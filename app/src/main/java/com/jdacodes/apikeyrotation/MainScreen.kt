package com.jdacodes.apikeyrotation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Initialize dependencies manually for simplicity
    val secureStorage = remember { SecureStorage(context) }
    val retrofit = remember { provideRetrofit(context, secureStorage) }
    val repository = remember { MainRepository(secureStorage, retrofit) }

    val viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(repository)
    )

    val plainKey by viewModel.plainKey.collectAsState()
    val decryptedKey by viewModel.decryptedKey.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadStoredKey()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("API Key Encryption Demo") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("🔐 Secure API Key Rotation Demo", style = MaterialTheme.typography.titleMedium)

            Button(onClick = { scope.launch { viewModel.fetchNewApiKey() } }) {
                Text("Fetch New (Mock) API Key")
            }

            Button(onClick = {
                scope.launch {
                    secureStorage.saveApiKey("expired_api_key")
                    viewModel.loadStoredKey()
                }
            }) {
                Text("Simulate Expired Key (401)")
            }


            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

            Text(
                "Plain Key (from MockAuthInterceptor):",
                style = MaterialTheme.typography.labelMedium
            )
            Text(plainKey ?: "None yet", style = MaterialTheme.typography.bodyLarge)

            Spacer(Modifier.height(16.dp))

            Text(
                "Decrypted Key (from SecureStorage):",
                style = MaterialTheme.typography.labelMedium
            )
            Text(decryptedKey ?: "None stored", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

