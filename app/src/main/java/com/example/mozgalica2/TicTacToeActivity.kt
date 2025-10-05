package com.example.mozgalica2

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.mozgalica2.db.DatabaseHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class TicTacToeActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private lateinit var restartButton: Button
    private lateinit var exitButton: Button
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var username: String

    private var board = Array(3) { Array(3) { "" } }
    private var currentPlayer = "X"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tic_tac_toe)

        dbHelper = DatabaseHelper(this)
        username = getSharedPreferences("MozgalicaPrefs", MODE_PRIVATE)
            .getString("username", getString(R.string.unknown_user)) ?: getString(R.string.unknown_user)

        gridLayout = findViewById(R.id.gridLayout)
        restartButton = findViewById(R.id.restartButton)
        exitButton = findViewById(R.id.exitButton)

        setupBoard()

        restartButton.setOnClickListener {
            resetBoard()
        }

        exitButton.setOnClickListener {
            finish()
        }
    }

    private fun setupBoard() {
        gridLayout.removeAllViews()

        for (i in 0..2) {
            for (j in 0..2) {
                val button = ImageButton(this)
                button.setBackgroundColor(0x00000000) // Transparent
                button.setImageResource(android.R.color.transparent)
                button.setBackgroundResource(R.drawable.border_cell)

                button.setOnClickListener { onCellClick(button, i, j) }

                val params = GridLayout.LayoutParams(
                    GridLayout.spec(i, 1f),
                    GridLayout.spec(j, 1f)
                )
                params.width = 0
                params.height = 0
                params.setMargins(8, 8, 8, 8)
                button.layoutParams = params
                gridLayout.addView(button)
            }
        }
    }

    private fun onCellClick(button: ImageButton, row: Int, col: Int) {
        if (board[row][col].isNotEmpty()) return

        board[row][col] = currentPlayer
        button.setImageResource(
            if (currentPlayer == "X") R.drawable.ic_xx else R.drawable.ic_oo
        )

        if (checkWin(currentPlayer)) {
            val winnerMessage = getString(R.string.winner, currentPlayer)
            val score = 100
            val resultMessage = getString(R.string.result_message, score)
            Toast.makeText(this, "$winnerMessage\n$resultMessage", Toast.LENGTH_LONG).show()

            saveResult(score)
            disableBoard()
        } else if (isBoardFull()) {
            val drawMessage = getString(R.string.draw)
            val score = 50
            val resultMessage = getString(R.string.result_message, score)
            Toast.makeText(this, "$drawMessage\n$resultMessage", Toast.LENGTH_LONG).show()

            saveResult(score)
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
        }
    }


    private fun checkWin(player: String): Boolean {
        for (i in 0..2) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) return true
            if (board[0][i] == player && board[1][i] == player && board[2][i] == player) return true
        }
        return (board[0][0] == player && board[1][1] == player && board[2][2] == player) ||
                (board[0][2] == player && board[1][1] == player && board[2][0] == player)
    }

    private fun isBoardFull(): Boolean {
        return board.all { row -> row.all { it.isNotEmpty() } }
    }

    private fun disableBoard() {
        for (i in 0 until gridLayout.childCount) {
            gridLayout.getChildAt(i).isEnabled = false
        }
    }

    private fun resetBoard() {
        board = Array(3) { Array(3) { "" } }
        currentPlayer = "X"
        setupBoard()
    }

    private fun saveResult(score: Int) {
        lifecycleScope.launch {
            dbHelper.insertResult(username, getString(R.string.game_tictactoe), score)
        }
    }
}
