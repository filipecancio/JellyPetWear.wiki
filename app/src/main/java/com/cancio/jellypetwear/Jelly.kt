package com.cancio.jellypetwear

import android.graphics.Paint
import android.graphics.RuntimeShader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun JellyPet(
    modifier: Modifier = Modifier,
    bodyColor: Color = Color(0xFF19B8FF),
    accentColor: Color = Color(0xFF9933FF),
    feedTrigger: Int = 0,
    onHapticFeedback: () -> Unit = {}
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val shader = remember {
        val code = context.assets.open("shaders/jelly_shader.fsh").bufferedReader().use { it.readText() }
        RuntimeShader(code)
    }

    val paint = remember(shader) {
        Paint().apply {
            this.shader = shader
            isAntiAlias = true
        }
    }

    var blendFactor by remember { mutableFloatStateOf(48f) }
    var time by remember { mutableFloatStateOf(0f) }

    val touchX = remember { Animatable(0f) }
    val touchY = remember { Animatable(0f) }

    // Animação da gota de Snack (Alimentar)
    val snackRadius = remember { Animatable(0f) }
    val snackOffsetY = remember { Animatable(-150f) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            time += 0.016f
            kotlinx.coroutines.delay(16)
        }
    }

    LaunchedEffect(feedTrigger) {
        if (feedTrigger > 0) {
            snackRadius.snapTo(28f)
            snackOffsetY.snapTo(-150f)
            snackOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.4f,
                    stiffness = Spring.StiffnessMedium
                )
            )
            snackRadius.animateTo(0f)
        }
    }

    val focusRequester = remember { FocusRequester() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                blendFactor = (blendFactor + event.verticalScrollPixels * 0.1f).coerceIn(10f, 60f)
                true
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        onHapticFeedback()
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        scope.launch {
                            touchX.snapTo(offset.x - centerX)
                            touchY.snapTo(offset.y - centerY)
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            launch {
                                touchX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.35f,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                            launch {
                                touchY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.35f,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                        }
                        onHapticFeedback()
                    },
                    onDragCancel = {
                        scope.launch {
                            launch { touchX.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow)) }
                            launch { touchY.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow)) }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            touchX.snapTo(touchX.value + dragAmount.x)
                            touchY.snapTo(touchY.value + dragAmount.y)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val pokeX = (offset.x - centerX)
                        val pokeY = (offset.y - centerY)

                        onHapticFeedback()
                        scope.launch {
                            touchX.snapTo(pokeX)
                            touchY.snapTo(pokeY)
                            launch { touchX.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow)) }
                            launch { touchY.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessLow)) }
                        }

                        tryAwaitRelease()
                        onHapticFeedback()
                    }
                )
            }
    ) {
        shader.setFloatUniform("uResolution", size.width, size.height)
        shader.setFloatUniform("uCenter", size.width / 2f, size.height / 2f)
        shader.setFloatUniform("uTouch", touchX.value, touchY.value)
        shader.setFloatUniform("uBlendK", with(density) { blendFactor.dp.toPx() })
        shader.setFloatUniform("uAnimTime", time)
        shader.setFloatUniform("uPetting", if (snackRadius.value > 0f || touchX.value != 0f || touchY.value != 0f) 2.0f else 0.0f)
        shader.setFloatUniform("uBlink", 0.0f)
        shader.setFloatUniform("uBodyColor", bodyColor.red, bodyColor.green, bodyColor.blue)
        shader.setFloatUniform("uAccentColor", accentColor.red, accentColor.green, accentColor.blue)
        shader.setFloatUniform("uSnackCenter", size.width / 2f, (size.height / 2f) + snackOffsetY.value)
        shader.setFloatUniform("uSnackRadius", snackRadius.value)

        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRect(
                0f, 0f, size.width, size.height, paint
            )
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
