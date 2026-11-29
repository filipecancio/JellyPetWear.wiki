package com.cancio.jellypetwear

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import android.graphics.RuntimeShader
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vibrator = getSystemService(Vibrator::class.java)
        
        setContent {
            MaterialTheme {
                JellyPetApp(
                    onHapticFeedback = {
                        vibrator.vibrate(
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun JellyPetApp(onHapticFeedback: () -> Unit) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val shader = remember {
        val code = context.assets.open("shaders/jelly_shader.fsh").bufferedReader().use { it.readText() }
        RuntimeShader(code)
    }
    val paint = remember(shader) {
        android.graphics.Paint().apply {
            this.shader = shader
            isAntiAlias = true
        }
    }
    
    var blendFactor by remember { mutableFloatStateOf(48f) }
    var time by remember { mutableFloatStateOf(0f) }
    
    val touchX = remember { Animatable(0f) }
    val touchY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            time += 0.016f
            kotlinx.coroutines.delay(16)
        }
    }

    val focusRequester = remember { FocusRequester() }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                // Usa a coroa digital para ajustar a tensão/blend factor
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
                        // Soltou: snapback elástico com mola para o centro
                        scope.launch {
                            launch {
                                touchX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.35f, // Bouncy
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
        // Passa as uniforms pro shader AGSL (com as propriedades do iOS)
        shader.setFloatUniform("uResolution", size.width, size.height)
        shader.setFloatUniform("uCenter", size.width / 2f, size.height / 2f)
        shader.setFloatUniform("uTouch", touchX.value, touchY.value)
        shader.setFloatUniform("uBlendK", with(density) { blendFactor.dp.toPx() })
        shader.setFloatUniform("uAnimTime", time)
        shader.setFloatUniform("uPetting", if (touchX.value != 0f || touchY.value != 0f) 1.0f else 0.0f)
        shader.setFloatUniform("uBlink", 0.0f)
        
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
