package com.example.tictactoe

import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun TicTacToeScreen(
    navController: NavController,
    mode: String
) {
    val isComputerMode = mode == "ai"

    var board by rememberSaveable { mutableStateOf(List(9) { "" }) }
    var currentPlayer by rememberSaveable { mutableStateOf("X") }
    var winner by rememberSaveable { mutableStateOf<String?>(null) }
    var isDraw by rememberSaveable { mutableStateOf(false) }
    var xScore by rememberSaveable { mutableStateOf(0) }
    var oScore by rememberSaveable { mutableStateOf(0) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val audio = MediaPlayer.create(context, R.raw.cllk)
    val waudio = MediaPlayer.create(context, R.raw.clk)
    val daudio = MediaPlayer.create(context, R.raw.err)
    val caudio = MediaPlayer.create(context, R.raw.click)

    fun resetBoard() {
        board = List(9) { "" }
        currentPlayer = "X"
        winner = null
        isDraw = false
        showDialog = false
    }

    fun resetGame() {
        resetBoard()
        xScore = 0
        oScore = 0
    }

    fun makeMove(index: Int) {
        if (board[index].isNotEmpty() || winner != null || isDraw) return

        val updatedBoard = board.toMutableList()
        updatedBoard[index] = currentPlayer
        board = updatedBoard

        val gameWinner = checkWinner(board)
        when {
            gameWinner != null -> {
                winner = gameWinner
                if (gameWinner == "X") xScore++ else oScore++
                showDialog = true
            }
            board.all { it.isNotEmpty() } -> {
                isDraw = true
                showDialog = true
            }
            else -> {
                currentPlayer = if (currentPlayer == "X") "O" else "X"
            }
        }
    }

    LaunchedEffect(board, currentPlayer, winner, isDraw, isComputerMode) {
        if (
            isComputerMode &&
            currentPlayer == "O" &&
            winner == null &&
            !isDraw
        ) {
            delay(350)
            val move = getComputerMove(board)
            if (move != -1) {
                caudio.start()
                makeMove(move)
            }
        }
    }

    if (showDialog) {
        val resultText = when {
            isDraw -> "It's a Draw"
            winner == "X" && isComputerMode -> "You Win!"
            winner == "O" && isComputerMode -> "Computer Wins!"
            winner != null -> "Winner: $winner"
            else -> ""
        }

        if (resultText == "It's a Draw") {
            daudio.start()
        } else {
            waudio.start()
        }

        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = "Game Finished",
                    color = Color(0xFFfffbaa)
                )
            },
            text = {
                Text(
                    text = resultText,
                    color = Color(0xFFfffbaa)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        audio.start()
                        showDialog = false
                        resetBoard()
                    }
                ) {
                    Text(
                        text = "Play Again",
                        color = Color(0xFFfffbaa)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        audio.start()
                        showDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text(
                        text = "Back",
                        color = Color(0xFFfffbaa)
                    )
                }
            },
            containerColor = Color(0xFF95d4e4)
        )
    }

    val backgroundBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1e3b51),
            Color(0xFF95d4e4),
            Color(0xFF95d4e4),
            Color(0xFF1e3b51)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.size(16.dp))

        if (isComputerMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Image(
                    painter = painterResource(R.drawable.playerx),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
                Image(
                    painter = painterResource(R.drawable.aio),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Image(
                    painter = painterResource(R.drawable.playerx),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
                Image(
                    painter = painterResource(R.drawable.playero),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
            }
        }

        Spacer(modifier = Modifier.size(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            ScoreCard(
                title = if (isComputerMode) "You X" else "Player X",
                score = xScore
            )
            ScoreCard(
                title = if (isComputerMode) "AI O" else "Player O",
                score = oScore
            )
        }

        Spacer(modifier = Modifier.size(24.dp))

        Text(
            text = when {
                winner != null -> {
                    if (isComputerMode) {
                        if (winner == "X") "Winner: You" else "Winner: Computer"
                    } else {
                        "Winner: $winner"
                    }
                }
                isDraw -> "It's a draw"
                isComputerMode && currentPlayer == "O" -> "Computer is thinking..."
                isComputerMode && currentPlayer == "X" -> "Your turn"
                else -> "Turn: $currentPlayer"
            },
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFfffbaa)
        )

        Spacer(modifier = Modifier.size(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        Cell(
                            value = board[index],
                            onClick = {
                                caudio.start()
                                if (isComputerMode && currentPlayer == "O") return@Cell
                                makeMove(index)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    audio.start()
                    resetBoard()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFfffbaa),
                    contentColor = Color(0xFF1e3b51)
                )
            ) {
                Text("New Round")
            }
            Button(
                onClick = {
                    audio.start()
                    resetGame()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFfffbaa),
                    contentColor = Color(0xFF1e3b51)
                )
            ) {
                Text("Reset Score")
            }
        }
    }
}

@Composable
fun ScoreCard(title: String, score: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFfffbaa)
        )
        Text(
            text = "score: $score",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFfffbaa)
        )
    }
}

@Composable
fun Cell(value: String, onClick: () -> Unit) {

    Box(
        modifier = Modifier
            .size(100.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF95d4e4))
            .border(
                width = 2.dp,
                Color(0xFFfffbaa),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = when (value) {
                "X" -> Color(0xFFb3ffb4)
                "O" -> Color(0xFFef8af4)
                else -> Color.Black
            }
        )
    }
}

fun checkWinner(board: List<String>): String? {
    val winningPatterns = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    for (pattern in winningPatterns) {
        val (a, b, c) = pattern
        if (board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c]) {
            return board[a]
        }
    }
    return null
}

fun getComputerMove(board: List<String>): Int {
    val emptyCells = board.mapIndexedNotNull { index, value ->
        if (value.isEmpty()) index else null
    }

    for (cell in emptyCells) {
        val testBoard = board.toMutableList()
        testBoard[cell] = "O"
        if (checkWinner(testBoard) == "O") return cell
    }

    for (cell in emptyCells) {
        val testBoard = board.toMutableList()
        testBoard[cell] = "X"
        if (checkWinner(testBoard) == "X") return cell
    }

    if (board[4].isEmpty()) return 4

    val corners = listOf(0, 2, 6, 8).filter { board[it].isEmpty() }
    if (corners.isNotEmpty()) return corners.random()

    return emptyCells.firstOrNull() ?: -1
}