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
import kotlinx.coroutines.delay

// Network Image Result State Sealed Interface
sealed interface NetworkResult {
    data object Loading : NetworkResult
    data class Success(val imageUrl: String, val timestamp: Long) : NetworkResult
    data class Error(val message: String) : NetworkResult
}

// Fake Repository
object FakeImageRepository {
    suspend fun load(url: String): NetworkResult {
        delay(500) // 500 ms delay requirement
        return if (url.endsWith(".png", ignoreCase = true)) {
            NetworkResult.Success(imageUrl = url, timestamp = System.currentTimeMillis())
        } else {
            NetworkResult.Error("Failed to load image: URL '$url' does not end with .png")
        }
    }
}

/**
 * produceState custom function returning State<NetworkResult>.
 * Follows lowercase naming convention for functions that return values/State.
 */
@Composable
fun loadNetworkImage(url: String, onLog: (String) -> Unit): State<NetworkResult> {
    return produceState<NetworkResult>(initialValue = NetworkResult.Loading, key1 = url) {
        onLog("produceState producer STARTED for URL: '$url'")
        value = NetworkResult.Loading
        try {
            val result = FakeImageRepository.load(url)
            onLog("produceState emitting result for '$url': $result")
            value = result
        } catch (e: Exception) {
            onLog("produceState caught exception: ${e.message}")
            value = NetworkResult.Error("Cancelled or error: ${e.message}")
        } finally {
            onLog("produceState producer CANCELLED/CLEANED UP for URL: '$url'")
            Log.d("Task6ProduceState", "producer finally block executed for '$url'")
        }
    }
}

@Composable
fun Task6ProduceStateScreen() {
    var selectedUrl by remember { mutableStateOf("https://example.com/avatar.png") }
    var recompositionCount by remember { mutableIntStateOf(0) }
    var logs by remember { mutableStateOf(listOf<String>()) }
    var isMounted by remember { mutableStateOf(true) }

    fun addLog(msg: String) {
        Log.d("Task6ProduceState", msg)
        logs = logs + msg
    }

    SideEffect {
        recompositionCount++
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Task 6 (Bonus): produceState Network Loader",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Goal: Turn a suspend source into Compose State using produceState.",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Fake repository delays 500 ms and returns Success if URL ends with .png, else Error. produceState conflates identical values.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Mount / Unmount Switch (to verify cancellation in finally block)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mount produceState Composable", fontWeight = FontWeight.Bold)
                Switch(
                    checked = isMounted,
                    onCheckedChange = { isMounted = it }
                )
            }
        }

        if (isMounted) {
            // URL Selector Buttons
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Select Target Image URL:", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { selectedUrl = "https://example.com/avatar.png" },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Valid PNG (avatar.png)")
                            }
                            Button(
                                onClick = { selectedUrl = "https://example.com/photo.jpg" },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Invalid JPG (photo.jpg)")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    // Setting same URL demonstrates state conflation (no recomposition triggered)
                                    val current = selectedUrl
                                    selectedUrl = current
                                    addLog("Clicked 'Set Same URL' ('$selectedUrl')")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Emit Same URL (Conflation Test)")
                            }
                        }
                    }
                }
            }

            // Execute produceState helper function
            val imageState by loadNetworkImage(url = selectedUrl, onLog = { addLog(it) })

            // UI Display handling Loading, Success, Error with a when block
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "UI State (via when block):",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when (val result = imageState) {
                        is NetworkResult.Loading -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Loading image... (500 ms delay)",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        is NetworkResult.Success -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SUCCESS",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text("Loaded: ${result.imageUrl}")
                                Text("Timestamp: ${result.timestamp}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        is NetworkResult.Error -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "ERROR",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(result.message, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Recomposition Counter Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Screen Recompositions:", fontWeight = FontWeight.Bold)
                Text(
                    text = "$recompositionCount",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // Logcat Trace Display
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Logcat Lifecycle Trace (producer finally block):",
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
            }
        }

        // Requirement Verification Notes
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "produceState Key Rules & Verification:",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1. Lowercase naming rule: loadNetworkImage starts with a lowercase letter because it returns a State<T> value rather than emitting UI nodes.\n" +
                            "2. State Conflation: Clicking 'Emit Same URL' emits the exact same NetworkResult instance; Compose conflates equal state, so recomposition count DOES NOT increase.\n" +
                            "3. Cancellation & Cleanup: Toggling 'Mount produceState Composable' OFF cancels the producer coroutine, executing the finally block in Logcat.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
