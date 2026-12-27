package io.geekcrimesunit.carriercraft.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.SpoofStoreData

enum class UiStyle(val key: String) {
    MATERIAL("material"),
    MIUIX("miuix"),
    LIQUID_GLASS("liquid_glass");

    companion object {
        fun fromKey(key: String?): UiStyle =
            entries.firstOrNull { it.key == key } ?: MATERIAL
    }
}

data class ThemeSettings(
    val uiStyle: UiStyle = UiStyle.MATERIAL,
    val useDynamicColor: Boolean = true,
    val presetColorIndex: Int = 0,
)

object ConfigRepository {
    const val MODULE_PACKAGE = "io.geekcrimesunit.carriercraft"
    const val PREFS_NAME = "carrier_craft_prefs"
    const val KEY_STORE_JSON = "spoof_store_json"
    const val KEY_LANGUAGE_TAG = "app_language_tag"
    const val KEY_UI_STYLE = "ui_style"
    const val KEY_USE_DYNAMIC_COLOR = "use_dynamic_color"
    const val KEY_PRESET_COLOR_INDEX = "preset_color_index"
    const val PROVIDER_AUTHORITY = "io.geekcrimesunit.carriercraft.provider"

    @SuppressLint("WorldReadableFiles")
    @Suppress("DEPRECATION")
    private fun getPrefs(context: Context): SharedPreferences {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: SecurityException) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun load(context: Context): SpoofStoreData {
        val json = getPrefs(context).getString(KEY_STORE_JSON, null)
        return SpoofStoreData.fromJsonString(json)
    }

    fun save(context: Context, data: SpoofStoreData) {
        getPrefs(context).edit()
            .putString(KEY_STORE_JSON, data.toJsonString())
            .apply()
    }

    fun updateGlobal(context: Context, enabled: Boolean, config: AppSpoofConfig?): SpoofStoreData {
        val current = load(context)
        val updated = current.copy(globalEnabled = enabled, globalConfig = config)
        save(context, updated)
        return updated
    }

    fun updateAppConfig(context: Context, packageName: String, config: AppSpoofConfig): SpoofStoreData {
        val current = load(context)
        val newMap = current.appConfigs.toMutableMap().apply {
            put(packageName, config)
        }
        val updated = current.copy(appConfigs = newMap)
        save(context, updated)
        return updated
    }

    fun removeAppConfig(context: Context, packageName: String): SpoofStoreData {
        val current = load(context)
        val newMap = current.appConfigs.toMutableMap().apply {
            remove(packageName)
        }
        val updated = current.copy(appConfigs = newMap)
        save(context, updated)
        return updated
    }

    fun getLanguageTag(context: Context): String =
        getPrefs(context).getString(KEY_LANGUAGE_TAG, "").orEmpty()

    fun setLanguageTag(context: Context, tag: String) {
        getPrefs(context).edit()
            .putString(KEY_LANGUAGE_TAG, tag)
            .apply()
    }

    fun loadThemeSettings(context: Context): ThemeSettings {
        val prefs = getPrefs(context)
        return ThemeSettings(
            uiStyle = UiStyle.fromKey(prefs.getString(KEY_UI_STYLE, UiStyle.MATERIAL.key)),
            useDynamicColor = prefs.getBoolean(KEY_USE_DYNAMIC_COLOR, true),
            presetColorIndex = prefs.getInt(KEY_PRESET_COLOR_INDEX, 0).coerceIn(0, 5),
        )
    }

    fun saveThemeSettings(context: Context, settings: ThemeSettings) {
        getPrefs(context).edit()
            .putString(KEY_UI_STYLE, settings.uiStyle.key)
            .putBoolean(KEY_USE_DYNAMIC_COLOR, settings.useDynamicColor)
            .putInt(KEY_PRESET_COLOR_INDEX, settings.presetColorIndex)
            .apply()
    }
}
