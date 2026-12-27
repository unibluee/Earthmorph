package io.geekcrimesunit.carriercraft.xposed

import android.app.Application
import android.content.Context
import android.net.Uri
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.geekcrimesunit.carriercraft.data.ConfigRepository
import io.geekcrimesunit.carriercraft.model.AppSpoofConfig
import io.geekcrimesunit.carriercraft.model.SpoofStoreData
import io.geekcrimesunit.carriercraft.provider.ConfigProvider

class XposedEntry : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        val pkg = lpparam.packageName ?: return

        if (pkg == ConfigRepository.MODULE_PACKAGE) {
            hookSelfStatus(lpparam.classLoader)
        }

        // Channel A: XSharedPreferences (fast, works immediately in Root LSPosed)
        val xspConfig = loadFromXSharedPreferences(pkg)
        if (xspConfig != null) {
            XposedBridge.log("[CarrierCraft] [$pkg] Loaded via XSharedPreferences -> ${xspConfig.operatorNumeric} (${xspConfig.iso})")
            CarrierHooks.installIfNeeded(lpparam.classLoader, xspConfig)
            return
        }

        // Channel B: ContentProvider on Application.attach (for non-root LSPatch Local & Integrated)
        runCatching {
            XposedHelpers.findAndHookMethod(
                Application::class.java,
                "attach",
                Context::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val ctx = param.args.firstOrNull() as? Context ?: return
                        val providerConfig = loadFromContentProvider(ctx, pkg)
                        if (providerConfig != null) {
                            XposedBridge.log("[CarrierCraft] [$pkg] Loaded via ContentProvider (LSPatch) -> ${providerConfig.operatorNumeric} (${providerConfig.iso})")
                            CarrierHooks.installIfNeeded(lpparam.classLoader, providerConfig)
                        }
                    }
                }
            )
        }.onFailure {
            XposedBridge.log("[CarrierCraft] Failed to hook Application.attach for $pkg: ${it.message}")
        }
    }

    private fun hookSelfStatus(classLoader: ClassLoader) {
        runCatching {
            val statusClass = XposedHelpers.findClass(
                "io.geekcrimesunit.carriercraft.xposed.ModuleStatus",
                classLoader
            )
            XposedHelpers.findAndHookMethod(
                statusClass,
                "isModuleActive",
                XC_MethodReplacement.returnConstant(true)
            )
            val bridgeVersion = runCatching { XposedBridge.getXposedVersion() }.getOrDefault(82)
            XposedHelpers.findAndHookMethod(
                statusClass,
                "getFrameworkInfo",
                XC_MethodReplacement.returnConstant("Xposed API $bridgeVersion")
            )
        }
    }

    private fun loadFromXSharedPreferences(packageName: String): AppSpoofConfig? {
        return runCatching {
            val prefs = XSharedPreferences(ConfigRepository.MODULE_PACKAGE, ConfigRepository.PREFS_NAME)
            if (!prefs.file.canRead()) return null
            prefs.reload()
            val json = prefs.getString(ConfigRepository.KEY_STORE_JSON, null)
            val store = SpoofStoreData.fromJsonString(json)
            store.resolveForPackage(packageName)
        }.getOrNull()
    }

    private fun loadFromContentProvider(context: Context, packageName: String): AppSpoofConfig? {
        return runCatching {
            val uri = Uri.parse("content://${ConfigRepository.PROVIDER_AUTHORITY}/config/$packageName")
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(ConfigProvider.COL_CONFIG_JSON)
                    if (idx >= 0) {
                        val json = cursor.getString(idx)
                        return AppSpoofConfig.fromJsonString(json)
                    }
                }
            }
            null
        }.getOrNull()
    }
}
