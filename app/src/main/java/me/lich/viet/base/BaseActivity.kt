package me.lich.viet.base

import android.content.Context
import androidx.activity.ComponentActivity
import me.lich.viet.data.Language
import me.lich.viet.utils.LocaleManager

abstract class BaseActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Use SharedPreferences fallback like VietnamCalendarApplication
        val prefs = newBase.getSharedPreferences("settings", MODE_PRIVATE)
        val languageCode =
            prefs.getString("language", Language.VIETNAMESE.code) ?: Language.VIETNAMESE.code
        val language = Language.entries.find { it.code == languageCode } ?: Language.VIETNAMESE
        val localeContext = LocaleManager.setLocale(newBase, language)
        super.attachBaseContext(localeContext)
    }
}
