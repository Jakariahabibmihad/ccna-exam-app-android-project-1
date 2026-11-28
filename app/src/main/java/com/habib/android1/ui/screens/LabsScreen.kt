package com.habib.android1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.habib.android1.data.local.entity.LabEntity
import com.habib.android1.ui.viewmodel.CcnaViewModel

@Composable
fun LabsScreen(viewModel: CcnaViewModel) {
    val labs by viewModel.labs.collectAsState()
    var activeTerminalLab by remember { mutableStateOf<LabEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Hands-On Cisco CLI Labs",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Practice CLI configuration commands in our interactive Cisco IOS Terminal simulator.",
            style = MaterialTheme.typography.bodyMedium
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(labs) { lab ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                lab.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Badge(
                                containerColor = when (lab.status) {
                                    "Completed" -> MaterialTheme.colorScheme.primary
                                    "InProgress" -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(lab.status)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Level: ${lab.level} | Domain ${lab.domainId}", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(lab.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Verification Commands:\n${lab.verifyCommands}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { activeTerminalLab = lab },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Launch CLI Terminal")
                            }

                            if (lab.status != "Completed") {
                                OutlinedButton(
                                    onClick = { viewModel.updateLabStatus(lab, "Completed") }
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Complete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // CLI Terminal Dialog Simulator
    activeTerminalLab?.let { lab ->
        CiscoTerminalDialog(
            lab = lab,
            onDismiss = { activeTerminalLab = null },
            onCompleteLab = {
                viewModel.updateLabStatus(lab, "Completed")
                activeTerminalLab = null
            }
        )
    }
}

@Composable
fun CiscoTerminalDialog(
    lab: LabEntity,
    onDismiss: () -> Unit,
    onCompleteLab: () -> Unit
) {
    var promptMode by remember { mutableStateOf("Switch>") }
    var cliInput by remember { mutableStateOf("") }
    var logs by remember {
        mutableStateOf(
            listOf(
                "Cisco IOS Software, C2960 Software (C2960-LANBASEK9-M), Version 15.0(2)SE4",
                "Technical Support: http://www.cisco.com/techsupport",
                "Copyright (c) 1986-2024 by Cisco Systems, Inc.",
                "Type 'help' or '?' for available simulated commands.",
                "----------------------------------------------------------------",
                "LAB GOAL: ${lab.name}",
                "VERIFY COMMANDS: ${lab.verifyCommands.replace("\n", " | ")}",
                "----------------------------------------------------------------"
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = Color(0xFF1E1E1E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Terminal Title Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Cisco IOS Terminal - ${lab.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Green,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color.White)
                    }
                }

                HorizontalDivider(color = Color.DarkGray)

                // Terminal Output Area
                val scrollState = rememberScrollState()
                LaunchedEffect(logs.size) {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .verticalScroll(scrollState)
                ) {
                    Column {
                        logs.forEach { logLine ->
                            Text(
                                logLine,
                                color = if (logLine.startsWith(promptMode) || logLine.startsWith("Switch")) Color.Yellow else Color.Green,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color.DarkGray)

                // Input Command Line
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        promptMode,
                        color = Color.Yellow,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = cliInput,
                        onValueChange = { cliInput = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Green,
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (cliInput.isNotBlank()) {
                                    val cmd = cliInput.trim()
                                    val newLogs = logs.toMutableList()
                                    newLogs.add("$promptMode $cmd")

                                    val (response, newPrompt) = executeSimulatedCommand(cmd, promptMode)
                                    if (response.isNotEmpty()) {
                                        newLogs.add(response)
                                    }
                                    promptMode = newPrompt
                                    logs = newLogs
                                    cliInput = ""
                                }
                            }
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (cliInput.isNotBlank()) {
                                val cmd = cliInput.trim()
                                val newLogs = logs.toMutableList()
                                newLogs.add("$promptMode $cmd")

                                val (response, newPrompt) = executeSimulatedCommand(cmd, promptMode)
                                if (response.isNotEmpty()) {
                                    newLogs.add(response)
                                }
                                promptMode = newPrompt
                                logs = newLogs
                                cliInput = ""
                            }
                        }
                    ) {
                        Text("Send")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCompleteLab) {
                        Text("Mark Lab Complete", color = Color.Cyan)
                    }
                }
            }
        }
    }
}

private fun executeSimulatedCommand(inputCmd: String, currentPrompt: String): Pair<String, String> {
    val lower = inputCmd.lowercase().trim()
    return when {
        lower == "enable" || lower == "en" -> {
            "" to "Switch#"
        }
        lower == "disable" -> {
            "" to "Switch>"
        }
        lower == "configure terminal" || lower == "conf t" -> {
            "Enter configuration commands, one per line. End with CNTL/Z." to "Switch(config)#"
        }
        lower.startsWith("interface") || lower.startsWith("int ") -> {
            if (currentPrompt == "Switch(config)#") {
                "" to "Switch(config-if)#"
            } else "% Command rejected: Not in configuration mode." to currentPrompt
        }
        lower == "exit" -> {
            when (currentPrompt) {
                "Switch(config-if)#" -> "" to "Switch(config)#"
                "Switch(config)#" -> "% SYS-5-CONFIG_I: Configured from console by console" to "Switch#"
                "Switch#" -> "" to "Switch>"
                else -> "" to currentPrompt
            }
        }
        lower == "end" -> {
            "% SYS-5-CONFIG_I: Configured from console by console" to "Switch#"
        }
        lower.startsWith("show ip int") || lower.startsWith("sh ip int") -> {
            """
                Interface              IP-Address      OK? Method Status                Protocol
                GigabitEthernet0/1     unassigned      YES unset  up                    up      
                GigabitEthernet0/2     192.168.1.1     YES manual up                    up      
                Vlan1                  192.168.1.254   YES manual up                    up      
            """.trimIndent() to currentPrompt
        }
        lower.startsWith("show vlan") || lower.startsWith("sh vlan") -> {
            """
                VLAN Name                             Status    Ports
                ---- -------------------------------- --------- -------------------------------
                1    default                          active    Gi0/1, Gi0/2, Gi0/3
                10   Sales                            active    Gi0/4
                20   Engineering                      active    Gi0/5
            """.trimIndent() to currentPrompt
        }
        lower.startsWith("show ip route") || lower.startsWith("sh ip route") -> {
            """
                Codes: C - connected, S - static, R - RIP, M - mobile, B - BGP
                       D - EIGRP, EX - EIGRP external, O - OSPF, IA - OSPF inter area 

                Gateway of last resort is 192.168.1.1 to network 0.0.0.0

                C    192.168.1.0/24 is directly connected, GigabitEthernet0/2
                O    10.0.0.0/8 [110/2] via 192.168.1.1, 00:04:12, GigabitEthernet0/2
            """.trimIndent() to currentPrompt
        }
        lower.startsWith("ping") -> {
            """
                Type escape sequence to abort.
                Sending 5, 100-byte ICMP Echos to 8.8.8.8, timeout is 2 seconds:
                !!!!!
                Success rate is 100 percent (5/5), round-trip min/avg/max = 1/2/4 ms
            """.trimIndent() to currentPrompt
        }
        lower == "no shutdown" || lower == "no shut" -> {
            "%LINK-3-UPDOWN: Interface GigabitEthernet0/1, changed state to up\n%LINEPROTO-5-UPDOWN: Line protocol on Interface GigabitEthernet0/1, changed state to up" to currentPrompt
        }
        lower.startsWith("switchport mode") || lower.startsWith("ip address") -> {
            "Configuring interface... Done." to currentPrompt
        }
        lower == "help" || lower == "?" -> {
            "Available commands: enable, disable, configure terminal, interface g0/1, switchport mode trunk, ip address, no shutdown, show ip interface brief, show vlan brief, show ip route, ping, exit" to currentPrompt
        }
        else -> {
            "% Ambiguous or unknown command: '$inputCmd'. Type 'help' for commands." to currentPrompt
        }
    }
}
