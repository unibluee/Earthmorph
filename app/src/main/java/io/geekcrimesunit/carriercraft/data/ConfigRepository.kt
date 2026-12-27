package io.geekcrimesunit.carriercraft.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.SpoofStoreData

object ConfigRepository {
    const val MODULE_PACKAGE = "io.geekcrimesunit.carriercraft"
    const val PREFS_NAME = "carrier_craft_prefs"
    const val KEY_STORE_JSON = "spoof_store_json"
    const val KEY_LANGUAGE_TAG = "app_language_tag"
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
}
