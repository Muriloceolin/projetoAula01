# Etapas de Implementação na Aula - Versão Simplificada

## 🎯 Objetivo da Aula
Ensinar 3 conceitos principais:
1. **Carregar um modelo 3D na tela AR**
2. **Animar o modelo**
3. **Detectar colisão entre objetos**

---

## 📋 SETUP INICIAL (Já implementado)

O que já estará funcionando:
- ✅ Estrutura básica do Composable
- ✅ Configuração do ARCore
- ✅ Lifecycle management
- ✅ Modelo alvo já carregado e visível na tela
- ✅ **Listener de toque na tela** (já implementado)
- ✅ **Função calcularDistancia()** (já implementada)
- ✅ **Função diminuirERemoverAlvo()** (já implementada)

**O que o aluno verá ao abrir:**
- Câmera AR funcionando
- Modelo alvo (ex: Mewtwo) já visível na cena
- Ao tocar na tela, o sistema está pronto para arremessar

---

## 🎓 ETAPA 1: Carregar Modelo 3D na Tela

### Objetivo
Aprender como carregar e exibir um modelo 3D no AR.

### Onde implementar:
Função `carregarModeloArremessado()` - linha ~116 do arquivo `MyArObjectScene.kt`

### Código a implementar:

```kotlin
private fun carregarModeloArremessado(
    cena: ARSceneView,
    caminhoModelo: String,
    posicaoInicial: Position,
    aoCarregar: (ModelNode) -> Unit
) {
    // ✅ Passo 1: Carregar o modelo 3D de forma assíncrona
    cena.modelLoader.loadModelAsync(caminhoModelo) { modelo ->
        modelo?.let { modeloCarregado ->
            // ✅ Passo 2: Criar uma instância do modelo
            val instancia = cena.modelLoader.createInstance(modeloCarregado)
            instancia?.let { inst ->
                // ✅ Passo 3: Criar um nó na cena com o modelo
                val noModelo = ModelNode(modelInstance = inst).apply {
                    // ✅ Passo 4: Definir posição inicial
                    position = posicaoInicial
                    // ✅ Passo 5: Definir tamanho (escala)
                    scale = Scale(x = 0.05f, y = 0.05f, z = 0.05f)
                    // ✅ Passo 6: Tornar visível
                    isVisible = true
                }
                // ✅ Passo 7: Adicionar à cena AR
                cena.addChildNode(noModelo)
                // ✅ Passo 8: Notificar que carregou
                aoCarregar(noModelo)
            }
        }
    }
}
```

### Conceitos ensinados:
- `loadModelAsync()` - carregamento assíncrono
- `createInstance()` - criar instância do modelo
- `ModelNode` - nó na cena 3D
- `position` - posicionamento no espaço 3D
- `scale` - redimensionamento
- `addChildNode()` - adicionar à cena

### Tempo estimado: 15-20 minutos

---

## 🎓 ETAPA 2: Animar o Modelo

### Objetivo
Aprender como animar um objeto 3D movendo-o pela cena.

### Onde implementar:
Função `animarObjeto()` - linha ~127 do arquivo `MyArObjectScene.kt`

### Código a implementar:

```kotlin
private suspend fun animarObjeto(
    objeto: ModelNode,
    posicaoInicial: Position,
    posicaoFinal: Position,
    modeloAlvo: ModelNode?,
    aoColidir: (Position) -> Unit
) {
    // ✅ Passo 1: Definir parâmetros da animação
    val duracao = 250L
    val passos = 20
    val tempoPorPasso = duracao / passos
    
    // ✅ Passo 2: Loop de animação
    for (i in 0..passos) {
        // ✅ Passo 3: Calcular progresso (0.0 até 1.0)
        val progresso = i.toFloat() / passos.toFloat()
        
        // ✅ Passo 4: Interpolar posição (com trajetória em arco)
        val posicaoAtual = Position(
            x = posicaoInicial.x + (posicaoFinal.x - posicaoInicial.x) * progresso,
            y = posicaoInicial.y + (posicaoFinal.y - posicaoInicial.y) * progresso + 
                (2.0f * progresso * (1.0f - progresso)), // Arco parabólico
            z = posicaoInicial.z + (posicaoFinal.z - posicaoInicial.z) * progresso
        )
        
        // ✅ Passo 5: Atualizar posição do objeto
        objeto.position = posicaoAtual
        
        // ✅ Passo 6: Aguardar antes do próximo frame
        delay(tempoPorPasso)
    }
    
    // ✅ Passo 7: Se não acertou, remover objeto ao final
    objeto.parent?.removeChildNode(objeto) ?: run {
        objeto.isVisible = false
    }
}
```

### Conceitos ensinados:
- Loops de animação (`for`)
- Interpolação linear
- Trajetória parabólica (física)
- Progresso (0.0 a 1.0)
- `delay()` - pausa entre frames
- Corrotinas (`suspend`)

### Tempo estimado: 20-25 minutos

---

## 🎓 ETAPA 3: Detectar Colisão

### Objetivo
Aprender como detectar quando dois objetos 3D se tocam.

