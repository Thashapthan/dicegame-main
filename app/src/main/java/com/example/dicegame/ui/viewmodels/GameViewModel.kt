package com.example.dicegame.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class GameState(
    val humanDice: List<Int> = List(5) { 0 },
    val computerDice: List<Int> = List(5) { 0 },
    val selectedDice: List<Boolean> = List(5) { false },
    val rollCount: Int = 0,
    val humanScore: Int = 0,
    val computerScore: Int = 0,
    val humanWins: Int = 0,
    val computerWins: Int = 0,
    val targetScore: Int = 101,
    val isGameOver: Boolean = false,
    val hasScored: Boolean = false,
    val canReroll: Boolean = false
)

class GameViewModel {
    var gameState by mutableStateOf(GameState())
        private set

    private var _showWinDialog = false
    val showWinDialog: Boolean get() = _showWinDialog

    private var _winMessage = ""
    val winMessage: String get() = _winMessage

    private var _winMessageColor = Color.Black
    val winMessageColor: Color get() = _winMessageColor

    fun setTargetScore(score: Int) {
        gameState = gameState.copy(targetScore = score)
    }

    fun rollDice() {
        val newHumanDice = gameState.humanDice.mapIndexed { index, value ->
            if (!gameState.selectedDice[index]) Random.nextInt(1, 7) else value
        }
        
        // Computer strategy
        val (newComputerDice, keptDice) = if (gameState.rollCount == 0) {
            Pair(List(5) { Random.nextInt(1, 7) }, emptyList())
        } else {
            computerStrategy(gameState.computerDice, gameState.computerScore, gameState.humanScore)
        }

        gameState = gameState.copy(
            humanDice = newHumanDice,
            computerDice = newComputerDice,
            rollCount = gameState.rollCount + 1,
            canReroll = gameState.rollCount < 2,
            hasScored = false
        )

        if (gameState.rollCount == 3) {
            score()
        }
    }

    fun toggleDiceSelection(index: Int) {
        val newSelectedDice = gameState.selectedDice.toMutableList()
        newSelectedDice[index] = !newSelectedDice[index]
        gameState = gameState.copy(selectedDice = newSelectedDice)
    }

    fun score() {
        val humanTotal = gameState.humanScore + gameState.humanDice.sum()
        val computerTotal = gameState.computerScore + gameState.computerDice.sum()
        
        var newHumanWins = gameState.humanWins
        var newComputerWins = gameState.computerWins
        var isGameOver = false
        
        if (humanTotal >= gameState.targetScore || computerTotal >= gameState.targetScore) {
            isGameOver = true
            when {
                humanTotal > computerTotal -> {
                    _winMessage = "You win!"
                    _winMessageColor = Color.Green
                    newHumanWins++
                }
                computerTotal > humanTotal -> {
                    _winMessage = "You lose!"
                    _winMessageColor = Color.Red
                    newComputerWins++
                }
                else -> {
                    // Handle tie
                    val humanFinalRoll = Random.nextInt(1, 7)
                    val computerFinalRoll = Random.nextInt(1, 7)
                    when {
                        humanFinalRoll > computerFinalRoll -> {
                            _winMessage = "You win in tiebreak!"
                            _winMessageColor = Color.Green
                            newHumanWins++
                        }
                        else -> {
                            _winMessage = "You lose in tiebreak!"
                            _winMessageColor = Color.Red
                            newComputerWins++
                        }
                    }
                }
            }
            _showWinDialog = true
        }

        gameState = gameState.copy(
            humanScore = humanTotal,
            computerScore = computerTotal,
            rollCount = 0,
            selectedDice = List(5) { false },
            hasScored = true,
            isGameOver = isGameOver,
            humanWins = newHumanWins,
            computerWins = newComputerWins
        )
    }

    fun dismissWinDialog() {
        _showWinDialog = false
        gameState = GameState(
            humanWins = gameState.humanWins,
            computerWins = gameState.computerWins
        )
    }

    private fun computerStrategy(
        currentDice: List<Int>,
        computerScore: Int,
        humanScore: Int
    ): Pair<List<Int>, List<Int>> {
        // Simple strategy: Keep dice with values 4 or higher
        val keptDice = currentDice.filter { it >= 4 }
        val rerollCount = 5 - keptDice.size
        val newDice = keptDice + List(rerollCount) { Random.nextInt(1, 7) }
        return Pair(newDice, keptDice)
    }
} 