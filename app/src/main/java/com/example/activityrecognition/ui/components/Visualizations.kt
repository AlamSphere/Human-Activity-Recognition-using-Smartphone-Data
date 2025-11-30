package com.example.activityrecognition.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun TiltVisualizer(
    accX: Float,
    accY: Float,
    accZ: Float
) {
    // Calculate pitch and roll from accelerometer data
    // Pitch: Rotation around X-axis
    // Roll: Rotation around Y-axis
    val pitch = kotlin.math.atan2(accY.toDouble(), sqrt((accX * accX + accZ * accZ).toDouble())) * (180 / PI)
    val roll = kotlin.math.atan2(-accX.toDouble(), accZ.toDouble()) * (180 / PI)

    val animatedPitch by animateFloatAsState(targetValue = pitch.toFloat(), label = "pitch")
    val animatedRoll by animateFloatAsState(targetValue = roll.toFloat(), label = "roll")

    Box(
        modifier = Modifier
            .size(150.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        // 3D Cube representation
        Box(
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer {
                    rotationX = animatedPitch
                    rotationY = animatedRoll
                    cameraDistance = 12f * density
                }
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    ),
                    shape = MaterialTheme.shapes.small
                )
                .border(2.dp, Color.White.copy(alpha = 0.5f), MaterialTheme.shapes.small)
        ) {
            Text(
                text = "FRONT",
                color = Color.White,
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        
        Text(
            text = "3D Orientation",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
fun GForceMeter(
    accX: Float,
    accY: Float,
    accZ: Float
) {
    // Calculate total G-Force (magnitude of acceleration vector)
    // Normal gravity is ~9.8 m/s^2, which is 1G
    val magnitude = sqrt(accX * accX + accY * accY + accZ * accZ)
    val gForce = magnitude / 9.81f
    
    // Clamp for display purposes (0G to 3G)
    val displayG = gForce.coerceIn(0f, 3f)
    val animatedG by animateFloatAsState(targetValue = displayG, label = "g-force")

    Box(
        modifier = Modifier
            .size(150.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.width / 2
            
            // Draw background arc
            drawArc(
                color = Color.Gray.copy(alpha = 0.3f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 15f, cap = StrokeCap.Round)
            )
            
            // Draw active arc based on G-force
            // Map 0..3G to 0..270 degrees
            val sweep = (animatedG / 3f) * 270f
            
            // Color changes based on intensity
            val color = when {
                animatedG < 1.2f -> Color.Green
                animatedG < 2.0f -> Color.Yellow
                else -> Color.Red
            }
            
            drawArc(
                color = color,
                startAngle = 135f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 15f, cap = StrokeCap.Round)
            )
            
            // Draw text in center
            
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1f G", gForce),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Impact",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
