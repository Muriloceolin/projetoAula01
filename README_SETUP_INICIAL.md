# Setup Inicial - Branch para Aula

## 📋 O que está implementado

Esta branch contém o **setup inicial** do projeto AR, com as partes básicas já funcionando:

✅ **Estrutura básica do Composable**
- ARSceneView configurado
- Lifecycle management (pausar/resumir câmera)

✅ **Configuração do ARCore**
- Iluminação HDR configurada
- Sessão AR inicializada

✅ **Modelo alvo carregado**
- Modelo 3D (Mewtwo) já aparece na cena
- Posicionado e dimensionado corretamente

✅ **Funções auxiliares**
- `configurarARCore()` - Configuração do AR
- `carregarModeloAlvo()` - Carregamento do modelo alvo

## 🎓 O que será implementado na aula

### ETAPA 1: Carregar Modelo 3D na Tela
- Função: `carregarModeloArremessado()`
- Conceitos: loadModelAsync, ModelNode, position, scale

### ETAPA 2: Animar o Modelo
- Função: `animarObjeto()`
- Conceitos: loops, interpolação, corrotinas

### ETAPA 3: Detectar Colisão
- Função: `calcularDistancia()` + lógica de colisão
- Conceitos: distância 3D, threshold, flags

## 📖 Como usar

1. **Abrir o projeto** nesta branch
2. **Executar o app** - O modelo alvo já deve aparecer na cena AR
3. **Seguir o arquivo** `ETAPAS_AULA_SIMPLIFICADO.md` para implementar as 3 etapas
4. **Procurar por TODOs** no código para saber onde implementar

## 🔍 Onde estão os TODOs

### No arquivo `MyArObjectScene.kt`:

1. **Linha ~47**: TODO ETAPA 1 - Variável para objeto arremessado
2. **Linha ~57**: TODO ETAPA 1 - Listener de toque
3. **Linha ~107**: TODO ETAPA 1, 2 e 3 - LaunchedEffect para arremesso
4. **Linha ~200**: TODO ETAPA 1 - Função `carregarModeloArremessado()`
5. **Linha ~230**: TODO ETAPA 2 - Função `animarObjeto()`
6. **Linha ~260**: TODO ETAPA 3 - Função `calcularDistancia()`

## 📚 Documentação

- **ETAPAS_AULA_SIMPLIFICADO.md** - Passo a passo completo de cada etapa
- **README_SETUP_INICIAL.md** - Este arquivo (visão geral)

## ✅ Checklist antes da aula

- [ ] Projeto compila sem erros
- [ ] Modelo alvo aparece na cena AR
- [ ] Câmera AR funciona corretamente
- [ ] Arquivo ETAPAS_AULA_SIMPLIFICADO.md está acessível
- [ ] TODOs estão claramente marcados no código

## 🎯 Resultado esperado após implementar as 3 etapas

1. Ao tocar na tela, um objeto 3D aparece
2. O objeto se move em direção ao alvo
3. Quando o objeto toca o alvo, a colisão é detectada
4. Algo acontece quando há colisão (log, remoção, etc)

---

**Boa aula! 🚀**

