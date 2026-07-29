package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ui.NutritionViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NutritionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)

                    when (viewModel.currentScreen) {
                        "splash" -> SplashScreen(modifier = contentModifier)
                        "onboarding" -> OnboardingScreen(
                            onGetStarted = { viewModel.navigateTo("login") },
                            modifier = contentModifier
                        )
                        "login" -> LoginScreen(
                            viewModel = viewModel,
                            onNavigateToRegister = { viewModel.navigateTo("register") },
                            modifier = contentModifier
                        )
                        "register" -> RegisterScreen(
                            viewModel = viewModel,
                            onNavigateToLogin = { viewModel.navigateTo("login") },
                            modifier = contentModifier
                        )
                        "forgot_password" -> ForgotPasswordScreen(
                            viewModel = viewModel,
                            onNavigateToLogin = { viewModel.navigateTo("login") },
                            modifier = contentModifier
                        )
                        "email_verification" -> EmailVerificationScreen(
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                        "complete_profile" -> CompleteProfileScreen(
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                        "dashboard" -> DashboardScreen(
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
