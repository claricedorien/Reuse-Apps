package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Product
import com.example.ui.components.AIConditionBadge
import com.example.ui.components.AIVerifiedBadge
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val product = uiState.selectedProduct ?: return

    var showCheckoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Produk",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_detail")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Bagikan",
                            tint = ReUseTextPrimary
                        )
                    }
                    IconButton(onClick = { viewModel.toggleFavorite(product.id) }) {
                        Icon(
                            imageVector = if (product.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (product.isFavorite) Color.Red else ReUseTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReUseSurface)
            )
        },
        bottomBar = {
            Surface(
                color = ReUseSurface,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chat Merchant Icon Button
                    IconButton(
                        onClick = { viewModel.openMerchantChat(product) },
                        modifier = Modifier.testTag("btn_chat_from_detail_bottom")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Chat,
                            contentDescription = "Chat Merchant",
                            tint = ReUsePrimary,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    // Cart Icon
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        modifier = Modifier.testTag("btn_cart_from_detail")
                    ) {
                        val cartCount = uiState.cart.fold(0) { acc, item -> acc + item.quantity }
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = ReUseGreen,
                                        modifier = Modifier.offset(x = (-2).dp, y = 2.dp)
                                    ) {
                                        Text("$cartCount", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = "Keranjang",
                                tint = ReUsePrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // + Keranjang Button
                    OutlinedButton(
                        onClick = { viewModel.addToCart(product) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ReUseGreenDark),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, ReUseGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_add_to_cart")
                    ) {
                        Text("+ Keranjang", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Beli Sekarang Button
                    Button(
                        onClick = { showCheckoutDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_buy_now")
                    ) {
                        Text("Beli Sekarang", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding)
        ) {
            // Product Hero Image Carousel
            item {
                val imageList = remember(product) {
                    val list = mutableListOf<String>()
                    product.imageUri?.let { list.add(it) }
                    list.addAll(product.additionalImageUris)
                    list
                }
                var selectedIndex by remember(product.id) { mutableIntStateOf(0) }

                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .background(Color(0xFFE2E8F0))
                    ) {
                        if (imageList.isNotEmpty()) {
                            val activeUri = imageList.getOrNull(selectedIndex) ?: imageList.first()
                            AsyncImage(
                                model = activeUri,
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (product.imageResId != null) {
                            Image(
                                painter = painterResource(id = product.imageResId),
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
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
                                        text = when (product.category) {
                                            "Elektronik" -> "💻"
                                            "Fashion" -> "👕"
                                            "Furniture" -> "🪑"
                                            "Buku" -> "📚"
                                            "Aksesoris" -> "⌚"
                                            "Fotografi" -> "📷"
                                            else -> "📦"
                                        },
                                        fontSize = 64.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Foto produk belum tersedia",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ReUseTextMuted
                                    )
                                }
                            }
                        }

                        // Pagination Badge
                        val totalCount = if (imageList.isNotEmpty()) imageList.size else 1
                        val currentNum = if (imageList.isNotEmpty()) selectedIndex + 1 else 1
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "$currentNum/$totalCount",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Optional multi-photo thumbnails bar
                    if (imageList.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ReUseSurface)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            imageList.forEachIndexed { idx, uri ->
                                val isSelected = idx == selectedIndex
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) ReUsePrimary else Color(0xFFCBD5E1)
                                    ),
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clickable { selectedIndex = idx }
                                ) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Sudut ${idx + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Product Main Info
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReUseSurface)
                        .padding(18.dp)
                ) {
                    if (product.isAiVerified) {
                        AIVerifiedBadge()
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = product.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = product.formattedPrice,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReUsePrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${product.rating} (${product.reviewCount})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ReUseTextPrimary
                            )
                        }

                        Text(text = "•", color = ReUseTextMuted)

                        Text(
                            text = "${product.soldCount} Terjual",
                            fontSize = 12.sp,
                            color = ReUseTextSecondary
                        )

                        Text(text = "•", color = ReUseTextMuted)

                        Text(
                            text = "📍 ${product.location}",
                            fontSize = 12.sp,
                            color = ReUseTextSecondary
                        )
                    }

                    if (product.brand != null || product.model != null || product.subcategory != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            product.brand?.let { b ->
                                Surface(
                                    color = Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Brand: $b",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ReUseTextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            product.model?.let { m ->
                                Surface(
                                    color = Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Model: $m",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ReUseTextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            product.subcategory?.let { sc ->
                                Surface(
                                    color = Color(0xFFEFF6FF),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = sc,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF2563EB),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Condition Score Bar
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Condition Score",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ReUseTextPrimary
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${product.conditionScore}/100",
                                        color = Color(0xFF1B5E20),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = product.conditionGrade,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // AI Condition Report Card (from Figma)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ReUseAIPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI Condition Report",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary
                                )
                            }
                            Text(
                                text = "Lihat Detail",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ReUseGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ConditionReportRow(label = "Overall Condition", value = product.overallCondition, isGood = true)
                        if (!product.batteryHealth.isNullOrBlank()) {
                            ConditionReportRow(label = "Battery", value = product.batteryHealth, isGood = true)
                        }
                        if (!product.screenCondition.isNullOrBlank()) {
                            ConditionReportRow(label = "Screen", value = product.screenCondition, isGood = true)
                        }
                        ConditionReportRow(label = "Body / Fisik", value = product.bodyCondition, isGood = product.conditionScore >= 80)

                        if (product.diagnosticAttributes.isNotEmpty()) {
                            product.diagnosticAttributes.forEach { (key, value) ->
                                ConditionReportRow(label = key, value = value, isGood = true)
                            }
                        }

                        if (product.defects.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Temuan Cacat / Keausan Terdeteksi AI:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                            product.defects.forEach { defect ->
                                Text(
                                    text = "• $defect",
                                    fontSize = 12.sp,
                                    color = Color(0xFF991B1B),
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        if (product.highlights.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Keunggulan Fisik Terverifikasi:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16A34A)
                            )
                            product.highlights.forEach { hl ->
                                Text(
                                    text = "✓ $hl",
                                    fontSize = 12.sp,
                                    color = Color(0xFF166534),
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        ConditionReportRow(label = "Recommendation", value = product.aiRecommendation, isGood = true)
                    }
                }
            }

            // Seller Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { viewModel.openMerchantChat(product) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "🏪", fontSize = 24.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = product.sellerName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${product.sellerRating} • ${product.sellerActiveTime}",
                                        fontSize = 11.sp,
                                        color = ReUseTextSecondary
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.openMerchantChat(product) },
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ReUseGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ReUseGreenDark),
                            modifier = Modifier.testTag("btn_chat_seller")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Chat,
                                contentDescription = null,
                                tint = ReUseGreenDark,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat", fontSize = 12.sp, color = ReUseGreenDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Product Description
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Deskripsi Produk",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = product.description,
                            fontSize = 13.sp,
                            color = ReUseTextSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Safe Transaction Guarantee Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Garansi ReUse 7 Hari Uang Kembali",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                            Text(
                                text = "Dana aman di sistem Escrow ReUse hingga kamu memastikan barang sesuai dengan AI Condition Report.",
                                fontSize = 11.sp,
                                color = Color(0xFF15803D),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Direct Checkout Bottom Sheet / Dialog
    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = {
                Text(
                    text = "Konfirmasi Pembelian",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = product.formattedPrice,
                        fontWeight = FontWeight.Bold,
                        color = ReUsePrimary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("🛡️ Perlindungan Escrow Aktif", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Penjual baru menerima dana setelah barang kamu terima & verifikasi.", fontSize = 11.sp, color = ReUseTextSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCheckoutDialog = false
                        viewModel.addToCart(product)
                        viewModel.navigateTo(AppScreen.CART)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                ) {
                    Text("Lanjut ke Keranjang & Bayar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text("Batal", color = ReUseTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ConditionReportRow(
    label: String,
    value: String,
    isGood: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f, fill = false),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isGood) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = if (isGood) Color(0xFF16A34A) else Color(0xFFF59E0B),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                color = ReUseTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ReUseTextPrimary,
            modifier = Modifier.weight(1f, fill = false),
            softWrap = true
        )
    }
}
