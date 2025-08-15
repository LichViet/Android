package me.lich.viet.utils

import android.content.Context
import android.content.res.Configuration
import me.lich.viet.data.Language
import java.util.Locale

object LocaleManager {

    fun setLocale(context: Context, language: Language): Context {
        // Always use Vietnamese locale
        val locale = Locale.Builder().setLanguage("vi").setRegion("VN").build()

        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)

        config.setLocale(locale)

        val newContext = context.createConfigurationContext(config)

        return newContext
    }
}
