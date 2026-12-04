package com.example.specialkeywords

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Simple external Analytics object (outside Compose management)
object Analytics {
    var userType: String = "Guest"
}

@Composable
fun Task4SideEffectScreen() {
    var userTypeState by remember { mutableStateOf("Guest") }
    var recompositionTriggerCount by remember { mutableIntStateOf(0) }
    var sideEffectRunCount by remember { mutableIntStateOf(0) }
    var logs by remember { mutableStateOf(listOf<String>()) }

    fun addLog(msg: String) {
        Log.d("Task4SideEffect", msg)
        logs = logs + msg
    }

    // SideEffect: Safely pass Compose state to external Analytics object after committed recomposition
    SideEffect {
        Analytics.userType = userTypeState
        sideEffectRunCount++
        Log.d("Task4SideEffect", "SideEffect executed #${sideEffectRunCount} -> Analytics.userType set to '${Analytics.userType}'")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Task 4: SideEffect & Analytics",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Goal: Safely pass Compose state to an external non-managed object.",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "SideEffect { Analytics.userType = userType } executes after every successful recomposition commit.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // State Selectors
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Select User Type State:",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Guest", "Subscriber", "Admin").forEach { type ->
                        FilterChip(
                            selected = userTypeState == type,
                            onClick = {
                                userTypeState = type
                                addLog("User selected userType = '$type'")
                            },
                            label = { Text(type) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Trigger Recomposition Button
        Button(
            onClick = {
                recompositionTriggerCount++
                addLog("Trigger Recomposition Button Clicked (#$recompositionTriggerCount)")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Force Recomposition (#$recompositionTriggerCount)")
        }

        // Display current states
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Analytics.userType", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = Analytics.userType,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("SideEffect Run Count", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "$sideEffectRunCount",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // Logcat verification block
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Logcat SideEffect Execution Trace:",
                    fontWeight = FontWeight.Bold,
                    color = Color.Green,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                logs.takeLast(8).forEach { logLine ->
                    Text(
                        text = "• $logLine",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "• [SideEffect] Analytics.userType updated to '${Analytics.userType}' (Total runs: $sideEffectRunCount)",
                    color = Color.Yellow,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Requirements Explanation Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Observations & Attempt Model Explanation:",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1. Why SideEffect runs after every recomposition:\n" +
                            "   • SideEffect has no key parameters. It guarantees execution after every successful composition commit to the UI tree, ensuring external non-managed objects (like Analytics) stay synchronized.\n\n" +
                            "2. The Lecture's Attempt Model:\n" +
                            "   • During recomposition, if a composition attempt fails or is discarded mid-frame (commits=false), direct code in the body executes anyway and pollutes external state.\n" +
                            "   • SideEffect ONLY runs when the attempt successfully commits (commits=true), preventing corrupt side-effects from aborted composition attempts.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
