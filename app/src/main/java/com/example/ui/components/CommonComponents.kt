package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Product
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReUseTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = ReUseTextPrimary
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("btn_top_bar_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ReUseTextPrimary
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ReUseSurface
        )
    )
}

@Composable
fun AIConditionBadge(
    conditionScore: Int,
    modifier: Modifier = Modifier,
    showScoreOnly: Boolean = false
) {
    val bgColor = when {
        conditionScore >= 90 -> Color(0xFFE8F5E9)
        conditionScore >= 80 -> Color(0xFFE0F2FE)
        else -> Color(0xFFFFF7ED)
    }
    val textColor = when {
        conditionScore >= 90 -> Color(0xFF1B5E20)
        conditionScore >= 80 -> Color(0xFF0369A1)
        else -> Color(0xFFC2410C)
    }
    val grade = when {
        conditionScore >= 90 -> "Excellent"
        conditionScore >= 80 -> "Very Good"
        conditionScore >= 70 -> "Good"
        else -> "Fair"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$conditionScore/100",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                softWrap = false
            )
            if (!showScoreOnly) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = grade,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun AIVerifiedBadge(modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFE8F5E9),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "AI Verified",
                color = Color(0xFF2E7D32),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TradeAvailableBadge(modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFF3E8FF),
        shape = RoundedCornerShape(6.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD8B4FE)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = Color(0xFF7C3AED),
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Tukar Tambah",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6D28D9),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Color(0xFFF8FAFC))
            ) {
                if (product.imageUri != null) {
                    AsyncImage(
                        model = product.imageUri,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                } else if (product.imageResId != null) {
                    Image(
                        painter = painterResource(id = product.imageResId),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when {
                                    product.category.contains("Elektronik", true) || product.category.contains("Laptop", true) || product.category.contains("Phone", true) -> "💻"
                                    product.category.contains("Fashion", true) || product.category.contains("Baju", true) -> "👕"
                                    product.category.contains("Furniture", true) || product.category.contains("Kursi", true) -> "🪑"
                                    product.category.contains("Buku", true) -> "📚"
                                    product.category.contains("Kamera", true) || product.category.contains("Camera", true) -> "📷"
                                    product.category.contains("Audio", true) || product.category.contains("Headphone", true) -> "🎧"
                                    else -> "📦"
                                },
                                fontSize = 36.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Foto Belum Tersedia",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = ReUseTextMuted,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Badges with end padding so they never overlap the heart button
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 8.dp, end = 44.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (product.isAiVerified) {
                        AIVerifiedBadge()
                    }
                    if (product.isTradeAvailable) {
                        TradeAvailableBadge()
                    }
                }

                // Favorite button
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                        .padding(4.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (product.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorit",
                        tint = if (product.isFavorite) Color.Red else ReUseTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = ReUseTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = product.formattedPrice,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ReUseTextPrimary,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AIConditionBadge(
                        conditionScore = product.conditionScore,
                        showScoreOnly = true
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "📍 ${product.location}",
                        fontSize = 10.sp,
                        color = ReUseTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}
