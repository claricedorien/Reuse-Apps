package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MarketplaceCategory
import com.example.model.CategoryRegistry
import com.example.model.Product
import com.example.ui.components.AIConditionBadge
import com.example.ui.components.AIVerifiedBadge
import com.example.ui.components.ProductCard
import com.example.ui.components.ReUseBrandLogo
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@Composable
fun HomeScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ReUseBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // 1. Top Header (ReUse Brand Logo + Hi User + Chat + Notification + Cart)
        item {
            val firstName = uiState.currentUserName.substringBefore(" ").ifBlank { "Andika" }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    ReUseBrandLogo(
                        width = 112.dp,
                        height = 34.dp,
                        showCardContainer = false
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Hi, $firstName!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "👋", fontSize = 16.sp)
                    }
                    Text(
                        text = "Mau cari barang apa hari ini?",
                        fontSize = 12.sp,
                        color = ReUseTextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Chat Merchant Icon
                    IconButton(
                        onClick = { viewModel.openChatInbox() },
                        modifier = Modifier.testTag("btn_home_chat")
                    ) {
                        val chatCount = uiState.merchantChats.size
                        BadgedBox(
                            badge = {
                                if (chatCount > 0) {
                                    Badge(
                                        containerColor = ReUseGreenDark,
                                        modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                                    ) {
                                        Text("$chatCount", fontSize = 9.sp, color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Chat,
                                contentDescription = "Chat Merchant",
                                tint = ReUseTextPrimary
                            )
                        }
                    }

                    // Notification Icon
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.DONATION_HUB) },
                        modifier = Modifier.testTag("btn_notifications")
                    ) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = ReUseDonateOrange,
                                    modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                                ) {
                                    Text("3", fontSize = 9.sp)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi",
                                tint = ReUseTextPrimary
                            )
                        }
                    }

                    // Cart Icon
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        modifier = Modifier.testTag("btn_cart")
                    ) {
                        val cartCount = uiState.cart.fold(0) { acc, item -> acc + item.quantity }
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = ReUseGreen,
                                        modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                                    ) {
                                        Text("$cartCount", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = "Keranjang",
                                tint = ReUseTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // 2. Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ReUseSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { viewModel.navigateTo(AppScreen.EXPLORE) }
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = ReUseTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Cari barang, kategori, atau toko...",
                        fontSize = 14.sp,
                        color = ReUseTextMuted
                    )
                }
            }
        }

        // 3. AI Assistant Hero Banner (Matching Figma with 3D Mascot Robot)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clickable { viewModel.navigateTo(AppScreen.AI_ASSISTANT) }
                    .testTag("banner_ai_assistant")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF384666),
                                    Color(0xFF5A5CB0),
                                    Color(0xFF887CF6)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI Assistant",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Cari barang? Tanya AI aja!",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color.White,
                                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.AI_ASSISTANT) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Chat dengan AI",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ReUsePrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = ReUsePrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        // Mascot 3D Robot Image
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_robot),
                                contentDescription = "AI Robot Mascot",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }

        // 4. "4 CARA BERTRANSAKSI" (Buy, Sell, Trade, Donate)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Buy
                QuickActionItem(
                    title = "Buy",
                    subtitle = "Beli Barang",
                    icon = Icons.Default.ShoppingBag,
                    tint = ReUseAccentBlue,
                    bgColor = ReUseAccentBlueLight,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(AppScreen.EXPLORE) }
                )

                // Sell
                QuickActionItem(
                    title = "Sell",
                    subtitle = "Jual Barang",
                    icon = Icons.Default.Storefront,
                    tint = ReUseGreen,
                    bgColor = ReUseGreenLight,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(AppScreen.SELL) }
                )

                // Trade
                QuickActionItem(
                    title = "Trade",
                    subtitle = "Tukar Barang",
                    icon = Icons.Default.SyncAlt,
                    tint = ReUseAIPurple,
                    bgColor = ReUseAIPurpleLight,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(AppScreen.SELL) }
                )

                // Donate
                QuickActionItem(
                    title = "Donate",
                    subtitle = "Donasi Barang",
                    icon = Icons.Default.VolunteerActivism,
                    tint = ReUseDonateOrange,
                    bgColor = ReUseDonateLight,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(AppScreen.DONATION_HUB) }
                )
            }
        }

        // 5. Kategori Populer
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kategori Populer",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = "Lihat Semua >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ReUseGreen,
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.EXPLORE) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val homeCategories = CategoryRegistry.categories.filter { it.name != "Semua" }.take(8)

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(homeCategories) { catItem ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    viewModel.selectCategory(catItem.name)
                                    viewModel.navigateTo(AppScreen.EXPLORE)
                                }
                                .widthIn(min = 64.dp, max = 80.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when (catItem.name) {
                                    "Elektronik", "Smartphones", "Laptops and computers" -> Color(0xFFEBF5FF)
                                    "Fashion", "Shoes", "Bags and accessories" -> Color(0xFFF3E8FF)
                                    "Furniture", "Home living" -> Color(0xFFFEF3C7)
                                    "Books", "Stationery" -> Color(0xFFECFDF5)
                                    "Cameras and photography equipment", "Headphones and audio equipment" -> Color(0xFFFEE2E2)
                                    else -> Color(0xFFF1F5F9)
                                },
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = catItem.iconEmoji, fontSize = 24.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = catItem.shortName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = ReUseTextPrimary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 6. Pilihan Untukmu (Matching Figma Product Cards)
        item {
            Column(modifier = Modifier.padding(top = 22.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pilihan Untukmu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = "Lihat Semua >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ReUseGreen,
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.EXPLORE) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val featuredProducts = uiState.allProducts.take(2)
                    featuredProducts.forEach { product ->
                        ProductCard(
                            product = product,
                            onClick = { viewModel.openProductDetail(product) },
                            onFavoriteClick = { viewModel.toggleFavorite(product.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 7. Flash Sale Section (with countdown timer)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .background(Color.White)
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Flash Sale",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "🔥", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))

                        // Countdown Pill
                        Surface(
                            color = Color(0xFFDC2626),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "02:45:10",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "Lihat Semua >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ReUseGreen,
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.EXPLORE) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.flashSaleProducts) { flashItem ->
                        FlashSaleItemCard(
                            product = flashItem,
                            onClick = { viewModel.openProductDetail(flashItem) }
                        )
                    }
                }
            }
        }

        // 8. Kenapa ReUse? (Value Propositions from Figma)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "KENAPA REUSE?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextMuted,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ValuePropRow(
                            icon = Icons.Default.AutoAwesome,
                            iconColor = ReUseAIPurple,
                            title = "AI Powered",
                            desc = "Bantuan AI untuk pencarian, analisis kondisi, dan rekomendasi harga."
                        )
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                        ValuePropRow(
                            icon = Icons.Default.Shield,
                            iconColor = ReUseGreen,
                            title = "Aman & Terpercaya",
                            desc = "Transaksi aman di dalam aplikasi dengan sistem escrow ReUse."
                        )
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                        ValuePropRow(
                            icon = Icons.Default.FactCheck,
                            iconColor = ReUseAccentBlue,
                            title = "Transparan",
                            desc = "Informasi kondisi barang jelas berkat AI Quality Check report."
                        )
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))
                        ValuePropRow(
                            icon = Icons.Default.VolunteerActivism,
                            iconColor = ReUseDonateOrange,
                            title = "Bermanfaat",
                            desc = "Jual, beli, tukar, dan donasi dalam satu platform ramah lingkungan."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ReUseTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = ReUseTextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FlashSaleItemCard(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier
            .width(160.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.Center
            ) {
                if (product.imageUri != null) {
                    AsyncImage(
                        model = product.imageUri,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (product.imageResId != null) {
                    Image(
                        painter = painterResource(id = product.imageResId),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(text = "🏷️", fontSize = 36.sp)
                }

                // Discount tag
                if (product.discountPercent != null) {
                    Surface(
                        color = Color(0xFFDC2626),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ReUseTextPrimary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = product.formattedPrice,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC2626)
            )

            product.formattedOriginalPrice?.let { orig ->
                Text(
                    text = orig,
                    fontSize = 10.sp,
                    color = ReUseTextMuted,
                    textDecoration = TextDecoration.LineThrough
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Progress bar "Terjual 80%"
            Column {
                LinearProgressIndicator(
                    progress = { 0.8f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFDC2626),
                    trackColor = Color(0xFFFEE2E2),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Terjual 80%",
                    fontSize = 9.sp,
                    color = ReUseTextMuted
                )
            }
        }
    }
}

@Composable
private fun ValuePropRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = iconColor.copy(alpha = 0.12f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ReUseTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                color = ReUseTextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}
