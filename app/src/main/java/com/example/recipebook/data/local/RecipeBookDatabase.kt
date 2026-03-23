package com.example.recipebook.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [FavouriteMealEntity::class],
    version = RecipeBookDatabase.VERSION,
    exportSchema = false
)
abstract class RecipeBookDatabase : RoomDatabase() {

    abstract fun favouriteDao(): FavouriteDao

    companion object {
        const val VERSION = 1
        const val NAME = "recipebook.db"
    }
}
