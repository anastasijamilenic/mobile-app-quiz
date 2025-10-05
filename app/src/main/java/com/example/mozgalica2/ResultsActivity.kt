package com.example.mozgalica2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.example.mozgalica2.db.DatabaseHelper
import com.example.mozgalica2.db.Result
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class ResultsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var resultsRecyclerView: RecyclerView
    private lateinit var resultsAdapter: ResultsAdapter

    private lateinit var filterUsernameEditText: TextInputEditText
    private lateinit var filterButton: MaterialButton

    private lateinit var filterScoreEditText: TextInputEditText
    private lateinit var filterScoreButton: MaterialButton

    private lateinit var filterGameEditText: TextInputEditText
    private lateinit var filterGameButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        dbHelper = DatabaseHelper(this)

        // Veze za UI
        resultsRecyclerView = findViewById(R.id.resultsRecyclerView)
        filterUsernameEditText = findViewById(R.id.filterUsernameEditText)
        filterButton = findViewById(R.id.filterButton)
        filterScoreEditText = findViewById(R.id.filterScoreEditText)
        filterScoreButton = findViewById(R.id.filterScoreButton)
        filterGameEditText = findViewById(R.id.filterGameEditText)
        filterGameButton = findViewById(R.id.filterGameButton)

        // Setup RecyclerView
        resultsRecyclerView.layoutManager = LinearLayoutManager(this)
        resultsAdapter = ResultsAdapter(emptyList())
        resultsRecyclerView.adapter = resultsAdapter

        // Prikaži sve rezultate na startu asinhrono
        lifecycleScope.launch {
            val results = dbHelper.getResults()
            showResults(results)
        }

        filterButton.setOnClickListener {
            lifecycleScope.launch {
                applyCombinedFilter()
            }
        }

        filterScoreButton.setOnClickListener {
            lifecycleScope.launch {
                applyCombinedFilter()
            }
        }

        filterGameButton.setOnClickListener {
            lifecycleScope.launch {
                val gameInput = filterGameEditText.text.toString().trim()
                if (gameInput.isNotEmpty()) {
                    val filteredResults = dbHelper.getResultsByGameName(gameInput)
                    showResults(filteredResults)
                } else {
                    val allResults = dbHelper.getResults()
                    showResults(allResults)
                }
            }
        }
    }

    private fun showResults(results: List<Result>) {
        resultsAdapter.updateData(results)
    }

    private suspend fun applyCombinedFilter() {
        val usernameInput = filterUsernameEditText.text.toString().trim()
        val scoreInput = filterScoreEditText.text.toString().trim()
        val minScore = scoreInput.toIntOrNull()

        val filteredResults = dbHelper.getResultsByUsernameAndMinScore(
            if (usernameInput.isEmpty()) null else usernameInput,
            minScore
        )

        showResults(filteredResults)
    }


}
