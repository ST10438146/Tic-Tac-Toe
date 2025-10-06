package student.projects.tic_tac_toe

import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // Game state variables
    private var board = IntArray(9) { 0 } // 0: Empty, 1: Player 1 (X), 2: Player 2/AI (O)
    private var isPlayerOneTurn = true // True for X, False for O
    private var isGameActive = true
    private var isSoloMode = false // Controls AI behavior

    // View references
    private lateinit var textStatus: TextView
    private lateinit var boardButtons: List<Button>

    // Winning patterns (all 8 possible lines)
    private val winningLines = arrayOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8), // Rows
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8), // Columns
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)                      // Diagonals
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textStatus = findViewById(R.id.text_status)
        val btnSolo = findViewById<Button>(R.id.btn_mode_solo)
        val btnMulti = findViewById<Button>(R.id.btn_mode_multi)
        val btnReset = findViewById<Button>(R.id.btn_reset)
        val gridLayout = findViewById<GridLayout>(R.id.game_board)

        // Map the 9 buttons from the GridLayout
        boardButtons = (0 until gridLayout.childCount).map {
            gridLayout.getChildAt(it) as Button
        }

        // Set listeners for all board buttons
        boardButtons.forEach { button ->
            button.setOnClickListener { onCellClicked(it as Button) }
        }

        // Set up mode and reset buttons
        btnSolo.setOnClickListener { setGameMode(true) }
        btnMulti.setOnClickListener { setGameMode(false) }
        btnReset.setOnClickListener { resetGame() }

        // Start the game in default mode (2-player)
        setGameMode(false)
    }

    /** Sets the game mode and starts a new game. */
    private fun setGameMode(solo: Boolean) {
        isSoloMode = solo
        resetGame()
        textStatus.text = if (solo) "Solo Mode (X vs O AI) - Your Turn (X)" else "2-Player Mode - X's Turn"
    }

    /** Resets the game board and state. */
    private fun resetGame() {
        board.fill(0)
        isPlayerOneTurn = true
        isGameActive = true
        textStatus.text = if (isSoloMode) "Your Turn (X)" else "X's Turn"

        boardButtons.forEach { button ->
            button.text = ""
            button.isEnabled = true
        }
    }

    /** Handles a click on a game cell. */
    private fun onCellClicked(button: Button) {
        if (!isGameActive) return

        // Get the index of the clicked button from its tag (0 to 8)
        val cellIndex = button.tag.toString().toInt()

        // Check if the cell is already taken
        if (board[cellIndex] != 0) return

        // Place the marker
        val player = if (isPlayerOneTurn) 1 else 2
        board[cellIndex] = player
        button.text = if (player == 1) "X" else "O"
        button.isEnabled = false

        // Check for win/draw
        if (checkForWin(player)) {
            textStatus.text = "${if (player == 1) "X" else "O"} Wins!"
            isGameActive = false
            disableBoard()
            return
        }

        if (board.none { it == 0 }) {
            textStatus.text = "It's a Draw!"
            isGameActive = false
            disableBoard()
            return
        }

        // Switch turn
        isPlayerOneTurn = !isPlayerOneTurn

        if (isSoloMode && !isPlayerOneTurn) {
            // AI's turn
            textStatus.text = "O's Turn (AI Thinking...)"
            // Delay the AI move slightly for visual effect
            button.postDelayed({ aiMove() }, 500)
        } else {
            // Human player's turn (in 2-Player mode or after AI move)
            textStatus.text = "${if (isPlayerOneTurn) "X" else "O"}'s Turn"
        }
    }

    /** Simple AI logic for Solo Mode (O player). */
    private fun aiMove() {
        if (!isGameActive) return

        // 1. Try to win (check for 2 'O's in a line)
        var bestMove = findWinningOrBlockingMove(2)

        // 2. Try to block the human player (check for 2 'X's in a line)
        if (bestMove == -1) {
            bestMove = findWinningOrBlockingMove(1)
        }

        // 3. Take the center (if available)
        if (bestMove == -1 && board[4] == 0) {
            bestMove = 4
        }

        // 4. Take a random available corner
        val corners = listOf(0, 2, 6, 8).filter { board[it] == 0 }
        if (bestMove == -1 && corners.isNotEmpty()) {
            bestMove = corners.random()
        }

        // 5. Take any random available cell
        if (bestMove == -1) {
            val emptyCells = board.indices.filter { board[it] == 0 }
            if (emptyCells.isNotEmpty()) {
                bestMove = emptyCells.random()
            }
        }

        // Execute the move
        if (bestMove != -1) {
            onCellClicked(boardButtons[bestMove])
        }
    }

    /** Finds a cell to complete a line for the given player (or block the opponent). */
    private fun findWinningOrBlockingMove(player: Int): Int {
        winningLines.forEach { line ->
            var playerCount = 0
            var emptyCell = -1

            line.forEach { cellIndex ->
                when (board[cellIndex]) {
                    player -> playerCount++
                    0 -> emptyCell = cellIndex
                }
            }

            // If the player has 2 markers in the line and the third is empty, return the empty cell
            if (playerCount == 2 && emptyCell != -1) {
                return emptyCell
            }
        }
        return -1
    }

    /** Checks if the current player has won the game. */
    private fun checkForWin(player: Int): Boolean {
        return winningLines.any { line ->
            line.all { cellIndex -> board[cellIndex] == player }
        }
    }

    /** Disables all board buttons when the game ends. */
    private fun disableBoard() {
        boardButtons.forEach { it.isEnabled = false }
    }
}