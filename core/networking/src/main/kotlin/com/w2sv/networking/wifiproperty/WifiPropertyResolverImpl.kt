package com.w2sv.networking.wifiproperty

import android.annotation.SuppressLint
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.CellInfo
import android.telephony.CellSignalStrength
import android.telephony.CellSignalStrengthCdma
import android.telephony.CellSignalStrengthGsm
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.CellSignalStrengthWcdma
import android.telephony.SignalStrength
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import com.w2sv.domain.location.IsLocationEnabled
import com.w2sv.domain.networking.ActiveNetworkTransport
import com.w2sv.domain.networking.RemoteNetworkData
import com.w2sv.domain.wifiproperty.ResolvedWifiProperty
import com.w2sv.domain.wifiproperty.WifiProperty
import com.w2sv.domain.wifiproperty.WifiPropertyResolver
import com.w2sv.domain.wifiproperty.settings.IpSetting
import com.w2sv.kotlinutils.coroutines.runCatchingCancellable
import com.w2sv.networking.connectivity.systemIpAddresses
import com.w2sv.networking.connectivity.wifiNetworkSnapshot
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import slimber.log.e

internal class WifiPropertyResolverImpl @Inject constructor(
    private val wifiManager: WifiManager,
    private val connectivityManager: ConnectivityManager,
    private val telephonyManager: TelephonyManager,
    private val isLocationEnabled: IsLocationEnabled
) : WifiPropertyResolver {

    override suspend fun invoke(
        enabledProperties: List<WifiProperty>,
        enabledIpSettings: (WifiProperty.IpProperty) -> List<IpSetting>,
        remoteNetworkData: RemoteNetworkData,
        transport: ActiveNetworkTransport
    ): List<ResolvedWifiProperty> =
        withContext(Dispatchers.Default) {
            val wifiSnapshot = captureWifiSnapshot(remoteNetworkData, transport)

            enabledProperties.map { property ->
                ensureActive()

                val values = runCatchingCancellable {
                    property.resolve(
                        wifiSnapshot,
                        enabledIpSettings
                    )
                }
                    .getOrElse { throwable ->
                        e { "Failed resolving property $property; $throwable" }
                        throw CancellationException()
                    }

                ResolvedWifiProperty(property = property, values = values)
            }
        }

    /** Collects the local link once so all IP properties in this pass use the same addresses. */
    @Suppress("DEPRECATION")
    private fun captureWifiSnapshot(
        remoteNetworkData: RemoteNetworkData,
        transport: ActiveNetworkTransport
    ): WifiSnapshot {
        val defaultNetwork = connectivityManager.activeNetwork
        val defaultCapabilities = defaultNetwork?.let(connectivityManager::getNetworkCapabilities)
        // NAT64 and classified addresses must come from the same identified link.
        val wifiLinkProperties = connectivityManager.wifiNetworkSnapshot(
            wifiEnabled = wifiManager.isWifiEnabled,
            defaultNetwork = defaultNetwork,
            defaultCapabilities = defaultCapabilities
        ).linkProperties
        val linkProperties = if (transport == ActiveNetworkTransport.Cellular) {
            defaultNetwork?.let(connectivityManager::getLinkProperties)
        } else {
            wifiLinkProperties
        }
        return WifiSnapshot(
            connectionInfo = wifiManager.connectionInfo,
            dhcpInfo = wifiManager.dhcpInfo,
            linkProperties = linkProperties,
            publicIps = remoteNetworkData.publicIps,
            systemIps = linkProperties.systemIpAddresses(),
            ipApiData = remoteNetworkData.ipApiData,
            isLocationEnabled = isLocationEnabled(),
            isVpnActive = defaultCapabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true,
            cellular = captureCellularSnapshot(defaultCapabilities, transport)
        )
    }

    private fun captureCellularSnapshot(
        capabilities: NetworkCapabilities?,
        transport: ActiveNetworkTransport
    ): CellularSnapshot? {
        if (transport != ActiveNetworkTransport.Cellular) return null

        val carrierName = try {
            telephonyManager.networkOperatorName
                ?.takeIf { it.isNotBlank() }
                ?: telephonyManager.simOperatorName?.takeIf { it.isNotBlank() }
        } catch (exception: SecurityException) {
            e { "Cellular carrier name requires phone permission: $exception" }
            null
        }
        val capabilitySignal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            capabilities?.signalStrength
        } else {
            null
        }
        // Some platform versions expose dBm here, others a 0–4 level; the value ranges differ.
        val capabilitySignalDbm = capabilitySignal?.takeIf { it in -200..-1 }
        val capabilitySignalLevel = capabilitySignal?.takeIf { it in 0..4 }
        val telephonySignal = telephonySignalStrength()
        val primaryCell = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            telephonySignal?.cellSignalStrengths.orEmpty().primaryCellOrNull()
        } else {
            null
        }
        val signalStrengthDbm = capabilitySignalDbm ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            primaryCell?.dbmOrNull()
                ?: telephonySignal?.cellSignalStrengths.orEmpty().firstOrNull()?.dbmOrNull()
        } else {
            null
        }
        val signalLevel = capabilitySignalLevel
            ?: telephonySignal?.levelOrNull()
            ?: signalStrengthDbm?.let(::signalBarsForDbm)
        return CellularSnapshot(
            carrierName = carrierName,
            networkType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                primaryCell?.networkTypeLabel()
            } else {
                null
            } ?: telephonyNetworkTypeLabel(),
            signalStrengthDbm = signalStrengthDbm,
            signalLevel = signalLevel
        )
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun telephonySignalStrength(): SignalStrength? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                telephonyManager.signalStrength
            } catch (exception: SecurityException) {
                e { "Cellular signal strength requires phone or location permission: $exception" }
                null
            }
        } else {
            null
        }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun telephonyNetworkTypeLabel(): String? =
        try {
            telephonyManager.dataNetworkType.toNetworkTypeLabel()
        } catch (exception: SecurityException) {
            null
        }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun List<CellSignalStrength>.primaryCellOrNull(): CellSignalStrength? =
    firstOrNull { it is CellSignalStrengthNr }
        ?: firstOrNull { it is CellSignalStrengthLte }
        ?: firstOrNull { it is CellSignalStrengthWcdma }
        ?: firstOrNull { it is CellSignalStrengthGsm }
        ?: firstOrNull { it is CellSignalStrengthCdma }
        ?: firstOrNull()

