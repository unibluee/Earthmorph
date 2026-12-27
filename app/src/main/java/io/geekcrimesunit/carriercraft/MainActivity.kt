package io.geekcrimesunit.carriercraft

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import io.geekcrimesunit.carriercraft.data.ConfigRepository
import io.geekcrimesunit.carriercraft.data.LocaleHelper
import io.geekcrimesunit.carriercraft.ui.MainScreen
import io.geekcrimesunit.carriercraft.ui.MainViewModel
import io.geekcrimesunit.carriercraft.ui.theme.CarrierCraftTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeSettings by remember { mutableStateOf(ConfigRepository.loadThemeSettings(this)) }
            CarrierCraftTheme(settings = themeSettings) {
                val vm: MainViewModel = viewModel()
                MainScreen(
                    viewModel = vm,
                    themeSettings = themeSettings,
                    onThemeSettingsChanged = { updated ->
                        themeSettings = updated
                        ConfigRepository.saveThemeSettings(this, updated)
                    },
                    onLanguageSelected = { tag ->
                        ConfigRepository.setLanguageTag(this, tag)
                        recreate()
                    }
                )
            }
        }
    }
}
