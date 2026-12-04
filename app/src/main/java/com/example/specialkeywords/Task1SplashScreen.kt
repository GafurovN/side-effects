package com.example.specialkeywords

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Task1SplashScreen() {
    var version by remember { mutableIntStateOf(0) }
    var logs by remember { mutableStateOf(listOf<String>()) }
    var keyResetTimerLogs by remember { mutableStateOf(listOf<String>()) }
    var showLanding by remember { mutableStateOf(true) }
    var useKeyResetVariant by remember { mutableStateOf(false) }

    fun addLog(msg: String) {
        Log.d("Task1Splash", msg)
        logs = logs + msg
    }

    fun addKeyLog(msg: String) {
        Log.d("Task1KeyReset", msg)
        keyResetTimerLogs = keyResetTimerLogs + msg
    }

    // Version counter increasing every 500 ms
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(500)
            version++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Task 1: Splash Screen (rememberUpdatedState)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Goal: Call a non-stale callback with LaunchedEffect and rememberUpdatedState.",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Parent version counter updates every 500 ms (Current Version: v$version). LandingScreen waits 2000 ms before invoking onTimeout().",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    logs = emptyList()
                    keyResetTimerLogs = emptyList()
                    showLanding = false
                    showLanding = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Restart Splash Test")
            }

            FilterChip(
                selected = useKeyResetVariant,
                onClick = { useKeyResetVariant = !useKeyResetVariant },
                label = { Text(if (useKeyResetVariant) "Variant: LaunchedEffect(onTimeout)" else "Variant: Side-by-side") }
            )
        }

        if (showLanding) {
            if (!useKeyResetVariant) {
                Text(
                    text = "Side-by-Side Comparison:",
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Left Variant: Stale Direct Lambda Capture
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "1. Direct Lambda (Stale)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "LaunchedEffect(true) captures onTimeout v0 on initial composition.",
                                style = MaterialTheme.typography.bodySmall
                            )

                            LandingScreenDirectStale(
                                onTimeout = {
                                    addLog("Stale Variant Called: v$version")
                                }
                            )
                        }
                    }

                    // Right Variant: Safe rememberUpdatedState
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "2. rememberUpdatedState",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Reads currentOnTimeout by rememberUpdatedState(onTimeout).",
                                style = MaterialTheme.typography.bodySmall
                            )

                            LandingScreenUpdatedState(
                                onTimeout = {
                                    addLog("rememberUpdatedState Called: v$version")
                                }
                            )
                        }
                    }
                }
            } else {
                // Key Reset Variant
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Variant: LaunchedEffect(onTimeout)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Because parent creates a new lambda instance every 500 ms, LaunchedEffect(onTimeout) restarts the 2000 ms timer continuously and NEVER finishes!",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        LandingScreenKeyReset(
                            onTimeout = {
                                addKeyLog("Key Reset Variant Finished (Should not happen!): v$version")
                            },
                            onRestarted = {
                                addKeyLog("Timer cancelled & restarted due to new lambda at v$version")
                            }
                        )
                    }
                }
            }
        }

        // Logcat / Output Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Logcat Verification:",
                    fontWeight = FontWeight.Bold,
                    color = Color.Green,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (logs.isEmpty() && keyResetTimerLogs.isEmpty()) {
                    Text(
                        text = "Waiting 2000 ms for splash screen timer to complete...",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                logs.forEach { logLine ->
                    Text(
                        text = "• $logLine",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                keyResetTimerLogs.takeLast(6).forEach { logLine ->
                    Text(
                        text = "• $logLine",
                        color = Color.Yellow,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Key Takeaway & Requirement Comment:",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• When LaunchedEffect(true) is used without rememberUpdatedState, the captured lambda reference stays fixed to v0 (stale).\n" +
                            "• When rememberUpdatedState is used, currentOnTimeout dynamically yields the newest lambda (e.g. v4).\n" +
                            "• Changing key to LaunchedEffect(onTimeout) causes the effect to cancel and restart every 500 ms when parent recomposes, so the 2-second timer never completes.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LandingScreenDirectStale(onTimeout: () -> Unit) {
    LaunchedEffect(true) {
        kotlinx.coroutines.delay(2000)
        onTimeout()
    }
}

@Composable
private fun LandingScreenUpdatedState(onTimeout: () -> Unit) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(true) {
        kotlinx.coroutines.delay(2000)
        currentOnTimeout()
    }
}

@Composable
private fun LandingScreenKeyReset(onTimeout: () -> Unit, onRestarted: () -> Unit) {
    // This demonstrates LaunchedEffect(onTimeout) restarting continuously
    LaunchedEffect(onTimeout) {
        onRestarted()
        kotlinx.coroutines.delay(2000)
        onTimeout()
    }
}
