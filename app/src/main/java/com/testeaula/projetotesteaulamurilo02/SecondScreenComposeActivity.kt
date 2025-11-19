package com.testeaula.projetotesteaulamurilo02

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class SecondScreenComposeActivity : ComponentActivity() {
    companion object {
        const val EXTRA_TEXTO_DIGITADO = "TEXTO_DIGITADO"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val textoRecebido = intent.getStringExtra(EXTRA_TEXTO_DIGITADO) ?: ""
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SecondScreenCompose(
                        textoRecebido = textoRecebido,
                        activity = this@SecondScreenComposeActivity
                    )
                }
            }
        }
    }
}

@Composable
fun SecondScreenCompose(
    textoRecebido: String,
    activity: ComponentActivity
) {
    val context = LocalContext.current
    
    // Estado para controlar se a permissão foi concedida
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Launcher para solicitar permissão
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            // Permissão concedida, abrir câmera
            openCamera(activity)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Título
        Text(
            text = "Segunda Tela",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Texto recebido da primeira tela
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Texto recebido:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = textoRecebido.ifEmpty { "Nenhum texto foi digitado" },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Botão para abrir câmera
        Button(
            onClick = {
                if (hasCameraPermission) {
                    openCamera(activity)
                } else {
                    // Solicitar permissão
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Abrir Câmera")
        }
    }
}

private fun openCamera(activity: ComponentActivity) {
    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    if (intent.resolveActivity(activity.packageManager) != null) {
        activity.startActivity(intent)
    }
}

