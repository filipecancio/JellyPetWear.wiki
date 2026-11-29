# Física e Feedback Tátil

## Oscilador Harmônico Subamortecido
A criatura precisa parecer viva, gordinha e cheia de líquido. Se o usuário arrastar a gelatina para a borda da tela e soltar, ela deve tremer até voltar ao centro.

Isso é feito usando a física de mola (Spring Physics) já nativa do Jetpack Compose:

```kotlin
animateFloatAsState(
    targetValue = if (isPressed) touchX else 0f,
    animationSpec = spring(
        dampingRatio = 0.4f, // Subamortecido (underdamped), balança além do ponto
        stiffness = Spring.StiffnessLow
    )
)
```

## Feedback Tátil
A experiência original do *JellyPetWatch* no Apple Watch depende muito do Taptic Engine, passando o senso de "peso" da gelatina. No Wear OS, usamos o `Vibrator` e as constantes hápticas para emular essa sensação no pulso do usuário.

```kotlin
val vibrator = getSystemService(Vibrator::class.java)
vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
```
Isso é disparado quando o usuário inicia o arrasto e quando a gelatina volta a "bater" no centro.

---
**Navegação:**
⬅️ Anterior: [Entendendo os Shaders AGSL e SDF](AGSL-Shaders) | 🏠 [Home](Home)
