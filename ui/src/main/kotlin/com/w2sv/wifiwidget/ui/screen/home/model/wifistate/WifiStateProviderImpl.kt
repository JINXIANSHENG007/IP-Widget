package com.w2sv.wifiwidget.ui.screen.home.model.wifistate

import com.hoc081098.flowext.withLatestFrom
import com.w2sv.common.logging.logOnCancellation
import com.w2sv.domain.location.IsLocationEnabled
import com.w2sv.domain.networking.ActiveNetworkTransport
import com.w2sv.domain.networking.RemoteNetworkData
import com.w2sv.domain.networking.RemoteNetworkDataRepository
import com.w2sv.domain.networking.WifiStatus
import com.w2sv.domain.widget.WidgetConfig
import com.w2sv.domain.widget.WidgetConfigSource
import com.w2sv.domain.wifiproperty.presentation.WifiPropertyPresentationProvider
import com.w2sv.kotlinutils.coroutines.flow.collectOn
import com.w2sv.kotlinutils.makeIf
import com.w2sv.wifiwidget.ui.screen.home.synchronization.RemoteDataSynchronizer
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import slimber.log.d

/**
 * Combines reconciled remote requirements with independently observed presentation configuration,
 * published remote data, and location access. A changed requirement holds the previous displayed
 * state until synchronization catches up; local presentation changes need no repository work.
 */
@ViewModelScoped
class WifiStateProviderImpl @Inject constructor(
    remoteDataSynchronizer: RemoteDataSynchronizer,
    widgetConfigSource: WidgetConfigSource,
    wifiPropertyPresentationProvider: WifiPropertyPresentationProvider,
    remoteNetworkDataRepository: RemoteNetworkDataRepository,
    isLocationEnabled: IsLocationEnabled,
    private val scope: CoroutineScope
) : WifiStateProvider {
    private val locationAccessChanged = MutableSharedFlow<Unit>().apply {
        isLocationEnabled.flow
            .distinctUntilChanged()
            .collectOn(scope) { emit(Unit) }
    }

    private val presentationConfig = widgetConfigSource.flow
        .distinctUntilChanged { old, new ->
            old.propertyConfig == new.propertyConfig &&
                old.propertyOrder == new.propertyOrder &&
                old.accessPointNames == new.accessPointNames
        }

    private val locationAccessChangedWhileDependentPropertiesEnabled: Flow<Unit> = locationAccessChanged
        .withLatestFrom(presentationConfig) { _, config -> config }
        .filter { it.isAnyLocationAccessRequiringPropertyEnabled }
        .map { }
        .onStart { emit(Unit) }

    private val displayInputs = combine(
        remoteDataSynchronizer.inputs,
        presentationConfig,
        remoteNetworkDataRepository.data,
        locationAccessChangedWhileDependentPropertiesEnabled
    ) { reconciled, config, remoteData, _ ->
        makeIf(reconciled.remoteDataConfig == config.remoteDataConfig) {
            DisplayInputs(
                status = reconciled.status,
                transport = reconciled.activeNetworkTransport,
                isVpnActive = reconciled.isVpnActive,
                config = config,
                remoteData = remoteData
            )
        }
    }.filterNotNull()

    override val wifiState: StateFlow<WifiState> = displayInputs
        .mapLatest { inputs ->
            val displayStatus = when {
                inputs.isVpnActive -> WifiStatus.Vpn
                inputs.transport == ActiveNetworkTransport.Cellular -> WifiStatus.Cellular
                else -> inputs.status
            }
            when (displayStatus) {
                WifiStatus.Disabled -> WifiState.Disabled

                WifiStatus.NotConnected -> WifiState.Disconnected

                else -> {
                    d { "Computing connected network state for ${inputs.transport} ${inputs.status} ${inputs.remoteData} ${inputs.config}" }
                    WifiState.Connected(
                        status = displayStatus,
                        propertyPresentations = wifiPropertyPresentationProvider(
                            enabledProperties = inputs.config.enabledProperties.filter {
                                it.isApplicableTo(inputs.transport)
                            },
                            enabledIpSettings = inputs.config::enabledIpSettings,
                            remoteNetworkData = inputs.remoteData,
                            accessPointNames = inputs.config.accessPointNames,
                            transport = inputs.transport
                        )
                    )
                }
            }
        }
        .logOnCancellation("wifiState")
        .stateIn(scope, SharingStarted.WhileSubscribed(), WifiState.Disconnected)

    override fun onLocationAccessChanged() {
        scope.launch { locationAccessChanged.emit(Unit) }
    }
}

private data class DisplayInputs(
    val status: WifiStatus,
    val transport: ActiveNetworkTransport,
    val isVpnActive: Boolean,
    val config: WidgetConfig,
    val remoteData: RemoteNetworkData
)
