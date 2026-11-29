package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import com.example.model.OrderTimelineStep
import com.example.ui.components.AIConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateBack()
    }

    val uiState = viewModel.uiState.collectAsState().value
    val order = uiState.selectedOrder

    if (order == null) {
        Box(
            modifier = modifier.fillMaxSize().background(ReUseBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pesanan tidak ditemukan", color = ReUseTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { viewModel.navigateBack() }) {
                    Text("Kembali")
                }
            }
        }
        return
    }

    var showPayDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showTrackingModal by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Detail Pesanan",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = "Order #${order.id}",
                            fontSize = 12.sp,
                            color = ReUseTextMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_order_detail")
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
        },
        bottomBar = {
            Surface(
                color = ReUseSurface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (order.status) {
                        OrderStatus.BELUM_BAYAR -> {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Batalkan Pesanan", color = ReUseTextSecondary, fontSize = 13.sp)
                            }

                            Button(
                                onClick = { showPayDialog = true },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                            ) {
                                Text("Bayar Sekarang", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            }
                        }

                        OrderStatus.DIKEMAS -> {
                            OutlinedButton(
                                onClick = {
                                    order.primaryProduct?.let { prod ->
                                        viewModel.openMerchantChat(prod)
                                    } ?: viewModel.openChatInbox()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = ReUseGreenDark, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Chat Penjual (${order.sellerName})", color = ReUseGreenDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }

                        OrderStatus.DIKIRIM -> {
                            OutlinedButton(
                                onClick = { showTrackingModal = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Lacak Pesanan", color = ReUseAccentBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Button(
                                onClick = { viewModel.confirmOrderReceived(order.id) },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                            ) {
                                Text("Selesai & Terima", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            }
                        }

                        OrderStatus.SELESAI -> {
                            if (order.reviewRating == null) {
                                OutlinedButton(
                                    onClick = { showReviewDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFF59E0B))
                                ) {
                                    Text("⭐ Beri Ulasan", color = Color(0xFFB45309), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    order.primaryProduct?.let { prod ->
                                        viewModel.openProductDetail(prod)
                                    } ?: viewModel.navigateTo(AppScreen.EXPLORE)
                                },
                                modifier = Modifier
                                    .weight(if (order.reviewRating == null) 1f else 1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary)
                            ) {
                                Text("Beli Lagi", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            }
                        }

                        OrderStatus.DIBATALKAN -> {
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.EXPLORE) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary)
                            ) {
                                Text("Cari Barang Serupa", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Order Status Banner Card
            item {
                StatusBannerCard(status = order.status, orderDate = order.orderDate)
            }

            // Escrow Protection Card
            item {
                EscrowGuaranteeCard()
            }

            // Seller Card + Chat Button
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ReUseGreenLight,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🏪", fontSize = 20.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = order.sellerName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${order.sellerRating} • ${order.sellerLocation}", fontSize = 11.sp, color = ReUseTextSecondary)
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                order.primaryProduct?.let { prod ->
                                    viewModel.openMerchantChat(prod)
                                } ?: viewModel.openChatInbox()
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = ReUseGreenDark, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat Penjual", fontSize = 12.sp, color = ReUseGreenDark, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Ordered Products List Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Rincian Barang (${order.totalItemCount})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        order.items.forEachIndexed { index, item ->
                            val product = item.product
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.openProductDetail(product) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.size(68.dp)
                                ) {
                                    if (product.imageResId != null) {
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
                                                fontSize = 28.sp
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
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${item.quantity} x ${item.formattedPrice}",
                                        fontSize = 12.sp,
                                        color = ReUseTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AIConditionBadge(conditionScore = product.conditionScore, showScoreOnly = true)
                                }

                                Text(
                                    text = item.formattedSubtotal,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUsePrimary
                                )
                            }

                            if (index < order.items.size - 1) {
                                Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))
                            }
                        }
                    }
                }
            }

            // Delivery & Recipient Information
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = ReUseGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Informasi Pengiriman",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${order.recipientName} (${order.recipientPhone})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReUseTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = order.deliveryAddress,
                            fontSize = 12.sp,
                            color = ReUseTextSecondary,
                            lineHeight = 16.sp
                        )

                        if (order.shippingProvider != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Jasa Ekspedisi", fontSize = 11.sp, color = ReUseTextMuted)
                                    Text(order.shippingProvider, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                }
                                if (order.trackingNumber != null) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("No. Resi", fontSize = 11.sp, color = ReUseTextMuted)
                                        Text(order.trackingNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ReUseGreenDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Order Timeline (Progress Status Lifecycle)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = ReUseGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Status & Perjalanan Pesanan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val timelineSteps = if (order.timeline.isNotEmpty()) {
                            order.timeline
                        } else {
                            getDefaultTimeline(order.status, order.orderDate)
                        }

                        timelineSteps.forEachIndexed { index, step ->
                            val isLast = index == timelineSteps.size - 1
                            TimelineStepItem(step = step, isLast = isLast)
                        }
                    }
                }
            }

            // Payment Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Rincian Pembayaran",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        SummaryRow("Subtotal Produk", order.formattedSubtotal)
                        SummaryRow("Ongkos Kirim", order.formattedShipping)
                        SummaryRow("Biaya Jaminan Escrow", order.formattedEscrowFee)
                        if (order.voucherDiscount > 0) {
                            SummaryRow("Diskon Voucher", order.formattedVoucherDiscount, isHighlightGreen = true)
                        }

                        Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Pembayaran",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextPrimary
                            )
                            Text(
                                text = order.formattedTotal,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ReUseGreenDark
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Metode Pembayaran", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text(order.paymentMethod, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Status Pembayaran", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text(order.paymentStatus, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (order.status == OrderStatus.BELUM_BAYAR) Color(0xFFD97706) else Color(0xFF166534))
                        }
                    }
                }
            }

            // User Review Display (if reviewed)
            if (order.reviewRating != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ulasan Kamu", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                Row {
                                    repeat(order.reviewRating) {
                                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"${order.reviewComment ?: "Barang sangat sesuai dengan AI Condition Report!"}\"",
                                fontSize = 12.sp,
                                color = Color(0xFF78350F),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    // Modal: Pay Order Dialog
    if (showPayDialog) {
        AlertDialog(
            onDismissRequest = { showPayDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Payment, contentDescription = null, tint = ReUseGreenDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bayar Pesanan #${order.id}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total Pembayaran: ${order.formattedTotal}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ReUsePrimary)
                    Text("Metode Pembayaran: ${order.paymentMethod}", fontSize = 13.sp, color = ReUseTextSecondary)
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("🛡️ Dilindungi ReUse Escrow", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                            Text("Dana kamu aman di rekening bersama ReUse & baru dicairkan ke penjual setelah barang tiba.", fontSize = 11.sp, color = Color(0xFF15803D))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        showPayDialog = false
                        viewModel.payOrder(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                ) {
                    Text("Konfirmasi & Bayar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPayDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Modal: Cancel Order Dialog
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Batalkan Pesanan #${order.id}?", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Text("Apakah kamu yakin ingin membatalkan pesanan ini? Kamu dapat memesan kembali kapan saja.", fontSize = 13.sp, color = ReUseTextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        showCancelDialog = false
                        viewModel.cancelOrder(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Ya, Batalkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Kembali")
                }
            }
        )
    }

    // Modal: Tracking Modal
    if (showTrackingModal) {
        AlertDialog(
            onDismissRequest = { showTrackingModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = ReUseAccentBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lacak Pengiriman", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("No. Pesanan: #${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ReUsePrimary)
                    Text("Ekspedisi: ${order.shippingProvider ?: "JNE Regular"}", fontSize = 12.sp, color = ReUseTextSecondary)
                    Text("No. Resi: ${order.trackingNumber ?: "JP123456789"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseGreenDark)
                    Text("Estimasi Tiba: ${order.estimatedDelivery ?: "Besok"}", fontSize = 12.sp, color = ReUseTextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = ReUseCardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Status Perjalanan:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TrackingRow("06 Okt 08:30", "Paket sedang dibawa kurir menuju alamat penerima", isLatest = true)
                        TrackingRow("05 Okt 21:15", "Paket tiba di Sorting Hub Jakarta Selatan", isLatest = false)
                        TrackingRow("05 Okt 18:00", "Paket telah diserahkan oleh penjual (${order.sellerName}) ke kurir", isLatest = false)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTrackingModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary)
                ) {
                    Text("Tutup", color = Color.White)
                }
            }
        )
    }

    // Modal: Review Dialog
    if (showReviewDialog) {
        var stars by remember { mutableIntStateOf(5) }
        var reviewText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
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
                        text = "Bagikan pengalamanmu berbelanja di ReUse (+10 Poin ReUse!)",
                        fontSize = 11.sp,
                        color = ReUseTextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { stars = star }) {
                                Icon(
                                    imageVector = if (star <= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star Bintang",
                                    tint = if (star <= stars) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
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
                        placeholder = { Text("Kondisi sangat mulus sesuai AI Report...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = order.id
                        val comment = if (reviewText.isNotBlank()) reviewText else "Barang sangat memuaskan dan sesuai AI Report!"
                        showReviewDialog = false
                        viewModel.submitOrderReview(id, stars, comment)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ReUseGreenDark)
                ) {
                    Text("Kirim Ulasan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun StatusBannerCard(status: OrderStatus, orderDate: String) {
    val bgColor = when (status) {
        OrderStatus.BELUM_BAYAR -> Color(0xFFFFFBEB)
        OrderStatus.DIKEMAS -> Color(0xFFF0FDF4)
        OrderStatus.DIKIRIM -> Color(0xFFF5F3FF)
        OrderStatus.SELESAI -> Color(0xFFDCFCE7)
        OrderStatus.DIBATALKAN -> Color(0xFFFEF2F2)
    }
    val icon = when (status) {
        OrderStatus.BELUM_BAYAR -> "⏳"
        OrderStatus.DIKEMAS -> "📦"
        OrderStatus.DIKIRIM -> "🚚"
        OrderStatus.SELESAI -> "✅"
        OrderStatus.DIBATALKAN -> "❌"
    }
    val title = when (status) {
        OrderStatus.BELUM_BAYAR -> "● Menunggu Pembayaran"
        OrderStatus.DIKEMAS -> "● Sedang Dikemas"
        OrderStatus.DIKIRIM -> "● Sedang Dikirim"
        OrderStatus.SELESAI -> "✓ Pesanan Selesai"
        OrderStatus.DIBATALKAN -> "✕ Pesanan Dibatalkan"
    }
    val subtitle = when (status) {
        OrderStatus.BELUM_BAYAR -> "Selesaikan pembayaran dalam 24 jam untuk memproses pesanan"
        OrderStatus.DIKEMAS -> "Penjual sedang menyiapkan barang & kemasan pelindung"
        OrderStatus.DIKIRIM -> "Paket sedang dalam perjalanan menuju alamat tujuanmu"
        OrderStatus.SELESAI -> "Barang telah diterima pembeli & dana Escrow diteruskan ke penjual"
        OrderStatus.DIBATALKAN -> "Pesanan telah dibatalkan oleh pembeli"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = ReUseTextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun EscrowGuaranteeCard() {
    Surface(
        color = Color(0xFFF0FDF4),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = Color(0xFF16A34A),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Jaminan ReUse Escrow & 7 Hari Garansi Uang Kembali",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF166534)
                )
                Text(
                    text = "Dana aman tertahan di Escrow dan hanya dilepas saat barang sudah diterima sesuai laporan AI.",
                    fontSize = 11.sp,
                    color = Color(0xFF15803D),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun TimelineStepItem(step: OrderTimelineStep, isLast: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = when {
                    step.isCompleted -> ReUseGreenDark
                    step.isCurrent -> Color(0xFF0284C7)
                    else -> Color(0xFFCBD5E1)
                },
                modifier = Modifier.size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (step.isCompleted) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    } else if (step.isCurrent) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                    }
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(34.dp)
                        .background(if (step.isCompleted) ReUseGreenDark else Color(0xFFE2E8F0))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = if (!isLast) 12.dp else 0.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = step.title,
                    fontSize = 13.sp,
                    fontWeight = if (step.isCurrent || step.isCompleted) FontWeight.Bold else FontWeight.Medium,
                    color = if (step.isCurrent || step.isCompleted) ReUseTextPrimary else ReUseTextMuted
                )
                Text(
                    text = step.timestamp,
                    fontSize = 10.sp,
                    color = ReUseTextMuted
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = step.description,
                fontSize = 11.sp,
                color = ReUseTextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isHighlightGreen: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = ReUseTextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = if (isHighlightGreen) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlightGreen) ReUseGreenDark else ReUseTextPrimary
        )
    }
}

@Composable
private fun TrackingRow(time: String, desc: String, isLatest: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isLatest) ReUseGreenDark else Color(0xFF94A3B8))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = time, fontSize = 11.sp, fontWeight = if (isLatest) FontWeight.Bold else FontWeight.Normal, color = if (isLatest) ReUseGreenDark else ReUseTextMuted)
            Text(text = desc, fontSize = 12.sp, color = if (isLatest) ReUseTextPrimary else ReUseTextSecondary)
        }
    }
}

private fun getDefaultTimeline(status: OrderStatus, orderDate: String): List<OrderTimelineStep> {
    return when (status) {
        OrderStatus.BELUM_BAYAR -> listOf(
            OrderTimelineStep("Pesanan Dibuat", "Menunggu konfirmasi pembayaran", orderDate, isCompleted = true, isCurrent = true),
            OrderTimelineStep("Pembayaran Berhasil", "Dana diamankan di Escrow", "-", isCompleted = false, isCurrent = false),
            OrderTimelineStep("Sedang Dikemas", "Penjual menyiapkan paket", "-", isCompleted = false, isCurrent = false),
            OrderTimelineStep("Sedang Dikirim", "Kurir membawa barang", "-", isCompleted = false, isCurrent = false),
            OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli", "-", isCompleted = false, isCurrent = false)
        )
        OrderStatus.DIKEMAS -> listOf(
            OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", orderDate, isCompleted = true, isCurrent = false),
            OrderTimelineStep("Pembayaran Berhasil", "Dana diamankan di Escrow ReUse", "Baru saja", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Sedang Dikemas", "Penjual sedang menyiapkan barang", "Baru saja", isCompleted = true, isCurrent = true),
            OrderTimelineStep("Sedang Dikirim", "Kurir membawa barang", "-", isCompleted = false, isCurrent = false),
            OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli", "-", isCompleted = false, isCurrent = false)
        )
        OrderStatus.DIKIRIM -> listOf(
            OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", orderDate, isCompleted = true, isCurrent = false),
            OrderTimelineStep("Pembayaran Berhasil", "Dana diamankan di Escrow", "05 Okt", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Sedang Dikemas", "Barang selesai di-packing", "05 Okt", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Sedang Dikirim", "Kurir sedang mengantar ke alamatmu", "06 Okt", isCompleted = true, isCurrent = true),
            OrderTimelineStep("Pesanan Selesai", "Barang diterima pembeli", "-", isCompleted = false, isCurrent = false)
        )
        OrderStatus.SELESAI -> listOf(
            OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", orderDate, isCompleted = true, isCurrent = false),
            OrderTimelineStep("Pembayaran Berhasil", "Dana diamankan di Escrow", "Lunas", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Sedang Dikemas", "Barang selesai di-packing", "Selesai", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Sedang Dikirim", "Tiba di kota tujuan", "Selesai", isCompleted = true, isCurrent = false),
            OrderTimelineStep("Pesanan Selesai", "Barang diterima & dana Escrow diteruskan ke penjual", "Selesai", isCompleted = true, isCurrent = true)
        )
        OrderStatus.DIBATALKAN -> listOf(
            OrderTimelineStep("Pesanan Dibuat", "Pesanan dibuat", orderDate, isCompleted = true, isCurrent = false),
            OrderTimelineStep("Pesanan Dibatalkan", "Pesanan dibatalkan", "Hari ini", isCompleted = true, isCurrent = true)
        )
    }
}
