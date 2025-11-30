package com.testeaula.projetotesteaulamurilo02

import android.annotation.SuppressLint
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.node.ModelNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.core.Point
import android.util.Log
import io.github.sceneview.math.Rotation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

@SuppressLint("ClickableViewAccessibility")
@Composable
fun MyArObjectScene(
    viewModel: ARThrowViewModel,
    modelPath: String = "models/mewtwo_official.glb",
//    modelPath: String = "models/pokemon_growlithe.glb",
    throwModelPath: String = "models/pokebola.gltf"
//    throwModelPath: String = "models/pokeball.glb"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }
    var targetModelNode by remember { mutableStateOf<ModelNode?>(null) }
    var modelLoaded by remember { mutableStateOf(false) }
    var isThrowing by remember { mutableStateOf(false) } // Flag para evitar múltiplos arremessos simultâneos
    var targetHit by remember { mutableStateOf(false) } // Flag para indicar que o alvo foi atingido
    val throwRequest by viewModel.throwRequest.collectAsState()

    AndroidView(
        factory = { ctx ->
            Log.d("MyArObjectScene", "Criando ARSceneView...")
            ARSceneView(ctx).apply {
                arSceneView = this

                // Adicionar listener de toque diretamente na view
                setOnTouchListener { view, motionEvent ->
                    if (motionEvent.action == android.view.MotionEvent.ACTION_DOWN) {
                        val touchX = motionEvent.x
                        val touchY = motionEvent.y
                        Log.d("MyArObjectScene", "Toque detectado na view! X: $touchX, Y: $touchY, isThrowing: $isThrowing")

                        // Verificar se não há arremesso em andamento
                        val currentSession = session
                        if (!isThrowing && currentSession != null) {
                            try {
                                // Obter o frame atual do ARCore
                                val frame = currentSession.update()
                                
                                // Fazer raycast (hitTest) para converter toque 2D em posição 3D
                                val hitResults = frame.hitTest(touchX.toFloat(), touchY.toFloat())
                                
                                // Usar o primeiro hit result que encontrar um plano ou ponto
                                val hitResult = hitResults.firstOrNull { hit ->
                                    val trackable = hit.trackable
                                    trackable is Plane || trackable is Point
                                }
                                
                                val targetPos = if (hitResult != null) {
                                    // Converter posição do hit result para Position do SceneView
                                    val hitPose = hitResult.hitPose
                                    // Pose tem métodos tx(), ty(), tz() para translação
                                    Position(x = hitPose.tx(), y = hitPose.ty(), z = hitPose.tz())
                                } else {
                                    // Se não encontrar plano, usar posição fixa à frente da câmera
                                    // Baseado na direção da câmera
                                    val cameraPose = frame.camera.displayOrientedPose
                                    val forward = floatArrayOf(0f, 0f, -1.5f) // 1.5 metros à frente
                                    val translation = cameraPose.transformPoint(forward)
                                    Position(x = translation[0], y = translation[1], z = translation[2])
                                }
                                
                                // Posição inicial: perto da câmera (ligeiramente à frente)
                                val startPos = Position(x = 0.0f, y = 0.0f, z = -0.5f)
                                Log.d("MyArObjectScene", "Toque detectado - arremessando de $startPos para $targetPos")
                                isThrowing = true // Marcar que está arremessando
                                viewModel.throwBall(targetPos, startPos)
                                true // Consumir o evento
                            } catch (e: Exception) {
                                Log.e("MyArObjectScene", "Erro ao fazer raycast: ${e.message}", e)
                                // Fallback: usar posição fixa
                                val startPos = Position(x = 0.0f, y = 0.0f, z = -0.5f)
                                val targetPos = Position(x = 0.0f, y = -0.5f, z = -2.0f)
                                isThrowing = true
                                viewModel.throwBall(targetPos, startPos)
                                true
                            }
                        } else {
                            if (isThrowing) {
                                Log.d("MyArObjectScene", "Arremesso já em andamento, ignorando toque")
                            }
                            false
                        }
                    } else {
                        false
                    }
                }

                Log.d("MyArObjectScene", "ARSceneView criado. Session: ${session}")
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    // Gerenciar lifecycle do ARSceneView
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    Log.d("MyArObjectScene", "ON_RESUME - resumindo sessão AR")
                    arSceneView?.session?.resume()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    Log.d("MyArObjectScene", "ON_PAUSE - pausando sessão AR")
                    arSceneView?.session?.pause()
                }
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            Log.d("MyArObjectScene", "Dispose - removendo observer")
            lifecycleOwner.lifecycle.removeObserver(observer)
            arSceneView?.session?.pause()
        }
    }

    // Carregar modelo alvo (o que será atingido)
    LaunchedEffect(arSceneView) {
        arSceneView?.let { sceneView ->
            if (!modelLoaded && sceneView.session != null) {
                Log.d("MyArObjectScene", "Aguardando inicialização do ARCore...")
                delay(3000)

                sceneView.session?.let { session ->
                    try {
                        val config = Config(session)
                        config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
                        session.configure(config)
                        Log.d("MyArObjectScene", "Light estimation ENVIRONMENTAL_HDR configurado")
                    } catch (e: Exception) {
                        Log.e("MyArObjectScene", "Erro ao configurar light estimation HDR: ${e.message}")
                    }
                }

                Log.d("MyArObjectScene", "Carregando modelo alvo: $modelPath")
                sceneView.modelLoader.loadModelAsync(modelPath) { model ->
                    if (model != null) {
                        Log.d("MyArObjectScene", "Modelo alvo carregado com sucesso")
                        val modelInstance = sceneView.modelLoader.createInstance(model)

                        if (modelInstance != null) {
                            Log.d("MyArObjectScene", "Criando ModelNode alvo...")
                            val modelNode = ModelNode(modelInstance = modelInstance).apply {
                                position = Position(x = 0.0f, y = -0.5f, z = -1.5f)
                                scale = Scale(x = 0.2f, y = 0.2f, z = 0.2f)

                                // Tentar tornar visível explicitamente
                                isVisible = true
                                Log.d("MyArObjectScene", "ModelNode alvo criado. Posição: $position, Escala: $scale, Rotação: $rotation, Visible: $isVisible")
                            }

                            sceneView.addChildNode(modelNode)
                            targetModelNode = modelNode
                            Log.d("MyArObjectScene", "ModelNode alvo adicionado à cena")
                            modelLoaded = true
                        } else {
                            Log.e("MyArObjectScene", "Erro: modelInstance é null")
                        }
                    } else {
                        Log.e("MyArObjectScene", "Erro: modelo não foi carregado")
                    }
                }
            }
        }
    }

    // Arremessar objeto quando houver solicitação
    LaunchedEffect(throwRequest, arSceneView, modelLoaded, isThrowing) {
        throwRequest?.let { request ->
            arSceneView?.let { sceneView ->
                if (modelLoaded && isThrowing) {
                    Log.d("MyArObjectScene", "Criando objeto para arremessar...")
                    
                    // Carregar o modelo pokeball para o objeto arremessado
                    sceneView.modelLoader.loadModelAsync(throwModelPath) { ballModel ->
                        ballModel?.let { model ->
                            val ballInstance = sceneView.modelLoader.createInstance(model)
                            
                            ballInstance?.let { instance ->
                                // Criar objeto pequeno para arremessar
                                val ballNode = ModelNode(modelInstance = instance).apply {
                                    position = request.startPosition
                                    scale = Scale(x = 0.05f, y = 0.05f, z = 0.05f)
                                    // Tornar visível explicitamente
                                    isVisible = true
                                }
                                
                                sceneView.addChildNode(ballNode)
                                Log.d("MyArObjectScene", "Objeto criado. Arremessando de ${request.startPosition} para ${request.targetPosition}")
                                
                                // Animar o objeto em direção ao alvo
                                CoroutineScope(Dispatchers.Main).launch {
                                    animateBallToTarget(
                                        ballNode, 
                                        request.targetPosition, 
                                        targetModelNode, // Passar o modelo alvo para detectar colisão
                                        sceneView,
                                        onTargetHit = { hitNode, ballPosition ->
                                            // Callback quando o alvo for atingido - diminuir e remover
                                            // ballPosition é a posição do objeto que atingiu
                                            if (!targetHit) {
                                                targetHit = true
                                                CoroutineScope(Dispatchers.Main).launch {
                                                    shrinkAndRemoveTarget(hitNode, ballPosition, sceneView)
                                                }
                                            }
                                        }
                                    ) {
                                        // Callback quando a animação terminar - resetar flag
                                        isThrowing = false
                                        Log.d("MyArObjectScene", "Arremesso concluído, flag resetada")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Função para calcular distância entre duas posições 3D
private fun calculateDistance(pos1: Position, pos2: Position): Float {
    val dx = pos1.x - pos2.x
    val dy = pos1.y - pos2.y
    val dz = pos1.z - pos2.z
    return kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
}

// Função para diminuir e remover o modelo alvo quando atingido
// O modelo se move em direção à posição do objeto que o atingiu enquanto diminui
private suspend fun shrinkAndRemoveTarget(
    targetNode: ModelNode,
    ballPosition: Position, // Posição do objeto que atingiu (para onde o modelo vai se mover)
    sceneView: ARSceneView
) {
    val initialScale = targetNode.scale
    val initialPosition = targetNode.position
    val duration = 400L // 0.4 segundos para diminuir (mais rápido)
    val steps = 40 // Menos steps para animação mais rápida
    val stepDuration = duration / steps
    
    Log.d("MyArObjectScene", "Iniciando animação de diminuição do modelo alvo em direção ao objeto...")
    Log.d("MyArObjectScene", "Posição inicial do modelo: $initialPosition")
    Log.d("MyArObjectScene", "Posição do objeto que atingiu: $ballPosition")
    
    for (i in 0..steps) {
        val t = i.toFloat() / steps.toFloat()
        // Interpolação: de 1.0 até 0.0 (diminuindo)
        val scaleFactor = 1.0f - t
        
        // Aplicar nova escala mantendo as proporções
        val newScale = Scale(
            x = initialScale.x * scaleFactor,
            y = initialScale.y * scaleFactor,
            z = initialScale.z * scaleFactor
        )
        targetNode.scale = newScale
        
        // Mover o modelo em direção ao objeto que o atingiu
        // Interpolação linear da posição inicial até a posição do objeto
        val newX = initialPosition.x + (ballPosition.x - initialPosition.x) * t
        val newY = initialPosition.y + (ballPosition.y - initialPosition.y) * t
        val newZ = initialPosition.z + (ballPosition.z - initialPosition.z) * t
        targetNode.position = Position(x = newX, y = newY, z = newZ)
        
        // Se ficou muito pequeno, remover
        if (scaleFactor < 0.01f) {
            Log.d("MyArObjectScene", "Modelo alvo muito pequeno, removendo...")
            break
        }
        
        delay(stepDuration)
    }
    
    // Remover o modelo alvo da cena
    try {
        targetNode.parent?.removeChildNode(targetNode)
        Log.d("MyArObjectScene", "✅ Modelo alvo removido após ser atingido")
    } catch (e: Exception) {
        Log.e("MyArObjectScene", "Erro ao remover modelo alvo: ${e.message}")
        try {
            targetNode.isVisible = false
        } catch (e2: Exception) {
            Log.e("MyArObjectScene", "Erro ao tornar modelo alvo invisível: ${e2.message}")
        }
    }
}

// Função para animar o objeto arremessado
private suspend fun animateBallToTarget(
    ballNode: ModelNode,
    targetPosition: Position,
    targetModelNode: ModelNode?, // Modelo alvo para detectar colisão
    sceneView: ARSceneView,
    onTargetHit: ((ModelNode, Position) -> Unit)? = null, // Callback quando o alvo for atingido (passa posição do objeto)
    onComplete: () -> Unit = {}
) {
    val startPos = ballNode.position
    val duration = 500L // 0.5 segundos (mais rápido)
    val steps = 30 // Menos steps para animação mais fluida e rápida
    val stepDuration = duration / steps
    val collisionThreshold = 0.3f // Distância mínima para considerar colisão (30cm)
    var hasCollided = false
    
    for (i in 0..steps) {
        // Se já colidiu, parar o loop
        if (hasCollided) {
            break
        }
        
        val t = i.toFloat() / steps.toFloat()
        
        // Trajetória parabólica (arco)
        val currentX = startPos.x + (targetPosition.x - startPos.x) * t
        val currentY = startPos.y + (targetPosition.y - startPos.y) * t + (2.0f * t * (1.0f - t)) // Arco
        val currentZ = startPos.z + (targetPosition.z - startPos.z) * t
        
        val currentPos = Position(x = currentX, y = currentY, z = currentZ)
        ballNode.position = currentPos
        
        // ⚠️ AQUI É ONDE DETECTAMOS COLISÃO ⚠️
        // Verificar se o objeto está próximo o suficiente do modelo alvo
        if (!hasCollided && targetModelNode != null) {
            val targetPos = targetModelNode.position
            val distance = calculateDistance(currentPos, targetPos)
            
            if (distance <= collisionThreshold) {
                // 🎯 COLISÃO DETECTADA! 🎯
                hasCollided = true
                Log.d("MyArObjectScene", "🎯 COLISÃO DETECTADA! Distância: $distance metros")
                
                // Remover objeto imediatamente após colisão
                try {
                    ballNode.parent?.removeChildNode(ballNode)
                    Log.d("MyArObjectScene", "Objeto removido após colisão")
                } catch (e: Exception) {
                    Log.e("MyArObjectScene", "Erro ao remover nó após colisão: ${e.message}")
                    ballNode.isVisible = false
                }
                
                // Chamar callback para iniciar animação de diminuição do modelo alvo
                // Passar a posição atual do objeto arremessado para o modelo se mover em direção a ela
                if (onTargetHit != null) {
                    onTargetHit(targetModelNode, currentPos)
                }
                
                // Parar a animação
                break
            }
        }
        
        // Verificar se o objeto passou muito longe (errou completamente)
        // Se o objeto já passou do alvo e está se afastando, remover imediatamente
        if (targetModelNode != null && !hasCollided && i > steps / 2) {
            val targetPos = targetModelNode.position
            val distance = calculateDistance(currentPos, targetPos)
            val startDistance = calculateDistance(startPos, targetPos)
            
            // Se está se afastando do alvo e já passou da metade da animação, remover
            if (distance > startDistance && distance > collisionThreshold * 2) {
                Log.d("MyArObjectScene", "Objeto errou o alvo e está se afastando. Removendo...")
                try {
                    ballNode.parent?.removeChildNode(ballNode)
                    Log.d("MyArObjectScene", "Objeto removido por ter errado o alvo")
                } catch (e: Exception) {
                    Log.e("MyArObjectScene", "Erro ao remover nó: ${e.message}")
                    ballNode.isVisible = false
                }
                break
            }
        }
        
        // Usar delay menor para animação mais rápida
        delay(stepDuration)
    }
    
    // Se não houve colisão e o objeto ainda existe, remover ao final da animação
    if (!hasCollided) {
        Log.d("MyArObjectScene", "Objeto não atingiu o alvo. Removendo ao final da animação...")
        try {
            // Verificar se o nó ainda existe antes de remover
            if (ballNode.parent != null) {
                ballNode.parent?.removeChildNode(ballNode)
                Log.d("MyArObjectScene", "✅ Objeto removido (errou o alvo)")
            } else {
                // Se já foi removido, apenas tornar invisível
                ballNode.isVisible = false
                Log.d("MyArObjectScene", "Objeto já havia sido removido, tornando invisível")
            }
        } catch (e: Exception) {
            Log.e("MyArObjectScene", "Erro ao remover nó: ${e.message}")
            try {
                ballNode.isVisible = false
            } catch (e2: Exception) {
                Log.e("MyArObjectScene", "Erro ao tornar nó invisível: ${e2.message}")
            }
        }
    }
    
    // Chamar callback quando terminar
    onComplete()
}
