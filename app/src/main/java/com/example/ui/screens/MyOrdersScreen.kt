package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.AIConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateBack()
    }

    val uiState = viewModel.uiState.collectAsState().value
    val selectedStatus = uiState.selectedOrderStatus
    val isHistoryMode = uiState.isOrderHistoryMode

    // Filter orders
    val filteredOrders = if (isHistoryMode) {
        uiState.orders.filter { it.status == OrderStatus.SELESAI || it.status == OrderStatus.DIBATALKAN }
    } else {
        uiState.orders.filter { it.status == selectedStatus }
    }

    var orderToPay by remember { mutableStateOf<Order?>(null) }
    var orderToCancel by remember { mutableStateOf<Order?>(null) }
    var orderToReview by remember { mutableStateOf<Order?>(null) }
    var orderToTrack by remember { mutableStateOf<Order?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isHistoryMode) "Riwayat Pesanan" else "Pesanan Saya",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_orders")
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
                        onClick = { viewModel.navigateTo(AppScreen.CART) },
                        modifier = Modifier.testTag("btn_cart_from_orders")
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding)
        ) {
            // Horizontal Status Tabs
            Surface(
                color = ReUseSurface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusList = listOf(
                        OrderStatus.BELUM_BAYAR,
                        OrderStatus.DIKEMAS,
                        OrderStatus.DIKIRIM,
                        OrderStatus.SELESAI
                    )

                    items(statusList) { status ->
                        val isSelected = !isHistoryMode && selectedStatus == status
                        val count = uiState.orders.count { it.status == status }

                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectOrderStatus(status) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = status.tabTitle,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (count > 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = if (isSelected) Color.White else ReUseGreenLight,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) ReUseGreenDark else Color(0xFF166534),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ReUseGreenDark,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF1F5F9),
                                labelColor = ReUseTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) ReUseGreenDark else ReUseCardBorder
                            ),
                            modifier = Modifier.testTag("tab_order_${status.name}")
                        )
                    }
                }
            }

            // Escrow Buyer Protection Reminder Banner
            Surface(
                color = Color(0xFFF0FDF4),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Dana aman di ReUse Escrow hingga kamu konfirmasi barang sesuai AI Condition Report.",
                        fontSize = 11.sp,
                        color = Color(0xFF166534),
                        lineHeight = 15.sp
                    )
                }
            }

            // Body: Loading, Error, Empty State, or Orders List
            when {
                uiState.isOrdersLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = ReUseGreenDark,
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Memuat pesanan...",
                                fontSize = 13.sp,
                                color = ReUseTextSecondary
                            )
                        }
                    }
                }

                uiState.ordersError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Pesanan tidak dapat dimuat.",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.ordersError ?: "Terjadi kesalahan jaringan",
                                fontSize = 12.sp,
                                color = ReUseTextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.retryLoadOrders() },
                                colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary)
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                filteredOrders.isEmpty() -> {
                    OrderEmptyState(
                        status = selectedStatus,
                        isHistoryMode = isHistoryMode,
                        onExploreClick = { viewModel.navigateTo(AppScreen.EXPLORE) }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredOrders, key = { it.id }) { order ->
                            OrderCard(
                                order = order,
                                onClick = { viewModel.openOrderDetail(order) },
                                onPayClick = { orderToPay = order },
                                onCancelClick = { orderToCancel = order },
                                onTrackClick = { orderToTrack = order },
                                onConfirmReceivedClick = { viewModel.confirmOrderReceived(order.id) },
                                onReviewClick = { orderToReview = order },
                                onChatSellerClick = {
                                    order.primaryProduct?.let { prod ->
                                        viewModel.openMerchantChat(prod)
                                    } ?: viewModel.openChatInbox()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal: Pay Order Dialog
    orderToPay?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToPay = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Payment, contentDescription = null, tint = ReUseGreenDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bayar Pesanan #${order.id}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Total Pembayaran: ${order.formattedTotal}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReUsePrimary
                    )
                    Text(
                        text = "Metode Pembayaran: ${order.paymentMethod}",
                        fontSize = 13.sp,
                        color = ReUseTextSecondary
                    )
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("🛡️ Dilindungi ReUse Escrow", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                            Text("Dana kamu aman & baru diteruskan ke penjual setelah kamu menerima barang.", fontSize = 11.sp, color = Color(0xFF15803D))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        orderToPay = null
                        viewModel.payOrder(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                ) {
                    Text("Konfirmasi & Bayar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderToPay = null }) {
                    Text("Batal", color = ReUseTextSecondary)
                }
            }
        )
    }

    // Modal: Cancel Order Dialog
    orderToCancel?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToCancel = null },
            title = { Text("Batalkan Pesanan #${order.id}?", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Text("Apakah kamu yakin ingin membatalkan pesanan ini? Pesanan yang belum dibayar dapat dibatalkan sewaktu-waktu.", fontSize = 13.sp, color = ReUseTextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        orderToCancel = null
                        viewModel.cancelOrder(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Ya, Batalkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderToCancel = null }) {
                    Text("Kembali")
                }
            }
        )
    }

    // Modal: Order Tracking Dialog
    orderToTrack?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToTrack = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = ReUseAccentBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lacak Pengiriman", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Pesanan #${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ReUsePrimary)
                    Text("Ekspedisi: ${order.shippingProvider ?: "JNE Regular"}", fontSize = 12.sp, color = ReUseTextSecondary)
                    Text("No. Resi: ${order.trackingNumber ?: "JP123456789"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseGreenDark)
                    Text("Estimasi Tiba: ${order.estimatedDelivery ?: "Besok, 08 Okt 2026"}", fontSize = 12.sp, color = ReUseTextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = ReUseCardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Status Perjalanan:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TrackingCheckpointRow(
                            time = "06 Okt 08:30",
                            desc = "Paket sedang dibawa kurir menuju alamat penerima",
                            isLatest = true
                        )
                        TrackingCheckpointRow(
                            time = "05 Okt 21:15",
                            desc = "Paket tiba di Sorting Hub Jakarta Selatan",
                            isLatest = false
                        )
                        TrackingCheckpointRow(
                            time = "05 Okt 18:00",
                            desc = "Paket telah diserahkan oleh penjual (${order.sellerName}) ke kurir",
                            isLatest = false
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { orderToTrack = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary)
                ) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }

    // Modal: Review Order Dialog
    orderToReview?.let { order ->
        var selectedStars by remember { mutableIntStateOf(5) }
        var reviewText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { orderToReview = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⭐", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Beri Ulasan Barang", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = order.primaryProduct?.name ?: "Barang Bekas",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = "Bagikan pengalaman kondisi barang & AI Quality Report (+10 Poin ReUse!)",
                        fontSize = 11.sp,
                        color = ReUseTextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Star Rating selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { selectedStars = star }) {
                                Icon(
                                    imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star Bintang",
                                    tint = if (star <= selectedStars) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Tulis ulasanmu...") },
                        placeholder = { Text("Barang sangat mulus sesuai AI Report...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        val comment = if (reviewText.isNotBlank()) reviewText else "Barang sangat sesuai dengan AI Condition Report!"
                        orderToReview = null
                        viewModel.submitOrderReview(id, selectedStars, comment)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                ) {
                    Text("Kirim Ulasan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderToReview = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    onPayClick: () -> Unit,
    onCancelClick: () -> Unit,
    onTrackClick: () -> Unit,
    onConfirmReceivedClick: () -> Unit,
    onReviewClick: () -> Unit,
    onChatSellerClick: () -> Unit
) {
    val primaryProduct = order.primaryProduct

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Store Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "🏪", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = order.sellerName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Status Badge
                OrderStatusPill(status = order.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Order ID & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "No. Pesanan: #${order.id}",
                    fontSize = 11.sp,
                    color = ReUseTextMuted
                )
                Text(
                    text = order.orderDate,
                    fontSize = 11.sp,
                    color = ReUseTextMuted
                )
            }

            Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))

            // Product Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Product Image
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(64.dp)
                ) {
                    if (primaryProduct?.imageResId != null) {
                        Image(
                            painter = painterResource(id = primaryProduct.imageResId),
                            contentDescription = primaryProduct.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when (primaryProduct?.category) {
                                    "Elektronik" -> "💻"
                                    "Fashion" -> "👕"
                                    "Furniture" -> "🪑"
                                    else -> "📦"
                                },
                                fontSize = 28.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = primaryProduct?.name ?: "Barang Bekas",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${order.totalItemCount} barang x ${primaryProduct?.formattedPrice ?: order.formattedTotal}",
                        fontSize = 12.sp,
                        color = ReUseTextSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    primaryProduct?.let {
                        AIConditionBadge(conditionScore = it.conditionScore, showScoreOnly = true)
                    }
                }
            }

            // Shipping / Tracking info if in delivery
            if (order.status == OrderStatus.DIKIRIM && order.trackingNumber != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${order.shippingProvider ?: "JNE"} • Resi: ${order.trackingNumber}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF166534)
                        )
                    }
                }
            }

            Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))

            // Total Payment & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Total Belanja", fontSize = 11.sp, color = ReUseTextSecondary)
                    Text(
                        text = order.formattedTotal,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ReUsePrimary
                    )
                }

                // Dynamic Action Buttons based on order status
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (order.status) {
                        OrderStatus.BELUM_BAYAR -> {
                            OutlinedButton(
                                onClick = onCancelClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Batalkan", fontSize = 11.sp, color = ReUseTextSecondary)
                            }

                            Button(
                                onClick = onPayClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Bayar Sekarang", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        OrderStatus.DIKEMAS -> {
                            OutlinedButton(
                                onClick = onChatSellerClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Chat Penjual", fontSize = 11.sp, color = ReUseGreenDark, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = onClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Lihat Detail", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        OrderStatus.DIKIRIM -> {
                            OutlinedButton(
                                onClick = onTrackClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Lacak Pesanan", fontSize = 11.sp, color = ReUseAccentBlue, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onConfirmReceivedClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Selesai & Terima", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        OrderStatus.SELESAI -> {
                            if (order.reviewRating == null) {
                                OutlinedButton(
                                    onClick = onReviewClick,
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("⭐ Beri Ulasan", fontSize = 11.sp, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = onClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Lihat Detail", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        OrderStatus.DIBATALKAN -> {
                            Button(
                                onClick = onClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Lihat Detail", fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderStatusPill(status: OrderStatus) {
    val (bg, textColor, text) = when (status) {
        OrderStatus.BELUM_BAYAR -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "Menunggu Bayar")
        OrderStatus.DIKEMAS -> Triple(Color(0xFFE0F2FE), Color(0xFF0369A1), "Sedang Dikemas")
        OrderStatus.DIKIRIM -> Triple(Color(0xFFEDE9FE), Color(0xFF6D28D9), "Sedang Dikirim")
        OrderStatus.SELESAI -> Triple(Color(0xFFDCFCE7), Color(0xFF166534), "Pesanan Selesai")
        OrderStatus.DIBATALKAN -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), "Dibatalkan")
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun OrderEmptyState(
    status: OrderStatus,
    isHistoryMode: Boolean,
    onExploreClick: () -> Unit
) {
    val (icon, title, desc, btnText) = when {
        isHistoryMode -> listOf(
            "📜",
            "Belum Ada Riwayat Pesanan",
            "Riwayat belanja barang bekasmu akan tersimpan rapi di sini.",
            "Mulai Belanja"
        )
        status == OrderStatus.BELUM_BAYAR -> listOf(
            "💳",
            "Belum Ada Pesanan",
            "Pesanan yang menunggu pembayaran akan muncul di sini.",
            "Mulai Belanja"
        )
        status == OrderStatus.DIKEMAS -> listOf(
            "📦",
            "Belum Ada Pesanan yang Dikemas",
            "Pesanan yang sedang diproses penjual akan muncul di sini.",
            "Explore REUSE"
        )
        status == OrderStatus.DIKIRIM -> listOf(
            "🚚",
            "Belum Ada Pesanan yang Dikirim",
            "Pesanan yang sedang dalam perjalanan akan muncul di sini.",
            "Explore REUSE"
        )
        else -> listOf(
            "✅",
            "Belum Ada Pesanan Selesai",
            "Pesanan yang telah selesai akan muncul di sini.",
            "Explore REUSE"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFF1F5F9),
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = icon, fontSize = 38.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ReUseTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = desc,
                fontSize = 13.sp,
                color = ReUseTextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onExploreClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
            ) {
                Text(btnText, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun TrackingCheckpointRow(
    time: String,
    desc: String,
    isLatest: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isLatest) ReUseGreenDark else Color(0xFF94A3B8))
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(26.dp)
                    .background(Color(0xFFCBD5E1))
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = time,
                fontSize = 11.sp,
                fontWeight = if (isLatest) FontWeight.Bold else FontWeight.Normal,
                color = if (isLatest) ReUseGreenDark else ReUseTextMuted
            )
            Text(
                text = desc,
                fontSize = 12.sp,
                fontWeight = if (isLatest) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isLatest) ReUseTextPrimary else ReUseTextSecondary
            )
        }
    }
}

