package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderStatus
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@Composable
fun ProfileScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ReUseBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Back Button
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { viewModel.navigateBack() },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("btn_back_profile")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ReUseTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Profil Saya",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextPrimary
                )
            }
        }

        // User Profile Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFE2E8F0),
                        border = androidx.compose.foundation.BorderStroke(2.dp, ReUseGreen),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🙋🏻‍♂️", fontSize = 32.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.currentUserName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = uiState.currentUserHandle,
                            fontSize = 12.sp,
                            color = ReUseTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEBF7E7),
                            modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEADERBOARD) }
                        ) {
                            Text(
                                text = "🏆 Rank #12 Leaderboard Donasi >",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Points & Environmental Impact Cards Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.navigateTo(AppScreen.POINTS_REWARD) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ReUse Points", fontSize = 11.sp, color = ReUseTextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format("%,d", uiState.userPoints).replace(',', '.'),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                        Text("Tukar Poin >", fontSize = 10.sp, color = ReUseGreen, fontWeight = FontWeight.SemiBold)
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.navigateTo(AppScreen.DONATION_HUB) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Donasi", fontSize = 11.sp, color = ReUseTextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.totalDonatedItems} Barang",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1)
                        )
                        Text("Berdonasi >", fontSize = 10.sp, color = ReUseAccentBlue, fontWeight = FontWeight.SemiBold)
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("CO₂ Dihemat", fontSize = 11.sp, color = ReUseTextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.co2SavedKg} Kg",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                        Text("Eco Impact", fontSize = 10.sp, color = Color(0xFFD97706), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Pesanan Saya
        item {
            val belumBayarCount = uiState.orders.count { it.status == OrderStatus.BELUM_BAYAR }
            val dikemasCount = uiState.orders.count { it.status == OrderStatus.DIKEMAS }
            val dikirimCount = uiState.orders.count { it.status == OrderStatus.DIKIRIM }
            val selesaiCount = uiState.orders.count { it.status == OrderStatus.SELESAI }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pesanan Saya",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = "Riwayat Pesanan >",
                            fontSize = 12.sp,
                            color = ReUseGreenDark,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { viewModel.openOrders(OrderStatus.SELESAI, isHistory = true) }
                                .testTag("btn_riwayat_pesanan")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        OrderStatItem(
                            icon = Icons.Outlined.Payment,
                            label = "Belum Bayar",
                            count = belumBayarCount,
                            onClick = { viewModel.openOrders(OrderStatus.BELUM_BAYAR) },
                            testTag = "btn_order_status_belum_bayar"
                        )
                        OrderStatItem(
                            icon = Icons.Outlined.Inventory2,
                            label = "Dikemas",
                            count = dikemasCount,
                            onClick = { viewModel.openOrders(OrderStatus.DIKEMAS) },
                            testTag = "btn_order_status_dikemas"
                        )
                        OrderStatItem(
                            icon = Icons.Outlined.LocalShipping,
                            label = "Dikirim",
                            count = dikirimCount,
                            onClick = { viewModel.openOrders(OrderStatus.DIKIRIM) },
                            testTag = "btn_order_status_dikirim"
                        )
                        OrderStatItem(
                            icon = Icons.Outlined.CheckCircle,
                            label = "Selesai",
                            count = selesaiCount,
                            onClick = { viewModel.openOrders(OrderStatus.SELESAI) },
                            testTag = "btn_order_status_selesai"
                        )
                    }
                }
            }
        }

        // Fitur Utama ReUse
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fitur Platform ReUse", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.Chat,
                        iconColor = ReUseGreenDark,
                        title = "Chat dengan Merchant",
                        subtitle = "Pesan & negosiasi harga langsung dengan penjual",
                        onClick = { viewModel.openChatInbox() }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.VolunteerActivism,
                        iconColor = Color(0xFF166534),
                        title = "Donation Hub & Leaderboard",
                        subtitle = "Lihat peringkat donatur terbaik dan salurkan barang",
                        onClick = { viewModel.navigateTo(AppScreen.DONATION_HUB) }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.Stars,
                        iconColor = Color(0xFFEAB308),
                        title = "ReUse Points & Rewards",
                        subtitle = "Klaim poin harian dan tukar voucher belanja",
                        onClick = { viewModel.navigateTo(AppScreen.POINTS_REWARD) }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.Park,
                        iconColor = Color(0xFF1D4030),
                        title = "My Green Impact — Tree Tracker",
                        subtitle = "Lacak kontribusi tanam pohon dari ReUse Points",
                        onClick = { viewModel.openMyGreenImpact() }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.AutoAwesome,
                        iconColor = ReUseAIPurple,
                        title = "AI Assistant",
                        subtitle = "Konsultasi pencarian dan rekomendasi barang bekas",
                        onClick = { viewModel.navigateTo(AppScreen.AI_ASSISTANT) }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.Shield,
                        iconColor = Color(0xFF0284C7),
                        title = "Sistem Perlindungan Escrow",
                        subtitle = "Pelajari jaminan keamanan pembayaran ReUse",
                        onClick = { }
                    )
                    Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))

                    ProfileMenuRow(
                        icon = Icons.Default.Logout,
                        iconColor = Color(0xFFDC2626),
                        title = "Keluar Akun (Logout)",
                        subtitle = "Kembali ke halaman Login / Daftar",
                        onClick = {
                            context.getSharedPreferences("reuse_auth_prefs", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putBoolean("is_logged_in", false)
                                .apply()
                            viewModel.logout()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int = 0,
    onClick: () -> Unit = {},
    testTag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge(
                        containerColor = ReUseGreenDark,
                        contentColor = Color.White,
                        modifier = Modifier.offset(x = (-2).dp, y = 2.dp)
                    ) {
                        Text("$count", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ReUseTextPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = ReUseTextSecondary)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = iconColor.copy(alpha = 0.12f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
            Text(text = subtitle, fontSize = 11.sp, color = ReUseTextSecondary)
        }
        Text(text = ">", fontSize = 14.sp, color = ReUseTextMuted, fontWeight = FontWeight.Bold)
    }
}
