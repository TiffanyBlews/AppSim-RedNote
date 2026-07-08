package com.example.rednote_sim.presentation.me

import android.content.Context
import com.example.rednote_sim.presentation.me.MeContract
import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.common.utils.DataStorage
import com.example.rednote_sim.common.utils.CollectionManager
import com.example.rednote_sim.common.utils.LikeManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MePresenter(
    private val dataLoader: JsonDataLoader,
    private val dataStorage: DataStorage,
    private val context: Context
) : MeContract.Presenter {

    private val collectionManager = CollectionManager(context)
    private val likeManager = LikeManager(context)

    private var view: MeContract.View? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun attachView(view: MeContract.View) {
        this.view = view
    }

    override fun detachView() {
        view = null
    }

    override fun loadUserData() {
        scope.launch {
            view?.showLoading(true)
            try {
                val currentUser = withContext(Dispatchers.IO) {
                    dataLoader.getCurrentUser()
                }
                
                val follows = withContext(Dispatchers.IO) {
                    dataLoader.loadFollows()
                }

                currentUser?.let { user ->
                    view?.showUserProfile(user)
                    
                    val followingCount = follows.count { it.followerId == user.id }
                    val followerCount = follows.count { it.followingId == user.id }
                    val likesAndCollections = user.followerCount // Using followerCount as proxy for likes
                    
                    view?.showUserStats(followingCount, followerCount, likesAndCollections)
                }
            } catch (e: Exception) {
                view?.showError("Failed to load user data: ${e.message}")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun loadUserNotes() {
        scope.launch {
            try {
                val notes = withContext(Dispatchers.IO) {
                    dataLoader.loadNotes().filter { it.author.id == "user_current" }
                }
                view?.showNotes(notes)
            } catch (e: Exception) {
                view?.showError("Failed to load notes: ${e.message}")
            }
        }
    }

    override fun loadUserCollections() {
        scope.launch {
            try {
                val collections = withContext(Dispatchers.IO) {
                    collectionManager.getUserCollections("user_current")
                }
                view?.showCollections(collections)
            } catch (e: Exception) {
                view?.showError("Failed to load collections: ${e.message}")
            }
        }
    }

    override fun loadLikedNotes() {
        scope.launch {
            try {
                // Load liked notes from LikeManager
                val likedNotes = withContext(Dispatchers.IO) {
                    likeManager.getUserLikedNotes("user_current")
                }

                view?.showLikedNotes(likedNotes)
            } catch (e: Exception) {
                view?.showError("Failed to load liked notes: ${e.message}")
            }
        }
    }

    override fun onEditProfileClicked() {
        // TODO: Navigate to edit profile screen
    }

    override fun onSettingsClicked() {
        // TODO: Navigate to settings screen
    }

    override fun onNotesTabSelected() {
        loadUserNotes()
    }

    override fun onCollectionsTabSelected() {
        loadUserCollections()
    }

    override fun onLikedTabSelected() {
        loadLikedNotes()
    }

    override fun refreshUserData() {
        loadUserData()
    }

    override fun onNoteCollected(noteId: String) {
        scope.launch {
            try {
                val isCollected = withContext(Dispatchers.IO) {
                    collectionManager.isNoteCollected(noteId)
                }

                val success = if (isCollected) {
                    // Remove collection
                    withContext(Dispatchers.IO) {
                        collectionManager.removeCollection(noteId)
                    }
                } else {
                    // Add collection
                    withContext(Dispatchers.IO) {
                        collectionManager.addCollection(noteId)
                    }
                }

                if (success) {
                    // Reload collections to update the list
                    loadUserCollections()
                }
            } catch (e: Exception) {
                view?.showError("Failed to update collection: ${e.message}")
            }
        }
    }
}