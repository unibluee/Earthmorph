package io.geekcrimesunit.carriercraft.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.geekcrimesunit.carriercraft.R
import io.geekcrimesunit.carriercraft.data.ConfigRepository
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.SpoofStoreData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val icon: ImageBitmap?,
)

data class DiagnosticSnapshot(
    val simOperator: String = "",
    val simCountryIso: String = "",
    val simOperatorName: String = "",
    val networkOperator: String = "",
    val networkCountryIso: String = "",
    val networkOperatorName: String = "",
    val subscriptionInfoSummary: String = "",
    val configMccMnc: String = "",
    val sysPropSimNumeric: String = "",
    val sysPropNetNumeric: String = "",
    val sysPropSimIso: String = "",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _storeData = MutableStateFlow(ConfigRepository.load(application))
    val storeData: StateFlow<SpoofStoreData> = _storeData.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _diagnostics = MutableStateFlow(DiagnosticSnapshot())
    val diagnostics: StateFlow<DiagnosticSnapshot> = _diagnostics.asStateFlow()

    init {
        loadInstalledApps()
        refreshDiagnostics(application)
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingApps.value = true
            val pm = getApplication<Application>().packageManager
            val apps = runCatching {
                pm.getInstalledApplications(PackageManager.GET_META_DATA)
            }.getOrDefault(emptyList())

            val mapped = apps.mapNotNull { info ->
                runCatching {
                    val label = info.loadLabel(pm).toString().ifBlank { info.packageName }
                    val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    val icon = runCatching {
                        info.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
                    }.getOrNull()
                    InstalledAppItem(
                        packageName = info.packageName,
                        label = label,
                        isSystem = isSystem,
                        icon = icon,
                    )
                }.getOrNull()
            }.sortedWith(
                compareBy<InstalledAppItem> { it.isSystem }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            )

            _installedApps.value = mapped
            _isLoadingApps.value = false
        }
    }

    fun updateGlobalConfig(enabled: Boolean, config: AppSpoofConfig?) {
        val ctx = getApplication<Application>()
        _storeData.value = ConfigRepository.updateGlobal(ctx, enabled, config)
    }

    fun saveAppConfig(packageName: String, config: AppSpoofConfig) {
        val ctx = getApplication<Application>()
        _storeData.value = ConfigRepository.updateAppConfig(ctx, packageName, config)
    }

    fun removeAppConfig(packageName: String) {
        val ctx = getApplication<Application>()
        _storeData.value = ConfigRepository.removeAppConfig(ctx, packageName)
    }

    @SuppressLint("PrivateApi", "MissingPermission")
    @Suppress("DEPRECATION")
    fun refreshDiagnostics(localizedContext: Context) {
        val tm = localizedContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val resConfig = localizedContext.resources.configuration
        val emptyText = localizedContext.getString(R.string.diag_empty)

        val subSummary = runCatching {
            val sm = localizedContext.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
            val list = sm?.activeSubscriptionInfoList
            if (list.isNullOrEmpty()) {
                localizedContext.getString(R.string.diag_no_perm)
            } else {
                list.joinToString("\n") { sub ->
                    val mcc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        sub.mccString ?: sub.mcc.toString()
                    } else {
                        sub.mcc.toString()
                    }
                    val mnc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        sub.mncString ?: sub.mnc.toString()
                    } else {
                        sub.mnc.toString()
                    }
                    val slot = localizedContext.getString(R.string.diag_slot, sub.simSlotIndex + 1)
                    "$slot: $mcc$mnc (${sub.countryIso}) · ${sub.carrierName}"
                }
            }
        }.getOrElse { localizedContext.getString(R.string.diag_perm_needed) }

        fun getSysProp(key: String): String = runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String).orEmpty().ifBlank { emptyText }
        }.getOrDefault(localizedContext.getString(R.string.diag_unreadable))

        _diagnostics.value = DiagnosticSnapshot(
            simOperator = tm?.simOperator.orEmpty().ifBlank { emptyText },
            simCountryIso = tm?.simCountryIso.orEmpty().ifBlank { emptyText },
            simOperatorName = tm?.simOperatorName.orEmpty().ifBlank { emptyText },
            networkOperator = tm?.networkOperator.orEmpty().ifBlank { emptyText },
            networkCountryIso = tm?.networkCountryIso.orEmpty().ifBlank { emptyText },
            networkOperatorName = tm?.networkOperatorName.orEmpty().ifBlank { emptyText },
            subscriptionInfoSummary = subSummary,
            configMccMnc = "MCC=${resConfig.mcc}, MNC=${resConfig.mnc}",
            sysPropSimNumeric = getSysProp("gsm.sim.operator.numeric"),
            sysPropNetNumeric = getSysProp("gsm.operator.numeric"),
            sysPropSimIso = getSysProp("gsm.sim.operator.iso-country"),
        )
    }
}
