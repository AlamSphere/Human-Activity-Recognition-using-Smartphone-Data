package com.example.activityrecognition.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import com.example.activityrecognition.R

enum class AILabScreenState { MENU, CHAT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AILabScreen() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(AILabScreenState.MENU) }

    // Handle system back button
    BackHandler(enabled = currentScreen == AILabScreenState.CHAT) {
        currentScreen = AILabScreenState.MENU
    }

    if (currentScreen == AILabScreenState.MENU) {
        AILabMenu(
            context = context,
            onEnterChat = { currentScreen = AILabScreenState.CHAT }
        )
    } else {
        GeminiChatScreen(
            context = context,
            onBack = { currentScreen = AILabScreenState.MENU }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AILabMenu(context: Context, onEnterChat: () -> Unit) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ai_lab_logo),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp).padding(end = 8.dp)
                        )
                        Text("AI Lab") 
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Unlock Your Data's Potential",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Transform your raw sensor recordings into intelligent models using modern AI tools.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Entry Point to Chat
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .clickable { onEnterChat() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "✨ Enter AI Chat",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Chat with your sensor data using Gemini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_ai_lab_logo),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Text(
                text = "What can you build?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 16.dp)
            )

            // Use Cases
            UseCaseCard(
                title = "🏋️ Fitness Tracker",
                description = "Train a model to count reps, detect specific exercises (squats, pushups), or analyze form."
            )
            UseCaseCard(
                title = "👴 Fall Detection",
                description = "Build a safety system that detects sudden falls and alerts emergency contacts."
            )
            UseCaseCard(
                title = "🎮 Gesture Control",
                description = "Control games or apps by tilting and shaking your phone in specific patterns."
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action Section
            Text(
                text = "Ready to Train?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                border = ButtonDefaults.outlinedButtonBorder,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Merge & Export Data",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Combine all your recordings into one dataset and share it.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Button(
                        onClick = { mergeAndShareData(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text("Export for AI")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. Copy AI Prompt",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { copyPromptToClipboard(context) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                        }
                    }
                    
                    Text(
                        text = "Paste this prompt into Gemini or ChatGPT along with your CSV file to get a training script instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Text(
                        text = "\"I have attached a CSV file with accelerometer data...\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 2,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                            .fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isError: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiChatScreen(context: Context, onBack: () -> Unit) {
    val sharedPreferences = remember { context.getSharedPreferences("ai_prefs", Context.MODE_PRIVATE) }
    var apiKey by remember { mutableStateOf(sharedPreferences.getString("gemini_api_key", "") ?: "") }
    
    // Chat State
    var chatHistory by remember { mutableStateOf(listOf<ChatMessage>()) }
    var userInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    // Gemini Chat Session
    val generativeModel = remember(apiKey) {
        if (apiKey.isNotEmpty()) {
            com.google.ai.client.generativeai.GenerativeModel(
                modelName = "gemini-flash-latest",
                apiKey = apiKey
            )
        } else null
    }
    
    val chatSession = remember(generativeModel) {
        generativeModel?.startChat()
    }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Auto-scroll to bottom
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    fun sendMessage(message: String, isAnalysisRequest: Boolean = false) {
        if (apiKey.isBlank()) return
        
        val userMsg = if (isAnalysisRequest) "Analyze Last Recording" else message
        chatHistory = chatHistory + ChatMessage(userMsg, true)
        userInput = ""
        isLoading = true

        Thread {
            try {
                val response = kotlinx.coroutines.runBlocking {
                    chatSession?.sendMessage(message)
                }
                val aiText = response?.text ?: "No response."
                chatHistory = chatHistory + ChatMessage(aiText, false)
            } catch (e: Exception) {
                chatHistory = chatHistory + ChatMessage("Error: ${e.localizedMessage}", false, true)
            } finally {
                isLoading = false
            }
        }.start()
    }

    fun analyzeRecording() {
        val directory = File(context.getExternalFilesDir(null), "ActivityData")
        val files = directory.listFiles { file -> file.extension == "csv" && !file.name.contains("merged") }
        val lastFile = files?.maxByOrNull { it.lastModified() }

        if (lastFile != null) {
            val dataSample = lastFile.useLines { lines -> lines.take(50).joinToString("\n") }
            val prompt = """
                Analyze this accelerometer and gyroscope data sample. 
                Identify the activity (Walking, Running, Standing) and explain why based on the X, Y, Z values.
                
                Data:
                $dataSample
            """.trimIndent()
            sendMessage(prompt, isAnalysisRequest = true)
        } else {
            chatHistory = chatHistory + ChatMessage("No recording found to analyze.", false, true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ai_lab_logo),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp).padding(end = 8.dp)
                        )
                        Text("Gemini Chat") 
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // API Key Input (Compact)
            if (apiKey.isEmpty()) {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { 
                        apiKey = it
                        sharedPreferences.edit().putString("gemini_api_key", it).apply()
                    },
                    label = { Text("Enter Gemini API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = clipboard.primaryClip
                            if (clip != null && clip.itemCount > 0) {
                                val newKey = clip.getItemAt(0).text.toString()
                                apiKey = newKey
                                sharedPreferences.edit().putString("gemini_api_key", newKey).apply()
                            }
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Paste")
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Chat History
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                items(chatHistory) { message ->
                    ChatBubble(message)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Controls
            if (chatHistory.isEmpty()) {
                Button(
                    onClick = { analyzeRecording() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading && apiKey.isNotEmpty()
                ) {
                    Text("Start Analysis (Last Recording)")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { userInput = it },
                        placeholder = { Text("Ask a follow-up question...") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { sendMessage(userInput) },
                        enabled = !isLoading && userInput.isNotBlank()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val backgroundColor = if (message.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    // Clean up Gemini's markdown
    val cleanedText = if (!message.isUser) {
        val text = message.text
            .replace(Regex("(?m)^#+\\s*"), "") // Remove headers (##, ###)
            .replace(Regex("(?m)^\\*\\s+"), "• ") // Replace bullets (* ) with dots
            .replace(Regex("(?m)^-\\s+"), "• ") // Replace bullets (- ) with dots
            .replace(Regex("(?m)^---\\s*$"), "") // Remove horizontal rules
            .trim()
        formatMath(text)
    } else {
        message.text
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Box(
            modifier = Modifier
                .background(backgroundColor, RoundedCornerShape(8.dp))
                .padding(8.dp)
                .widthIn(max = 340.dp) // Increased width for tables
        ) {
            Column {
                val blocks = parseMarkdownBlocks(cleanedText)
                blocks.forEach { block ->
                    when (block) {
                        is MarkdownBlock.Text -> {
                            MarkdownText(block.content)
                        }
                        is MarkdownBlock.Table -> {
                            MarkdownTable(block.rows)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MarkdownText(text: String) {
    val parts = text.split("**")
    val annotatedString = androidx.compose.ui.text.buildAnnotatedString {
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                withStyle(style = androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(part)
                }
            } else {
                append(part)
            }
        }
    }
    Text(text = annotatedString, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun MarkdownTable(rows: List<List<String>>) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        rows.forEachIndexed { index, row ->
            Row(
                modifier = Modifier
                    .background(if (index == 0) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                    .padding(8.dp)
            ) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .width(120.dp)
                            .padding(end = 8.dp)
                    )
                }
            }
            if (index < rows.size - 1) {
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }
        }
    }
}

sealed class MarkdownBlock {
    data class Text(val content: String) : MarkdownBlock()
    data class Table(val rows: List<List<String>>) : MarkdownBlock()
}

fun parseMarkdownBlocks(text: String): List<MarkdownBlock> {
    val lines = text.lines()
    val blocks = mutableListOf<MarkdownBlock>()
    var currentTableRows = mutableListOf<List<String>>()
    var currentTextLines = mutableListOf<String>()

    fun flushText() {
        if (currentTextLines.isNotEmpty()) {
            blocks.add(MarkdownBlock.Text(currentTextLines.joinToString("\n")))
            currentTextLines.clear()
        }
    }

    fun flushTable() {
        if (currentTableRows.isNotEmpty()) {
            blocks.add(MarkdownBlock.Table(currentTableRows.toList()))
            currentTableRows.clear()
        }
    }

    for (line in lines) {
        if (line.trim().startsWith("|")) {
            flushText()
            val cells = line.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            // Check if it's a separator line (e.g., "---", ":---")
            val isSeparator = cells.all { it.all { char -> char == '-' || char == ':' || char == ' ' } }
            if (!isSeparator && cells.isNotEmpty()) {
                currentTableRows.add(cells)
            }
        } else {
            flushTable()
            currentTextLines.add(line)
        }
    }
    flushText()
    flushTable()
    return blocks
}

fun formatMath(input: String): String {
    val mathPattern = Regex("\\$([^$]+)\\$")
    return mathPattern.replace(input) { matchResult ->
        val content = matchResult.groupValues[1]
        content
            .replace("\\sqrt", "√")
            .replace("\\approx", "≈")
            .replace("\\pm", "±")
            .replace("\\le", "≤")
            .replace("\\ge", "≥")
            .replace("\\times", "×")
            .replace("\\div", "÷")
            .replace("^2", "²")
            .replace("^3", "³")
            .replace("m/s^2", "m/s²")
            .replace("\\_", "_")
            .replace("{", "")
            .replace("}", "")
            .replace("\\", "") // Remove remaining backslashes
    }
}

@Composable
fun UseCaseCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun copyPromptToClipboard(context: Context) {
    val prompt = """
        I have attached a CSV file containing accelerometer and gyroscope data collected from an Android device. 
        The columns are: timestamp, activity, acc_x, acc_y, acc_z, gyro_x, gyro_y, gyro_z.
        The 'activity' column contains the ground truth labels (e.g., WALKING, RUNNING).
        
        Please:
        1. Load this dataset.
        2. Perform exploratory data analysis (EDA) to visualize the differences between activities.
        3. Train a machine learning model (like Random Forest or a Neural Network) to classify the activity.
        4. Evaluate the model's accuracy.
        5. Provide the complete Python code to train this model and export it to TensorFlow Lite format for use in an Android app.
    """.trimIndent()

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("AI Prompt", prompt)
    clipboard.setPrimaryClip(clip)
    
    Toast.makeText(context, "Prompt copied to clipboard!", Toast.LENGTH_SHORT).show()
}

private fun mergeAndShareData(context: Context) {
    try {
        val directory = File(context.getExternalFilesDir(null), "ActivityData")
        if (!directory.exists() || directory.listFiles()?.isEmpty() == true) {
            Toast.makeText(context, "No data found to export", Toast.LENGTH_SHORT).show()
            return
        }

        // Output file
        val mergedFile = File(context.cacheDir, "full_dataset_for_ai.csv")
        val fos = FileOutputStream(mergedFile)
        
        // Header
        val header = "timestamp,activity,acc_x,acc_y,acc_z,gyro_x,gyro_y,gyro_z\n"
        fos.write(header.toByteArray())

        // Read all CSVs in the directory
        val files = directory.listFiles { file -> file.extension == "csv" && !file.name.contains("merged") } ?: emptyArray()
        
        var totalLines = 0
        
        files.forEach { file ->
            val lines = file.readLines()
            if (lines.isNotEmpty()) {
                // Skip header of individual files if present
                val dataLines = if (lines[0].startsWith("timestamp")) lines.drop(1) else lines
                
                dataLines.forEach { line ->
                    fos.write((line + "\n").toByteArray())
                    totalLines++
                }
            }
        }
        
        fos.close()

        if (totalLines == 0) {
            Toast.makeText(context, "No valid data lines found", Toast.LENGTH_SHORT).show()
            return
        }

        // Also copy prompt automatically for convenience
        copyPromptToClipboard(context)

        // Share
        val uri = FileProvider.getUriForFile(
            context,
            "com.example.activityrecognition.fileprovider",
            mergedFile
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, uri)
            type = "text/csv"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Export Data to AI"))

    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error exporting data: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
