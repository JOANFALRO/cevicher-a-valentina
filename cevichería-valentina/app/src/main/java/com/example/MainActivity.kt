package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreens
import com.example.ui.screens.ClientMenuScreen
import com.example.ui.theme.DeepNavySecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()

        // Safely extract our application container and initialize repository
        val app = application as CevicheriaApp
        val factory = MainViewModelFactory(app.repository)
        val viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val currentPage by viewModel.currentPage.collectAsState()
                val snackMessage by viewModel.snackbarMessage.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Switch active content according to MVVM navigation flow
                        when (currentPage) {
                            "login", "register" -> {
                                AuthScreens(viewModel = viewModel)
                            }
                            "admin_dashboard" -> {
                                AdminDashboardScreen(viewModel = viewModel)
                            }
                            else -> {
                                // Default Client screens (client_menu, client_orders, etc)
                                ClientMenuScreen(viewModel = viewModel)
                            }
                        }

                        // Reactive Toast / Snackbar feedback alert
                        AnimatedVisibility(
                            visible = snackMessage != null,
                            enter = slideInVertically(initialOffsetY = { -it }),
                            exit = slideOutVertically(targetOffsetY = { -it }),
                            modifier = Modifier.align(Alignment.TopCenter)
                        ) {
                            snackMessage?.let { msg ->
                                CardOverlayAlert(
                                    message = msg,
                                    onDismiss = { viewModel.clearSnackbar() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardOverlayAlert(
    message: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DeepNavySecondary)
            .clickable { onDismiss() }
            .padding(vertical = 12.dp, horizontal = 16.dp)
            .testTag("app_snackbar")
    ) {
        Text(
            text = message,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
