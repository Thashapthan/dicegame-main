package com.example.dicegame.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onNewGameClick: (Int) -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var targetScore by remember { mutableStateOf("101") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Dice Game",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = targetScore,
            onValueChange = { 
                targetScore = it
                showError = false
            },
            label = { Text("Target Score (Default: 101)") },
            singleLine = true,
            isError = showError,
            supportingText = if (showError) {
                { Text("Please enter a valid number greater than 0") }
            } else null
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                val score = targetScore.toIntOrNull()
                if (score != null && score > 0) {
                    onNewGameClick(score)
                } else {
                    showError = true
                }
            },
            modifier = Modifier.width(200.dp)
        ) {
            Text("New Game")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onAboutClick,
            modifier = Modifier.width(200.dp)
        ) {
            Text("About")
        }
    }
} 