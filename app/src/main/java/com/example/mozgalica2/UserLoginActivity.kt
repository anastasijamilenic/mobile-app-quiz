package com.example.mozgalica2

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mozgalica2.db.DatabaseHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class UserLoginActivity : AppCompatActivity() {

    private lateinit var usernameEditText: EditText
    private lateinit var startButton: Button
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_login)

        dbHelper = DatabaseHelper(this)
        preferences = getSharedPreferences("MozgalicaPrefs", MODE_PRIVATE)

        usernameEditText = findViewById(R.id.usernameEditText)
        startButton = findViewById(R.id.startButton)

        startButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, getString(R.string.enter_username), Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val inserted = dbHelper.insertUser(username)
                    if (inserted) {
                        Toast.makeText(this@UserLoginActivity, getString(R.string.user_added), Toast.LENGTH_SHORT).show()
                    }

                    preferences.edit().putString("username", username).apply()

                    val intent = Intent(this@UserLoginActivity, MainMenuActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }

        }
        }
    }
