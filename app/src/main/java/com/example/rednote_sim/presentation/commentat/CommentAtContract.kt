package com.example.rednote_sim.presentation.commentat

import com.example.rednote_sim.data.model.Comment
import com.example.rednote_sim.data.model.Note

data class CommentNotification(
    val comment: Comment,
    val originalNote: Note,
    val isLiked: Boolean = false,
    val replies: List<String> = emptyList(),
    val showReplyInput: Boolean = false
)

interface CommentAtContract {
    interface View {
        fun showCommentNotifications(notifications: List<CommentNotification>)
        fun showLoading(loading: Boolean)
        fun showError(message: String)
        fun updateCommentLikeStatus(commentId: String, isLiked: Boolean, likeCount: Int)
        fun showReplySuccess()
        fun updateReplyVisibility(commentId: String, showInput: Boolean)
        fun addReplyToComment(commentId: String, replyText: String)
    }

    interface Presenter {
        fun attachView(view: View)
        fun detachView()
        fun loadCommentNotifications()
        fun onCommentLikeClicked(commentId: String)
        fun onReplyClicked(commentId: String)
        fun onReplySubmitted(commentId: String, replyText: String)
        fun refreshCommentNotifications()
    }
}