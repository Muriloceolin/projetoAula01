//package com.testeaula.projetotesteaulamurilo02
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//
//data class GameState(
//    val score: Int = 0,
//    val shots: Int = 0,
//    val isArReady: Boolean = false
//)
//
//class ArGameViewModel : ViewModel() {
//    private val _gameState = MutableStateFlow(GameState())
//    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
//
//    fun setArReady(ready: Boolean) {
//        _gameState.value = _gameState.value.copy(isArReady = ready)
//    }
//
//    fun throwBall() {
//        _gameState.value = _gameState.value.copy(shots = _gameState.value.shots + 1)
//    }
//
//    fun hitTarget() {
//        _gameState.value = _gameState.value.copy(score = _gameState.value.score + 1)
//    }
//
//    fun resetGame() {
//        _gameState.value = GameState(isArReady = _gameState.value.isArReady)
//    }
//}
//
