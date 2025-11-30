package com.testeaula.projetotesteaulamurilo02

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.ar.core.Config
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.delay

@SuppressLint("ClickableViewAccessibility")
@Composable
fun MyArObjectScene(
    modelPath: String = "models/mewtwo_official.glb",
    throwModelPath: String = "models/pokebola.gltf"
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }
    var modeloAlvo by remember { mutableStateOf<ModelNode?>(null) }
    var modeloCarregado by remember { mutableStateOf(false) }
    var objetoArremessado by remember { mutableStateOf<ModelNode?>(null) }
    var deveArremessar by remember { mutableStateOf(false) }

    AndroidView(
        factory = { context ->
            ARSceneView(context).apply {
                arSceneView = this

                setOnTouchListener { _, evento ->
                    if (evento.action == MotionEvent.ACTION_DOWN && modeloCarregado && objetoArremessado == null) {
                        deveArremessar = true
                        true
                    } else {
                        false
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> arSceneView?.session?.resume()
                Lifecycle.Event.ON_PAUSE -> arSceneView?.session?.pause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            arSceneView?.session?.pause()
        }
    }

    LaunchedEffect(arSceneView) {
        arSceneView?.let { cena ->
            if (!modeloCarregado && cena.session != null) {
                delay(3000)
                configurarARCore(cena.session)
                carregarModeloAlvo(
                    cena = cena,
                    caminhoModelo = modelPath,
                    aoCarregar = { modelo ->
                        modeloAlvo = modelo
                        modeloCarregado = true
                    }
                )
            }
        }
    }

    // TODO ETAPA 1, 2 e 3: Quando deveArremessar for true, carregar modelo, animar e detectar colisão
    LaunchedEffect(deveArremessar, modeloCarregado) {
        arSceneView?.let { cena ->
            if (deveArremessar && modeloCarregado && objetoArremessado == null) {
                deveArremessar = false
                
                // TODO ETAPA 1: Carregar modelo arremessado

            }
        }
    }
}

private fun configurarARCore(sessao: com.google.ar.core.Session?) {
    sessao?.let {
        try {
            val configuracao = Config(it)
            configuracao.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            it.configure(configuracao)
        } catch (ignored: Exception) { }
    }
}

private fun carregarModeloAlvo(
    cena: ARSceneView,
    caminhoModelo: String,
    aoCarregar: (ModelNode) -> Unit
) {
    cena.modelLoader.loadModelAsync(caminhoModelo) { modelo ->
        modelo?.let { modeloCarregado ->
            val instancia = cena.modelLoader.createInstance(modeloCarregado)
            instancia?.let { inst ->
                val noModelo = ModelNode(modelInstance = inst).apply {
                    position = Position(x = 0.0f, y = -0.5f, z = -1.5f)
                    scale = Scale(x = 0.2f, y = 0.2f, z = 0.2f)
                    isVisible = true
                }
                cena.addChildNode(noModelo)
                aoCarregar(noModelo)
            }
        }
    }
}

// TODO ETAPA 1: Implementar função carregarModeloArremessado
// Ver ETAPAS_AULA_SIMPLIFICADO.md para o código completo
private fun carregarModeloArremessado(
    cena: ARSceneView,
    caminhoModelo: String,
    posicaoInicial: Position,
    aoCarregar: (ModelNode) -> Unit
) {
}

// TODO ETAPA 2: Implementar função animarObjeto
// Ver ETAPAS_AULA_SIMPLIFICADO.md para o código completo
// Lembre-se de adicionar a verificação de colisão (ETAPA 3) dentro desta função
private suspend fun animarObjeto(
    objeto: ModelNode,
    posicaoInicial: Position,
    posicaoFinal: Position,
    modeloAlvo: ModelNode?,
    aoColidir: (Position) -> Unit
) {
}

// Função já implementada - calcula distância entre dois pontos 3D
private fun calcularDistancia(ponto1: Position, ponto2: Position): Float {
    val diferencaX = ponto1.x - ponto2.x
    val diferencaY = ponto1.y - ponto2.y
    val diferencaZ = ponto1.z - ponto2.z
    return kotlin.math.sqrt(
        diferencaX * diferencaX + 
        diferencaY * diferencaY + 
        diferencaZ * diferencaZ
    )
}

// Função já implementada - faz o modelo alvo diminuir e se mover quando atingido
private suspend fun diminuirERemoverAlvo(
    alvo: ModelNode,
    posicaoBola: Position
) {
    val escalaInicial = alvo.scale
    val posicaoInicial = alvo.position
    val duracao = 400L
    val passos = 40
    val tempoPorPasso = duracao / passos
    
    for (i in 0..passos) {
        val progresso = i.toFloat() / passos.toFloat()
        val fatorEscala = 1.0f - progresso
        
        alvo.scale = Scale(
            x = escalaInicial.x * fatorEscala,
            y = escalaInicial.y * fatorEscala,
            z = escalaInicial.z * fatorEscala
        )
        
        alvo.position = Position(
            x = posicaoInicial.x + (posicaoBola.x - posicaoInicial.x) * progresso,
            y = posicaoInicial.y + (posicaoBola.y - posicaoInicial.y) * progresso,
            z = posicaoInicial.z + (posicaoBola.z - posicaoInicial.z) * progresso
        )
        
        if (fatorEscala < 0.01f) break
        delay(tempoPorPasso)
    }
    
    alvo.parent?.removeChildNode(alvo) ?: run {
        alvo.isVisible = false
    }
}
