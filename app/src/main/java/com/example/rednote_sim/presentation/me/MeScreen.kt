package com.example.rednote_sim.presentation.me

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.data.model.Collection
import com.example.rednote_sim.data.model.Note
import com.example.rednote_sim.data.model.NoteVisibility
import com.example.rednote_sim.data.model.User
import com.example.rednote_sim.presentation.notedetail.NoteDetailScreen

private val ProfileHeaderGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF636570), Color(0xFF8F8165), Color(0xFF9B8E74)),
    start = Offset.Zero,
    end = Offset(900f, 1500f)
)

private val PageBackground = Color(0xFFF7F4EE)
private val CardTint = Color(0xFFADA083)
private val CardOverlay = Color(0x26FFFFFF)
private val AccentRed = Color(0xFFFF2846)
private val LightText = Color(0xE6FFFFFF)
private val MutedLightText = Color(0xB3FFFFFF)
private val SecondarySurface = Color(0xFFF1EEE8)
private val SecondaryText = Color(0xFF8F8B83)
private val DividerColor = Color(0xFFE6E0D7)
private const val GridColumnCount = 2

@Composable
fun MeScreen(
    refreshKey: Int = 0,
    onFollowingClicked: () -> Unit = {},
    onFansClicked: () -> Unit = {},
    onProfileEditClicked: () -> Unit = {},
    onSettingsClicked: () -> Unit = {},
    onNoteDetailStateChanged: (Boolean) -> Unit = {},
    onAuthorClicked: (String) -> Unit = {},
    onNavigateToBlank: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val dataLoader = remember { JsonDataLoader(context) }
    val dataStorage = remember { com.example.rednote_sim.common.utils.DataStorage(context) }
    val presenter = remember { MePresenter(dataLoader, dataStorage, context) }

    var currentUser by remember { mutableStateOf<User?>(null) }
    var followingCount by remember { mutableIntStateOf(0) }
    var followerCount by remember { mutableIntStateOf(0) }
    var likesAndCollections by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var collections by remember { mutableStateOf<List<Collection>>(emptyList()) }
    var likedNotes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNoteDetail by remember { mutableStateOf(false) }
    var currentNoteId by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    val view = object : MeContract.View {
        override fun showUserProfile(user: User) {
            currentUser = user
        }

        override fun showUserStats(newFollowingCount: Int, newFollowerCount: Int, newLikesAndCollections: Int) {
            followingCount = newFollowingCount
            followerCount = newFollowerCount
            likesAndCollections = newLikesAndCollections
        }

        override fun showNotes(newNotes: List<Note>) {
            notes = newNotes
        }

        override fun showCollections(newCollections: List<Collection>) {
            collections = newCollections
        }

        override fun showLikedNotes(newNotes: List<Note>) {
            likedNotes = newNotes
        }

        override fun showLoading(newIsLoading: Boolean) = Unit

        override fun showError(message: String) = Unit
    }

    LaunchedEffect(Unit) {
        presenter.attachView(view)
        presenter.loadUserData()
        presenter.loadUserNotes()
    }

    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) {
            presenter.refreshUserData()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            presenter.detachView()
        }
    }

    LaunchedEffect(showNoteDetail) {
        onNoteDetailStateChanged(showNoteDetail)
        if (!showNoteDetail) {
            when (selectedTab) {
                1 -> presenter.loadUserCollections()
                2 -> presenter.loadLikedNotes()
            }
        }
    }

    if (showNoteDetail && currentNoteId != null) {
        NoteDetailScreen(
            noteId = currentNoteId!!,
            onBackClicked = {
                showNoteDetail = false
                currentNoteId = null
                onNoteDetailStateChanged(false)
            },
            onAuthorClicked = { userId ->
                onAuthorClicked(userId)
            },
            onNavigateToBlank = onNavigateToBlank
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            currentUser?.let { user ->
                ProfileHeader(
                    user = user,
                    followingCount = followingCount,
                    followerCount = followerCount,
                    likesAndCollections = likesAndCollections,
                    onFollowingClicked = onFollowingClicked,
                    onFansClicked = onFansClicked,
                    onEditProfileClicked = onProfileEditClicked,
                    onSettingsClicked = onSettingsClicked,
                    onShareClicked = { onNavigateToBlank("分享主页") },
                    onBrowsingHistoryClicked = { onNavigateToBlank("浏览记录") },
                    onWalletClicked = { onNavigateToBlank("钱包") }
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    NotesTabsSection(
                        selectedTab = selectedTab,
                        onTabSelected = { tabIndex ->
                            selectedTab = tabIndex
                            when (tabIndex) {
                                0 -> presenter.onNotesTabSelected()
                                1 -> presenter.onCollectionsTabSelected()
                                2 -> presenter.onLikedTabSelected()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    when (selectedTab) {
                        0 -> NotesContent(
                            notes = notes,
                            onNoteClicked = { noteId ->
                                currentNoteId = noteId
                                showNoteDetail = true
                            },
                            onActionClicked = { onNavigateToBlank("发布笔记") }
                        )

                        1 -> CollectionsContent(
                            collections = collections,
                            onNoteClicked = { noteId ->
                                currentNoteId = noteId
                                showNoteDetail = true
                            },
                            onCollectClick = { noteId ->
                                presenter.onNoteCollected(noteId)
                            },
                            onActionClicked = { onNavigateToBlank("发布笔记") }
                        )

                        2 -> LikedNotesContent(
                            notes = likedNotes,
                            onNoteClicked = { noteId ->
                                currentNoteId = noteId
                                showNoteDetail = true
                            },
                            onActionClicked = { onNavigateToBlank("发布笔记") }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    user: User,
    followingCount: Int,
    followerCount: Int,
    likesAndCollections: Int,
    onFollowingClicked: () -> Unit,
    onFansClicked: () -> Unit,
    onEditProfileClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onBrowsingHistoryClicked: () -> Unit,
    onWalletClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfileHeaderGradient)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        TopActionBar(
            onEditProfileClicked = onEditProfileClicked,
            onSettingsClicked = onSettingsClicked,
            onShareClicked = onShareClicked
        )

        Spacer(modifier = Modifier.height(26.dp))

        UserIdentitySection(user = user)

        Spacer(modifier = Modifier.height(22.dp))

        UserStatsSection(
            followingCount = followingCount,
            followerCount = followerCount,
            likesAndCollections = likesAndCollections,
            onFollowingClicked = onFollowingClicked,
            onFansClicked = onFansClicked
        )

        Spacer(modifier = Modifier.height(18.dp))

        UserBioSection(user = user)

        Spacer(modifier = Modifier.height(18.dp))

        ActionCardsSection(
            onBrowsingHistoryClicked = onBrowsingHistoryClicked,
            onWalletClicked = onWalletClicked
        )
    }
}

@Composable
private fun TopActionBar(
    onEditProfileClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onShareClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCircleButton(
            icon = Icons.Default.Menu,
            contentDescription = "Menu",
            onClick = onSettingsClicked
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.clickable { onEditProfileClicked() },
                color = CardOverlay,
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Edit Profile",
                        tint = LightText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "编辑主页",
                        color = LightText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HeaderCircleButton(
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                onClick = onSettingsClicked
            )
            HeaderCircleButton(
                icon = Icons.Default.Share,
                contentDescription = "Share",
                onClick = onShareClicked
            )
        }
    }
}

@Composable
private fun HeaderCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun UserIdentitySection(user: User) {
    val avatarBitmap = rememberAssetImage(user.avatar)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(11.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Avatar",
                            tint = Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(82.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(18.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.nickname,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Dropdown",
                    tint = LightText,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "小红书号：${user.userNum ?: user.id}",
                    color = MutedLightText,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "IP属地：湖北",
                color = MutedLightText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun UserStatsSection(
    followingCount: Int,
    followerCount: Int,
    likesAndCollections: Int,
    onFollowingClicked: () -> Unit,
    onFansClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatItem(count = followingCount, label = "关注", onClick = onFollowingClicked)
        StatItem(count = followerCount, label = "粉丝", onClick = onFansClicked)
        StatItem(count = likesAndCollections, label = "获赞与收藏")
    }
}

@Composable
private fun StatItem(
    count: Int,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = count.toString(),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = LightText,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun UserBioSection(user: User) {
    Text(
        text = user.bio?.takeIf { it.isNotBlank() } ?: "暂时还没有简介",
        color = LightText,
        fontSize = 15.sp
    )
}

@Composable
private fun ActionCardsSection(
    onBrowsingHistoryClicked: () -> Unit,
    onWalletClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionCard(
            title = "浏览记录",
            subtitle = "看过的笔记",
            icon = Icons.Default.Refresh,
            modifier = Modifier.weight(1f),
            onClick = onBrowsingHistoryClicked
        )
        ActionCard(
            title = "钱包",
            subtitle = "查看详情",
            icon = Icons.Default.Star,
            modifier = Modifier.weight(1f),
            onClick = onWalletClicked
        )
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .height(76.dp)
            .clickable { onClick() },
        color = CardTint.copy(alpha = 0.55f),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = subtitle,
                color = MutedLightText,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun NotesTabsSection(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        Pair("笔记", null),
        Pair("收藏", null),
        Pair("赞过", Icons.Default.Lock)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            tabs.forEachIndexed { index, (label, icon) ->
                Column(
                    modifier = Modifier.clickable { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selectedTab == index) Color.Black else SecondaryText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            color = if (selectedTab == index) Color.Black else SecondaryText,
                            fontSize = 17.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selectedTab == index) AccentRed else Color.Transparent)
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = SecondaryText,
            modifier = Modifier.size(30.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}

@Composable
private fun NotesContent(
    notes: List<Note>,
    onNoteClicked: (String) -> Unit = {},
    onActionClicked: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val publicNotes = notes.filter { it.visibility == NoteVisibility.PUBLIC }
    val privateNotes = notes.filter {
        it.visibility == NoteVisibility.PRIVATE ||
            it.visibility == NoteVisibility.FRIENDS_ONLY ||
            it.visibility == NoteVisibility.SPECIFIC_FRIENDS
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SubTabRow(
            tabs = listOf(
                "公开 ${publicNotes.size}",
                "私密 ${privateNotes.size}",
                "合集 0"
            ),
            selectedIndex = selectedSubTab,
            onSelected = { selectedSubTab = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        when (selectedSubTab) {
            0 -> {
                if (publicNotes.isNotEmpty()) {
                    NoteGrid(
                        notes = publicNotes,
                        isPrivate = false,
                        onNoteClicked = onNoteClicked
                    )
                } else {
                    EmptyGridContent(
                        text = "还没有发布的公开笔记",
                        onActionClicked = onActionClicked
                    )
                }
            }

            1 -> {
                if (privateNotes.isNotEmpty()) {
                    NoteGrid(
                        notes = privateNotes,
                        isPrivate = true,
                        onNoteClicked = onNoteClicked
                    )
                } else {
                    EmptyGridContent(
                        text = "还没有发布的私密笔记",
                        onActionClicked = onActionClicked
                    )
                }
            }

            else -> EmptyGridContent(
                text = "还没有创建的合集",
                onActionClicked = onActionClicked
            )
        }
    }
}

@Composable
private fun CollectionsContent(
    collections: List<Collection>,
    onNoteClicked: (String) -> Unit = {},
    onCollectClick: (String) -> Unit = {},
    onActionClicked: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxWidth()) {
        SubTabRow(
            tabs = listOf("笔记 213", "专辑 21"),
            selectedIndex = selectedSubTab,
            onSelected = { selectedSubTab = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedSubTab == 0) {
            if (collections.isNotEmpty()) {
                CollectionGrid(
                    collections = collections,
                    onNoteClicked = onNoteClicked,
                    onCollectClick = onCollectClick
                )
            } else {
                EmptyGridContent(
                    text = "还没有收藏的笔记",
                    onActionClicked = onActionClicked
                )
            }
        } else {
            EmptyGridContent(
                text = "还没有收藏的专辑",
                onActionClicked = onActionClicked
            )
        }
    }
}

@Composable
private fun CollectionGrid(
    collections: List<Collection>,
    onNoteClicked: (String) -> Unit,
    onCollectClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        collections.chunked(GridColumnCount).forEach { rowCollections ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCollections.forEach { collection ->
                    Box(modifier = Modifier.weight(1f)) {
                        CollectionNoteCard(
                            collection = collection,
                            onNoteClicked = onNoteClicked,
                            onCollectClick = onCollectClick
                        )
                    }
                }

                if (rowCollections.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LikedNotesContent(
    notes: List<Note>,
    onNoteClicked: (String) -> Unit = {},
    onActionClicked: () -> Unit = {}
) {
    if (notes.isNotEmpty()) {
        NoteGrid(
            notes = notes,
            isPrivate = false,
            onNoteClicked = onNoteClicked,
            itemContent = { note ->
                LikedNoteCard(note = note, onNoteClicked = onNoteClicked)
            }
        )
    } else {
        EmptyGridContent(
            text = "还没有赞过的笔记",
            onActionClicked = onActionClicked
        )
    }
}

@Composable
private fun SubTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        tabs.forEachIndexed { index, tab ->
            Text(
                text = tab,
                color = if (selectedIndex == index) AccentRed else SecondaryText,
                fontSize = 14.sp,
                fontWeight = if (selectedIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.clickable { onSelected(index) }
            )
        }
    }
}

@Composable
private fun NoteGrid(
    notes: List<Note>,
    isPrivate: Boolean,
    onNoteClicked: (String) -> Unit,
    itemContent: (@Composable (Note) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        notes.chunked(GridColumnCount).forEach { rowNotes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowNotes.forEach { note ->
                    Box(modifier = Modifier.weight(1f)) {
                        if (itemContent != null) {
                            itemContent(note)
                        } else {
                            NoteGridItem(note = note, isPrivate = isPrivate, onNoteClicked = onNoteClicked)
                        }
                    }
                }

                if (rowNotes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NoteGridItem(
    note: Note,
    isPrivate: Boolean,
    onNoteClicked: (String) -> Unit = {}
) {
    val imageBitmap = rememberAssetImage(note.coverImage ?: note.images.firstOrNull())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.74f)
            .clickable { onNoteClicked(note.id) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFF0ECE6))
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = note.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Placeholder",
                            tint = SecondaryText,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                if (isPrivate) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = when (note.visibility) {
                                NoteVisibility.PRIVATE -> "仅自己可见"
                                NoteVisibility.FRIENDS_ONLY -> "仅好友可见"
                                NoteVisibility.SPECIFIC_FRIENDS -> "部分好友可见"
                                else -> "私密"
                            },
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = note.title,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Author",
                            tint = SecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = note.author.nickname,
                            color = SecondaryText,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Likes",
                            tint = AccentRed,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatLikeCount(note.likeCount),
                            color = SecondaryText,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionNoteCard(
    collection: Collection,
    onNoteClicked: (String) -> Unit = {},
    onCollectClick: (String) -> Unit = {}
) {
    val imageBitmap = rememberAssetImage(collection.note.coverImage ?: collection.note.images.firstOrNull())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.74f)
            .clickable { onNoteClicked(collection.note.id) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFF0ECE6))
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = collection.note.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Placeholder",
                            tint = SecondaryText,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = collection.note.title,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Author",
                            tint = SecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = collection.note.author.nickname,
                            color = SecondaryText,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.clickable { onCollectClick(collection.note.id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Collected",
                            tint = if (collection.note.isLiked) AccentRed else SecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatLikeCount(collection.note.likeCount),
                            color = SecondaryText,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LikedNoteCard(
    note: Note,
    onNoteClicked: (String) -> Unit = {}
) {
    val imageBitmap = rememberAssetImage(note.coverImage ?: note.images.firstOrNull())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.74f)
            .clickable { onNoteClicked(note.id) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFF0ECE6))
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = note.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Placeholder",
                            tint = SecondaryText,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                if (note.isLiked) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.88f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Liked",
                            tint = AccentRed,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(14.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = note.title,
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Author",
                            tint = SecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = note.author.nickname,
                            color = SecondaryText,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Collects",
                            tint = if (note.isCollected) Color(0xFFFFC64D) else SecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = formatLikeCount(note.collectCount),
                            color = SecondaryText,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyGridContent(
    text: String,
    onActionClicked: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(SecondarySurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Empty",
                    tint = DividerColor,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = text,
                color = SecondaryText,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onActionClicked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFFD7D0C7)),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "去发布",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun rememberAssetImage(path: String?): ImageBitmap? {
    val context = LocalContext.current
    var imageBitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(path) {
        imageBitmap = if (path.isNullOrBlank()) {
            null
        } else {
            try {
                context.assets.open(path).use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    return imageBitmap
}

private fun formatLikeCount(count: Int): String = count.toString()
