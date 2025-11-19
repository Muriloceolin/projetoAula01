package com.testeaula.projetotesteaulamurilo02

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class FirstScreenComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FirstScreenCompose()
                }
            }
        }
    }
}

@Composable
fun FirstScreenCompose() {
    var textoDigitado by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Input de Texto
        OutlinedTextField(
            value = textoDigitado,
            onValueChange = { textoDigitado = it },
            label = { Text("Digite seu texto aqui") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            singleLine = true
        )

        // Botão para navegar
        Button(
            onClick = {
                Log.d("FirstScreenComposeActivity", "Texto digitado: $textoDigitado")
                
                // Criar Intent para navegar para a segunda tela
                val intent = Intent(context, SecondScreenComposeActivity::class.java)
                intent.putExtra(SecondScreenComposeActivity.EXTRA_TEXTO_DIGITADO, textoDigitado)
                context.startActivity(intent)
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Ir para Próxima Tela")
        }
    }
}

