package io.geekcrimesunit.carriercraft.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

data class AppLanguageOption(
    val tag: String,
    val nativeName: String,
)

object LocaleHelper {
    val supportedLanguages: List<AppLanguageOption> = listOf(
        AppLanguageOption("", "System Default"),
        AppLanguageOption("zh-TW", "繁體中文"),
        AppLanguageOption("zh-CN", "简体中文"),
        AppLanguageOption("en", "English"),
        AppLanguageOption("es", "Español"),
        AppLanguageOption("ja", "日本語"),
        AppLanguageOption("ko", "한국어"),
    )

    fun wrapContext(base: Context): Context {
        val tag = ConfigRepository.getLanguageTag(base)
        if (tag.isBlank()) return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    fun currentLocale(context: Context): Locale {
        val tag = ConfigRepository.getLanguageTag(context)
        return if (tag.isBlank()) {
            context.resources.configuration.locales[0] ?: Locale.getDefault()
        } else {
            Locale.forLanguageTag(tag)
        }
    }
}
