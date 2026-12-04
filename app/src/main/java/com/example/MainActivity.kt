package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.features.auth.AuthViewModel
import com.example.features.auth.GarageSplashScreen
import com.example.features.auth.LoginScreen
import com.example.ui.navigation.GarageMainShell
import com.example.ui.theme.GarageOSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val container = (application as GarageOSApplication).container

        setContent {
            GarageOSTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.factory(container.repository, container.preferences)
                )
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()

                val stage = when {
                    !authState.isSplashDone -> "SPLASH"
                    !authState.isUnlocked -> "AUTH_LOCK"
                    else -> "MAIN"
                }

                Crossfade(targetState = stage, label = "garageos_root_stage") { currentStage ->
                    when (currentStage) {
                        "SPLASH" -> GarageSplashScreen(
                            businessName = authState.settings.businessName,
                            address = authState.settings.address
                        )

                        "AUTH_LOCK" -> LoginScreen(
                            uiState = authState,
                            onEmailChange = authViewModel::updateEmail,
                            onPasswordChange = authViewModel::updatePassword,
                            onSubmit = authViewModel::submitLogin
                        )

                        else -> GarageMainShell(
                            container = container,
                            activeUser = authState.activeUser,
                            allUsers = authState.users,
                            workshopName = authState.settings.businessName,
                            onSwitchUser = { authViewModel.lockApp() },
                            onLockApp = authViewModel::lockApp
                        )
                    }
                }
            }
        }
    }
}
