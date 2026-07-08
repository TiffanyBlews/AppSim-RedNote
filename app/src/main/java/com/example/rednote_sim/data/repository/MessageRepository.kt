package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MessageRepository(private val dataLoader: JsonDataLoader) {
    suspend fun getMessages(): List<Message> = withContext(Dispatchers.IO) {
        dataLoader.loadMessages()
    }

    suspend fun getMessagesByConversationId(conversationId: String): List<Message> = withContext(Dispatchers.IO) {
        dataLoader.loadMessages().filter { it.conversationId == conversationId }
    }
}
