package com.example.mozgalica2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameDetailsActivity : AppCompatActivity() {

    private lateinit var gameTitleTextView: TextView
    private lateinit var rulesTextView: TextView
    private lateinit var scoringTextView: TextView
    private lateinit var videoButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_details)

        // Pronađi UI elemente na klasičan način
        gameTitleTextView = findViewById(R.id.gameTitleTextView)
        rulesTextView = findViewById(R.id.rulesTextView)
        scoringTextView = findViewById(R.id.scoringTextView)
        videoButton = findViewById(R.id.videoButton)

        val gameName = intent.getStringExtra("gameName")

        when (gameName) {
            "TicTacToe" -> {
                gameTitleTextView.text = getString(R.string.title_tictactoe)
                rulesTextView.text = getString(R.string.rules_tictactoe)
                scoringTextView.text = getString(R.string.scoring_tictactoe)
                videoButton.setOnClickListener {
                    val url = "https://youtu.be/WUX0hB1u0vE?si=qChHcvaBLopmaoPY"
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
            "MemoryMatch" -> {
                gameTitleTextView.text = getString(R.string.title_memory_match)
                rulesTextView.text = getString(R.string.rules_memory_match)
                scoringTextView.text = getString(R.string.scoring_memory_match)
                videoButton.setOnClickListener {
                    val url = "https://youtu.be/jwPpxSFQNvw?si=dOnYoWgkctOCo8Rw"
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
            "Anagram" -> {
                gameTitleTextView.text = getString(R.string.title_anagram)
                rulesTextView.text = getString(R.string.rules_anagram)
                scoringTextView.text = getString(R.string.scoring_anagram)
                videoButton.setOnClickListener {
                    val url = "https://youtube.com/shorts/lXkT-YOTAnM?si=_cSuFnlldKuo07yp"
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        }
    }
}
