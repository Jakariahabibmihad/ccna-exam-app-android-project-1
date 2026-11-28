package com.habib.android1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habib.android1.ui.viewmodel.CcnaViewModel

@Composable
fun PracticeScreen(viewModel: CcnaViewModel) {
    val quizState by viewModel.quizState.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val domains by viewModel.domains.collectAsState()

    if (!quizState.isActive) {
        // --- Practice Home & Mode Selection ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Practice & Mock Exam",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Test your knowledge with ${questions.size} official Cisco CCNA exam-style questions with detailed explanations.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Start New Practice Session",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.startQuizSession(count = 10, kind = "practice") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("⚡ 10-Question Quick Drill")
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { viewModel.startQuizSession(count = 25, kind = "exam") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🎓 25-Question Practice Exam")
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Domain-Specific Quiz",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Focus on a specific CCNA domain to target your weaknesses:", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))

                        domains.forEach { domain ->
                            val domainQCount = questions.count { it.domainId == domain.id }
                            OutlinedButton(
                                onClick = { viewModel.startQuizSession(count = 15, domainId = domain.id, kind = "domain") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                enabled = domainQCount > 0
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Domain ${domain.id}: ${domain.name}")
                                    Text("($domainQCount Qs)")
                                }
                            }
                        }
                    }
                }
            }
        }
    } else if (quizState.isFinished) {
        // --- Quiz Session Finished / Summary Screen ---
        val scorePercent = if (quizState.questions.isNotEmpty()) {
            (quizState.correctCount * 100) / quizState.questions.size
        } else 0
        val isPassed = scorePercent >= 80

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPassed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (isPassed) "🎉 Exam Passed!" else "💪 Keep Studying!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Score: $scorePercent%",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${quizState.correctCount} / ${quizState.questions.size} correct answers",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.exitQuizSession() }) {
                            Text("Back to Practice Home")
                        }
                    }
                }
            }

            item {
                Text(
                    "Question Review",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            itemsIndexed(quizState.questions) { idx, qState ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Q${idx + 1}: Domain ${qState.question.domainId}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (qState.isCorrect) {
                                Badge(containerColor = MaterialTheme.colorScheme.primary) { Text("Correct") }
                            } else {
                                Badge(containerColor = MaterialTheme.colorScheme.error) { Text("Incorrect") }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(qState.question.questionText, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Explanation:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(qState.question.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    } else {
        // --- Active Question Screen ---
        val currentQ = quizState.questions[quizState.currentIndex]
        val isMultiChoice = currentQ.correctAnswers.size > 1

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Question ${quizState.currentIndex + 1} of ${quizState.questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Badge {
                        Text("Domain ${currentQ.question.domainId}")
                    }
                }

                LinearProgressIndicator(
                    progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size },
                    modifier = Modifier.fillMaxWidth()
                )

                // Question Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            currentQ.question.questionText,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (isMultiChoice) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "*(Select all that apply - ${currentQ.correctAnswers.size} answers)*",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Options List
                currentQ.options.forEachIndexed { optIndex, optionText ->
                    val isSelected = currentQ.selectedIndices.contains(optIndex)
                    val isCorrectChoice = currentQ.correctAnswers.contains(optIndex)

                    val backgroundColor = when {
                        !currentQ.isSubmitted -> if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        isCorrectChoice -> MaterialTheme.colorScheme.primaryContainer
                        isSelected && !isCorrectChoice -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = backgroundColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !currentQ.isSubmitted) {
                                viewModel.toggleOptionSelection(optIndex)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isMultiChoice) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = null,
                                    enabled = !currentQ.isSubmitted
                                )
                            } else {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                    enabled = !currentQ.isSubmitted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (currentQ.isSubmitted) {
                                if (isCorrectChoice) {
                                    Icon(Icons.Default.Check, contentDescription = "Correct", tint = MaterialTheme.colorScheme.primary)
                                } else if (isSelected) {
                                    Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // Answer Explanation Box (Shown after submission)
                if (currentQ.isSubmitted) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (currentQ.isCorrect) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                if (currentQ.isCorrect) "✅ Correct!" else "❌ Incorrect",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                currentQ.question.explanation,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = { viewModel.exitQuizSession() }) {
                    Text("Exit")
                }

                if (!currentQ.isSubmitted) {
                    Button(
                        onClick = { viewModel.submitCurrentQuestion() },
                        enabled = currentQ.selectedIndices.isNotEmpty()
                    ) {
                        Text("Submit Answer")
                    }
                } else {
                    Button(
                        onClick = { viewModel.nextQuestion() }
                    ) {
                        Text(if (quizState.currentIndex < quizState.questions.size - 1) "Next Question" else "Finish Session")
                    }
                }
            }
        }
    }
}
