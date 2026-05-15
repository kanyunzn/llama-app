package com.kanyun.llama.ui.setup

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanyun.llama.data.AppSettings
import com.kanyun.llama.network.LlamaApiClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSetupScreen(onConnected: () -> Unit) {
    val context = LocalContext.current
    val settings = remember { AppSettings(context) }
    val scope = rememberCoroutineScope()
    
    var serverUrl by remember { mutableStateOf("") }
    var isTesting by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }

    // Load saved URL
    LaunchedEffect(Unit) {
        settings.serverUrl.collect { saved ->
            if (saved.isNotEmpty() && serverUrl.isEmpty()) {
                serverUrl = saved
            }
        }
    }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Text(
                    text = "Llama",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    text = "连接你的 llama.cpp 服务器",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // URL Input
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { 
                        serverUrl = it
                        statusMessage = null
                        isSuccess = false
                    },
                    label = { Text("服务器地址") },
                    placeholder = { Text("http://192.168.3.44:8035") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (serverUrl.isNotBlank()) {
                                isTesting = true
                                statusMessage = null
                                val client = LlamaApiClient(serverUrl.trimEnd('/'))
                                client.testConnection(object : LlamaApiClient.ConnectionCallback {
                                    override fun onSuccess() {
                                        scope.launch {
                                            settings.saveServerUrl(serverUrl)
                                        }
                                        isTesting = false
                                        isSuccess = true
                                        statusMessage = "✅ 连接成功！"
                                        onConnected()
                                    }
                                    override fun onError(message: String) {
                                        isTesting = false
                                        isSuccess = false
                                        statusMessage = "❌ $message"
                                    }
                                })
                            }
                        }
                    ),
                    enabled = !isTesting
                )

                // Status message
                AnimatedVisibility(visible = statusMessage != null) {
                    statusMessage?.let { msg ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSuccess) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = msg,
                                modifier = Modifier.padding(12.dp),
                                color = if (isSuccess)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                // Test button
                Button(
                    onClick = {
                        if (serverUrl.isNotBlank()) {
                            isTesting = true
                            statusMessage = null
                            val client = LlamaApiClient(serverUrl.trimEnd('/'))
                            client.testConnection(object : LlamaApiClient.ConnectionCallback {
                                override fun onSuccess() {
                                    scope.launch { settings.saveServerUrl(serverUrl) }
                                    isTesting = false
                                    isSuccess = true
                                    statusMessage = "✅ 连接成功！"
                                    onConnected()
                                }
                                override fun onError(message: String) {
                                    isTesting = false
                                    isSuccess = false
                                    statusMessage = "❌ $message"
                                }
                            })
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = serverUrl.isNotBlank() && !isTesting
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isTesting) "连接中..." else "连接服务器")
                }

                // Skip with saved URL
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val saved = settings.serverUrl.collect { it }.let { null }
                            settings.serverUrl.first().let { url ->
                                if (url.isNotEmpty()) {
                                    onConnected()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isTesting
                ) {
                    Text("使用已保存的地址")
                }
            }
        }
    }
}
