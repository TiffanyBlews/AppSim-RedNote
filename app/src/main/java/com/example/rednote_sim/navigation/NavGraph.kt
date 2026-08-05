package com.example.rednote_sim.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rednote_sim.presentation.me.MeScreen
import com.example.rednote_sim.presentation.home.HomeScreen
import com.example.rednote_sim.presentation.market.MarketScreen
import com.example.rednote_sim.presentation.messages.MessagesScreen
import com.example.rednote_sim.presentation.post.PostScreen
import com.example.rednote_sim.presentation.notedetail.NoteDetailScreen
import com.example.rednote_sim.presentation.cart.CartScreen
import com.example.rednote_sim.presentation.search.SearchScreen
import com.example.rednote_sim.presentation.following.FollowingScreen
import com.example.rednote_sim.presentation.bloggerdetail.BloggerDetailScreen
import com.example.rednote_sim.presentation.fan.FanScreen
import com.example.rednote_sim.presentation.fan.FanTabType
import com.example.rednote_sim.presentation.commentat.CommentAtScreen
import com.example.rednote_sim.presentation.profileedit.ProfileEditScreen
import com.example.rednote_sim.presentation.searchdetail.SearchDetailScreen
import com.example.rednote_sim.presentation.postnext.PostNextScreen
import com.example.rednote_sim.presentation.messagedetail.MessageDetailScreen
import com.example.rednote_sim.presentation.settings.SettingsScreen
import com.example.rednote_sim.presentation.accountsecurity.AccountSecurityScreen
import com.example.rednote_sim.presentation.blank.BlankScreen

