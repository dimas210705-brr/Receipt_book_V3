package com.example.recipebook

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.recipebook.data.local.FavouriteMealEntity
import com.example.recipebook.data.local.RecipeBookDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FavouriteDaoIntegrationTest {

    private lateinit var database: RecipeBookDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, RecipeBookDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertSameMealTwice_producesNoDuplicates() = runBlocking {
        val dao = database.favouriteDao()
        val entity = FavouriteMealEntity(id = 1, title = "Pasta", image = "img.jpg")

        dao.insert(entity)
        dao.insert(entity.copy(title = "Pasta Updated"))

        val result = dao.observeAll().first()
        assertEquals(1, result.size)
        assertEquals("Pasta Updated", result[0].title)
    }
}
