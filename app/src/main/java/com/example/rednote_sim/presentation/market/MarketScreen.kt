package com.example.rednote_sim.presentation.market

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import com.example.rednote_sim.data.model.Product
import com.example.rednote_sim.presentation.market.MarketPresenter
import com.example.rednote_sim.common.utils.JsonDataLoader
import kotlin.math.absoluteValue

@Composable
fun MarketScreen(
    onCartClicked: () -> Unit = {},
    onNavigateToBlank: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val dataLoader = remember { JsonDataLoader(context) }
    val presenter = remember { MarketPresenter(dataLoader) }
    
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("推荐") }

    val view = object : MarketContract.View {
        override fun showProducts(productList: List<Product>) {
            products = productList
        }

        override fun showLoading(loading: Boolean) {
            isLoading = loading
        }

        override fun showError(message: String) {
            errorMessage = message
        }

        override fun updateSearchResults(productList: List<Product>) {
            products = productList
        }
    }

    LaunchedEffect(Unit) {
        presenter.attachView(view)
        presenter.loadProducts()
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
        if (isLoading) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Red)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFD9E2),
                                        Color(0xFFFFF3F5),
                                        Color.White
                                    )
                                )
                            )
                    ) {
                        SearchBar(
                            searchText = searchText,
                            onSearchTextChange = {
                                searchText = it
                                presenter.searchProducts(it)
                            },
                            onCartClicked = onCartClicked
                        )

                        CategoryTabs(
                            selectedCategory = selectedCategory,
                            onCategorySelected = { category ->
                                selectedCategory = category
                                presenter.onCategorySelected(category)
                                onNavigateToBlank(category)
                            }
                        )
                    }
                }

                item {
                    MarketIconsGrid(onIconClicked = onNavigateToBlank)
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(products.chunked(2)) { rowProducts ->
                    ProductRow(
                        products = rowProducts,
                        onProductClicked = { productId ->
                            presenter.onProductClicked(productId)
                            onNavigateToBlank("商品详情")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onCartClicked: () -> Unit = {}
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp), clip = false)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(start = 18.dp, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = Color(0xFF444444),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { keyboardController?.hide() }
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    if (searchText.isEmpty()) {
                        Text(
                            text = "拼豆图纸",
                            color = Color(0xFF9A9A9A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            )

            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color(0xFF3B3B3B),
                modifier = Modifier.size(26.dp)
            )

            VerticalDivider(
                modifier = Modifier
                    .height(34.dp)
                    .padding(horizontal = 14.dp),
                thickness = 1.dp,
                color = Color(0xFFE6E6E6)
            )

            Text(
                text = "搜索",
                color = Color(0xFF262626),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { keyboardController?.hide() }
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.94f))
                .border(1.dp, Color(0xFFF1D9DF), CircleShape)
                .clickable { onCartClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Cart",
                tint = Color(0xFF252525),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CategoryTabs(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("推荐", "球迷市集", "穿搭", "运动", "食饮", "生鲜", "潮玩", "家居")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(categories) { category ->
            CategoryTab(
                text = category,
                isSelected = category == selectedCategory,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
private fun CategoryTab(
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
            color = if (isSelected) Color(0xFFE01F3D) else Color(0xFF2B2B2B),
            fontSize = 17.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE01F3D))
            )
        }
    }
}

@Composable
private fun MarketIconsGrid(onIconClicked: (String) -> Unit = {}) {
    val iconItems = listOf(
        listOf(
            MarketIconItem("直播广场", "🌹", Color(0xFFE52340)),
            MarketIconItem("星光夜市", "🔮", Color(0xFF4667FF)),
            MarketIconItem("超级合拍", "👏", Color(0xFFE01F3D)),
            MarketIconItem("好货市场", "📦", Color(0xFF8A552A)),
            MarketIconItem("宠粉清单", "❤️", Color(0xFFFF5A63))
        ),
        listOf(
            MarketIconItem("我的订单", "🧾", Color(0xFFFF4B81)),
            MarketIconItem("购物车", "🛒", Color(0xFFFFB82F)),
            MarketIconItem("优惠券", "🎟️", Color(0xFFFF9444)),
            MarketIconItem("客服消息", "💬", Color(0xFF32CFBE)),
            MarketIconItem("商品足迹", "🕘", Color(0xFFFF4DB8))
        )
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp)
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0xFFF1F1F1)
        )

        iconItems.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { item ->
                    MarketIconCard(item = item, onClick = { onIconClicked(item.title) })
                }
            }
        }
    }
}

