package com.w2sv.wifiwidget.ui.screen.widgetconfig.wifiproperties

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.w2sv.composed.ui.unit.dpIfOrZero
import com.w2sv.domain.networking.AccessPointConnection
import com.w2sv.domain.widget.WidgetConfig
import com.w2sv.domain.wifiproperty.WifiProperty
import com.w2sv.wifiwidget.ui.screen.widgetconfig.UpdateWidgetConfig
import com.w2sv.wifiwidget.ui.screen.widgetconfig.WidgetConfigDialog
import com.w2sv.wifiwidget.ui.screen.widgetconfig.WidgetConfigListDimens

/** Renders cellular properties as checkable rows; their group order is independent of the Wi-Fi list. */
internal fun LazyListScope.cellularPropertyItems(
    properties: List<WifiProperty>,
    config: WidgetConfig,
    updateConfig: UpdateWidgetConfig,
    showDialog: (WidgetConfigDialog) -> Unit,
    accessPointConnection: AccessPointConnection,
    openAccessPointSheet: (AccessPointSheetPage) -> Unit
) {
    itemsIndexed(
        items = properties,
        key = { _, property -> "cellular_${property.protoId}" }
    ) { index, property ->
        val interactionSource = remember { MutableInteractionSource() }
        WifiPropertyConfigItem(
            state = rememberWifiPropertyConfigPresentationState(
                property = property,
                config = config,
                updateConfig = updateConfig,
                showDialog = showDialog,
                accessPointConnection = accessPointConnection,
                openAccessPointSheet = openAccessPointSheet,
                index = index,
                isDragging = false,
                propertyCount = properties.size
            ),
            modifier = Modifier.padding(
                bottom = dpIfOrZero(index == properties.lastIndex) { WidgetConfigListDimens.sectionSpacing }
            ),
            interactionSource = interactionSource
        )
    }
}
