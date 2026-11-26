package com.cancio.jellypetwear

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.RuntimeShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.wear.compose.material.MaterialTheme
import kotlinx.coroutines.delay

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
    val shader = remember { RuntimeShader(JellyShader.AGSL_CODE) }
    
    var touchX by remember { mutableStateOf(0f) }
    var touchY by remember { mutableStateOf(0f) }
    var isPressed by remember { mutableStateOf(false) }
    
    var time by remember { mutableStateOf(0f) }
    var blendFactor by remember { mutableStateOf(30f) } // Controlado pela Coroa Digital

    // Física de mola (Spring Physics)
    val animatedTouchX by animateFloatAsState(
        targetValue = if (isPressed) touchX else 0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow),
        label = "touchX"
    )
    
    val animatedTouchY by animateFloatAsState(
        targetValue = if (isPressed) touchY else 0f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessLow),
        label = "touchY"
    )

    LaunchedEffect(Unit) {
        while (true) {
            time += 0.016f
            delay(16) // ~60fps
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
                    onDragStart = { 
                        isPressed = true 
                        onHapticFeedback()
                    },
                    onDragEnd = { 
                        isPressed = false 
                        onHapticFeedback()
                    }
                ) { change, _ ->
                    val center = size.minDimension / 2f
                    touchX = change.position.x - center
                    touchY = change.position.y - center
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onHapticFeedback()
                        tryAwaitRelease()
                        isPressed = false
                        onHapticFeedback()
                    }
                )
            }
    ) {
        // Passa as uniforms pro shader AGSL
        shader.setFloatUniform("iResolution", size.width, size.height)
        shader.setFloatUniform("iTime", time)
        shader.setFloatUniform("touchOffset", animatedTouchX, animatedTouchY)
        shader.setFloatUniform("blendFactor", blendFactor)
        
        drawRect(brush = ShaderBrush(shader))
    }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
