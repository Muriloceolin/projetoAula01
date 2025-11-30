package com.testeaula.projetotesteaulamurilo02

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.node.ModelNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.ar.core.Config
import com.google.ar.core.Plane
import com.google.ar.core.Point
import com.google.ar.core.Session
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * Tela principal do jogo AR onde o usuário arremessa objetos em um alvo 3D
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun MyArObjectScene(
    viewModel: ARThrowViewModel,
    modelPath: String = "models/mewtwo_official.glb",
    throwModelPath: String = "models/pokebola.gltf"
) {
    // Estados da tela
    val lifecycleOwner = LocalLifecycleOwner.current
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }
    var modeloAlvo by remember { mutableStateOf<ModelNode?>(null) }
    var modeloCarregado by remember { mutableStateOf(false) }
    var estaArremessando by remember { mutableStateOf(false) }
    val pedidoArremesso by viewModel.throwRequest.collectAsState()

    // 1. Criar a view da câmera AR
    AndroidView(
        factory = { context ->
            ARSceneView(context).apply {
                arSceneView = this

                // Quando o usuário tocar na tela, arremessar um objeto
                setOnTouchListener { _, evento ->
                    quandoUsuarioTocaNaTela(
                        evento = evento,
                        sessaoAR = session,
                        estaArremessando = estaArremessando,
                        aoArremessar = { posicaoAlvo ->
                            estaArremessando = true
                            val posicaoInicial = Position(x = 0.0f, y = 0.0f, z = -0.5f)
                            viewModel.throwBall(posicaoAlvo, posicaoInicial)
                        }
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    // 2. Gerenciar o ciclo de vida da câmera AR (pausar/resumir)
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

    // 3. Carregar o modelo alvo quando a câmera estiver pronta
    LaunchedEffect(arSceneView) {
        arSceneView?.let { cena ->
            if (!modeloCarregado && cena.session != null) {
                delay(3000) // Aguardar ARCore inicializar
                configurarARCore(cena.session)
                carregarModeloAlvo(
                    cena = cena,
                    caminhoModelo = modelPath,
                    aoCarregar = { modelo ->
                        modeloAlvo = modelo
                        modeloCarregado = true
                    })
            }
        }
    }

    // 4. Quando houver pedido de arremesso, criar e arremessar o objeto
    LaunchedEffect(pedidoArremesso, arSceneView, modeloCarregado, estaArremessando) {
        pedidoArremesso?.let { pedido ->
            arSceneView?.let { cena ->
                if (modeloCarregado && estaArremessando) {
                    arremessarObjeto(
                        cena = cena,
                        caminhoModelo = throwModelPath,
                        pedido = pedido,
                        modeloAlvo = modeloAlvo
                    ) {
                        estaArremessando = false
                    }
                }
            }
        }
    }
}

// ============================================================================
// FUNÇÕES DE INTERAÇÃO DO USUÁRIO
// ============================================================================

/**
 * Função chamada quando o usuário toca na tela
 * Converte o toque em uma posição 3D no mundo AR e solicita um arremesso
 */
private fun quandoUsuarioTocaNaTela(
    evento: MotionEvent,
    sessaoAR: Session?,
    estaArremessando: Boolean,
    aoArremessar: (Position) -> Unit
): Boolean {
    // Só processar se for um toque (não arrastar) e não estiver arremessando
    if (evento.action != MotionEvent.ACTION_DOWN || estaArremessando) {
        return false
    }
    
    val sessao = sessaoAR ?: return false
    
    return try {
        // Calcular onde o usuário tocou no mundo 3D
        val posicaoAlvo = calcularPosicaoDoToque(sessao, evento.x, evento.y)
        aoArremessar(posicaoAlvo)
        true
    } catch (e: Exception) {
        // Se der erro, usar uma posição padrão
        val posicaoPadrao = Position(x = 0.0f, y = -0.5f, z = -2.0f)
        aoArremessar(posicaoPadrao)
        true
    }
}

/**
 * Converte as coordenadas do toque na tela (2D) em uma posição no mundo AR (3D)
 * Usa raycasting para descobrir onde o usuário está apontando
 */
private fun calcularPosicaoDoToque(
    sessao: Session,
    x: Float,
    y: Float
): Position {
    // Obter o frame atual da câmera
    val frame = sessao.update()
    
    // Fazer um "raio" do toque para descobrir o que foi atingido
    val resultados = frame.hitTest(x, y)
    
    // Procurar por um plano ou ponto detectado pelo ARCore
    val resultado = resultados.firstOrNull { 
        it.trackable is Plane || it.trackable is Point 
    }
    
    return if (resultado != null) {
        // Se encontrou algo, usar essa posição
        val pose = resultado.hitPose
        Position(x = pose.tx(), y = pose.ty(), z = pose.tz())
    } else {
        // Se não encontrou, usar uma posição fixa à frente da câmera
        val poseCamera = frame.camera.displayOrientedPose
        val frente = floatArrayOf(0f, 0f, -1.5f) // 1.5 metros à frente
        val traducao = poseCamera.transformPoint(frente)
        Position(x = traducao[0], y = traducao[1], z = traducao[2])
    }
}

// ============================================================================
// FUNÇÕES DE CONFIGURAÇÃO DO AR
// ============================================================================

/**
 * Configura o ARCore para melhor iluminação e qualidade visual
 */
private fun configurarARCore(sessao: Session?) {
    sessao?.let {
        try {
            val configuracao = Config(it)
            configuracao.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            it.configure(configuracao)
        } catch (ignored: Exception) { }
    }
}

/**
 * Carrega o modelo 3D que será o alvo do jogo
 */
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
                    // Posicionar o modelo na cena
                    position = Position(x = 0.0f, y = -0.5f, z = -1.5f)
                    // Reduzir o tamanho do modelo
                    scale = Scale(x = 0.2f, y = 0.2f, z = 0.2f)
                    isVisible = true
                }
                cena.addChildNode(noModelo)
                aoCarregar(noModelo)
            }
        }
    }
}

