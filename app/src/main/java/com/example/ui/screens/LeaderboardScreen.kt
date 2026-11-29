package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Donatur
import com.example.ui.theme.*
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val timeframes = listOf("Mingguan", "Bulanan", "Sepanjang Waktu")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Leaderboard Donasi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_leaderboard")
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
        },
        bottomBar = {
            Surface(
                color = ReUseSurface,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { /* Share Leaderboard */ },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_share_leaderboard")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bagikan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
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
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Timeframe Tabs (Mingguan | Bulanan | Sepanjang Waktu)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReUseSurface)
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    timeframes.forEach { tf ->
                        val isSelected = uiState.leaderboardTimeframe == tf
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.selectLeaderboardTimeframe(tf) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = tf,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ReUseGreenDark else ReUseTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(3.dp)
                                    .background(
                                        if (isSelected) ReUseGreenDark else Color.Transparent,
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                }
            }

            // Top 3 Podium (from Figma)
            item {
                val donaturs = uiState.donaturs
                val first = donaturs.find { it.rank == 1 }
                val second = donaturs.find { it.rank == 2 }
                val third = donaturs.find { it.rank == 3 }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ReUseSurface)
                        .padding(top = 16.dp, bottom = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Rank 2 (Silver)
                        second?.let {
                            PodiumUserItem(
                                donatur = it,
                                rank = 2,
                                avatarSize = 64.dp,
                                medalEmoji = "🥈",
                                onClick = { viewModel.openDonaturProfile(it) }
                            )
                        }

                        // Rank 1 (Gold - Center & Elevated)
                        first?.let {
                            PodiumUserItem(
                                donatur = it,
                                rank = 1,
                                avatarSize = 80.dp,
                                medalEmoji = "👑",
                                isCenter = true,
                                onClick = { viewModel.openDonaturProfile(it) }
                            )
                        }

                        // Rank 3 (Bronze)
                        third?.let {
                            PodiumUserItem(
                                donatur = it,
                                rank = 3,
                                avatarSize = 64.dp,
                                medalEmoji = "🥉",
                                onClick = { viewModel.openDonaturProfile(it) }
                            )
                        }
                    }
                }
            }

            // Ranked List (4..12)
            val rankedList = uiState.donaturs.filter { it.rank > 3 }
            items(rankedList) { donatur ->
                RankedListItem(
                    donatur = donatur,
                    onClick = { viewModel.openDonaturProfile(donatur) }
                )
            }
        }
    }
}

@Composable
private fun PodiumUserItem(
    donatur: Donatur,
    rank: Int,
    avatarSize: androidx.compose.ui.unit.Dp,
    medalEmoji: String,
    isCenter: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
    ) {
        // Crown or medal on top
        Text(text = medalEmoji, fontSize = if (isCenter) 26.sp else 20.sp)

        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                shape = CircleShape,
                color = when (rank) {
                    1 -> Color(0xFFFEF08A)
                    2 -> Color(0xFFE2E8F0)
                    else -> Color(0xFFFED7AA)
                },
                border = androidx.compose.foundation.BorderStroke(
                    3.dp,
                    when (rank) {
                        1 -> Color(0xFFEAB308)
                        2 -> Color(0xFF94A3B8)
                        else -> Color(0xFFF97316)
                    }
                ),
                modifier = Modifier.size(avatarSize)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = when (rank) {
                            1 -> "👨🏻‍💼"
                            2 -> "👩🏻"
                            else -> "👩🏻‍🦰"
                        },
                        fontSize = (avatarSize.value * 0.5f).sp
                    )
                }
            }

            // Rank badge on bottom of avatar
            Surface(
                shape = CircleShape,
                color = when (rank) {
                    1 -> Color(0xFFEAB308)
                    2 -> Color(0xFF94A3B8)
                    else -> Color(0xFFF97316)
                },
                modifier = Modifier
                    .size(20.dp)
                    .offset(y = 6.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$rank",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = donatur.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = ReUseTextPrimary
        )

        Text(
            text = donatur.formattedPoints,
            fontSize = 12.sp,
            color = ReUseTextSecondary
        )
    }
}

@Composable
private fun RankedListItem(
    donatur: Donatur,
    onClick: () -> Unit
) {
    val isUser = donatur.isCurrentUser

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUser) Color(0xFFEBF7E7) else ReUseSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isUser) Color(0xFF86EFAC) else ReUseCardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${donatur.rank}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReUseTextSecondary,
                    modifier = Modifier.width(26.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = if (isUser) "🙋🏻‍♂️" else "👤", fontSize = 20.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = donatur.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    if (isUser && donatur.rankChange.isNotEmpty()) {
                        Text(
                            text = donatur.rankChange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }

            Text(
                text = donatur.formattedPoints,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ReUseTextPrimary
            )
        }
    }
}
