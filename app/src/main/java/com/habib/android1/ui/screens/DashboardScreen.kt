package com.habib.android1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habib.android1.ui.viewmodel.CcnaViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun DashboardScreen(
    viewModel: CcnaViewModel,
    onNavigateToPractice: () -> Unit = {},
    onNavigateToCards: () -> Unit = {},
    onNavigateToLabs: () -> Unit = {}
) {
    val examVersion by viewModel.examVersion.collectAsState()
    val examDateStr by viewModel.examDate.collectAsState()
    val streak by viewModel.streak.collectAsState()
    val questionsToday by viewModel.questionsToday.collectAsState()
    val dueCards by viewModel.dueFlashcardsCount.collectAsState()
    val domains by viewModel.domains.collectAsState()
    val topics by viewModel.topics.collectAsState()
    val recentSessions by viewModel.recentSessions.collectAsState()

    val daysRemaining = remember(examDateStr) {
        if (!examDateStr.isNullOrBlank()) {
            try {
                val target = LocalDate.parse(examDateStr)
                val now = LocalDate.now()
                ChronoUnit.DAYS.between(now, target)
            } catch (_: Exception) {
                null
            }
        } else null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "CCNA 200-301 Study Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Exam Blueprint: $examVersion",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (daysRemaining != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "⏳ $daysRemaining days until exam ($examDateStr)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Daily Progress & Streak Card
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Daily Progress & Stats",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔥", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "$streak Days",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Streak", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("✅", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "$questionsToday",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Questions Today", style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🗂️", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "$dueCards",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Due Flashcards", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Quick Action Buttons
        item {
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.startQuizSession(count = 10, kind = "practice")
                        onNavigateToPractice()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("10-Q Drill")
                }
                OutlinedButton(
                    onClick = onNavigateToCards,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Review Cards")
                }
                OutlinedButton(
                    onClick = onNavigateToLabs,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Labs")
                }
            }
        }

        // Exam Domains Progress
        item {
            Text(
                "Exam Domains & Blueprint Weight",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(domains) { domain ->
            val domainTopics = topics.filter {
                if (examVersion == "v1.1") it.domainV11 == domain.id else it.domainV20 == domain.id
            }
            val completedCount = domainTopics.count { it.completed }
            val progress = if (domainTopics.isNotEmpty()) completedCount.toFloat() / domainTopics.size else 0.2f

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Domain ${domain.id}: ${domain.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Badge {
                            Text("Weight: ${if (examVersion == "v1.1") domain.blueprintV11Weight else domain.blueprintV20Weight}%")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(domain.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Completed: $completedCount / ${domainTopics.size} topics",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Recent Activity Sessions
        if (recentSessions.isNotEmpty()) {
            item {
                Text(
                    "Recent Practice Sessions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            items(recentSessions.take(5)) { session ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Session: ${session.kind.uppercase()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Score: ${session.correct} / ${session.total} (${if (session.total > 0) session.correct * 100 / session.total else 0}%)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            "${session.durationSec}s",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}