// ============================================================================
// FUNÇÕES DE ARREMESSO
// ============================================================================

/**
 * Cria um objeto e o arremessa em direção ao alvo
 */
private fun arremessarObjeto(
    cena: ARSceneView,
    caminhoModelo: String,
    pedido: ARThrowViewModel.ThrowRequest,
    modeloAlvo: ModelNode?,
    aoCompletar: () -> Unit
) {
    cena.modelLoader.loadModelAsync(caminhoModelo) { modeloBola ->
        modeloBola?.let { modelo ->
            val instanciaBola = cena.modelLoader.createInstance(modelo)
            instanciaBola?.let { inst ->
                // Criar o objeto que será arremessado
                val noBola = ModelNode(modelInstance = inst).apply {
                    position = pedido.startPosition
                    scale = Scale(x = 0.05f, y = 0.05f, z = 0.05f) // Objeto pequeno
                    isVisible = true
                }
                cena.addChildNode(noBola)
                
                // Animar o objeto arremessado
                CoroutineScope(Dispatchers.Main).launch {
                    animarBolaAteAlvo(
                        bola = noBola,
                        posicaoAlvo = pedido.targetPosition,
                        modeloAlvo = modeloAlvo,
                        aoAcertar = { alvoAtingido, posicaoBola ->
                            // Quando acertar, fazer o alvo desaparecer
                            CoroutineScope(Dispatchers.Main).launch {
                                diminuirERemoverAlvo(alvoAtingido, posicaoBola)
                            }
                        }
                    ) {
                        aoCompletar()
                    }
                }
            }
        }
    }
}

/**
 * Anima a bola arremessada em direção ao alvo
 * Verifica se houve colisão durante o movimento
 */
private suspend fun animarBolaAteAlvo(
    bola: ModelNode,
    posicaoAlvo: Position,
    modeloAlvo: ModelNode?,
    aoAcertar: (ModelNode, Position) -> Unit,
    aoCompletar: () -> Unit
) {
    val posicaoInicial = bola.position
    val duracao = 250L // Tempo da animação em milissegundos
    val passos = 20 // Quantidade de frames da animação
    val tempoPorPasso = duracao / passos
    val distanciaColisao = 0.35f // Distância mínima para considerar colisão
    var acertou = false
    
    // Mover a bola passo a passo até o alvo
    for (i in 0..passos) {
        val progresso = i.toFloat() / passos.toFloat()
        
        // Calcular posição atual (com trajetória em arco)
        val posicaoAtual = Position(
            x = posicaoInicial.x + (posicaoAlvo.x - posicaoInicial.x) * progresso,
            y = posicaoInicial.y + (posicaoAlvo.y - posicaoInicial.y) * progresso + (2.0f * progresso * (1.0f - progresso)),
            z = posicaoInicial.z + (posicaoAlvo.z - posicaoInicial.z) * progresso
        )
        bola.position = posicaoAtual
        
        // Verificar se acertou o alvo
        if (!acertou && modeloAlvo != null) {
            val distancia = calcularDistancia(posicaoAtual, modeloAlvo.position)
            if (distancia <= distanciaColisao) {
                acertou = true
                aoAcertar(modeloAlvo, posicaoAtual)
            }
        }
        
        delay(tempoPorPasso)
    }
    
    // Se não acertou, remover a bola ao final
    if (!acertou) {
        bola.parent?.removeChildNode(bola) ?: run {
            bola.isVisible = false
        }
    }
    
    aoCompletar()
}

/**
 * Calcula a distância entre dois pontos no espaço 3D
 */
private fun calcularDistancia(ponto1: Position, ponto2: Position): Float {
    val diferencaX = ponto1.x - ponto2.x
    val diferencaY = ponto1.y - ponto2.y
    val diferencaZ = ponto1.z - ponto2.z
    return kotlin.math.sqrt(diferencaX * diferencaX + diferencaY * diferencaY + diferencaZ * diferencaZ)
}

/**
 * Faz o modelo alvo diminuir e se mover em direção à bola quando for atingido
 */
private suspend fun diminuirERemoverAlvo(
    alvo: ModelNode,
    posicaoBola: Position
) {
    val escalaInicial = alvo.scale
    val posicaoInicial = alvo.position
    val duracao = 400L
    val passos = 40
    val tempoPorPasso = duracao / passos
    
    // Animar a diminuição e movimento do alvo
    for (i in 0..passos) {
        val progresso = i.toFloat() / passos.toFloat()
        val fatorEscala = 1.0f - progresso // Vai de 1.0 até 0.0
        
        // Diminuir o tamanho
        alvo.scale = Scale(
            x = escalaInicial.x * fatorEscala,
            y = escalaInicial.y * fatorEscala,
            z = escalaInicial.z * fatorEscala
        )
        
        // Mover em direção à bola
        alvo.position = Position(
            x = posicaoInicial.x + (posicaoBola.x - posicaoInicial.x) * progresso,
            y = posicaoInicial.y + (posicaoBola.y - posicaoInicial.y) * progresso,
            z = posicaoInicial.z + (posicaoBola.z - posicaoInicial.z) * progresso
        )
        
        // Se ficou muito pequeno, parar
        if (fatorEscala < 0.01f) break
        delay(tempoPorPasso)
    }
    
    // Remover o alvo da cena
    alvo.parent?.removeChildNode(alvo) ?: run {
        alvo.isVisible = false
    }
}