### Onde implementar:
Dentro da função `animarObjeto()`, no loop de animação (após atualizar a posição)

### Código a implementar:

```kotlin
// Dentro do loop de animarObjeto(), após atualizar objeto.position = posicaoAtual

// ✅ ETAPA 3: Verificar colisão
val distanciaColisao = 0.35f // Distância mínima para considerar colisão
var colidiu = false // Flag para marcar se já colidiu (declarar no início da função)

// No loop, após atualizar a posição:
if (!colidiu && modeloAlvo != null) {
    // ✅ Calcular distância entre objeto e alvo (usar função calcularDistancia já implementada)
    val distancia = calcularDistancia(posicaoAtual, modeloAlvo.position)
    
    // ✅ Se a distância for menor que o threshold, colidiu!
    if (distancia <= distanciaColisao) {
        colidiu = true
        // ✅ Chamar callback para fazer algo quando colidir
        aoColidir(posicaoAtual)
    }
}

// Modificar a remoção do objeto ao final:
if (!colidiu) {
    objeto.parent?.removeChildNode(objeto) ?: run {
        objeto.isVisible = false
    }
}
```

### Conceitos ensinados:
- Cálculo de distância 3D
- Fórmula matemática (teorema de Pitágoras 3D)
- Threshold de colisão
- Flags booleanas
- Callbacks

### Tempo estimado: 15-20 minutos

---

## 📊 Resumo Simplificado

| Etapa | Função | Linhas | Conceito Principal | Tempo |
|-------|--------|--------|-------------------|-------|
| 1 | `carregarModeloArremessado` | ~25 | Carregar modelo 3D | 15-20 min |
| 2 | `animarObjeto` | ~30 | Animações e loops | 20-25 min |
| 3 | Detecção de colisão | ~10 | Detecção de colisão | 15-20 min |

**Total:** ~65 linhas de código | **Tempo total:** 50-65 minutos

---

## 🎯 Estrutura do Código Final

```kotlin
@Composable
fun MyArObjectScene(...) {
    // Setup inicial (já implementado)
    // - ARSceneView
    // - Lifecycle
    // - Modelo alvo carregado
    // - Listener de toque (já implementado)
    
    // ETAPA 1: Carregar modelo arremessado
    LaunchedEffect(...) {
        carregarModeloArremessado(...) { objeto ->
            // ETAPA 2: Animar objeto
            CoroutineScope(Dispatchers.Main).launch {
                animarObjeto(
                    objeto = objeto,
                    posicaoInicial = ...,
                    posicaoFinal = ...,
                    modeloAlvo = modeloAlvo,
                    // ETAPA 3: Callback de colisão (já conectado a diminuirERemoverAlvo)
                    aoColidir = { posicao ->
                        diminuirERemoverAlvo(modeloAlvo, posicao)
                    }
                )
            }
        }
    }
}
```

---

## 💡 Vantagens desta Abordagem

✅ **Foco claro** - Apenas 3 conceitos principais
✅ **Progressão natural** - Do simples ao complexo
✅ **Tempo adequado** - ~1h de implementação
✅ **Visual imediato** - Alunos veem resultados rapidamente
✅ **Conceitos fundamentais** - Base para AR e jogos 3D
✅ **Funções auxiliares prontas** - Foco apenas no essencial

---

## 🔄 O que foi simplificado

❌ Removido: Raycasting complexo (toque 2D → 3D)
- **Solução:** Listener de toque já implementado, usa posição fixa

❌ Removido: Criação dinâmica de objetos
- **Solução:** Objeto criado quando toca na tela

✅ Mantido: Conceitos essenciais de AR e 3D
✅ Implementado: Listener de toque, calcularDistancia, diminuirERemoverAlvo

---

## 📝 Código Completo Final (Após Implementar Todas as Etapas)

Abaixo está o código completo do arquivo `MyArObjectScene.kt` **após implementar todas as 3 etapas**, mostrando como o código final deve ficar:

