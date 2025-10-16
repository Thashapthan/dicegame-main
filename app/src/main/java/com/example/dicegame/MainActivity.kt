package com.example.dicegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.dicegame.ui.screens.AboutDialog
import com.example.dicegame.ui.screens.GameScreen
import com.example.dicegame.ui.screens.HomeScreen
import com.example.dicegame.ui.theme.DiceGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiceGameContent()
        }
    }
}

@Composable
private fun DiceGameContent() {
    DiceGameTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
            var targetScore by remember { mutableStateOf(101) }
            
            when (val screen = currentScreen) {
                Screen.Home -> HomeScreen(
                    onNewGameClick = { score -> 
                        targetScore = score
                        currentScreen = Screen.Game 
                    },
                    onAboutClick = { currentScreen = Screen.About }
                )
                Screen.Game -> GameScreen(
                    targetScore = targetScore,
                    onNavigateBack = { currentScreen = Screen.Home }
                )
                Screen.About -> AboutDialog(
                    onDismiss = { currentScreen = Screen.Home }
                )
            }
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Game : Screen()
    object About : Screen()
}