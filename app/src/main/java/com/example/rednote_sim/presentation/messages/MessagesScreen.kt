package com.example.rednote_sim.presentation.messages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rednote_sim.presentation.messages.MessagesPresenter
import com.example.rednote_sim.common.utils.JsonDataLoader
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.absoluteValue

@Composable
fun MessagesScreen(
    onCommentAtClicked: () -> Unit = {},
    onMessageClicked: (String) -> Unit = {},
    onLikesAndCollectsClicked: () -> Unit = {},
    onNewFollowersClicked: () -> Unit = {},
    onNavigateToBlank: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val dataLoader = remember { JsonDataLoader(context) }
    val presenter = remember { MessagesPresenter(dataLoader) }
    
    var conversations by remember { mutableStateOf<List<ConversationItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val view = object : MessagesContract.View {
        override fun showConversations(conversationList: List<ConversationItem>) {
            conversations = conversationList
        }

        override fun showLoading(loading: Boolean) {
            isLoading = loading
        }

        override fun showError(message: String) {
            errorMessage = message
        }

        override fun updateUnreadCount(conversationId: String, count: Int) {
            conversations = conversations.map { conversation ->
                if (conversation.id == conversationId) {
                    conversation.copy(unreadCount = count)
                } else {
                    conversation
                }
            }
        }

        override fun navigateToMessageDetail(userId: String) {
            onMessageClicked(userId)
        }

        override fun navigateToBlank(title: String) {
            onNavigateToBlank(title)
        }
    }

    LaunchedEffect(Unit) {
        presenter.attachView(view)
        presenter.loadConversations()
    }

    DisposableEffect(Unit) {
        onDispose {
            presenter.detachView()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top Header
        TopHeader(
            onSearchClicked = { presenter.onSearchClicked() },
            onAddClicked = { presenter.onAddClicked() }
        )

        // Function Icons Row
        FunctionIconsRow(
            onCommentAtClicked = onCommentAtClicked,
            onLikesAndCollectsClicked = onLikesAndCollectsClicked,
            onNewFollowersClicked = onNewFollowersClicked
        )

        // Conversations List
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Red)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(conversations) { conversation ->
                    ConversationCard(
                        conversation = conversation,
                        onClick = { 
                            presenter.onConversationClicked(conversation.id)
                            if (conversation.unreadCount > 0) {
                                presenter.markAsRead(conversation.id)
                            }
                        }
                    )
                }
            }
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun TopHeader(
    onSearchClicked: () -> Unit,
    onAddClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(78.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "消息",
                color = Color(0xFF222222),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row {
            IconButton(
                onClick = onSearchClicked,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF222222),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.2.dp, Color(0xFF2B2B2B), CircleShape)
                    .clickable { onAddClicked() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    color = Color(0xFF222222),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun FunctionIconsRow(
    onCommentAtClicked: () -> Unit,
    onLikesAndCollectsClicked: () -> Unit,
    onNewFollowersClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        FunctionIcon(
            title = "赞和收藏",
            icon = Icons.Default.Favorite,
            backgroundBrush = Brush.linearGradient(
                listOf(Color(0xFFFFF0F2), Color(0xFFFFE6EA))
            ),
            iconTint = Color(0xFFFF5561)
        ) { onLikesAndCollectsClicked() }

        FunctionIcon(
            title = "新增关注",
            icon = Icons.Default.Person,
            backgroundBrush = Brush.linearGradient(
                listOf(Color(0xFFE8F1FF), Color(0xFFDCE8FF))
            ),
            iconTint = Color(0xFF4A8DFF)
        ) { onNewFollowersClicked() }

        FunctionIcon(
            title = "评论和@",
            icon = Icons.Default.Email,
            backgroundBrush = Brush.linearGradient(
                listOf(Color(0xFFE8FAF4), Color(0xFFDDF7EC))
            ),
            iconTint = Color(0xFF31D38D)
        ) { onCommentAtClicked() }
    }
}

@Composable
private fun FunctionIcon(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundBrush: Brush,
    iconTint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(12.dp, RoundedCornerShape(24.dp), clip = false)
                .clip(RoundedCornerShape(24.dp))
                .background(backgroundBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            color = Color(0xFF202020),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ConversationCard(
    conversation: ConversationItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(getAvatarColor(conversation.id))
        ) {
            if (conversation.isGroup) {
                Text(
                    text = "👥",
                    fontSize = 24.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Text(
                    text = getAvatarEmoji(conversation.id),
                    fontSize = 24.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (conversation.isGroup) {
                        conversation.groupName ?: "群聊"
                    } else {
                        conversation.user.nickname
                    },
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimestamp(conversation.lastMessage.createdAt),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    if (conversation.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Red, CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = conversation.lastMessage.content.ifEmpty { "[图片]" },
                color = Color.Gray,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun getAvatarColor(conversationId: String): Color {
    val colorIndex = conversationId.hashCode().absoluteValue % 6
    return when (colorIndex) {
        0 -> Color(0xFF4A90E2) // Blue
        1 -> Color(0xFFF5A623) // Orange  
        2 -> Color(0xFF7ED321) // Green
        3 -> Color(0xFFD0021B) // Red
        4 -> Color(0xFF9013FE) // Purple
        5 -> Color(0xFF50E3C2) // Teal
        else -> Color(0xFF4A90E2)
    }
}

private fun getAvatarEmoji(conversationId: String): String {
    val emojiIndex = conversationId.hashCode().absoluteValue % 8
    return when (emojiIndex) {
        0 -> "🔔"
        1 -> "💬"
        2 -> "📢"
        3 -> "👨‍🏫"
        4 -> "🏃"
        5 -> "🌟"
        6 -> "📚"
        7 -> "😊"
        else -> "😊"
    }
}

private fun formatTimestamp(date: Date?): String {
    if (date == null) return ""
    
    val now = Date()
    val diffInMillis = now.time - date.time
    val diffInDays = diffInMillis / (24 * 60 * 60 * 1000)
    
    return when {
        diffInDays == 0L -> {
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            format.format(date)
        }
        diffInDays == 1L -> "昨天"
        diffInDays < 7L -> {
            val format = SimpleDateFormat("EEEE", Locale.CHINESE)
            format.format(date)
        }
        else -> {
            val format = SimpleDateFormat("MM-dd", Locale.getDefault())
            format.format(date)
        }
    }
}
