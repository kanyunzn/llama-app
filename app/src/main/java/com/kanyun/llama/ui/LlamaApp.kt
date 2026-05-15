package com.kanyun.llama.ui

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kanyun.llama.data.AppSettings
import com.kanyun.llama.ui.chat.ChatScreen
import com.kanyun.llama.ui.setup.ServerSetupScreen
import kotlinx.coroutines.flow.first

@Composable
fun LlamaApp() {
    val context = LocalContext.current
    val settings = remember { AppSettings(context) }
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val savedUrl = settings.serverUrl.first()
        startDestination = if (savedUrl.isNotEmpty()) "chat" else "setup"
    }

    startDestination?.let { dest ->
        NavHost(navController = navController, startDestination = dest) {
            composable("setup") {
                ServerSetupScreen(
                    onConnected = {
                        navController.navigate("chat") {
                            popUpTo("setup") { inclusive = true }
                        }
                    }
                )
            }
            composable("chat") {
                ChatScreen(
                    onChangeServer = {
                        navController.navigate("setup") {
                            popUpTo("chat") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
