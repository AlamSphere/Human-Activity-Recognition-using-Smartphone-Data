package com.example.activityrecognition.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun LineChart(
    data: List<Triple<Float, Float, Float>>,
    modifier: Modifier = Modifier,
    yRange: Float = 20f // +/- 10 by default
) {
    if (data.isEmpty()) return

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val width = size.width
        val height = size.height
        val stepX = width / (data.size - 1).coerceAtLeast(1)
        
        // Helper to map Y value to canvas coordinate
        fun mapY(value: Float): Float {
            // Normalize value to 0..1 range based on yRange (-10 to 10)
            val normalized = (value.coerceIn(-yRange/2, yRange/2) + yRange/2) / yRange
            // Invert Y because canvas 0 is at top
            return height * (1 - normalized)
        }

        val pathX = Path()
        val pathY = Path()
        val pathZ = Path()

        data.forEachIndexed { index, point ->
            val x = index * stepX
            val yX = mapY(point.first)
            val yY = mapY(point.second)
            val yZ = mapY(point.third)

            if (index == 0) {
                pathX.moveTo(x, yX)
                pathY.moveTo(x, yY)
                pathZ.moveTo(x, yZ)
            } else {
                pathX.lineTo(x, yX)
                pathY.lineTo(x, yY)
                pathZ.lineTo(x, yZ)
            }
        }

        drawPath(pathX, Color(0xFF2196F3), style = Stroke(width = 3f))
        drawPath(pathY, Color(0xFF4CAF50), style = Stroke(width = 3f))
        drawPath(pathZ, Color(0xFFF44336), style = Stroke(width = 3f))
    }
}
