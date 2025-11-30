package com.testeaula.projetotesteaulamurilo02

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ARThrowViewModel : ViewModel() {
    
    private val _throwRequest = MutableStateFlow<ThrowRequest?>(null)
    val throwRequest: StateFlow<ThrowRequest?> = _throwRequest
    
    data class ThrowRequest(
        val targetPosition: io.github.sceneview.math.Position,
        val startPosition: io.github.sceneview.math.Position
    )
    
    fun throwBall(targetPosition: io.github.sceneview.math.Position, startPosition: io.github.sceneview.math.Position) {
        viewModelScope.launch {
            _throwRequest.value = ThrowRequest(targetPosition, startPosition)
            // Limpar após um momento para permitir novos arremessos
            kotlinx.coroutines.delay(100)
            _throwRequest.value = null
        }
    }
}
