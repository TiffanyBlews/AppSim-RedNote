package com.example.rednote_sim.presentation.home

import android.content.Context
import com.example.rednote_sim.presentation.home.HomeContract
import com.example.rednote_sim.presentation.home.HomeTabType
import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.common.utils.LikeManager
import com.example.rednote_sim.data.model.LikeTargetType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomePresenter(
    private val dataLoader: JsonDataLoader,
    private val context: Context
) : HomeContract.Presenter {

    private val likeManager = LikeManager(context)
    private var view: HomeContract.View? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun attachView(view: HomeContract.View) {
        this.view = view
    }

    override fun detachView() {
        view = null
    }

    override fun loadNotes(tabType: HomeTabType) {
        scope.launch {
            view?.showLoading(true)
            try {
                val allNotes = withContext(Dispatchers.IO) {
                    dataLoader.loadNotes()
                }

                // Filter notes based on tab type
                val filteredNotes = when (tabType) {
                    HomeTabType.FOLLOWING -> {
                        // Show notes from followed users
                        val follows = dataLoader.loadFollows().filter { it.followerId == "user_current" }
                        val followingIds = follows.map { it.followingId }
                        allNotes.filter { note -> followingIds.contains(note.author.id) }
                    }
                    HomeTabType.DISCOVER -> {
                        // Show all public notes
                        allNotes.filter { it.visibility.name == "PUBLIC" }
                    }
                    HomeTabType.LOCAL -> {
                        // For now, show notes with location info
                        allNotes.filter { it.location != null }
                    }
                }

                // Update like status and count for each note
                val notesWithLikeStatus = withContext(Dispatchers.IO) {
                    filteredNotes.map { note ->
                        val isLiked = likeManager.isNoteLiked(note.id)
                        val actualLikeCount = likeManager.getNoteLikeCount(note.id)
                        note.copy(isLiked = isLiked, likeCount = actualLikeCount)
                    }
                }

                view?.showNotes(notesWithLikeStatus)
            } catch (e: Exception) {
                view?.showError("Failed to load notes: ${e.message}")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun loadNotesByCategory(category: String) {
        scope.launch {
            view?.showLoading(true)
            try {
                val allNotes = withContext(Dispatchers.IO) {
                    dataLoader.loadNotes()
                }

                val filteredNotes = when (category) {
                    "视频" -> allNotes.filter { it.id in listOf("note_001", "note_002", "note_003", "note_004", "note_005") }
                    "直播" -> allNotes.filter { it.id in listOf("note_006", "note_007", "note_008", "note_009", "note_010") }
                    "短剧" -> allNotes.filter { it.id in listOf("note_011", "note_012", "note_013", "note_014", "note_015") }
                    else -> allNotes.filter { note ->
                        note.tags.any { tag ->
                            tag.contains(category, ignoreCase = true)
                        } || note.topics.any { topic ->
                            topic.contains(category, ignoreCase = true)
                        }
                    }
                }

                // Update like status and count for each note
                val notesWithLikeStatus = withContext(Dispatchers.IO) {
                    filteredNotes.map { note ->
                        val isLiked = likeManager.isNoteLiked(note.id)
                        val actualLikeCount = likeManager.getNoteLikeCount(note.id)
                        note.copy(isLiked = isLiked, likeCount = actualLikeCount)
                    }
                }

                view?.showNotes(notesWithLikeStatus)
            } catch (e: Exception) {
                view?.showError("Failed to load notes by category: ${e.message}")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun onNoteLiked(noteId: String) {
        scope.launch {
            try {
                // Get current note to access its like count
                val allNotes = withContext(Dispatchers.IO) {
                    dataLoader.loadNotes()
                }
                val currentNote = allNotes.find { it.id == noteId } ?: return@launch

                val isLiked = withContext(Dispatchers.IO) {
                    likeManager.isNoteLiked(noteId)
                }

                val success = if (isLiked) {
                    // Remove like
                    withContext(Dispatchers.IO) {
                        likeManager.removeLike(noteId, LikeTargetType.NOTE)
                    }
                } else {
                    // Add like
                    withContext(Dispatchers.IO) {
                        likeManager.addLike(noteId, LikeTargetType.NOTE)
                    }
                }

                if (success) {
                    val newLikeStatus = !isLiked
                    val newLikeCount = if (newLikeStatus) {
                        currentNote.likeCount + 1
                    } else {
                        currentNote.likeCount - 1
                    }
                    view?.updateNoteStatus(noteId, newLikeStatus, newLikeCount)
                }
            } catch (e: Exception) {
                view?.showError("Failed to like note: ${e.message}")
            }
        }
    }

    override fun onNoteClicked(noteId: String) {
        // TODO: Navigate to note detail screen
    }

    override fun onTabSelected(tabType: HomeTabType) {
        loadNotes(tabType)
    }

    override fun onCategorySelected(category: String) {
        if (category == "推荐") {
            loadNotes(HomeTabType.DISCOVER)
        } else {
            loadNotesByCategory(category)
        }
    }
}