package com.w2sv.wifiwidget.ui.screen.widgetconfig.wifiproperties

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.w2sv.core.resources.R
import com.w2sv.wifiwidget.ui.designsystem.IconHeadline
import com.w2sv.wifiwidget.ui.designsystem.SupportingTextWithInfoIcon
import com.w2sv.wifiwidget.ui.screen.widgetconfig.WidgetConfigListDimens

@Composable
internal fun CellularPropertiesConfigHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.testTag("cellular_properties_section")) {
        IconHeadline(
            iconRes = R.drawable.ic_cellular_24,
            stringRes = R.string.cellular_properties,
            modifier = Modifier.fillMaxWidth()
        )
        SupportingTextWithInfoIcon(
            text = stringResource(R.string.cellular_properties_information),
            iconTextSpacing = 14.dp,
            modifier = Modifier.padding(bottom = WidgetConfigListDimens.wifiHeaderToItemsSpacing)
        )
    }
}
