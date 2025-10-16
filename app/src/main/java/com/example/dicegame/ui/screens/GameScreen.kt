package com.example.dicegame.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.dicegame.R
import com.example.dicegame.ui.viewmodels.GameViewModel

@Composable
fun GameScreen(
    targetScore: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = remember { GameViewModel() }
) {
    LaunchedEffect(targetScore) {
        viewModel.setTargetScore(targetScore)
    }

    val gameState = viewModel.gameState
    val showWinDialog = viewModel.showWinDialog
    val winMessage = viewModel.winMessage
    val winMessageColor = viewModel.winMessageColor

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Score display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "H:${gameState.humanWins}/C:${gameState.computerWins}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Target: ${gameState.targetScore}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Score: ${gameState.humanScore} - ${gameState.computerScore}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Human dice
        Text("Your Dice", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            gameState.humanDice.forEachIndexed { index, value ->
                DiceImage(
                    value = value,
                    isSelected = gameState.selectedDice[index],
                    onToggleSelection = { viewModel.toggleDiceSelection(index) },
                    enabled = gameState.canReroll && !gameState.isGameOver
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Computer dice
        Text("Computer's Dice", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            gameState.computerDice.forEach { value ->
                DiceImage(
                    value = value,
                    isSelected = false,
                    onToggleSelection = { },
                    enabled = false
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Game controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { viewModel.rollDice() },
                enabled = !gameState.isGameOver && (gameState.rollCount < 3)
            ) {
                Text("Roll")
            }

            Button(
                onClick = { viewModel.score() },
                enabled = !gameState.isGameOver && gameState.rollCount > 0 && !gameState.hasScored
            ) {
                Text("Score")
            }
        }
    }

    if (showWinDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissWinDialog()
                onNavigateBack()
            },
            title = { Text("Game Over") },
            text = { 
                Text(
                    text = winMessage,
                    color = winMessageColor
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissWinDialog()
                        onNavigateBack()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun DiceImage(
    value: Int,
    isSelected: Boolean,
    onToggleSelection: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val diceResource = when (value) {
        1 -> R.drawable.dice_1
        2 -> R.drawable.dice_2
        3 -> R.drawable.dice_3
        4 -> R.drawable.dice_4
        5 -> R.drawable.dice_5
        else -> R.drawable.dice_6
    }

    Box(
        modifier = modifier
            .size(64.dp)
            .toggleable(
                value = isSelected,
                enabled = enabled,
                onValueChange = { onToggleSelection() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(diceResource),
            contentDescription = "Dice showing $value",
            modifier = Modifier.size(56.dp)
        )
        if (isSelected) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0x80000000)
            ) {}
        }
    }
} 