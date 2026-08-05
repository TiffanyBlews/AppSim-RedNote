package com.example.rednote_sim.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import com.example.rednote_sim.data.model.Note
import com.example.rednote_sim.data.model.SourceType
import com.example.rednote_sim.presentation.home.HomePresenter
import com.example.rednote_sim.common.utils.JsonDataLoader
import com.example.rednote_sim.presentation.notedetail.NoteDetailScreen
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    onSearchClicked: () -> Unit = {},
    onNoteDetailStateChanged: (Boolean) -> Unit = {},
    onAuthorClicked: (String) -> Unit = {},
    onNavigateToBlank: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val dataLoader = remember { JsonDataLoader(context) }
    val presenter = remember { HomePresenter(dataLoader, context) }

    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(HomeTabType.DISCOVER) }
    var selectedCategory by remember { mutableStateOf("推荐") }
    var showNoteDetail by remember { mutableStateOf(false) }
    var currentNoteId by remember { mutableStateOf<String?>(null) }

    // Move gridState to top level so it persists when showNoteDetail changes
    val gridState = rememberLazyGridState()

    val view = object : HomeContract.View {
        override fun showNotes(noteList: List<Note>) {
            notes = noteList
        }

        override fun showLoading(loading: Boolean) {
            isLoading = loading
        }

        override fun showError(message: String) {
            errorMessage = message
        }

        override fun updateNoteStatus(noteId: String, isLiked: Boolean, likeCount: Int) {
            notes = notes.map { note ->
                if (note.id == noteId) {
                    note.copy(isLiked = isLiked, likeCount = likeCount)
                } else note
            }
        }
    }

    LaunchedEffect(Unit) {
        presenter.attachView(view)
        presenter.loadNotes(HomeTabType.DISCOVER)
    }

    DisposableEffect(Unit) {
        onDispose {
            presenter.detachView()
        }
    }

    LaunchedEffect(showNoteDetail) {
        onNoteDetailStateChanged(showNoteDetail)
    }
    
    if (showNoteDetail && currentNoteId != null) {
        NoteDetailScreen(
            noteId = currentNoteId!!,
            sourceType = SourceType.HOME_FEED,  // 标记来源为首页信息流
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
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
        // Top Navigation Bar
        TopNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = { tabType ->
                selectedTab = tabType
                presenter.onTabSelected(tabType)
            },
            onSearchClicked = onSearchClicked,
            onBubbleClicked = { onNavigateToBlank("消息入口") }
        )

        // Category Filter Row
        CategoryFilterRow(
            selectedCategory = selectedCategory,
            onCategorySelected = { category ->
                selectedCategory = category
                presenter.onCategorySelected(category)
            }
        )

        // Notes Grid
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Red)
            }
        } else {
            NotesGrid(
                notes = notes,
                gridState = gridState,
                onNoteClicked = { noteId ->
                    currentNoteId = noteId
                    showNoteDetail = true
                },
                onNoteLiked = { noteId -> presenter.onNoteLiked(noteId) }
            )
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
}

@Composable
private fun TopNavigationBar(
    selectedTab: HomeTabType,
    onTabSelected: (HomeTabType) -> Unit,
    onSearchClicked: () -> Unit = {},
    onBubbleClicked: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBubbleClicked() },
                contentAlignment = Alignment.Center
            ) {
                BubbleToolbarIcon(
                    modifier = Modifier.size(24.dp),
                    tint = Color(0xFF111111)
                )
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(34.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TabItem(
                        text = "关注",
                        isSelected = selectedTab == HomeTabType.FOLLOWING,
                        onClick = { onTabSelected(HomeTabType.FOLLOWING) }
                    )
                    TabItem(
                        text = "发现",
                        isSelected = selectedTab == HomeTabType.DISCOVER,
                        onClick = { onTabSelected(HomeTabType.DISCOVER) }
                    )
                    TabItem(
                        text = "同城",
                        isSelected = selectedTab == HomeTabType.LOCAL,
                        onClick = { onTabSelected(HomeTabType.LOCAL) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onSearchClicked() },
                contentAlignment = Alignment.Center
            ) {
                SearchToolbarIcon(
                    modifier = Modifier.size(24.dp),
                    tint = Color(0xFF111111)
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0xFFECECEC)
        )
    }
}

