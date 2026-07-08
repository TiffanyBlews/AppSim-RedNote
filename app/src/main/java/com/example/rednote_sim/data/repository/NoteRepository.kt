package com.example.rednote_sim.data.repository

import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NoteRepository(private val dataLoader: JsonDataLoader) {
    suspend fun getNotes(): List<Note> = withContext(Dispatchers.IO) {
        dataLoader.loadNotes()
    }

    suspend fun getNoteById(noteId: String): Note? = withContext(Dispatchers.IO) {
        dataLoader.loadNotes().find { it.id == noteId }
    }

    suspend fun getNotesByCategory(category: String): List<Note> = withContext(Dispatchers.IO) {
        val allNotes = dataLoader.loadNotes()
        allNotes.filter { note ->
            note.tags.any { it.contains(category, ignoreCase = true) } ||
            note.topics.any { it.contains(category, ignoreCase = true) }
        }
    }
}
