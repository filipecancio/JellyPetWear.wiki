package com.cancio.jellypetwear

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vibrator = getSystemService(Vibrator::class.java)
        
        setContent {
            MaterialTheme {
                var colorIndex by remember { mutableIntStateOf(0) }
                var feedCount by remember { mutableIntStateOf(0) }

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
                        feedTrigger = feedCount,
                        onHapticFeedback = {
                            vibrator.vibrate(
                                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                            )
                        }
                    )

                    // Botões de ação (Snack / Alimentar e Cristal / Mudar Cor) na borda inferior
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 8.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Botão Snack (Alimentar)
                            Button(
                                onClick = {
                                    feedCount++
                                    vibrator.vibrate(
                                        VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), -1)
                                    )
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = "Alimentar (Snack)",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Botão Cristal (Mudar Cor)
                            Button(
                                onClick = {
                                    colorIndex = (colorIndex + 1) % colorPalettes.size
                                    vibrator.vibrate(
                                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                                    )
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Mudar Cor (${currentPalette.third})",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
