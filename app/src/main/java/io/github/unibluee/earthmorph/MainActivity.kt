package io.github.unibluee.earthmorph

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.unibluee.earthmorph.data.ConfigRepository
import io.github.unibluee.earthmorph.data.LocaleHelper
import io.github.unibluee.earthmorph.ui.MainScreen
import io.github.unibluee.earthmorph.ui.MainViewModel
import io.github.unibluee.earthmorph.ui.theme.EarthmorphTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EarthmorphTheme {
                val vm: MainViewModel = viewModel()
                MainScreen(
                    viewModel = vm,
                    onLanguageSelected = { tag ->
                        ConfigRepository.setLanguageTag(this, tag)
                        recreate()
                    }
                )
            }
        }
    }
}
