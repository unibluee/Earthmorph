package io.geekcrimesunit.carriercraft.model

import androidx.annotation.StringRes
import io.geekcrimesunit.carriercraft.R
import org.json.JSONObject
import java.util.Locale

enum class RegionGroup(@StringRes val labelRes: Int) {
    EAST_ASIA(R.string.group_east_asia),
    NORTH_AMERICA(R.string.group_north_america),
    EUROPE(R.string.group_europe),
    SEA_SOUTH_ASIA(R.string.group_sea_south_asia),
    OCEANIA_SA(R.string.group_oceania_sa),
}

data class CarrierPreset(
    val id: String,
    val flag: String,
    val fallbackCountryName: String,
    val regionGroup: RegionGroup,
    val carrierName: String,
    val mcc: String,
    val mnc: String,
    val iso: String,
) {
    val operatorNumeric: String get() = "$mcc$mnc"

    fun localizedCountryName(locale: Locale = Locale.getDefault()): String {
        val name = Locale.Builder().setRegion(iso.uppercase(Locale.ROOT)).build()
            .getDisplayCountry(locale)
        return name.ifBlank { fallbackCountryName }
    }

    fun displayTitle(locale: Locale = Locale.getDefault()): String =
        "$flag ${localizedCountryName(locale)} · $carrierName"
}

data class AppSpoofConfig(
    val enabled: Boolean = true,
    val presetId: String? = null,
    val mcc: String = "",
    val mnc: String = "",
    val iso: String = "",
    val operatorName: String = "",
    val hookSim: Boolean = true,
    val hookNetwork: Boolean = true,
    val hookSubscription: Boolean = true,
    val hookConfiguration: Boolean = true,
    val hookSystemProperties: Boolean = true,
) {
    val operatorNumeric: String get() = "$mcc$mnc"
    val mccInt: Int? get() = mcc.toIntOrNull()
    val mncInt: Int? get() = mnc.toIntOrNull()

    fun isValid(): Boolean =
        enabled && mcc.length == 3 && mcc.all { it.isDigit() } &&
            mnc.length in 2..3 && mnc.all { it.isDigit() }

    fun toJsonObject(): JSONObject = JSONObject().apply {
        put("enabled", enabled)
        if (presetId != null) put("presetId", presetId)
        put("mcc", mcc)
        put("mnc", mnc)
        put("iso", iso.lowercase(Locale.ROOT))
        put("operatorName", operatorName)
        put("hookSim", hookSim)
        put("hookNetwork", hookNetwork)
        put("hookSubscription", hookSubscription)
        put("hookConfiguration", hookConfiguration)
        put("hookSystemProperties", hookSystemProperties)
    }

    fun toJsonString(): String = toJsonObject().toString()

    companion object {
        fun fromPreset(preset: CarrierPreset, enabled: Boolean = true): AppSpoofConfig =
            AppSpoofConfig(
                enabled = enabled,
                presetId = preset.id,
                mcc = preset.mcc,
                mnc = preset.mnc,
                iso = preset.iso.lowercase(Locale.ROOT),
                operatorName = preset.carrierName,
            )

        fun fromJsonObject(obj: JSONObject): AppSpoofConfig = AppSpoofConfig(
            enabled = obj.optBoolean("enabled", true),
            presetId = obj.optString("presetId", "").ifEmpty { null },
            mcc = obj.optString("mcc", ""),
            mnc = obj.optString("mnc", ""),
            iso = obj.optString("iso", "").lowercase(Locale.ROOT),
            operatorName = obj.optString("operatorName", ""),
            hookSim = obj.optBoolean("hookSim", true),
            hookNetwork = obj.optBoolean("hookNetwork", true),
            hookSubscription = obj.optBoolean("hookSubscription", true),
            hookConfiguration = obj.optBoolean("hookConfiguration", true),
            hookSystemProperties = obj.optBoolean("hookSystemProperties", true),
        )

        fun fromJsonString(json: String?): AppSpoofConfig? {
            if (json.isNullOrBlank()) return null
            return runCatching { fromJsonObject(JSONObject(json)) }.getOrNull()
        }
    }
}

data class SpoofStoreData(
    val globalEnabled: Boolean = false,
    val globalConfig: AppSpoofConfig? = null,
    val appConfigs: Map<String, AppSpoofConfig> = emptyMap(),
) {
    fun resolveForPackage(packageName: String): AppSpoofConfig? {
        val perApp = appConfigs[packageName]
        if (perApp != null) {
            return if (perApp.isValid()) perApp else null
        }
        val global = globalConfig
        return if (globalEnabled && global != null && global.isValid()) global else null
    }

    fun toJsonString(): String = JSONObject().apply {
        put("globalEnabled", globalEnabled)
        if (globalConfig != null) {
            put("globalConfig", globalConfig.toJsonObject())
        }
        val appsObj = JSONObject()
        appConfigs.forEach { (pkg, cfg) ->
            appsObj.put(pkg, cfg.toJsonObject())
        }
        put("appConfigs", appsObj)
    }.toString()

    companion object {
        fun fromJsonString(json: String?): SpoofStoreData {
            if (json.isNullOrBlank()) return SpoofStoreData()
            return runCatching {
                val root = JSONObject(json)
                val globalEnabled = root.optBoolean("globalEnabled", false)
                val globalConfig = root.optJSONObject("globalConfig")
                    ?.let { AppSpoofConfig.fromJsonObject(it) }
                val appMap = linkedMapOf<String, AppSpoofConfig>()
                val appsObj = root.optJSONObject("appConfigs")
                if (appsObj != null) {
                    val keys = appsObj.keys()
                    while (keys.hasNext()) {
                        val pkg = keys.next()
                        appsObj.optJSONObject(pkg)?.let {
                            appMap[pkg] = AppSpoofConfig.fromJsonObject(it)
                        }
                    }
                }
                SpoofStoreData(
                    globalEnabled = globalEnabled,
                    globalConfig = globalConfig,
                    appConfigs = appMap,
                )
            }.getOrDefault(SpoofStoreData())
        }
    }
}
