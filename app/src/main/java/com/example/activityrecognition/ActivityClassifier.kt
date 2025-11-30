package com.example.activityrecognition

import kotlin.math.sqrt

class ActivityClassifier {
    
    // Simple heuristic classification
    // In a real app, this would use a TFLite model or more complex signal processing
    fun classify(accX: Float, accY: Float, accZ: Float): String {
        val magnitude = sqrt(accX * accX + accY * accY + accZ * accZ)
        
        // Gravity is around 9.8 m/s^2
        // If magnitude is significantly different from gravity, it implies movement
        // This is a very basic check for demonstration
        
        return if (magnitude > 12.0 || magnitude < 8.0) {
            "ACTIVE" // Walking, Running, etc.
        } else {
            "STATIONARY" // Sitting, Standing
        }
    }
}
