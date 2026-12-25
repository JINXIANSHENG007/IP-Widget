package com.w2sv.wifiwidget.ui.screen.home.components.navdrawer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.w2sv.androidutils.os.dynamicColorsSupported
import com.w2sv.composed.layout.Margins
import com.w2sv.composed.layout.TLayout
import com.w2sv.core.resources.R
import com.w2sv.wifiwidget.ui.designsystem.ThemeSelectionRow
import com.w2sv.wifiwidget.ui.designsystem.theme.ThemeController
import com.w2sv.wifiwidget.ui.designsystem.theme.explanation
import com.w2sv.wifiwidget.ui.util.VerticalAnimatedVisibility
import com.w2sv.wifiwidget.ui.util.useDarkTheme

private object NavDrawerTokens {
    val actionPadding = PaddingValues(top = 8.dp)
    val groupHeaderPadding = PaddingValues(top = 20.dp)
}

private object ContentType {
    const val ACTION = "action"
    const val HEADER = "header"
}

internal fun LazyListScope.navDrawerItems(
    themeController: ThemeController,
    onLocationAccessClick: () -> Unit,
    onLanguageClick: () -> Unit,
    @StringRes languageLabelRes: Int
) {
    header(R.string.appearance)
    item(key = R.string.theme, contentType = ContentType.ACTION) {
        DrawerRow(
            iconRes = R.drawable.ic_nightlight_24,
            labelRes = R.string.theme,
            modifier = Modifier.fillMaxWidth()
        ) {
            ThemeSelectionRow(
                selected = themeController.settings.theme,
                onSelect = { theme -> themeController.updateSettings { it.copy(theme = theme) } },
                badgeOutlineColor = MaterialTheme.colorScheme.surfaceContainerLow,
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            )
        }
    }
    item(key = R.string.amoled_black, contentType = ContentType.ACTION) {
        VerticalAnimatedVisibility(visible = useDarkTheme(themeController.settings.theme)) {
            DrawerSwitchRow(
                iconRes = R.drawable.ic_contrast_24,
                labelRes = R.string.amoled_black,
                explanationRes = R.string.amoled_black_explanation,
                checked = themeController.settings.useAmoledBlackTheme,
                onCheckedChange = { enabled -> themeController.updateSettings { it.copy(useAmoledBlackTheme = enabled) } }
            )
        }
    }
    item(key = R.string.dynamic_colors, contentType = ContentType.ACTION) {
        VerticalAnimatedVisibility(visible = dynamicColorsSupported) {
            DrawerSwitchRow(
                iconRes = R.drawable.ic_palette_24,
                labelRes = R.string.dynamic_colors,
                explanationRes = R.string.use_colors_derived_from_your_wallpaper,
                checked = themeController.settings.useDynamicColors,
                onCheckedChange = { enabled -> themeController.updateSettings { it.copy(useDynamicColors = enabled) } }
            )
        }
    }

    header(R.string.settings)
    item(key = R.string.location_access, contentType = ContentType.ACTION) {
        DrawerActionRow(
            iconRes = R.drawable.ic_location_on_24,
            labelRes = R.string.location_access,
            onClick = onLocationAccessClick
        )
    }
    item(key = R.string.language, contentType = ContentType.ACTION) {
        DrawerActionRow(
            iconRes = R.drawable.ic_translate_24,
            labelRes = R.string.language,
            explanationRes = languageLabelRes,
            onClick = onLanguageClick
        )
    }

}

private fun LazyListScope.header(@StringRes titleRes: Int) {
    item(key = titleRes, contentType = ContentType.HEADER) {
        Text(
            text = stringResource(titleRes),
            modifier = Modifier
                .padding(NavDrawerTokens.groupHeaderPadding)
                .semantics { heading() },
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DrawerActionRow(
    @DrawableRes iconRes: Int,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes explanationRes: Int? = null
) {
    DrawerRow(
        iconRes = iconRes,
        labelRes = labelRes,
        explanationRes = explanationRes,
        modifier = modifier
            .fillMaxWidth()
            .padding(NavDrawerTokens.actionPadding)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    )
}

@Composable
private fun DrawerSwitchRow(
    @DrawableRes iconRes: Int,
    @StringRes labelRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes explanationRes: Int? = null
) {
    DrawerRow(
        iconRes = iconRes,
        labelRes = labelRes,
        explanationRes = explanationRes,
        modifier = modifier
            .fillMaxWidth()
            .padding(NavDrawerTokens.actionPadding)
            .clip(MaterialTheme.shapes.large)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
    ) {
        Switch(checked = checked, onCheckedChange = null, modifier = Modifier.minimumInteractiveComponentSize())
    }
}

@Composable
private fun DrawerRow(
    @DrawableRes iconRes: Int,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier,
    @StringRes explanationRes: Int? = null,
    trailing: (@Composable BoxScope.() -> Unit)? = null
) {
    TLayout(modifier = modifier) {
        leading {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(28.dp)
            )
        }
        central(margins = Margins(start = 16.dp)) {
            Text(
                text = stringResource(labelRes),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
        explanationRes?.let { res ->
            below { Text(text = stringResource(res), style = MaterialTheme.typography.explanation) }
        }
        trailing?.let { trailing(content = it) }
    }
}

