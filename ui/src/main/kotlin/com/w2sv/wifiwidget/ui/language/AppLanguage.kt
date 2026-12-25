package com.w2sv.wifiwidget.ui.language

import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.w2sv.core.resources.R

/** User-selectable app language. System follows the device language. */
enum class AppLanguage(@StringRes val labelRes: Int) {
    System(R.string.follow_system_language),
    English(R.string.language_english),
    SimplifiedChinese(R.string.language_simplified_chinese);

    fun apply() {
        AppCompatDelegate.setApplicationLocales(
            when (this) {
                System -> LocaleListCompat.getEmptyLocaleList()
                English -> LocaleListCompat.forLanguageTags("en")
                SimplifiedChinese -> LocaleListCompat.forLanguageTags("zh-CN")
            }
        )
    }
}

fun currentAppLanguage(): AppLanguage {
    val locales = AppCompatDelegate.getApplicationLocales()
    if (locales.isEmpty) return AppLanguage.System
    return when (locales[0]?.language?.lowercase()) {
        "zh" -> AppLanguage.SimplifiedChinese
        "en" -> AppLanguage.English
        else -> AppLanguage.System
    }
}
