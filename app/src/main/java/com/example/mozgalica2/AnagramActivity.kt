package com.example.mozgalica2

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.mozgalica2.db.DatabaseHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.view.View


class AnagramActivity : AppCompatActivity() {

    private val allWords = listOf(
        "MARKO", "IGRICA", "SKOLA", "ANDROID", "MOZGALICA",
        "PROGRAM", "TELEFON", "KOMPJUTER", "TABLET", "ZADATAK",
        "APLIKACIJA", "KAMERA", "KODIRANJE", "IGRA", "MUZIKA"
    )

    private lateinit var words: List<String>
    private var currentWord = ""
    private var scrambledWord = ""
    private lateinit var wordTextView: TextView
    private lateinit var answerEditText: EditText
    private lateinit var submitButton: Button
    private lateinit var exitButton: Button
    private lateinit var resultTextView: TextView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var restartButton: Button

    private var score = 0
    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        words = allWords.shuffled().take(5)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anagram)

        dbHelper = DatabaseHelper(this)

        wordTextView = findViewById(R.id.scrambledWordTextView)
        answerEditText = findViewById(R.id.answerEditText)
        submitButton = findViewById(R.id.submitButton)
        exitButton = findViewById(R.id.exitButton)
        resultTextView = findViewById(R.id.resultTextView)
        restartButton = findViewById(R.id.restartButton)


        loadNextWord()

        restartButton.setOnClickListener {
            words = allWords.shuffled().take(5)

            score = 0
            index = 0
            submitButton.isEnabled = true
            resultTextView.text = ""
            restartButton.visibility = View.GONE
            loadNextWord()
        }

        submitButton.setOnClickListener {
            val answer = answerEditText.text.toString().uppercase()
            if (answer == currentWord) {
                score++
                Toast.makeText(this, getString(R.string.correct), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.incorrect, currentWord), Toast.LENGTH_SHORT).show()
            }
            answerEditText.text.clear()
            index++
            if (index < words.size) {
                loadNextWord()
            } else {
                resultTextView.text = getString(R.string.game_over, score)
                wordTextView.text = ""
                saveResult()
                submitButton.isEnabled = false
            }
            restartButton.visibility = View.VISIBLE

        }

        exitButton.setOnClickListener {
            finish()
        }
    }

    private fun loadNextWord() {
        currentWord = words[index]
        scrambledWord = currentWord.toCharArray().apply { shuffle() }.joinToString("")
        wordTextView.text = getString(R.string.anagram_label, scrambledWord)
    }

    private fun saveResult() {
        val prefs = getSharedPreferences("MozgalicaPrefs", MODE_PRIVATE)
        val username = prefs.getString("username", getString(R.string.unknown_user)) ?: getString(R.string.unknown_user)

        lifecycleScope.launch {
            dbHelper.insertResult(username, "Anagrami", score)
        }
    }
}
