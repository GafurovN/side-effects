package com.example.specialkeywords

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task2SnackbarScreen() {
    var isNavigatedAway by remember { mutableStateOf(false) }

    if (isNavigatedAway) {
        // Alternate screen view when navigated away
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Alternate Screen (Navigated Away)",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The previous Scaffold and SnackbarHost composable have left the Composition hierarchy.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { isNavigatedAway = false }) {
                Text("Return to Task 2 Screen")
            }
        }
    } else {
        SnackbarContentScreen(
            onNavigateAway = { isNavigatedAway = true }
        )
    }
}

@Composable
private fun SnackbarContentScreen(onNavigateAway: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var clickCount by remember { mutableIntStateOf(0) }
    var eventLogs by remember { mutableStateOf(listOf<String>()) }

    fun addLog(msg: String) {
        Log.d("Task2Snackbar", msg)
        eventLogs = eventLogs + msg
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Task 2: Snackbar Button (rememberCoroutineScope)",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Goal: Start a coroutine from a callback with rememberCoroutineScope.",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Tapping the button launches a coroutine from onClick using scope.launch { snackbarHostState.showSnackbar(...) }.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        clickCount++
                        val currentClick = clickCount
                        addLog("Button tapped #$currentClick -> Launching snackbar coroutine")

                        // Launch coroutine from callback using remembered scope
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Snackbar message #$currentClick",
                                actionLabel = "Dismiss",
                                duration = SnackbarDuration.Short
                            )
                            addLog("Snackbar #$currentClick finished with result: $result")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Show Snackbar (#$clickCount)")
                }

                OutlinedButton(
                    onClick = onNavigateAway,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Navigate Away")
                }
            }

            // Observations & Requirement Notes Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Task Observations & Explanations:",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. Why LaunchedEffect does NOT work here:\n" +
                                "   • LaunchedEffect is a @Composable function and CANNOT be invoked inside a non-composable onClick callback.\n" +
                                "   • LaunchedEffect is meant for side-effects triggered by entering composition or state key changes, NOT user click events.\n\n" +
                                "2. Navigating Away Behavior:\n" +
                                "   • When navigating away, the screen leaves Composition. The remembered CoroutineScope is automatically cancelled, so active snackbars disappear smoothly without crashing or leaving orphaned UI elements behind.\n\n" +
                                "3. Second Tap Before Snackbar Finishes:\n" +
                                "   • SnackbarHostState queues or dismisses the previous snackbar immediately to display the new one. The previous showSnackbar() suspend call returns SnackbarResult.Dismissed.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Event Log Display Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Event Execution Log:",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (eventLogs.isEmpty()) {
                        Text(
                            text = "Tap 'Show Snackbar' to trigger events...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        eventLogs.takeLast(8).forEach { logLine ->
                            Text(
                                text = "• $logLine",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
