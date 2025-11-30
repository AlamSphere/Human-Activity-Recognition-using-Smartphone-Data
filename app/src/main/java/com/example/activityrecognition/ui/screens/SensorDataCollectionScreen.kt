package com.example.activityrecognition.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activityrecognition.ui.components.LineChart
import com.example.activityrecognition.ui.components.TiltVisualizer
import com.example.activityrecognition.ui.components.GForceMeter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorDataCollectionScreen(
    isRecording: Boolean,
    currentActivity: String,
    accData: Triple<Float, Float, Float>,
    gyroData: Triple<Float, Float, Float>,
    recordingTimeSeconds: Int,
    recordingCount: Int,
    detectedActivity: String,
    saveAsTraining: Boolean,
    onToggleRecording: () -> Unit,
    onActivitySelected: (String) -> Unit,
    onSaveAsTrainingChanged: (Boolean) -> Unit
) {
    val activities = listOf("WALKING", "WALKING_UPSTAIRS", "WALKING_DOWNSTAIRS",
        "SITTING", "STANDING", "LAYING")
    var selectedActivityIndex by remember { mutableStateOf(activities.indexOf(currentActivity).coerceAtLeast(0)) }
    val scrollState = rememberScrollState()

    // Keep current activity updated if it changes externally
    LaunchedEffect(currentActivity) {
        val index = activities.indexOf(currentActivity)
        if (index >= 0) {
            selectedActivityIndex = index
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Activity selection card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Select Activity",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = activities[selectedActivityIndex],
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        activities.forEachIndexed { index, activity ->
                            DropdownMenuItem(
                                text = { Text(activity) },
                                onClick = {
                                    selectedActivityIndex = index
                                    onActivitySelected(activity)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Data set selection (Train/Test)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Data Set Selection",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilterChip(
                        selected = saveAsTraining,
                        onClick = { onSaveAsTrainingChanged(true) },
                        label = { Text("Training Data") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Training"
                            )
                        }
                    )

                    FilterChip(
                        selected = !saveAsTraining,
                        onClick = { onSaveAsTrainingChanged(false) },
                        label = { Text("Testing Data") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Create,
                                contentDescription = "Testing"
                            )
                        }
                    )
                }
            }
        }

        // Recording controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val buttonColor by animateColorAsState(
                    targetValue = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
                    animationSpec = tween(300),
                    label = "ButtonColor"
                )

                // Timer display
                if (isRecording) {
                    val infiniteTransition = rememberInfiniteTransition()
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0.2f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Text(
                        text = "Recording: ${formatTime(recordingTimeSeconds)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red.copy(alpha = alpha),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Show sensor readings counter during recording
                    Text(
                        text = "Data points: $recordingCount",
                        fontSize = 14.sp,
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Record button
                Button(
                    onClick = { onToggleRecording() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = if (isRecording) "Stop" else "Record",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = if (isRecording) "Stop Recording" else "Start Recording",
                        fontSize = 18.sp
                    )
                }

                if (isRecording) {
                    Text(
                        text = "Detected: $detectedActivity",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Text(
                    text = "Current: $currentActivity | Save to: ${if (saveAsTraining) "train.csv" else "test.csv"}",
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Advanced Visualizations Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TiltVisualizer(
                accX = accData.first,
                accY = accData.second,
                accZ = accData.third
            )
            
            GForceMeter(
                accX = accData.first,
                accY = accData.second,
                accZ = accData.third
            )
        }

        // Sensor data visualization
        SensorDataVisualization(accData, gyroData)

        Spacer(modifier = Modifier.height(16.dp))

        // Instructions
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Instructions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                InstructionItem(
                    icon = Icons.Default.Add,
                    text = "Select an activity type"
                )

                InstructionItem(
                    icon = Icons.Default.Info,
                    text = "Choose training or testing dataset"
                )

                InstructionItem(
                    icon = Icons.Default.PlayArrow,
                    text = "Press Start Recording and perform the activity"
                )

                InstructionItem(
                    icon = Icons.Default.Close,
                    text = "Press Stop Recording to save data"
                )

                InstructionItem(
                    icon = Icons.Default.Share,
                    text = "Share your data after recording"
                )

                // Using text without icon for the last instruction
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Or save directly to your Downloads folder",
                        modifier = Modifier.padding(start = 32.dp) // Align with other text
                    )
                }
            }
        }
    }
}

@Composable
fun InstructionItem(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(text = text)
    }
}

@Composable
fun SensorDataVisualization(
    accData: Triple<Float, Float, Float>,
    gyroData: Triple<Float, Float, Float>
) {
    val accHistory = remember { mutableStateListOf<Triple<Float, Float, Float>>() }
    val gyroHistory = remember { mutableStateListOf<Triple<Float, Float, Float>>() }

    LaunchedEffect(accData) {
        accHistory.add(accData)
        if (accHistory.size > 100) accHistory.removeAt(0)
    }

    LaunchedEffect(gyroData) {
        gyroHistory.add(gyroData)
        if (gyroHistory.size > 100) gyroHistory.removeAt(0)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Sensor Readings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Accelerometer visualization
            Text(
                text = "Accelerometer (m/s²)",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LineChart(data = accHistory, yRange = 20f)

            Spacer(modifier = Modifier.height(16.dp))

            // Gyroscope visualization
            Text(
                text = "Gyroscope (rad/s)",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LineChart(data = gyroHistory, yRange = 20f)
        }
    }
}



private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}
