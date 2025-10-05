package com.example.mozgalica2.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "mozgalica.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_RESULTS = "results"

        const val COL_ID = "id"
        const val COL_USERNAME = "username"

        const val COL_GAME = "game"
        const val COL_SCORE = "score"
        const val COL_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT UNIQUE NOT NULL
            )
        """.trimIndent()

        val createResults = """
            CREATE TABLE $TABLE_RESULTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT NOT NULL,
                $COL_GAME TEXT NOT NULL,
                $COL_SCORE INTEGER NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createResults)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESULTS")
        onCreate(db)
    }

    suspend fun insertUser(username: String): Boolean = withContext(Dispatchers.IO) {
        val db = this@DatabaseHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
        }
        val result = db.insert(TABLE_USERS, null, values)
        result != -1L
    }

    suspend fun getResultsByGameName(gameName: String): List<Result> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result>()
        val db = this@DatabaseHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_USERNAME, $COL_GAME, $COL_SCORE FROM $TABLE_RESULTS WHERE $COL_GAME LIKE ?",
            arrayOf("%$gameName%")
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val username = it.getString(0)
                    val game = it.getString(1)
                    val score = it.getInt(2)
                    results.add(Result(username, game, score))
                } while (it.moveToNext())
            }
        }
        results
    }


    suspend fun getResultsByUsernameAndMinScore(username: String?, minScore: Int?): List<Result> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result>()
        val db = this@DatabaseHelper.readableDatabase

        val selectionParts = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (!username.isNullOrEmpty()) {
            selectionParts.add("$COL_USERNAME LIKE ?")
            selectionArgs.add("%$username%")
        }

        if (minScore != null) {
            selectionParts.add("$COL_SCORE >= ?")
            selectionArgs.add(minScore.toString())
        }

        val selection = if (selectionParts.isNotEmpty()) {
            selectionParts.joinToString(" AND ")
        } else {
            null
        }

        val cursor = db.query(
            TABLE_RESULTS,
            arrayOf(COL_USERNAME, COL_GAME, COL_SCORE),
            selection,
            if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null,
            null, null, null
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val usernameResult = it.getString(0)
                    val gameName = it.getString(1)
                    val score = it.getInt(2)
                    results.add(Result(usernameResult, gameName, score))
                } while (it.moveToNext())
            }
        }
        results
    }

    suspend fun getResultsByMinScore(minScore: Int): List<Result> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result>()
        val db = this@DatabaseHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_USERNAME, $COL_GAME, $COL_SCORE FROM $TABLE_RESULTS WHERE $COL_SCORE >= ?",
            arrayOf(minScore.toString())
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val username = it.getString(0)
                    val gameName = it.getString(1)
                    val score = it.getInt(2)
                    results.add(Result(username, gameName, score))
                } while (it.moveToNext())
            }
        }
        results
    }

    suspend fun getResultsByUsername(username: String): List<Result> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result>()
        val db = this@DatabaseHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_USERNAME, $COL_GAME, $COL_SCORE FROM $TABLE_RESULTS WHERE $COL_USERNAME = ?",
            arrayOf(username)
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val uname = it.getString(0)
                    val game = it.getString(1)
                    val score = it.getInt(2)
                    results.add(Result(uname, game, score))
                } while (it.moveToNext())
            }
        }
        results
    }

    suspend fun insertResult(username: String, game: String, score: Int): Boolean = withContext(Dispatchers.IO) {
        val db = this@DatabaseHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_GAME, game)
            put(COL_SCORE, score)
            put(COL_TIMESTAMP, System.currentTimeMillis())
        }
        val result = db.insert(TABLE_RESULTS, null, values)
        result != -1L
    }

    suspend fun getResults(): List<Result> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result>()
        val db = this@DatabaseHelper.readableDatabase
        val cursor = db.rawQuery("SELECT username, game, score FROM results", null)

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val username = it.getString(0)
                    val gameName = it.getString(1)
                    val score = it.getInt(2)
                    results.add(Result(username, gameName, score))
                } while (it.moveToNext())
            }
        }
        results
    }

}