@Composable
fun MainNavigation() {
    var selectedTab by remember { mutableIntStateOf(0) } // Start with HomeTab selected
    var currentNoteId by remember { mutableStateOf<String?>(null) }
    var showNoteDetail by remember { mutableStateOf(false) }
    var showCart by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showFollowing by remember { mutableStateOf(false) }
    var showBloggerDetail by remember { mutableStateOf(false) }
    var currentBloggerId by remember { mutableStateOf<String?>(null) }
    var showFanTab by remember { mutableStateOf(false) }
    var showCommentAt by remember { mutableStateOf(false) }
    var showProfileEdit by remember { mutableStateOf(false) }
    var showSearchDetail by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showPostNext by remember { mutableStateOf(false) }
    var postNextData by remember { mutableStateOf<com.example.rednote_sim.presentation.postnext.PostData?>(null) }
    var showMessageDetail by remember { mutableStateOf(false) }
    var currentMessageUserId by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showAccountSecurity by remember { mutableStateOf(false) }
    var homeTabShowingNoteDetail by remember { mutableStateOf(false) }
    var meTabShowingNoteDetail by remember { mutableStateOf(false) }
    var meTabRefreshKey by remember { mutableIntStateOf(0) }
    var showBlankScreen by remember { mutableStateOf(false) }
    var blankScreenTitle by remember { mutableStateOf("") }
    
    // Navigation stack state to handle proper back navigation
    var fromSearchDetail by remember { mutableStateOf(false) }
    var fromSearchTab by remember { mutableStateOf(false) }
    var fromMessageDetail by remember { mutableStateOf(false) }
    var fromPostNext by remember { mutableStateOf(false) }
    val openBlankScreen: (String) -> Unit = { title ->
        blankScreenTitle = title
        showBlankScreen = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Content
        Box(modifier = Modifier.weight(1f)) {
            if (showBlankScreen) {
                BlankScreen(
                    title = blankScreenTitle,
                    onBackClicked = {
                        showBlankScreen = false
                        blankScreenTitle = ""
                    }
                )
            } else if (showPostNext && postNextData != null) {
                PostNextScreen(
                    postData = postNextData!!,
                    onBackClicked = {
                        showPostNext = false
                        postNextData = null
                        selectedTab = 2
                    },
                    onNavigateToNoteDetail = { noteId ->
                        showPostNext = false
                        postNextData = null
                        currentNoteId = noteId
                        fromPostNext = true
                        showNoteDetail = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showSearchDetail) {
                SearchDetailScreen(
                    initialQuery = searchQuery,
                    onBackClicked = {
                        showSearchDetail = false
                        searchQuery = ""
                        fromSearchDetail = false
                        showSearch = true
                    },
                    onAuthorClicked = { userId ->
                        currentBloggerId = userId
                        showBloggerDetail = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showProfileEdit) {
                ProfileEditScreen(
                    onBackPressed = { 
                        showProfileEdit = false
                        meTabRefreshKey++ // Trigger MeTab refresh
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showCommentAt) {
                CommentAtScreen(
                    onBackClicked = {
                        showCommentAt = false
                    }
                )
            } else if (showBloggerDetail && currentBloggerId != null) {
                BloggerDetailScreen(
                    userId = currentBloggerId!!,
                    onBackClicked = { 
                        showBloggerDetail = false
                        currentBloggerId = null
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showFanTab) {
                FanScreen(
                    initialTab = FanTabType.FANS,
                    onBackClicked = {
                        showFanTab = false
                    },
                    onUserClicked = { userId ->
                        currentBloggerId = userId
                        showBloggerDetail = true
                    },
                    onNavigateToFollowing = {
                        showFanTab = false
                        showFollowing = true
                    }
                )
            } else if (showFollowing) {
                FollowingScreen(
                    onBackClicked = {
                        showFollowing = false
                    },
                    onUserClicked = { userId ->
                        currentBloggerId = userId
                        showBloggerDetail = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showSearch) {
                SearchScreen(
                    onBackClicked = {
                        showSearch = false
                        fromSearchTab = false
                    },
                    onNoteClicked = { noteId ->
                        currentNoteId = noteId
                        fromSearchTab = true
                        showSearch = false
                        showNoteDetail = true
                    },
                    onSearchPerformed = { query ->
                        searchQuery = query
                        showSearch = false
                        showSearchDetail = true
                    },
                    onNavigateToBlank = { title ->
                        openBlankScreen(title)
                    }
                )
            } else if (showCart) {
                CartScreen(
                    onBackClicked = { 
                        showCart = false
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showAccountSecurity) {
                AccountSecurityScreen(
                    onBackClicked = {
                        showAccountSecurity = false
                        showSettings = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showSettings) {
                SettingsScreen(
                    onBackClicked = {
                        showSettings = false
                    },
                    onAccountSecurityClicked = {
                        showSettings = false
                        showAccountSecurity = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showMessageDetail && currentMessageUserId != null) {
                MessageDetailScreen(
                    userId = currentMessageUserId!!,
                    onBackClicked = {
                        showMessageDetail = false
                        currentMessageUserId = null
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showNoteDetail && currentNoteId != null && fromSearchTab) {
                NoteDetailScreen(
                    noteId = currentNoteId!!,
                    onBackClicked = {
                        showNoteDetail = false
                        currentNoteId = null
                        showSearch = true
                        fromSearchTab = false
                    },
                    onAuthorClicked = { userId ->
                        currentBloggerId = userId
                        showBloggerDetail = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else if (showNoteDetail && currentNoteId != null && fromPostNext) {
                NoteDetailScreen(
                    noteId = currentNoteId!!,
                    onBackClicked = {
                        showNoteDetail = false
                        currentNoteId = null
                        fromPostNext = false
                        selectedTab = 0 // Navigate back to home tab
                    },
                    onAuthorClicked = { userId ->
                        currentBloggerId = userId
                        showBloggerDetail = true
                    },
                    onNavigateToBlank = openBlankScreen
                )
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        onSearchClicked = {
                            showSearch = true
                        },
                        onNoteDetailStateChanged = { isShowing ->
                            homeTabShowingNoteDetail = isShowing
                        },
                        onAuthorClicked = { userId ->
                            currentBloggerId = userId
                            showBloggerDetail = true
                        },
                        onNavigateToBlank = openBlankScreen
                    )
                    1 -> MarketScreen(
                        onCartClicked = {
                            showCart = true
                        },
                        onNavigateToBlank = { title ->
                            openBlankScreen(title)
                        }
                    )
                    2 -> PostScreen(
                        onNavigateBack = { selectedTab = 0 },
                        onNavigateToPostNext = { title, content, images ->
                            postNextData = com.example.rednote_sim.presentation.postnext.PostData(
                                title = title,
                                content = content,
                                images = images
                            )
                            showPostNext = true
                        },
                        onNavigateToBlank = openBlankScreen
                    )
                    3 -> MessagesScreen(
                        onCommentAtClicked = {
                            showCommentAt = true
                        },
                        onMessageClicked = { userId ->
                            currentMessageUserId = userId
                            showMessageDetail = true
                        },
                        onLikesAndCollectsClicked = {
                            openBlankScreen("赞和收藏")
                        },
                        onNewFollowersClicked = {
                            openBlankScreen("新增关注")
                        },
                        onNavigateToBlank = openBlankScreen
                    )
                    4 -> MeScreen(
                        refreshKey = meTabRefreshKey,
                        onFollowingClicked = {
                            showFollowing = true
                        },
                        onFansClicked = {
                            showFanTab = true
                        },
                        onProfileEditClicked = {
                            showProfileEdit = true
                        },
                        onSettingsClicked = {
                            showSettings = true
                        },
                        onNoteDetailStateChanged = { isShowing ->
                            meTabShowingNoteDetail = isShowing
                        },
                        onAuthorClicked = { userId ->
                            currentBloggerId = userId
                            showBloggerDetail = true
                        },
                        onNavigateToBlank = openBlankScreen
                    )
                }
            }
        }

        // Bottom Navigation (隐藏在某些全屏页面中)
        if (!showSearchDetail && !showNoteDetail && !showCart && !showSearch &&
            !showFollowing && !showBloggerDetail && !showFanTab && !showCommentAt && !showProfileEdit && !showPostNext && !showMessageDetail && !showSettings && !showAccountSecurity && !showBlankScreen &&
            !homeTabShowingNoteDetail && !meTabShowingNoteDetail && selectedTab != 2) {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}

@Composable
private fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 0.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "首页",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            BottomNavItem(
                label = "市集",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )

            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF51838))
                    .clickable { onTabSelected(2) },
                contentAlignment = Alignment.Center
            ) {
                PlusButtonIcon(
                    modifier = Modifier.size(20.dp),
                    tint = Color.White
                )
            }

            BottomNavItem(
                label = "消息",
                isSelected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
            BottomNavItem(
                label = "我",
                isSelected = selectedTab == 4,
                onClick = { onTabSelected(4) }
            )
        }
    }
}

@Composable
private fun PlusButtonIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.12f
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val armLength = size.minDimension * 0.34f

        drawLine(
            color = tint,
            start = androidx.compose.ui.geometry.Offset(centerX - armLength, centerY),
            end = androidx.compose.ui.geometry.Offset(centerX + armLength, centerY),
            strokeWidth = strokeWidth,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = androidx.compose.ui.geometry.Offset(centerX, centerY - armLength),
            end = androidx.compose.ui.geometry.Offset(centerX, centerY + armLength),
            strokeWidth = strokeWidth,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(58.dp)
            .clickable { onClick() }
            .padding(top = 11.dp, bottom = 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else Color(0xFF9B9B9B),
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun HomeTabPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "首页 - 待开发",
            color = Color.White,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun MarketTabPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "市集 - 待开发",
            color = Color.White,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun PostTabPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "发布 - 待开发",
            color = Color.White,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun MessagesTabPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "消息 - 待开发",
            color = Color.White,
            fontSize = 18.sp
        )
    }
}
