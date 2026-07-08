package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val dataLoader: JsonDataLoader) {
    suspend fun getUsers(): List<User> = withContext(Dispatchers.IO) {
        dataLoader.loadUsers()
    }

    suspend fun getUserById(userId: String): User? = withContext(Dispatchers.IO) {
        dataLoader.loadUsers().find { it.id == userId }
    }

    suspend fun getCurrentUser(): User? = withContext(Dispatchers.IO) {
        dataLoader.loadUsers().firstOrNull { it.id == "user_current" }
    }
}
