# Arquitetura do JellyPetWear

O projeto é estruturado em Jetpack Compose exclusivo para Wear OS e tira proveito da aceleração de GPU dos dispositivos Android modernos.

## Estrutura de Arquivos

*   **`MainActivity.kt`**: Ponto de entrada do app Wear OS. Gerencia as interações de toque (pointerInput), rolagem da coroa digital (onRotaryScrollEvent) e Haptics.
*   **`JellyShader.kt`**: Contém o código GLSL/AGSL `RuntimeShader` que desenha toda a criatura, substituindo o Swift/Metal utilizado na versão original.

## O Pipeline CPU → GPU

Em cada quadro (a ~60FPS), o estado (posição do toque, força, animação da física de mola) é calculado na CPU usando o Compose:

```kotlin
// Compose Spring Animation
val animatedTouchX by animateFloatAsState(
    targetValue = if (isPressed) touchX else 0f,
    animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow)
)
```

Esses dados são passados para a GPU através de "Uniforms" do AGSL, onde a matemática real da renderização acontece:

```kotlin
shader.setFloatUniform("touchOffset", animatedTouchX, animatedTouchY)
```

---
**Navegação:**
🏠 [Home](Home) | ➡️ Próximo: [Entendendo os Shaders AGSL e SDF](AGSL-Shaders)
