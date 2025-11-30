package com.example.activityrecognition

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange // Using DateRange as a proxy for Statistics/Chart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.activityrecognition.ui.screens.HistoryScreen
import com.example.activityrecognition.ui.screens.SensorDataCollectionScreen
import com.example.activityrecognition.ui.screens.StatisticsScreen
import com.example.activityrecognition.ui.screens.AILabScreen
import com.example.activityrecognition.ui.theme.ActivityRecognitionTheme
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var isRecording by mutableStateOf(false)
    private var currentActivity by mutableStateOf("WALKING")
    private var accData by mutableStateOf(Triple(0f, 0f, 0f))
    private var gyroData by mutableStateOf(Triple(0f, 0f, 0f))
    private var recordingTimeSeconds by mutableStateOf(0)
    private var sensorData = StringBuilder()
    private var saveAsTraining by mutableStateOf(true)
    private val SENSOR_SAMPLING_PERIOD = SensorManager.SENSOR_DELAY_GAME // ~20ms
    private var recordingTimer: Timer? = null
    private var showShareDialog by mutableStateOf(false)
    private var currentSessionFile: File? = null
    private var currentSessionName by mutableStateOf("")

    // Added for fixing empty files
    private var lastRecordedData = ""
    private val DEBUG = true  // Set to true to see debug messages
    private var recordingCount = 0  // Count sensor readings
    private val classifier = ActivityClassifier()
    private var detectedActivity by mutableStateOf("Unknown")

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize sensors
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        // Initialize header for CSV
        sensorData.append("timestamp,activity,acc_x,acc_y,acc_z,gyro_x,gyro_y,gyro_z\n")

        setContent {
            ActivityRecognitionTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                
                // Permission handling
                var permissionGranted by remember { mutableStateOf(false) }
                val requestPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted: Boolean ->
                    permissionGranted = isGranted
                }

                LaunchedEffect(key1 = true) {
                    permissionGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED

                    if (!permissionGranted) {
                        requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                }

                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(navController)
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        composable("home") {
                            SensorDataCollectionScreen(
                                isRecording = isRecording,
                                currentActivity = currentActivity,
                                accData = accData,
                                gyroData = gyroData,
                                recordingTimeSeconds = recordingTimeSeconds,
                                recordingCount = recordingCount,
                                detectedActivity = detectedActivity,
                                saveAsTraining = saveAsTraining,
                                onToggleRecording = { toggleRecording() },
                                onActivitySelected = { currentActivity = it },
                                onSaveAsTrainingChanged = { saveAsTraining = it }
                            )
                        }
                        composable("history") { HistoryScreen() }
                        composable("statistics") { StatisticsScreen() }
                        composable("ai_lab") { AILabScreen() }
                    }

                    // Show share dialog if needed
                    if (showShareDialog) {
                        ShareDialog()
                    }
                }
            }
        }

        if (DEBUG) {
            // Log sensor availability
            Log.d("Sensors", "Accelerometer available: ${accelerometer != null}")
            Log.d("Sensors", "Gyroscope available: ${gyroscope != null}")
        }
    }

    @Composable
    fun BottomNavigationBar(navController: NavController) {
        val items = listOf(
            BottomNavItem("Home", "home", Icons.Default.Home),
            BottomNavItem("History", "history", Icons.Default.List),
            BottomNavItem("Stats", "statistics", Icons.Default.DateRange),
            BottomNavItem("AI Lab", "ai_lab", Icons.Default.AutoAwesome)
        )
        
        NavigationBar {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            items.forEach { item ->
                NavigationBarItem(
                    icon = { Icon(item.icon, contentDescription = item.title) },
                    label = { Text(item.title) },
                    selected = currentRoute == item.route,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }

    data class BottomNavItem(val title: String, val route: String, val icon: ImageVector)

    @Composable
    fun ShareDialog() {
        val context = LocalContext.current

        Dialog(onDismissRequest = { showShareDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Recording Saved",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Activity: $currentActivity",
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Text(
                        text = "Duration: ${formatTime(recordingTimeSeconds)}",
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Readings: $recordingCount points",
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "File: $currentSessionName",
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Storage options section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Storage Options",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Save to Downloads folder - simplified without icon
                        Button(
                            onClick = { saveToDownloads() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("Save to Downloads")
                        }
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Share file button
                        Button(
                            onClick = {
                                currentSessionFile?.let { file ->
                                    shareFile(file)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text("Share CSV")
                        }

                        // Close button
                        Button(
                            onClick = { showShareDialog = false }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text("Close")
                        }
                    }
                }
            }
        }
    }

    private fun shareFile(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "com.example.activityrecognition.fileprovider",
                file
            )

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "text/csv"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Share CSV File"))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error sharing file: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
            e.printStackTrace()
        }
    }

    private fun saveToDownloads() {
        // Check for permissions first
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(
                this,
                "Storage permission is required to save to Downloads",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Make sure we have data to save
        if (lastRecordedData.isEmpty() || lastRecordedData.length <= 100) {
            Toast.makeText(
                this,
                "No data available to save to Downloads",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            // For Android 10+ (Q and above), use MediaStore API
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, currentSessionName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val resolver = contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let {
                    resolver.openOutputStream(it)?.use { os ->
                        // Use the stored data instead of current sensorData
                        os.write(lastRecordedData.toByteArray())
                    }

                    Toast.makeText(
                        this,
                        "Saved to Downloads folder",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Offer to share this file
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_STREAM, uri)
                        type = "text/csv"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    startActivity(Intent.createChooser(shareIntent, "Share CSV File"))
                }
            } else {
                // For older Android versions
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }

                val downloadFile = File(downloadsDir, currentSessionName)
                FileOutputStream(downloadFile).use { fos ->
                    // Use the stored data instead of current sensorData
                    fos.write(lastRecordedData.toByteArray())
                }

                Toast.makeText(
                    this,
                    "Saved to Downloads folder",
                    Toast.LENGTH_SHORT
                ).show()

                // Make the file visible in the Downloads app
                MediaScannerConnection.scanFile(
                    this,
                    arrayOf(downloadFile.absolutePath),
                    arrayOf("text/csv"),
                    null
                )

                // Share this file
                val uri = FileProvider.getUriForFile(
                    this,
                    "com.example.activityrecognition.fileprovider",
                    downloadFile
                )

                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_STREAM, uri)
                    type = "text/csv"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(Intent.createChooser(shareIntent, "Share CSV File"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Error saving to Downloads: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("%02d:%02d", minutes, remainingSeconds)
    }

    private fun toggleRecording() {
        isRecording = !isRecording

        if (isRecording) {
            // Start recording
            recordingTimeSeconds = 0
            recordingCount = 0
            sensorData = StringBuilder()
            sensorData.append("timestamp,activity,acc_x,acc_y,acc_z,gyro_x,gyro_y,gyro_z\n")
            startTimer()

            // Register sensors with appropriate delay
            accelerometer?.let {
                sensorManager.registerListener(this, it, SENSOR_SAMPLING_PERIOD)
            }
            gyroscope?.let {
                sensorManager.registerListener(this, it, SENSOR_SAMPLING_PERIOD)
            }
        } else {
            // Stop recording
            stopTimer()
            sensorManager.unregisterListener(this)
            saveData()
        }
    }

    private fun startTimer() {
        recordingTimer = Timer()
        recordingTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                recordingTimeSeconds++
            }
        }, 1000, 1000)
    }

    private fun stopTimer() {
        recordingTimer?.cancel()
        recordingTimer = null
    }


    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                accData = Triple(x, y, z)

                if (isRecording) {
                    val timestamp = System.currentTimeMillis()
                    sensorData.append(timestamp).append(",")
                        .append(currentActivity).append(",")
                        .append(x).append(",").append(y).append(",").append(z).append(",")
                        .append(gyroData.first).append(",").append(gyroData.second).append(",")
                        .append(gyroData.third).append("\n")

                    recordingCount++

                    if (DEBUG && recordingCount % 100 == 0) {
                        Log.d("SensorData", "Data points: $recordingCount, Size: ${sensorData.length} chars")
                    }
                }

                // Classify activity based on accelerometer data
                detectedActivity = classifier.classify(x, y, z)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                gyroData = Triple(x, y, z)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used in this example
    }

    private fun saveData() {
        if (DEBUG) {
            Toast.makeText(
                this,
                "Data size: ${sensorData.length} chars, Points: $recordingCount",
                Toast.LENGTH_SHORT
            ).show()
            Log.d("SensorData", "Saving data size: ${sensorData.length}, Points: $recordingCount")
        }

        if (sensorData.length <= 100 || recordingCount < 5) { // Minimal useful data
            Toast.makeText(this, "Not enough data to save (min 5 readings)", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Create directory if it doesn't exist
            val directory = File(getExternalFilesDir(null), "ActivityData")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            // Save the current data
            val currentData = sensorData.toString()
            lastRecordedData = currentData // Store for later use

            // Determine filename based on selected dataset
            val filename = if (saveAsTraining) "train.csv" else "test.csv"
            val file = File(directory, filename)

            // Check if file exists to handle appending properly
            if (file.exists()) {
                // Append data without the header
                val dataWithoutHeader = currentData.substringAfter('\n')
                FileOutputStream(file, true).use { fos ->
                    fos.write(dataWithoutHeader.toByteArray())
                }
            } else {
                // New file with header
                FileOutputStream(file).use { fos ->
                    fos.write(currentData.toByteArray())
                }
            }

            // Also save individual session file as backup
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date())
            val sessionFilename = "${currentActivity}_${timestamp}.csv"
            currentSessionName = sessionFilename

            val backupFile = File(directory, sessionFilename)
            FileOutputStream(backupFile).use { fos ->
                fos.write(currentData.toByteArray())
            }

            // Save reference to the session file for sharing
            currentSessionFile = backupFile

            if (DEBUG) {
                Log.d("SensorData", "File saved successfully: ${backupFile.absolutePath}")
                Log.d("SensorData", "File size: ${backupFile.length()} bytes")
            }

            // Reset data buffer but keep the header
            sensorData = StringBuilder()
            sensorData.append("timestamp,activity,acc_x,acc_y,acc_z,gyro_x,gyro_y,gyro_z\n")

            // Show share dialog
            showShareDialog = true

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Error saving data: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
            Log.e("SensorData", "Error saving data", e)
        }
    }

    override fun onPause() {
        super.onPause()
        // Stop recording if app is paused
        if (isRecording) {
            stopTimer()
            sensorManager.unregisterListener(this)
            isRecording = false

            // Save data if we have some
            if (recordingCount > 5) {
                saveData()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Do nothing special here - UI is handled by Compose
    }
}

@Composable
fun ActivityRecognitionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}