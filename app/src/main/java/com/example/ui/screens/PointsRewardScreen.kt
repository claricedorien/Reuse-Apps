package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Reward
import com.example.model.RewardType
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointsRewardScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val tabs = listOf("Voucher", "Produk", "Donasi")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ReUse Points",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_points")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Help */ }) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = "Bantuan",
                            tint = ReUseTextSecondary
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
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Balance Card (Green / Teal gradient)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF166534),
                                        Color(0xFF15803D),
                                        Color(0xFF10B981)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ReUse Points Balance",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = String.format("%,d", uiState.userPoints).replace(',', '.'),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Poin Tersedia",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "⏳ Pending Donasi: +${String.format("%,d", uiState.pendingDonationPoints).replace(',', '.')} Poin (Menunggu Verifikasi)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.DONATION_HUB) }
                                ) {
                                    Text(
                                        text = "Total Donasi Diterima: +${uiState.totalPointsEarnedFromDonations} Poin >",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(text = "🪙", fontSize = 54.sp)
                        }
                    }
                }
            }

            // Cara Dapat Poin Card (with Daily Claim action)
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
                            text = "Cara Mendapatkan Poin",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        EarnPointRow(icon = "📦", title = "Donasi Barang Bekas", points = "Maks. +200 Poin / item")
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))
                        EarnPointRow(icon = "🛍️", title = "Transaksi Berhasil", points = "+20 - 200 Poin")
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))
                        EarnPointRow(icon = "⭐", title = "Beri Ulasan Produk", points = "+10 Poin")
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))

                        // Daily Claim
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "📅", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Login Harian", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    Text("+5 Poin setiap hari", fontSize = 11.sp, color = ReUseTextSecondary)
                                }
                            }

                            Button(
                                onClick = { viewModel.claimDailyLogin() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.claimedDailyLogin) Color(0xFFE2E8F0) else ReUseGreenDark
                                ),
                                enabled = !uiState.claimedDailyLogin,
                                modifier = Modifier.testTag("btn_claim_daily_points")
                            ) {
                                Text(
                                    text = if (uiState.claimedDailyLogin) "Sudah Klaim" else "Klaim",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.claimedDailyLogin) ReUseTextMuted else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Tukar Poin Title & Filter Tabs (from Figma)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = "Tukar Poin Kamu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = uiState.pointsTab == tab
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectPointsTab(tab) },
                                label = { Text(tab, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ReUseGreenDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = ReUseSurface,
                                    labelColor = ReUseTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            // Reward Items List
            val filteredRewards = when (uiState.pointsTab) {
                "Voucher" -> uiState.rewards.filter { it.type == RewardType.VOUCHER }
                "Produk" -> uiState.rewards.filter { it.type == RewardType.PRODUK }
                "Donasi" -> uiState.rewards.filter { it.type == RewardType.DONASI }
                else -> uiState.rewards
            }

            items(filteredRewards) { reward ->
                RewardItemCard(
                    reward = reward,
                    userPoints = uiState.userPoints,
                    onRedeem = { viewModel.redeemReward(reward) }
                )
            }
        }
    }
}

@Composable
private fun EarnPointRow(
    icon: String,
    title: String,
    points: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
        }
        Text(text = points, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
    }
}

@Composable
private fun RewardItemCard(
    reward: Reward,
    userPoints: Int,
    onRedeem: () -> Unit
) {
    val canAfford = userPoints >= reward.pointsCost

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("reward_item_${reward.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (reward.badge) {
                        "10RB", "25RB" -> Color(0xFFDCFCE7)
                        "FREE" -> Color(0xFFE0F2FE)
                        "TWS", "ECO" -> Color(0xFFFEF3C7)
                        else -> Color(0xFFEDE9FE)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = reward.badge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = reward.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = reward.subtitle,
                        fontSize = 11.sp,
                        color = ReUseTextSecondary,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "🪙 ${reward.formattedPoints}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onRedeem,
                enabled = canAfford && !reward.isRedeemed,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (reward.isRedeemed) Color(0xFF94A3B8) else Color(0xFF166534)
                )
            ) {
                Text(
                    text = if (reward.isRedeemed) "Ditukar" else "Tukar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
