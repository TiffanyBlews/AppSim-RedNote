package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Comment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CommentRepository(private val dataLoader: JsonDataLoader) {
    suspend fun getComments(): List<Comment> = withContext(Dispatchers.IO) {
        dataLoader.loadComments()
    }

    suspend fun getCommentsByNoteId(noteId: String): List<Comment> = withContext(Dispatchers.IO) {
        dataLoader.loadComments().filter { it.noteId == noteId }
    }
}
