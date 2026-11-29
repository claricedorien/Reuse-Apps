package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.model.CartItem
import com.example.ui.components.AIConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value

    val subtotal = uiState.cart.fold(0L) { acc, item -> acc + (item.product.price * item.quantity) }
    val voucherDiscount = uiState.appliedVoucher?.discountAmount ?: 0L
    val serviceFee = if (uiState.cart.isNotEmpty()) 1000L else 0L
    val totalPayment = (subtotal - voucherDiscount + serviceFee).coerceAtLeast(0L)

    val formattedSubtotal = String.format("%,d", subtotal).replace(',', '.')
    val formattedVoucher = String.format("%,d", voucherDiscount).replace(',', '.')
    val formattedTotal = String.format("%,d", totalPayment).replace(',', '.')

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Keranjang Belanja",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_cart")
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
            if (uiState.cart.isNotEmpty()) {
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
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Pembayaran", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text(
                                text = "Rp$formattedTotal",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ReUsePrimary
                            )
                        }

                        Button(
                            onClick = { viewModel.completeCheckout() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_checkout_cart")
                        ) {
                            Text(
                                text = "Bayar Sekarang",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (uiState.cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🛒", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Keranjang Belanja Kosong",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Temukan barang berkualitas hasil verifikasi AI",
                        fontSize = 13.sp,
                        color = ReUseTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.HOME) },
                        colors = ButtonDefaults.buttonColors(containerColor = ReUsePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mulai Belanja")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ReUseBackground)
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Escrow Guarantee Banner
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sistem Escrow Aktif: Pembayaran disimpan aman sampai kamu konfirmasi kondisi barang sesuai.",
                                fontSize = 11.sp,
                                color = Color(0xFF166534),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                // Cart Items List
                items(uiState.cart) { cartItem ->
                    CartItemRow(
                        cartItem = cartItem,
                        onAdd = { viewModel.updateCartQuantity(cartItem.product.id, 1) },
                        onRemove = { viewModel.updateCartQuantity(cartItem.product.id, -1) },
                        onDelete = { viewModel.removeFromCart(cartItem.product.id) }
                    )
                }

                // Voucher Section
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(AppScreen.POINTS_REWARD) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🎟️", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = uiState.appliedVoucher?.title ?: "Gunakan Voucher / Tukar Poin",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ReUseTextPrimary
                                    )
                                    Text(
                                        text = if (uiState.appliedVoucher != null) "Hemat Rp$formattedVoucher" else "Tukar poin ReUse kamu untuk diskon",
                                        fontSize = 11.sp,
                                        color = if (uiState.appliedVoucher != null) Color(0xFF16A34A) else ReUseTextSecondary
                                    )
                                }
                            }
                            Text("Ganti >", fontSize = 12.sp, color = ReUseGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Price Breakdown Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Ringkasan Pembayaran", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal Barang", fontSize = 13.sp, color = ReUseTextSecondary)
                                Text("Rp$formattedSubtotal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            if (voucherDiscount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Diskon Voucher", fontSize = 13.sp, color = Color(0xFF16A34A))
                                    Text("-Rp$formattedVoucher", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Biaya Perlindungan Escrow ReUse", fontSize = 13.sp, color = ReUseTextSecondary)
                                Text("Rp1.000", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Divider(color = ReUseCardBorder, modifier = Modifier.padding(vertical = 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Rp$formattedTotal", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = ReUsePrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    cartItem: CartItem,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.size(64.dp)
            ) {
                if (cartItem.product.imageUri != null) {
                    AsyncImage(
                        model = cartItem.product.imageUri,
                        contentDescription = cartItem.product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (cartItem.product.imageResId != null) {
                    Image(
                        painter = painterResource(id = cartItem.product.imageResId),
                        contentDescription = cartItem.product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (cartItem.product.category) {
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
                    text = cartItem.product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextPrimary,
                    maxLines = 1
                )
                Text(
                    text = cartItem.product.formattedPrice,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUsePrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                AIConditionBadge(conditionScore = cartItem.product.conditionScore, showScoreOnly = true)
            }

            // Quantity Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (cartItem.quantity > 1) Icons.Default.Remove else Icons.Default.DeleteOutline,
                        contentDescription = "Kurang",
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "${cartItem.quantity}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
