package com.testeaula.projetotesteaulamurilo02

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import android.util.Log
import kotlinx.coroutines.delay

@Composable
fun ARThrowScreen(viewModel: ARThrowViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }
    var modelLoaded by remember { mutableStateOf(false) }
    
    AndroidView(
        factory = { ctx ->
            ARSceneView(ctx).apply {
                arSceneView = this
                Log.d("ARThrowScreen", "ARSceneView criado")
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    
    // Carregar modelo de forma simples
    LaunchedEffect(arSceneView) {
        arSceneView?.let { sceneView ->
            if (!modelLoaded) {
                // Aguardar mais tempo para garantir que o ARCore esteja totalmente inicializado
                delay(3000)
                
                Log.d("ARThrowScreen", "Carregando modelo...")
                
                sceneView.modelLoader.loadModelAsync("models/dragonite.glb") { model ->
                    model?.let { loadedModel ->
                        val modelInstance = sceneView.modelLoader.createInstance(loadedModel)
                        
                        modelInstance?.let { instance ->
                            // Criar ModelNode
                            val modelNode = ModelNode(modelInstance = instance).apply {
                                // Posição: 1 metro à frente, no centro
                                position = Position(x = 0.0f, y = 0.0f, z = -1.0f)
                                Log.d("ARThrowScreen", "ModelNode criado. Posição: $position")
                            }
                            
                            // Adicionar à cena
                            sceneView.addChildNode(modelNode)
                            Log.d("ARThrowScreen", "ModelNode adicionado. Parent: ${modelNode.parent}")
                            modelLoaded = true
                        }
                    }
                }
            }
        }
    }
    
    DisposableEffect(lifecycleOwner) {
        onDispose { }
    }
}