@Composable
private fun MarketIconCard(item: MarketIconItem, onClick: () -> Unit = {}) {
    val style = marketIconStyle(item)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(style.shape)
                .background(brush = Brush.linearGradient(style.gradientColors))
                .then(
                    if (style.hasRing) {
                        Modifier.border(2.dp, Color(0xFFE92A48), CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.emoji,
                fontSize = style.emojiSize
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            color = Color(0xFF2D2D2D),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun ProductRow(
    products: List<Product>,
    onProductClicked: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        products.forEachIndexed { index, product ->
            ProductCard(
                modifier = Modifier.weight(1f),
                product = product,
                index = index,
                onClick = { onProductClicked(product.id) }
            )
        }

        if (products.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProductCard(
    modifier: Modifier = Modifier,
    product: Product,
    index: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(240.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                val context = LocalContext.current
                val imageName = product.thumbnailImage ?: product.images.firstOrNull()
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
                        contentDescription = "Product Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Fallback to colored background with emoji
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(getProductFallbackColor(product, index)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getProductFallbackEmoji(product, index),
                            fontSize = 48.sp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Text(
                    text = product.name,
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "¥${product.price}",
                            color = Color.Red,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.originalPrice != null && product.originalPrice > product.price) {
                            Text(
                                text = "¥${product.originalPrice}",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        }
                    }

                    Text(
                        text = "${formatSalesCount(product.salesCount)}已售",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

private fun getProductFallbackColor(product: Product, index: Int): Color {
    val colorIndex = (product.id.hashCode().absoluteValue + index) % 6
    return when (colorIndex) {
        0 -> Color(0xFF2196F3) // Blue
        1 -> Color(0xFF4CAF50) // Green
        2 -> Color(0xFFFF9800) // Orange
        3 -> Color(0xFFE91E63) // Pink
        4 -> Color(0xFF9C27B0) // Purple
        5 -> Color(0xFFFF5722) // Deep Orange
        else -> Color(0xFF2196F3)
    }
}

private fun getProductFallbackEmoji(product: Product, index: Int): String {
    val emojiIndex = (product.id.hashCode().absoluteValue + index) % 8
    return when (emojiIndex) {
        0 -> "🛍️"
        1 -> "👟"
        2 -> "💄"
        3 -> "👗"
        4 -> "🎧"
        5 -> "💡"
        6 -> "🧴"
        7 -> "🏃"
        else -> "🛍️"
    }
}

private fun formatSalesCount(count: Int): String {
    return when {
        count >= 10000 -> "${count / 10000}万"
        count >= 1000 -> "${count / 1000}k"
        else -> count.toString()
    }
}

private data class MarketIconVisualStyle(
    val gradientColors: List<Color>,
    val shape: androidx.compose.ui.graphics.Shape,
    val hasRing: Boolean = false,
    val emojiSize: androidx.compose.ui.unit.TextUnit = 28.sp
)

private fun marketIconStyle(item: MarketIconItem): MarketIconVisualStyle {
    return when (item.title) {
        "直播广场" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFFCF3), Color(0xFFFFF2DF)),
            shape = CircleShape,
            hasRing = true,
            emojiSize = 28.sp
        )
        "星光夜市" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFF9ED3FF), Color(0xFF4667FF)),
            shape = CircleShape,
            emojiSize = 29.sp
        )
        "超级合拍" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFD5E5), Color(0xFFFFF0F6)),
            shape = CircleShape,
            emojiSize = 27.sp
        )
        "好货市场" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFE1BF), Color(0xFFF8B971)),
            shape = RoundedCornerShape(16.dp)
        )
        "宠粉清单" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFEFE6), Color(0xFFFFF8F4)),
            shape = RoundedCornerShape(16.dp)
        )
        "我的订单" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFF83B0), Color(0xFFFF4B81)),
            shape = RoundedCornerShape(18.dp)
        )
        "购物车" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFD96C), Color(0xFFFFB82F)),
            shape = CircleShape
        )
        "优惠券" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFFC470), Color(0xFFFF9444)),
            shape = RoundedCornerShape(18.dp)
        )
        "客服消息" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFF74E6D5), Color(0xFF32CFBE)),
            shape = CircleShape
        )
        "商品足迹" -> MarketIconVisualStyle(
            gradientColors = listOf(Color(0xFFFF94D9), Color(0xFFFF4DB8)),
            shape = CircleShape
        )
        else -> MarketIconVisualStyle(
            gradientColors = listOf(item.color.copy(alpha = 0.75f), item.color),
            shape = RoundedCornerShape(16.dp)
        )
    }
}
