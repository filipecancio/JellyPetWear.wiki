package com.cancio.jellypetwear

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vibrator = getSystemService(Vibrator::class.java)
        
        setContent {
            MaterialTheme {
                var colorIndex by remember { mutableIntStateOf(0) }
                val colorPalettes = listOf(
                    Triple(Color(0xFF19B8FF), Color(0xFF9933FF), "Ciano"),
                    Triple(Color(0xFFFF5722), Color(0xFFFFEB3B), "Laranja"),
                    Triple(Color(0xFF4CAF50), Color(0xFF00BCD4), "Verde"),
                    Triple(Color(0xFFE91E63), Color(0xFF9C27B0), "Rosa")
                )

                val currentPalette = colorPalettes[colorIndex]

                Box(modifier = Modifier.fillMaxSize()) {
                    JellyPet(
                        modifier = Modifier.fillMaxSize(),
                        bodyColor = currentPalette.first,
                        accentColor = currentPalette.second,
                        onHapticFeedback = {
                            vibrator.vibrate(
                                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                            )
                        }
                    )

                    // Botão Cristal para alternar a cor do pet na parte inferior
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Button(
                            onClick = {
                                colorIndex = (colorIndex + 1) % colorPalettes.size
                                vibrator.vibrate(
                                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                                )
                            }
                        ) {
                            Text(text = "Cristal (${currentPalette.third})")
                        }
                    }
                }
            }
        }
    }
}