@Composable
private fun BubbleToolbarIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.Black
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.09f
        val bubbleWidth = size.width * 0.8f
        val bubbleHeight = size.height * 0.62f
        val bubbleLeft = size.width * 0.1f
        val bubbleTop = size.height * 0.14f

        drawRoundRect(
            color = tint,
            topLeft = Offset(bubbleLeft, bubbleTop),
            size = Size(bubbleWidth, bubbleHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                x = size.minDimension * 0.18f,
                y = size.minDimension * 0.18f
            ),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.3f, size.height * 0.66f),
            end = Offset(size.width * 0.22f, size.height * 0.86f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.3f, size.height * 0.66f),
            end = Offset(size.width * 0.43f, size.height * 0.73f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SearchToolbarIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.Black
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.1f
        val radius = size.minDimension * 0.28f
        val center = Offset(size.width * 0.46f, size.height * 0.44f)

        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.64f, size.height * 0.62f),
            end = Offset(size.width * 0.86f, size.height * 0.84f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.Black else Color(0xFF9B9B9B),
            fontSize = 17.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isSelected) Color(0xFFFF2E4D) else Color.Transparent)
        )
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("推荐", "视频", "直播", "短剧", "穿搭", "美食", "学习", "旅行", "科普", "家居", "职场", "漫画", "彩妆", "摄影")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(categories) { category ->
                CategoryChip(
                    text = category,
                    isSelected = category == selectedCategory,
                    onClick = { onCategorySelected(category) }
                )
            }
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "More Categories",
            tint = Color(0xFFA6A6A6),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun CategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = text,
        color = if (isSelected) Color.Black else Color(0xFF9B9B9B),
        fontSize = 16.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 2.dp)
    )
}

@Composable
private fun NotesGrid(
    notes: List<Note>,
    gridState: LazyGridState,
    onNoteClicked: (String) -> Unit,
    onNoteLiked: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 6.dp)
    ) {
        items(notes.size) { index ->
            val note = notes[index]
            NoteCard(
                note = note,
                index = index,
                onClick = { onNoteClicked(note.id) },
                onLikeClick = { onNoteLiked(note.id) }
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    index: Int,
    onClick: () -> Unit,
    onLikeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(312.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Cover Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                val context = LocalContext.current
                val imageName = note.coverImage ?: note.images.firstOrNull()
                val bitmap = remember(imageName) {
                    try {
                        if (imageName != null) {
                            val inputStream = context.assets.open(imageName)
                            BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                        } else {
                            null
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Note Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Fallback to colored background with emoji
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(getNoteImageColor(note, index)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getNoteImageEmoji(note, index),
                            fontSize = 60.sp
                        )
                    }
                }
                
                // Video play button for video notes
                if (note.type.name == "VIDEO") {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Video",
                        tint = Color.White,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .padding(8.dp)
                    )
                }
            }
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                // Title
                Text(
                    text = note.title,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Author and Like
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Author
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Author",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = note.author.nickname,
                            color = Color.Gray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    // Like button and count
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onLikeClick() }
                    ) {
                        Icon(
                            imageVector = if (note.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (note.isLiked) Color.Red else Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = formatLikeCount(note.likeCount),
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatLikeCount(count: Int): String {
    return count.toString()
}


private fun getNoteImageColor(note: Note, index: Int): Color {
    // Use different colors based on note ID or index to simulate different images
    val colorIndex = (note.id.hashCode().absoluteValue + index) % 6
    return when (colorIndex) {
        0 -> Color(0xFF4CAF50) // Green - nature scenery
        1 -> Color(0xFF2196F3) // Blue - sky/water scenery
        2 -> Color(0xFFFF9800) // Orange - sunset scenery
        3 -> Color(0xFF9C27B0) // Purple - urban scenery
        4 -> Color(0xFFFF5722) // Red - autumn scenery
        5 -> Color(0xFF607D8B) // Blue Grey - mountain scenery
        else -> Color(0xFF4CAF50)
    }
}

private fun getNoteImageEmoji(note: Note, index: Int): String {
    // Use different emojis based on note content to simulate different images
    val emojiIndex = (note.id.hashCode().absoluteValue + index) % 8
    return when (emojiIndex) {
        0 -> "🌸" // Flowers
        1 -> "🏔️" // Mountains
        2 -> "🌅" // Sunrise
        3 -> "🌊" // Waves
        4 -> "🌳" // Trees
        5 -> "🌙" // Moon
        6 -> "☀️" // Sun
        7 -> "⭐" // Stars
        else -> "🌸"
    }
}
