package com.habib.android1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.habib.android1.ui.viewmodel.CcnaViewModel

@Composable
fun MoreScreen(viewModel: CcnaViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "AI Tutor & App Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("🤖 AI CCNA Tutor") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("⚙️ Settings") }
            )
        }

        when (selectedTab) {
            0 -> AiTutorTab(viewModel = viewModel)
            1 -> SettingsTab(viewModel = viewModel)
        }
    }
}

@Composable
fun AiTutorTab(viewModel: CcnaViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    var inputPrompt by remember { mutableStateOf("") }
    val aiBaseUrl by viewModel.aiBaseUrl.collectAsState()
    val aiModel by viewModel.aiModel.collectAsState()

    val quickPrompts = listOf(
        "Explain OSPF vs EIGRP",
        "How to calculate subnets?",
        "Explain Spanning Tree states",
        "How to configure NAT/PAT?"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Badge { Text("Server: $aiModel ($aiBaseUrl)") }
            if (messages.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearChat() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear Chat")
                }
            }
        }

        // Quick Prompt Chips
        ScrollableTabRow(
            selectedTabIndex = 0,
            edgePadding = 0.dp
        ) {
            quickPrompts.forEach { prompt ->
                AssistChip(
                    onClick = {
                        viewModel.sendAiMessage(prompt)
                    },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Chat Message History
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.role == "user"
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            if (isUser) "You" else "🤖 AI CCNA Tutor",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            msg.content.ifEmpty { "Thinking..." },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (isGenerating) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // Prompt Input Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                label = { Text("Ask AI CCNA Tutor...") },
                modifier = Modifier.weight(1f),
                singleLine = false,
                maxLines = 3
            )
            Button(
                onClick = {
                    viewModel.sendAiMessage(inputPrompt)
                    inputPrompt = ""
                },
                enabled = !isGenerating && inputPrompt.isNotBlank()
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun SettingsTab(viewModel: CcnaViewModel) {
    val context = LocalContext.current

    val currentBaseUrl by viewModel.aiBaseUrl.collectAsState()
    val currentModel by viewModel.aiModel.collectAsState()
    val currentApiKey by viewModel.aiApiKey.collectAsState()
    val currentExamVersion by viewModel.examVersion.collectAsState()
    val currentExamDate by viewModel.examDate.collectAsState()
    val isDarkTheme by viewModel.darkTheme.collectAsState()

    var baseUrlInput by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }
    var modelInput by remember(currentModel) { mutableStateOf(currentModel) }
    var apiKeyInput by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var examDateInput by remember(currentExamDate) { mutableStateOf(currentExamDate ?: "2027-02-03") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Connection Settings Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI Tutor Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = baseUrlInput,
                    onValueChange = { baseUrlInput = it },
                    label = { Text("AI Base URL (Ollama / LocalAI / OpenAI)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = modelInput,
                    onValueChange = { modelInput = it },
                    label = { Text("AI Model Name (e.g. llama3, qwen2.5)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { Text("API Key (Optional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.setAiSettings(baseUrlInput.trim(), modelInput.trim(), apiKeyInput.trim())
                        Toast.makeText(context, "AI settings saved!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save AI Settings")
                }
            }
        }

        // Exam Profile Settings Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Exam Profile & Target Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Text("Blueprint Version:", style = MaterialTheme.typography.labelMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = currentExamVersion == "v2.0",
                        onClick = { viewModel.setExamVersion("v2.0") }
                    )
                    Text("CCNA v2.0 (Target Feb 2027)")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = currentExamVersion == "v1.1",
                        onClick = { viewModel.setExamVersion("v1.1") }
                    )
                    Text("CCNA v1.1")
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = examDateInput,
                    onValueChange = { examDateInput = it },
                    label = { Text("Target Exam Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.setExamDate(examDateInput.trim())
                        Toast.makeText(context, "Exam profile saved!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save Exam Settings")
                }
            }
        }

        // Appearance Settings Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Toggle app dark/light theme", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { viewModel.setDarkTheme(it) }
                )
            }
        }
    }
}
