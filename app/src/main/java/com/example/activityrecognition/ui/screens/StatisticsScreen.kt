package com.example.activityrecognition.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen() {
    val context = LocalContext.current
    var stats by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var totalDuration by remember { mutableStateOf(0L) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val directory = File(context.getExternalFilesDir(null), "ActivityData")
            val activityDurations = mutableMapOf<String, Long>()
            var total = 0L

            if (directory.exists()) {
                directory.listFiles()?.forEach { file ->
                    val name = file.name
                    
                    // Identify activity from filename
                    val activities = listOf("WALKING", "WALKING_UPSTAIRS", "WALKING_DOWNSTAIRS",
                        "SITTING", "STANDING", "LAYING")
                    
                    var activity = ""
                    for (act in activities) {
                        if (name.contains(act)) {
                            activity = act
                            break
                        }
                    }
                    
                    if (activity.isNotEmpty()) {
                        try {
                            // Estimate duration from line count (approx 50Hz sampling)
                            // This is an estimation, assuming 50Hz.
                            val lines = file.useLines { it.count() }
                            val durationSeconds = (lines - 1) / 50L // Minus header
                            if (durationSeconds > 0) {
                                activityDurations[activity] = (activityDurations[activity] ?: 0L) + durationSeconds
                                total += durationSeconds
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
            stats = activityDurations
            totalDuration = total
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Session Statistics") })
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (totalDuration == 0L) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No data available")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Recording Time", style = MaterialTheme.typography.titleMedium)
                        Text(
                            formatDuration(totalDuration),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    "Breakdown by Activity",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                stats.entries.sortedByDescending { it.value }.forEach { (activity, duration) ->
                    StatItem(activity, duration, totalDuration)
                }
            }
        }
    }
}

@Composable
fun StatItem(activity: String, duration: Long, total: Long) {
    val percentage = if (total > 0) duration.toFloat() / total else 0f
    
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(activity, fontWeight = FontWeight.Bold)
            Text(formatDuration(duration))
        }
        
        LinearProgressIndicator(
            progress = percentage,
            modifier = Modifier.fillMaxWidth().height(8.dp).padding(top = 4.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Text(
            "${(percentage * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

private fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    
    return if (hours > 0) {
        String.format("%dh %02dm %02ds", hours, minutes, secs)
    } else {
        String.format("%02dm %02ds", minutes, secs)
    }
}
