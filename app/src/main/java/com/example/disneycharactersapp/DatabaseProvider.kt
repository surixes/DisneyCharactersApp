package com.example.disneycharactersapp

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

object DatabaseProvider {

    private var database: AppDatabase? = null

    @Synchronized
    fun getDatabase(context: Context): AppDatabase {
        val existingDatabase = database

        if (existingDatabase != null) {
            return existingDatabase
        }

        val newDatabase = Room.databaseBuilder<AppDatabase>(
            context.applicationContext,
            "disney.db"
        ).setDriver(AndroidSQLiteDriver()).build()

        database = newDatabase
        return newDatabase
    }
}