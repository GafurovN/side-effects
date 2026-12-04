package com.example.specialkeywords

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class SideEffectTab(val title: String) {
    PartA("Part A: Theory"),
    Task1("Task 1: Splash"),
    Task2("Task 2: Snackbar"),
    Task3("Task 3: Lifecycle"),
    Task4("Task 4: SideEffect"),
    Task5("Task 5: Scroll"),
    Task6("Task 6: produceState")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SideEffectsLabApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SideEffectsLabApp() {
    var selectedTab by remember { mutableStateOf(SideEffectTab.PartA) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SideEffectsLab — Seminar 10") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                edgePadding = 16.dp
            ) {
                SideEffectTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.title) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    SideEffectTab.PartA -> PartATheoryScreen()
                    SideEffectTab.Task1 -> Task1SplashScreen()
                    SideEffectTab.Task2 -> Task2SnackbarScreen()
                    SideEffectTab.Task3 -> Task3LifecycleScreen()
                    SideEffectTab.Task4 -> Task4SideEffectScreen()
                    SideEffectTab.Task5 -> Task5ScrollScreen()
                    SideEffectTab.Task6 -> Task6ProduceStateScreen()
                }
            }
        }
    }
}
