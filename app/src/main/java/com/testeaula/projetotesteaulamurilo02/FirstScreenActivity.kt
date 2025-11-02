package com.testeaula.projetotesteaulamurilo02

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class FirstScreenActivity: AppCompatActivity() {

    private lateinit var editTextName: EditText
    private lateinit var buttonDone: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_first_screen)

        // Referenciar os componentes do layout
        editTextName = findViewById(R.id.name)
        buttonDone = findViewById(R.id.button_done)

        // Configurar ação do botão
        buttonDone.setOnClickListener {
            val textoDigitado = editTextName.text.toString()
            Log.d("FirstScreenActivity", "Texto digitado: $textoDigitado")
        }
    }
}