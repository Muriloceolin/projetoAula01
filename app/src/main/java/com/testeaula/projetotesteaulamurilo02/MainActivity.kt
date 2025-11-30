package com.testeaula.projetotesteaulamurilo02

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.util.Log

class MainActivity : ComponentActivity() {
    private val viewModel: ARThrowViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate chamado")
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ARScreenWithPermission(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ARScreenWithPermission(viewModel: ARThrowViewModel) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d("ARScreenWithPermission", "Permissão de câmera: $isGranted")
        hasPermission = isGranted
    }

    // Solicitar permissão automaticamente se não tiver
    LaunchedEffect(Unit) {
        if (!hasPermission) {
            Log.d("ARScreenWithPermission", "Solicitando permissão de câmera...")
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Ir direto para a tela AR (sem tela de status)
    // A verificação de ARCore será feita internamente pelo ARSceneView
    MyArObjectScene(viewModel = viewModel)
}
