package com.habib.android1.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habib.android1.ui.viewmodel.CcnaViewModel

@Composable
fun ToolsScreen(viewModel: CcnaViewModel) {
    val commands by viewModel.commands.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "CCNA Toolkit & Utilities",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("CLI Cheat Sheet") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Subnet Calculator") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Config Generator") }
            )
        }

        when (selectedTab) {
            0 -> CliCheatSheetTab(commands = commands)
            1 -> SubnetCalculatorTab()
            2 -> ConfigGeneratorTab()
        }
    }
}

@Composable
fun CliCheatSheetTab(commands: List<com.habib.android1.data.local.entity.CommandEntity>) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val context = LocalContext.current

    val categories = remember(commands) {
        listOf("All") + commands.map { it.category }.distinct()
    }

    val filteredCommands = commands.filter { cmd ->
        val matchesCategory = selectedCategory == "All" || cmd.category.equals(selectedCategory, true)
        val matchesSearch = searchQuery.isBlank() ||
                cmd.command.contains(searchQuery, true) ||
                cmd.description.contains(searchQuery, true) ||
                cmd.category.contains(searchQuery, true)
        matchesCategory && matchesSearch
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search Cisco IOS commands...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
            edgePadding = 0.dp
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = { Text(cat) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredCommands) { cmd ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Badge { Text("${cmd.category} | ${cmd.device}") }
                            Text(cmd.mode, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            cmd.command,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(cmd.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                copyToClipboard(context, cmd.command)
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Copy Command")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubnetCalculatorTab() {
    var ipInput by remember { mutableStateOf("192.168.1.100") }
    var cidrInput by remember { mutableStateOf("24") }

    val subnetResult = remember(ipInput, cidrInput) {
        calculateSubnet(ipInput, cidrInput.toIntOrNull() ?: 24)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("IPv4 Subnet Calculator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ipInput,
                        onValueChange = { ipInput = it },
                        label = { Text("IP Address") },
                        modifier = Modifier.weight(2f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cidrInput,
                        onValueChange = { cidrInput = it },
                        label = { Text("CIDR (/)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        subnetResult?.let { res ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Subnet Calculation Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    ResultRow("Network Address", res.networkAddress)
                    ResultRow("Broadcast Address", res.broadcastAddress)
                    ResultRow("Subnet Mask", res.subnetMask)
                    ResultRow("Wildcard Mask", res.wildcardMask)
                    ResultRow("Usable Host Range", "${res.firstHost} - ${res.lastHost}")
                    ResultRow("Usable Hosts", "${res.usableHosts}")
                    ResultRow("IP Class", res.ipClass)
                }
            }
        } ?: Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Please enter a valid IPv4 address (e.g., 192.168.1.100) and CIDR (0-32).",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun ConfigGeneratorTab() {
    var configType by remember { mutableStateOf("VLAN & Access Port") }
    var vlanId by remember { mutableStateOf("10") }
    var vlanName by remember { mutableStateOf("SALES") }
    var intName by remember { mutableStateOf("Gi0/1") }
    val context = LocalContext.current

    val generatedConfig = remember(configType, vlanId, vlanName, intName) {
        when (configType) {
            "VLAN & Access Port" -> """
                enable
                configure terminal
                vlan $vlanId
                 name $vlanName
                interface $intName
                 switchport mode access
                 switchport access vlan $vlanId
                 no shutdown
                end
                write memory
            """.trimIndent()

            "802.1Q Trunk Port" -> """
                enable
                configure terminal
                interface $intName
                 switchport trunk encapsulation dot1q
                 switchport mode trunk
                 switchport trunk allowed vlan $vlanId
                 no shutdown
                end
                write memory
            """.trimIndent()

            "OSPFv2 Single Area" -> """
                enable
                configure terminal
                router ospf 1
                 router-id 1.1.1.1
                 network 192.168.1.0 0.0.0.255 area 0
                 passive-interface default
                 no passive-interface $intName
                end
                write memory
            """.trimIndent()

            else -> "Select a configuration template above."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Cisco IOS Config Generator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { configType = "VLAN & Access Port" },
                        modifier = Modifier.weight(1f)
                    ) { Text("VLAN") }
                    OutlinedButton(
                        onClick = { configType = "802.1Q Trunk Port" },
                        modifier = Modifier.weight(1f)
                    ) { Text("Trunk") }
                    OutlinedButton(
                        onClick = { configType = "OSPFv2 Single Area" },
                        modifier = Modifier.weight(1f)
                    ) { Text("OSPF") }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = vlanId, onValueChange = { vlanId = it }, label = { Text("VLAN ID / Area") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = intName, onValueChange = { intName = it }, label = { Text("Interface (e.g. Gi0/1)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Generated Commands:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    generatedConfig,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { copyToClipboard(context, generatedConfig) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Copy Config")
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Cisco Command", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
}

private data class SubnetResult(
    val networkAddress: String,
    val broadcastAddress: String,
    val subnetMask: String,
    val wildcardMask: String,
    val firstHost: String,
    val lastHost: String,
    val usableHosts: Long,
    val ipClass: String
)

private fun calculateSubnet(ipStr: String, cidr: Int): SubnetResult? {
    if (cidr < 0 || cidr > 32) return null
    val parts = ipStr.split(".")
    if (parts.size != 4) return null
    val octets = parts.map { it.toIntOrNull() ?: return null }
    if (octets.any { it < 0 || it > 255 }) return null

    val ipNum = (octets[0].toLong() shl 24) or (octets[1].toLong() shl 16) or (octets[2].toLong() shl 8) or octets[3].toLong()
    val maskNum = if (cidr == 0) 0L else (0xFFFFFFFFL shl (32 - cidr)) and 0xFFFFFFFFL
    val wildcardNum = maskNum.inv() and 0xFFFFFFFFL

    val netNum = ipNum and maskNum
    val bcastNum = netNum or wildcardNum

    val firstHostNum = if (cidr >= 31) netNum else netNum + 1
    val lastHostNum = if (cidr >= 31) bcastNum else bcastNum - 1
    val usableHosts = when {
        cidr == 32 -> 1L
        cidr == 31 -> 2L
        else -> (1L shl (32 - cidr)) - 2
    }

    val ipClass = when (octets[0]) {
        in 1..126 -> "Class A"
        in 128..191 -> "Class B"
        in 192..223 -> "Class C"
        in 224..239 -> "Class D (Multicast)"
        else -> "Class E (Experimental)"
    }

    return SubnetResult(
        networkAddress = longToIp(netNum),
        broadcastAddress = longToIp(bcastNum),
        subnetMask = longToIp(maskNum),
        wildcardMask = longToIp(wildcardNum),
        firstHost = longToIp(firstHostNum),
        lastHost = longToIp(lastHostNum),
        usableHosts = usableHosts,
        ipClass = ipClass
    )
}

private fun longToIp(long: Long): String {
    return "${(long shr 24) and 0xFF}.${(long shr 16) and 0xFF}.${(long shr 8) and 0xFF}.${long and 0xFF}"
}
