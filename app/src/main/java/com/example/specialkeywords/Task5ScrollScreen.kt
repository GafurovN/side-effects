package com.example.specialkeywords

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun Task5ScrollScreen() {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var directRecompCount by remember { mutableIntStateOf(0) }
    var derivedRecompCount by remember { mutableIntStateOf(0) }
    var scrollAnalyticsEventCount by remember { mutableIntStateOf(0) }
    var logs by remember { mutableStateOf(listOf<String>()) }

    fun addLog(msg: String) {
        Log.d("Task5Scroll", msg)
        logs = logs + msg
    }

    // snapshotFlow + map + distinctUntilChanged + filter to send analytics event when scrolling past item 0
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { index -> index > 0 }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                scrollAnalyticsEventCount++
                addLog("Analytics Event Sent #${scrollAnalyticsEventCount}: Scrolled Past Item 0 (firstVisibleItemIndex = ${listState.firstVisibleItemIndex})")
            }
    }

    // derivedStateOf calculation for showButton
    val showButtonDerived by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    // Direct read for comparison
    val showButtonDirect = listState.firstVisibleItemIndex > 0

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Task 5: derivedStateOf & snapshotFlow",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Goal: Reduce recomposition with derivedStateOf and turn Compose state into Flow with snapshotFlow.",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Side-by-side Recomposition Metrics
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Direct Read Card
                DirectReadMetricCard(
                    showButtonDirect = showButtonDirect,
                    onRecompose = { directRecompCount++ },
                    recompCount = directRecompCount,
                    modifier = Modifier.weight(1f)
                )

                // derivedStateOf Card
                DerivedStateMetricCard(
                    showButtonDerived = showButtonDerived,
                    onRecompose = { derivedRecompCount++ },
                    recompCount = derivedRecompCount,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Analytics Event Log Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "snapshotFlow Analytics Events:",
                            fontWeight = FontWeight.Bold,
                            color = Color.Green,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Total Events: $scrollAnalyticsEventCount",
                            color = Color.Yellow,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (logs.isEmpty()) {
                        Text(
                            text = "Scroll down past item 0 to trigger analytics event...",
                            color = Color.LightGray,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    logs.takeLast(4).forEach { logLine ->
                        Text(
                            text = "• $logLine",
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // LazyColumn with 100 items
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(100) { index ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (index == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = "Item #$index ${if (index == 0) "(Threshold Item)" else ""}",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Floating Action Button "Scroll to Top"
        if (showButtonDerived) {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        listState.animateScrollToItem(0)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Scroll to top"
                )
            }
        }
    }
}

@Composable
private fun DirectReadMetricCard(
    showButtonDirect: Boolean,
    onRecompose: () -> Unit,
    recompCount: Int,
    modifier: Modifier = Modifier
) {
    SideEffect {
        onRecompose()
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("1. Direct Read", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            Text(
                text = "Show: $showButtonDirect",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$recompCount",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
            Text("Recompositions", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DerivedStateMetricCard(
    showButtonDerived: Boolean,
    onRecompose: () -> Unit,
    recompCount: Int,
    modifier: Modifier = Modifier
) {
    SideEffect {
        onRecompose()
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("2. derivedStateOf", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Show: $showButtonDerived",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$recompCount",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Recompositions", style = MaterialTheme.typography.labelSmall)
        }
    }
}
