package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Note
import com.example.rednote_sim.data.model.Product
import com.example.rednote_sim.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SearchRepository(private val dataLoader: JsonDataLoader) {
    suspend fun searchNotes(query: String): List<Note> = withContext(Dispatchers.IO) {
        dataLoader.loadNotes().filter { note ->
            note.title.contains(query, ignoreCase = true) ||
            note.content.contains(query, ignoreCase = true) ||
            note.tags.any { it.contains(query, ignoreCase = true) }
        }
    }

    suspend fun searchUsers(query: String): List<User> = withContext(Dispatchers.IO) {
        dataLoader.loadUsers().filter { user ->
            user.username.contains(query, ignoreCase = true) ||
            user.nickname.contains(query, ignoreCase = true)
        }
    }

    suspend fun searchProducts(query: String): List<Product> = withContext(Dispatchers.IO) {
        dataLoader.loadProducts().filter { product ->
            product.name.contains(query, ignoreCase = true) ||
            product.description.contains(query, ignoreCase = true)
        }
    }
}
