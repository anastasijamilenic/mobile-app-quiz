package com.example.mozgalica2

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.android.material.appbar.MaterialToolbar
import androidx.core.content.ContextCompat



class MainMenuActivity : AppCompatActivity() {

    private lateinit var welcomeTextView: TextView
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        val drawerLayout: DrawerLayout = findViewById(R.id.drawerLayout)
        val navView: NavigationView = findViewById(R.id.navigationView)
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.navigationIcon?.setTint(ContextCompat.getColor(this, R.color.white))


        setSupportActionBar(toolbar)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val headerView = navView.getHeaderView(0)
        val username = getSharedPreferences("MozgalicaPrefs", MODE_PRIVATE).getString("username", "Nepoznat")
        welcomeTextView = findViewById(R.id.welcomeTextView)
        welcomeTextView.text = getString(R.string.welcome, username)
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_tic_tac_toe -> startActivity(Intent(this, TicTacToeActivity::class.java))
                R.id.nav_anagram -> startActivity(Intent(this, AnagramActivity::class.java))
                R.id.nav_memory_match -> startActivity(Intent(this, MemoryMatchActivity::class.java))
                R.id.nav_results -> startActivity(Intent(this, ResultsActivity::class.java))
                R.id.nav_details_tt -> {
                    val intent = Intent(this, GameDetailsActivity::class.java)
                    intent.putExtra("gameName", "TicTacToe")
                    startActivity(intent)
                }
                R.id.nav_details_an -> {
                    val intent = Intent(this, GameDetailsActivity::class.java)
                    intent.putExtra("gameName", "Anagram")
                    startActivity(intent)
                }
                R.id.nav_details_mm -> {
                    val intent = Intent(this, GameDetailsActivity::class.java)
                    intent.putExtra("gameName", "MemoryMatch")
                    startActivity(intent)
                }




                R.id.nav_settings -> startActivity(Intent(this, SettingsActivity::class.java))
            }
            drawerLayout.closeDrawers()
            true
        }
    }

}
