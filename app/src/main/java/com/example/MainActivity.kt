package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ThemeMode
import com.example.ui.ZabangahViewModel
import com.example.ui.navigation.ZabangahRoot
import com.example.ui.theme.ZabangahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as ZabangahApp).container

        setContent {
            val vm: ZabangahViewModel = viewModel(factory = ZabangahViewModel.factory(appContainer))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val placementSession by vm.placementSession.collectAsStateWithLifecycle()
            val placementResult by vm.placementResult.collectAsStateWithLifecycle()

            val darkTheme = when (uiState.prefs.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ZabangahTheme(darkTheme = darkTheme) {
                    ZabangahRoot(
                        uiState = uiState,
                        placementSession = placementSession,
                        placementResult = placementResult,
                        isDarkTheme = darkTheme,
                        viewModel = vm
                    )
                }
            }
        }
    }
}
