package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocalOffer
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MerchantChatMessage
import com.example.model.MerchantChatThread
import com.example.model.Product
import com.example.model.SenderType
import com.example.ui.components.AIConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantChatScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateBack()
    }

    val uiState = viewModel.uiState.collectAsState().value
    val activeSeller = uiState.activeChatSeller
    val activeThread = activeSeller?.let { uiState.merchantChats[it] }

    if (activeThread == null) {
        MerchantChatInboxScreen(viewModel = viewModel, modifier = modifier)
        return
    }

    var inputText by remember { mutableStateOf("") }
    var showNegoDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(activeThread.messages.size, uiState.isMerchantTyping) {
        if (activeThread.messages.isNotEmpty()) {
            listState.animateScrollToItem(activeThread.messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "🏪", fontSize = 20.sp)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(ReUseGreen, CircleShape)
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeThread.sellerName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Merchant",
                                    tint = ReUseAccentBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${activeThread.sellerRating} • Online",
                                    fontSize = 11.sp,
                                    color = ReUseGreenDark,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_merchant_chat")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.openChatInbox() },
                        modifier = Modifier.testTag("btn_all_chats")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Forum,
                            contentDescription = "Semua Chat",
                            tint = ReUseTextSecondary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        modifier = Modifier.testTag("btn_cart_merchant_chat")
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
                                tint = ReUseTextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReUseSurface)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ReUseSurface)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                val quickReplies = listOf(
                    "Apakah barang ini masih ada?",
                    "Bisa kurang harganya kak?",
                    "Apa ada goresan di bagian layar?",
                    "Bagaimana kondisi baterainya?",
                    "Bagaimana cara checkout?",
                    "Bisa kirim hari ini?",
                    "Minta nomor WhatsApp ya kak"
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ReUseGreenLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, ReUseGreen),
                            modifier = Modifier
                                .clickable { showNegoDialog = true }
                                .testTag("chip_nego_harga")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalOffer,
                                    contentDescription = null,
                                    tint = ReUseGreenDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Tawar Harga",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseGreenDark
                                )
                            }
                        }
                    }

                    items(quickReplies) { reply ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.clickable {
                                viewModel.sendMerchantMessage(reply)
                            }
                        ) {
                            Text(
                                text = reply,
                                fontSize = 12.sp,
                                color = ReUseTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "Tulis pesan ke ${activeThread.sellerName}...",
                                fontSize = 13.sp,
                                color = ReUseTextMuted,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_merchant_chat"),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = ReUseGreenDark,
                            unfocusedBorderColor = ReUseCardBorder
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendMerchantMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(ReUseGreenDark, CircleShape)
                            .testTag("btn_send_merchant_chat")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim Pesan",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding)
        ) {
            // Pinned Product Context Card at the top of the chat
            PinnedProductChatBanner(
                product = activeThread.product,
                onProductClick = { viewModel.openProductDetail(activeThread.product) },
                onNegoClick = { showNegoDialog = true },
                onAddToCartClick = { viewModel.addToCart(activeThread.product) }
            )

            // Escrow Safety Notice
            Surface(
                color = Color(0xFFF0FDF4),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Selalu bertransaksi di dalam aplikasi ReUse agar dilindungi Garansi Escrow 7 Hari.",
                        fontSize = 11.sp,
                        color = Color(0xFF166534)
                    )
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pending Seller Question Notification Card
                if (activeThread.pendingSellerQuestion != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDD6FE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = Color(0xFF7C3AED),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Pertanyaan Menunggu Penjual",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6D28D9)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "\"${activeThread.pendingSellerQuestion}\"",
                                    fontSize = 12.sp,
                                    color = ReUseTextPrimary,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Penjual dinotifikasi untuk merespons",
                                        fontSize = 11.sp,
                                        color = ReUseTextMuted
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.simulateSellerDirectAnswer("Halo kak! Saya penjual dari ${activeThread.sellerName}. Mengenai pertanyaan kakak, saya pastikan barang aman sesuai dengan foto dan AI Condition Report ya kak. Siap dikirim hari ini!")
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF7C3AED))
                                    ) {
                                        Text(
                                            text = "Simulasi Balasan Seller",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF6D28D9)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(activeThread.messages, key = { it.id }) { msg ->
                    MerchantChatBubble(
                        message = msg,
                        sellerName = activeThread.sellerName,
                        onCheckoutOffer = { offerAmount ->
                            viewModel.acceptOfferAndCheckout(activeThread.product, offerAmount)
                        }
                    )
                }

                if (uiState.isMerchantTyping) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.White, RoundedCornerShape(16.dp))
                                .border(1.dp, ReUseCardBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = ReUseGreenDark,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${activeThread.sellerName} sedang mengetik...",
                                fontSize = 12.sp,
                                color = ReUseTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNegoDialog) {
        NegotiatePriceDialog(
            product = activeThread.product,
            onDismiss = { showNegoDialog = false },
            onSubmitOffer = { offerPrice ->
                showNegoDialog = false
                viewModel.sendMerchantOffer(offerPrice)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MerchantChatInboxScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val threads = uiState.merchantChats.values.toList()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Chat Merchant (${threads.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_chat_inbox")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReUseSurface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(threads, key = { it.sellerName }) { thread ->
                val lastMessage = thread.messages.lastOrNull()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openMerchantChat(thread.product) }
                        .testTag("chat_thread_${thread.sellerName}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE2E8F0),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "🏪", fontSize = 24.sp)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(ReUseGreen, CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = thread.sellerName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary
                                )
                                Text(
                                    text = lastMessage?.timestamp ?: "Baru saja",
                                    fontSize = 11.sp,
                                    color = ReUseTextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "Produk: ${thread.product.name}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ReUseGreenDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = lastMessage?.text ?: "Ketuk untuk mulai chat dengan penjual",
                                fontSize = 13.sp,
                                color = ReUseTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinnedProductChatBanner(
    product: Product,
    onProductClick: () -> Unit,
    onNegoClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    Surface(
        color = ReUseSurface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onProductClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.size(54.dp)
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
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (product.category) {
                                "Elektronik" -> "💻"
                                "Fashion" -> "👕"
                                "Furniture" -> "🪑"
                                else -> "📦"
                            },
                            fontSize = 26.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.formattedPrice,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ReUsePrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                AIConditionBadge(conditionScore = product.conditionScore, showScoreOnly = false)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onNegoClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseGreen),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("btn_banner_nego")
                ) {
                    Text("Tawar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ReUseGreenDark)
                }

                Button(
                    onClick = onAddToCartClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("btn_banner_cart")
                ) {
                    Text("+ Keranjang", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun MerchantChatBubble(
    message: MerchantChatMessage,
    sellerName: String,
    onCheckoutOffer: (Long) -> Unit
) {
    if (message.senderType == SenderType.SYSTEM_NOTIFICATION || message.isOffPlatformWarning) {
        // Distinct System Notification Card for safety warnings & policy alerts
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFEF4444)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = "Peringatan",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFDC2626)
                        ) {
                            Text(
                                text = "System Notification",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Deteksi Keamanan ReUse",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.text,
                        fontSize = 12.sp,
                        color = Color(0xFF7F1D1D),
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
    ) {
        if (!message.isFromUser) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            ) {
                when (message.senderType) {
                    SenderType.REUSE_ASSISTANT -> {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF7C3AED).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, Color(0xFF7C3AED))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("✨ ", fontSize = 9.sp)
                                Text(
                                    text = "Reuse Assistant",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6D28D9)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Asisten Resmi Terverifikasi",
                            fontSize = 10.sp,
                            color = ReUseTextMuted
                        )
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = ReUseGreenLight,
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, ReUseGreen)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("🏪 ", fontSize = 9.sp)
                                Text(
                                    text = "Seller",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseGreenDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sellerName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReUseTextPrimary
                        )
                    }
                }
            }
        }

        if (message.offerPrice != null) {
            val formattedOffer = "Rp" + String.format("%,d", message.offerPrice).replace(',', '.')
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (message.isFromUser) Color(0xFFECFDF5) else ReUseSurface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (message.offerStatus == "Diterima") ReUseGreen else Color(0xFFCBD5E1)
                ),
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = ReUseGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (message.isFromUser) "Penawaran Harga Kamu" else "Respon Penawaran Harga",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseGreenDark
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = formattedOffer,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReUsePrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = message.text,
                        fontSize = 13.sp,
                        color = ReUseTextSecondary,
                        lineHeight = 18.sp
                    )

                    if (!message.isFromUser && message.offerStatus == "Diterima") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onCheckoutOffer(message.offerPrice) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Checkout Harga Nego",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        } else {
            val isAssistant = message.senderType == SenderType.REUSE_ASSISTANT
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                    bottomEnd = if (message.isFromUser) 4.dp else 16.dp
                ),
                color = when {
                    message.isFromUser -> ReUsePrimary
                    isAssistant -> Color(0xFFFBF8FF)
                    else -> ReUseSurface
                },
                shadowElevation = if (message.isFromUser) 0.dp else 1.dp,
                border = when {
                    message.isFromUser -> null
                    isAssistant -> androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDD6FE))
                    else -> androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                },
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = if (message.isFromUser) Color.White else ReUseTextPrimary,
                        lineHeight = 20.sp
                    )

                    if (message.isSellerPendingConfirmation) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                color = Color(0xFF6D28D9),
                                strokeWidth = 1.5.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Menunggu konfirmasi penjual...",
                                fontSize = 10.sp,
                                color = Color(0xFF6D28D9),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = message.timestamp,
            fontSize = 10.sp,
            color = ReUseTextMuted,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun NegotiatePriceDialog(
    product: Product,
    onDismiss: () -> Unit,
    onSubmitOffer: (Long) -> Unit
) {
    val suggested90 = (product.price * 0.90).toLong()
    val suggested85 = (product.price * 0.85).toLong()
    var customPriceText by remember { mutableStateOf(suggested90.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalOffer,
                    contentDescription = null,
                    tint = ReUseGreenDark
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tawar Harga Merchant",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ReUseTextPrimary
                )
                Text(
                    text = "Harga Awal: ${product.formattedPrice}",
                    fontSize = 13.sp,
                    color = ReUseTextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Pilih nominal tawaran cepat:",
                    fontSize = 12.sp,
                    color = ReUseTextMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val fmt90 = "Rp" + String.format("%,d", suggested90).replace(',', '.')
                    val fmt85 = "Rp" + String.format("%,d", suggested85).replace(',', '.')

                    OutlinedButton(
                        onClick = { customPriceText = suggested90.toString() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text("Nego 10%\n$fmt90", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { customPriceText = suggested85.toString() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text("Nego 15%\n$fmt85", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customPriceText,
                    onValueChange = { value ->
                        customPriceText = value.filter { it.isDigit() }
                    },
                    label = { Text("Masukkan Harga Tawaran (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_offer_price")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = customPriceText.toLongOrNull()
                    if (price != null && price > 0) {
                        onSubmitOffer(price)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                modifier = Modifier.testTag("btn_submit_offer")
            ) {
                Text("Kirim Tawaran", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = ReUseTextSecondary)
            }
        }
    )
}
