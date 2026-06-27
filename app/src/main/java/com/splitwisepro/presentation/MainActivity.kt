package com.splitwisepro.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.splitwisepro.domain.model.ThemeMode
import com.splitwisepro.domain.repository.AuthRepository
import com.splitwisepro.domain.repository.PreferencesRepository
import com.splitwisepro.presentation.navigation.SplitWiseNavHost
import com.splitwisepro.presentation.ui.theme.SplitWiseTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var authRepo: AuthRepository
    @Inject lateinit var prefsRepo: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { authRepo.restoreSession() }

        setContent {
            val session by authRepo.currentSession.collectAsState(initial = null)
            val themeMode by prefsRepo.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val accent by prefsRepo.accentColor.collectAsState(initial = 0xFF1B8A6B)

            SplitWiseTheme(themeMode = themeMode, accentColorArgb = accent) {
                SplitWiseNavHost(isLoggedIn = session != null)
            }
        }
    }
}
