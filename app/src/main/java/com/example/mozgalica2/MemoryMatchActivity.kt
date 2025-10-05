package com.example.mozgalica2

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.mozgalica2.db.DatabaseHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlin.random.Random

class MemoryMatchActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private lateinit var timerTextView: TextView
    private lateinit var pauseButton: Button
    private lateinit var quitButton: Button

    private val numPairs = 8
    private lateinit var cards: MutableList<Int>
    private val buttons = mutableListOf<ImageButton>()

    private var firstCardIndex: Int? = null
    private var secondCardIndex: Int? = null
    private var isPaused = false

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var dbHelper: DatabaseHelper
    private var startTime: Long = 0
    private val timerHandler = Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (!isPaused) {
                val elapsed = (System.currentTimeMillis() - startTime) / 1000
                timerTextView.text = getString(R.string.timer_label, elapsed)
            }
            timerHandler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_memory_match)

        dbHelper = DatabaseHelper(this)

        gridLayout = findViewById(R.id.gridLayout)
        timerTextView = findViewById(R.id.timerTextView)
        pauseButton = findViewById(R.id.pauseButton)
        quitButton = findViewById(R.id.quitButton)

        pauseButton.setOnClickListener {
            isPaused = !isPaused
            pauseButton.text = if (isPaused) "Nastavi" else "Pauziraj"
        }

        quitButton.setOnClickListener {
            finish()
        }

        setupCards()
        setupGrid()

        startTime = System.currentTimeMillis()
        timerHandler.post(timerRunnable)
    }

    private fun setupCards() {
        val imageIds = listOf(
            R.drawable.ic_bow, R.drawable.ic_sun, R.drawable.ic_ball, R.drawable.ic_moon,
            R.drawable.ic_star, R.drawable.ic_earth2, R.drawable.ic_flower, R.drawable.ic_heart2
        )
        cards = (imageIds + imageIds).shuffled().toMutableList()
    }

    private fun setupGrid() {
        for (i in cards.indices) {
            val button = ImageButton(this).apply {
                setImageResource(R.drawable.ic_card_back)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                setOnClickListener {
                    if (!isPaused) onCardClicked(i, this)
                }
            }
            buttons.add(button)
            gridLayout.addView(button)
        }
    }

    private fun onCardClicked(index: Int, button: ImageButton) {
        if (firstCardIndex != null && secondCardIndex != null) return
        if (button.drawable.constantState == resources.getDrawable(cards[index], null).constantState) return

        button.setImageResource(cards[index])

        if (firstCardIndex == null) {
            firstCardIndex = index
        } else if (secondCardIndex == null && index != firstCardIndex) {
            secondCardIndex = index

            if (cards[firstCardIndex!!] == cards[secondCardIndex!!]) {
                Toast.makeText(this, "Par!", Toast.LENGTH_SHORT).show()
                resetSelection()
                checkGameOver()
            } else {
                handler.postDelayed({
                    buttons[firstCardIndex!!].setImageResource(R.drawable.ic_card_back)
                    buttons[secondCardIndex!!].setImageResource(R.drawable.ic_card_back)
                    resetSelection()
                }, 1000)
            }
        }
    }

    private fun resetSelection() {
        firstCardIndex = null
        secondCardIndex = null
    }

    private fun checkGameOver() {
        val allFlipped = buttons.all {
            it.drawable.constantState != resources.getDrawable(R.drawable.ic_card_back, null).constantState
        }

        if (allFlipped) {
            timerHandler.removeCallbacks(timerRunnable)
            val duration = ((System.currentTimeMillis() - startTime) / 1000).toInt()

            val username = getSharedPreferences("MozgalicaPrefs", MODE_PRIVATE)
                .getString("username", "Nepoznat") ?: "Nepoznat"

            val score = 1000 - duration // manji broj = brži = više poena

            lifecycleScope.launch {
                dbHelper.insertResult(username, "Memory Match", score)
            }

            // Prikaži poruku korisniku sa rezultatom koristeći strings.xml
            val congratsMessage = getString(R.string.game_completed)
            val scoreMessage = getString(R.string.score_message, score)

            Toast.makeText(this, "$congratsMessage\n$scoreMessage", Toast.LENGTH_LONG).show()

            // Pošalji korisnika nazad na meni nakon 2 sekunde
            handler.postDelayed({
                startActivity(Intent(this, MainMenuActivity::class.java))
                finish()
            }, 2000)
        }
    }

}
