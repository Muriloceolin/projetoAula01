package com.testeaula.projetotesteaulamurilo02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import android.util.Log

class ArGameActivity : ComponentActivity() {
    private val viewModel: ARThrowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Log.d("ArGameActivity", "onCreate chamado")
        
        try {
            setContent {
                MaterialTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ARThrowScreen(viewModel = viewModel)
                    }
                }
            }
            Log.d("ArGameActivity", "setContent executado com sucesso")
        } catch (e: Exception) {
            Log.e("ArGameActivity", "Erro no onCreate: ${e.message}", e)
            e.printStackTrace()
        }
    }
    
    override fun onResume() {
        super.onResume()
        Log.d("ArGameActivity", "onResume chamado")
    }
    
    override fun onPause() {
        super.onPause()
        Log.d("ArGameActivity", "onPause chamado")
    }
}
