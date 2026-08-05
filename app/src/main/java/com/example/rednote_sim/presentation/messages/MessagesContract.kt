package com.example.rednote_sim.presentation.messages

import com.example.rednote_sim.data.model.Message
import com.example.rednote_sim.data.model.User

data class ConversationItem(
    val id: String,
    val user: User,
    val lastMessage: Message,
    val unreadCount: Int = 0,
    val isGroup: Boolean = false,
    val groupName: String? = null
)

interface MessagesContract {
    interface View {
        fun showConversations(conversations: List<ConversationItem>)
        fun showLoading(isLoading: Boolean)
        fun showError(message: String)
        fun updateUnreadCount(conversationId: String, count: Int)
        fun navigateToMessageDetail(userId: String)
        fun navigateToBlank(title: String)
    }

    interface Presenter {
        fun attachView(view: View)
        fun detachView()
        fun loadConversations()
        fun onConversationClicked(conversationId: String)
        fun onSearchClicked()
        fun onAddClicked()
        fun markAsRead(conversationId: String)
    }
}