@RequiresApi(Build.VERSION_CODES.Q)
private fun CellSignalStrength.networkTypeLabel(): String? =
    when (this) {
        is CellSignalStrengthNr -> "5G NR"
        is CellSignalStrengthLte -> "4G LTE"
        is CellSignalStrengthWcdma -> "3G"
        is CellSignalStrengthGsm -> "2G"
        is CellSignalStrengthCdma -> "CDMA"
        else -> null
    }

private fun CellSignalStrength.dbmOrNull(): Int? =
    dbm.takeIf { it != CellInfo.UNAVAILABLE && it in -200..-1 }

private fun CellSignalStrength.levelOrNull(): Int? =
    level.takeIf { it in 0..4 }

/** Fallback 0–4 bars when the platform exposes dBm but no display level. */
private fun signalBarsForDbm(dbm: Int): Int =
    when {
        dbm >= -75 -> 4
        dbm >= -90 -> 3
        dbm >= -105 -> 2
        dbm >= -120 -> 1
        else -> 0
    }

@RequiresApi(Build.VERSION_CODES.P)
private fun SignalStrength.levelOrNull(): Int? =
    level.takeIf { it in 0..4 }

@Suppress("DEPRECATION")
private fun Int.toNetworkTypeLabel(): String =
    when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && this == TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
        this == TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        this in listOf(
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_HSPAP,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA,
            TelephonyManager.NETWORK_TYPE_UMTS
        ) -> "3G"
        this in listOf(
            TelephonyManager.NETWORK_TYPE_GPRS,
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_GSM
        ) -> "2G"
        this in listOf(
            TelephonyManager.NETWORK_TYPE_CDMA,
            TelephonyManager.NETWORK_TYPE_1xRTT,
            TelephonyManager.NETWORK_TYPE_EVDO_0,
            TelephonyManager.NETWORK_TYPE_EVDO_A,
            TelephonyManager.NETWORK_TYPE_EVDO_B,
            TelephonyManager.NETWORK_TYPE_EHRPD
        ) -> "CDMA"
        this == TelephonyManager.NETWORK_TYPE_IWLAN -> "Wi-Fi calling"
        else -> "Unknown"
    }
