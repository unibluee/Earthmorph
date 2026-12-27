package io.geekcrimesunit.carriercraft.xposed

import android.content.res.Configuration
import android.content.res.Resources
import android.telephony.SubscriptionInfo
import android.telephony.TelephonyManager
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import java.util.concurrent.atomic.AtomicBoolean

object CarrierHooks {
    private val installed = AtomicBoolean(false)

    @Volatile
    private var activeConfig: AppSpoofConfig? = null

    fun installIfNeeded(classLoader: ClassLoader, initialConfig: AppSpoofConfig) {
        activeConfig = initialConfig
        if (!installed.compareAndSet(false, true)) return

        hookSimTelephony()
        hookNetworkTelephony()
        hookSubscriptionInfo()
        hookResourcesConfiguration()
        hookSystemProperties(classLoader)
    }

    private fun hookSimTelephony() {
        val tmClass = TelephonyManager::class.java

        hookAll(tmClass, "getSimOperator", "getSimOperatorNumeric", "getSimOperatorNumericForPhone") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSim && cfg.isValid()) cfg.operatorNumeric else null
        }

        hookAll(tmClass, "getSimCountryIso", "getSimCountryIsoForPhone") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSim && cfg.isValid() && cfg.iso.isNotEmpty()) cfg.iso else null
        }

        hookAll(tmClass, "getSimOperatorName", "getSimOperatorNameForPhone") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSim && cfg.isValid() && cfg.operatorName.isNotEmpty()) cfg.operatorName else null
        }
    }

    private fun hookNetworkTelephony() {
        val tmClass = TelephonyManager::class.java

        hookAll(tmClass, "getNetworkOperator", "getNetworkOperatorForPhone") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookNetwork && cfg.isValid()) cfg.operatorNumeric else null
        }

        hookAll(tmClass, "getNetworkCountryIso", "getNetworkCountryIsoForPhone") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookNetwork && cfg.isValid() && cfg.iso.isNotEmpty()) cfg.iso else null
        }

        hookAll(tmClass, "getNetworkOperatorName") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookNetwork && cfg.isValid() && cfg.operatorName.isNotEmpty()) cfg.operatorName else null
        }
    }

    private fun hookSubscriptionInfo() {
        val subClass = SubscriptionInfo::class.java

        hookAll(subClass, "getMccString") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid()) cfg.mcc else null
        }

        hookAll(subClass, "getMncString") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid()) cfg.mnc else null
        }

        hookAll(subClass, "getMcc") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid()) cfg.mccInt else null
        }

        hookAll(subClass, "getMnc") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid()) cfg.mncInt else null
        }

        hookAll(subClass, "getCountryIso") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid() && cfg.iso.isNotEmpty()) cfg.iso else null
        }

        hookAll(subClass, "getCarrierName", "getDisplayName") {
            val cfg = activeConfig ?: return@hookAll null
            if (cfg.hookSubscription && cfg.isValid() && cfg.operatorName.isNotEmpty()) cfg.operatorName else null
        }
    }

    private fun hookResourcesConfiguration() {
        runCatching {
            XposedBridge.hookAllMethods(
                Resources::class.java,
                "getConfiguration",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val cfg = activeConfig ?: return
                        if (!cfg.hookConfiguration || !cfg.isValid()) return
                        val resConfig = param.result as? Configuration ?: return
                        cfg.mccInt?.let { resConfig.mcc = it }
                        cfg.mncInt?.let { resConfig.mnc = it }
                    }
                }
            )
        }
    }

    private fun hookSystemProperties(classLoader: ClassLoader) {
        runCatching {
            val sysPropClass = XposedHelpers.findClass("android.os.SystemProperties", classLoader)
            XposedBridge.hookAllMethods(
                sysPropClass,
                "get",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val cfg = activeConfig ?: return
                        if (!cfg.hookSystemProperties || !cfg.isValid()) return
                        val key = param.args.firstOrNull() as? String ?: return
                        val replacement = when (key) {
                            "gsm.sim.operator.numeric" -> if (cfg.hookSim) cfg.operatorNumeric else null
                            "gsm.operator.numeric" -> if (cfg.hookNetwork) cfg.operatorNumeric else null
                            "gsm.sim.operator.iso-country" -> if (cfg.hookSim && cfg.iso.isNotEmpty()) cfg.iso else null
                            "gsm.operator.iso-country" -> if (cfg.hookNetwork && cfg.iso.isNotEmpty()) cfg.iso else null
                            "gsm.sim.operator.alpha" -> if (cfg.hookSim && cfg.operatorName.isNotEmpty()) cfg.operatorName else null
                            "gsm.operator.alpha" -> if (cfg.hookNetwork && cfg.operatorName.isNotEmpty()) cfg.operatorName else null
                            else -> null
                        }
                        if (replacement != null) {
                            param.result = replacement
                        }
                    }
                }
            )
        }
    }

    private fun hookAll(
        clazz: Class<*>,
        vararg methodNames: String,
        valueProvider: () -> Any?
    ) {
        val callback = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val value = valueProvider()
                if (value != null) {
                    param.result = value
                }
            }
        }
        methodNames.forEach { name ->
            runCatching {
                XposedBridge.hookAllMethods(clazz, name, callback)
            }
        }
    }
}