```kotlin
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
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.node.ModelNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.ar.core.Config
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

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

                // ✅ Listener de toque já implementado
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

    // ✅ ETAPA 1, 2 e 3 IMPLEMENTADAS: Quando deveArremessar for true
    LaunchedEffect(deveArremessar, modeloCarregado) {
        arSceneView?.let { cena ->
            if (deveArremessar && modeloCarregado && objetoArremessado == null) {
                deveArremessar = false
                
                // ✅ ETAPA 1 IMPLEMENTADA: Carregar modelo arremessado
                carregarModeloArremessado(
                    cena = cena,
                    caminhoModelo = throwModelPath,
                    posicaoInicial = Position(x = 0.0f, y = 0.0f, z = -0.5f),
                    aoCarregar = { objeto ->
                        objetoArremessado = objeto
                        
                        // ✅ ETAPA 2 IMPLEMENTADA: Animar objeto
                        CoroutineScope(Dispatchers.Main).launch {
                            animarObjeto(
                                objeto = objeto,
                                posicaoInicial = Position(x = 0.0f, y = 0.0f, z = -0.5f),
                                posicaoFinal = Position(x = 0.0f, y = -0.5f, z = -2.0f),
                                modeloAlvo = modeloAlvo,
                                aoColidir = { posicao ->
                                    // ✅ Quando colidir, fazer o alvo desaparecer
                                    modeloAlvo?.let { alvo ->
                                        CoroutineScope(Dispatchers.Main).launch {
                                            diminuirERemoverAlvo(alvo, posicao)
                                        }
                                    }
                                }
                            )
                        }
                    }
                )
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

// ✅ ETAPA 1 IMPLEMENTADA: Função carregarModeloArremessado
private fun carregarModeloArremessado(
    cena: ARSceneView,
    caminhoModelo: String,
    posicaoInicial: Position,
    aoCarregar: (ModelNode) -> Unit
) {
    cena.modelLoader.loadModelAsync(caminhoModelo) { modelo ->
        modelo?.let { modeloCarregado ->
            val instancia = cena.modelLoader.createInstance(modeloCarregado)
            instancia?.let { inst ->
                val noModelo = ModelNode(modelInstance = inst).apply {
                    position = posicaoInicial
                    scale = Scale(x = 0.05f, y = 0.05f, z = 0.05f)
                    isVisible = true
                }
                cena.addChildNode(noModelo)
                aoCarregar(noModelo)
            }
        }
    }
}

// ✅ ETAPA 2 e 3 IMPLEMENTADAS: Função animarObjeto com detecção de colisão
private suspend fun animarObjeto(
    objeto: ModelNode,
    posicaoInicial: Position,
    posicaoFinal: Position,
    modeloAlvo: ModelNode?,
    aoColidir: (Position) -> Unit
) {
    val duracao = 250L
    val passos = 20
    val tempoPorPasso = duracao / passos
    val distanciaColisao = 0.35f
    var colidiu = false
    
    for (i in 0..passos) {
        val progresso = i.toFloat() / passos.toFloat()
        
        val posicaoAtual = Position(
            x = posicaoInicial.x + (posicaoFinal.x - posicaoInicial.x) * progresso,
            y = posicaoInicial.y + (posicaoFinal.y - posicaoInicial.y) * progresso + 
                (2.0f * progresso * (1.0f - progresso)),
            z = posicaoInicial.z + (posicaoFinal.z - posicaoInicial.z) * progresso
        )
        objeto.position = posicaoAtual
        
        // ✅ ETAPA 3 IMPLEMENTADA: Verificar colisão
        if (!colidiu && modeloAlvo != null) {
            val distancia = calcularDistancia(posicaoAtual, modeloAlvo.position)
            if (distancia <= distanciaColisao) {
                colidiu = true
                aoColidir(posicaoAtual)
            }
        }
        
        delay(tempoPorPasso)
    }
    
    if (!colidiu) {
        objeto.parent?.removeChildNode(objeto) ?: run {
            objeto.isVisible = false
        }
    }
}

// ✅ Função já implementada - calcula distância entre dois pontos 3D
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

// ✅ Função já implementada - faz o modelo alvo diminuir e se mover quando atingido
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
```

### 📌 Checklist de Implementação

Use este checklist para acompanhar o progresso:

- [ ] **ETAPA 1:**
  - [ ] Implementar `carregarModeloArremessado()` com loadModelAsync
  - [ ] Criar ModelNode com position e scale
  - [ ] Adicionar à cena com addChildNode
  - [ ] Testar se o objeto aparece na tela

- [ ] **ETAPA 2:**
  - [ ] Implementar loop de animação em `animarObjeto()`
  - [ ] Adicionar interpolação de posição
  - [ ] Adicionar trajetória em arco
  - [ ] Testar movimento do objeto

- [ ] **ETAPA 3:**
  - [ ] Adicionar variável `colidiu` e `distanciaColisao` em `animarObjeto()`
  - [ ] Adicionar verificação de colisão no loop (usar `calcularDistancia()`)
  - [ ] Chamar `aoColidir()` quando detectar colisão
  - [ ] Modificar remoção do objeto para não remover se colidiu
  - [ ] Testar detecção de colisão

---

## 📍 Onde Implementar Cada Etapa

### ETAPA 1: `carregarModeloArremessado()`
**Arquivo:** `MyArObjectScene.kt`  
**Linha:** ~116  
**Função:** `carregarModeloArremessado()`

### ETAPA 2: `animarObjeto()`
**Arquivo:** `MyArObjectScene.kt`  
**Linha:** ~127  
**Função:** `animarObjeto()`

### ETAPA 3: Detecção de colisão
**Arquivo:** `MyArObjectScene.kt`  
**Linha:** ~127 (dentro de `animarObjeto()`)  
**Local:** Dentro do loop `for`, após atualizar `objeto.position`

---

## ✅ Funções Já Implementadas (Não Precisa Fazer)

- ✅ `calcularDistancia()` - linha ~137
- ✅ `diminuirERemoverAlvo()` - linha ~144
- ✅ Listener de toque - linha ~42
- ✅ `configurarARCore()` - linha ~83
- ✅ `carregarModeloAlvo()` - linha ~93
