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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner as ComposeLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

@Composable
fun Task3LifecycleScreen() {
    var isObserverVisible by remember { mutableStateOf(true) }
    var addObserverCount by remember { mutableIntStateOf(0) }
    var removeObserverCount by remember { mutableIntStateOf(0) }
    var lifecycleLogs by remember { mutableStateOf(listOf<String>()) }

    fun addLog(msg: String) {
        Log.d("Task3Lifecycle", msg)
        lifecycleLogs = lifecycleLogs + msg
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Task 3: Lifecycle Logger (DisposableEffect)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Goal: Add and remove a listener with DisposableEffect.",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Observe ON_START and ON_STOP lifecycle events, and clean up the observer in onDispose when the composable unmounts.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Switch to toggle child composable
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Show Observer Composable",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isObserverVisible) "Composable is MOUNTED" else "Composable is UNMOUNTED",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isObserverVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
                Switch(
                    checked = isObserverVisible,
                    onCheckedChange = { isObserverVisible = it }
                )
            }
        }

        // Counts comparison display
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
                    Text("addObserver Count", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "$addObserverCount",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("removeObserver Count", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "$removeObserverCount",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Child composable with DisposableEffect
        if (isObserverVisible) {
            LifecycleObserverChild(
                onAdd = {
                    addObserverCount++
                    addLog("Observer Added (addObserver count = $addObserverCount)")
                },
                onRemove = {
                    removeObserverCount++
                    addLog("Observer Removed via onDispose (removeObserver count = $removeObserverCount)")
                },
                onEvent = { event ->
                    addLog("Lifecycle Event Triggered: $event")
                }
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "Observer Composable is unmounted. Turn on switch to mount again.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Logcat verification container
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Logcat Lifecycle Trace:",
                    fontWeight = FontWeight.Bold,
                    color = Color.Green,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (lifecycleLogs.isEmpty()) {
                    Text(
                        text = "No logs recorded yet.",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                lifecycleLogs.takeLast(10).forEach { logLine ->
                    Text(
                        text = "• $logLine",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Build Error & Requirement Notes Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Requirement Verification & Notes:",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1. Toggle Switch 5 Times Verification:\n" +
                            "   • Mounting and unmounting 5 times produces EQUAL counts for addObserver ($addObserverCount) and removeObserver ($removeObserverCount).\n\n" +
                            "2. What happens if onDispose is omitted?\n" +
                            "   • Removing onDispose causes a COMPILER ERROR: 'DisposableEffect must end with a call to onDispose'.\n" +
                            "   • Omitting cleanup in listener scenarios leads to memory leaks as observers remain attached to the LifecycleOwner.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LifecycleObserverChild(
    lifecycleOwner: LifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onEvent: (Lifecycle.Event) -> Unit
) {
    // DisposableEffect with lifecycleOwner as effect key
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_STOP) {
                onEvent(event)
            }
        }

        // Register observer
        lifecycleOwner.lifecycle.addObserver(observer)
        onAdd()

        // Mandatory onDispose cleanup block
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onRemove()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Child Composable Active",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Listening to ON_START and ON_STOP events via DisposableEffect(lifecycleOwner).",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
