package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonaturProfileScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState.collectAsState().value
    val donatur = uiState.selectedDonatur ?: return

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_donatur_profile")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share Profile */ }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF166534))
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding)
        ) {
            // Dark Green Hero Header (from Figma)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF166534))
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "👑", fontSize = 28.sp)

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFE2E8F0),
                            border = androidx.compose.foundation.BorderStroke(3.dp, Color(0xFFFDE047)),
                            modifier = Modifier.size(90.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (donatur.isCurrentUser) "🙋🏻‍♂️" else "👨🏻‍💼",
                                    fontSize = 44.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = donatur.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = donatur.username,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Stats Pill Row (Poin | Barang Donasi | Orang Terbantu)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ReUseSurface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-14).dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(value = donatur.formattedPoints.replace(" Poin", ""), label = "Poin")
                        Divider(
                            modifier = Modifier
                                .height(30.dp)
                                .width(1.dp),
                            color = ReUseCardBorder
                        )
                        StatColumn(value = "${donatur.donatedItemsCount}", label = "Barang Donasi")
                        Divider(
                            modifier = Modifier
                                .height(30.dp)
                                .width(1.dp),
                            color = ReUseCardBorder
                        )
                        StatColumn(value = "${donatur.peopleHelpedCount}", label = "Orang Terbantu")
                    }
                }
            }

            // Tentang Donatur Card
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
                            text = "Tentang Donatur",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = donatur.bio,
                            fontSize = 13.sp,
                            color = ReUseTextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Riwayat Donasi Terbaru (from Figma)
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat Donasi Terbaru",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = "Lihat Semua >",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReUseGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            val recentList = if (donatur.recentDonations.isNotEmpty()) donatur.recentDonations else listOf(
                com.example.model.DonationHistoryItem("r1", "Buku Pelajaran SMA Lengkap", "Buku", "12 Mei 2024", 350),
                com.example.model.DonationHistoryItem("r2", "Pakaian Layak Pakai", "Fashion", "28 Apr 2024", 500),
                com.example.model.DonationHistoryItem("r3", "Meja Belajar Lipat", "Furniture", "14 Mar 2024", 450)
            )

            items(recentList) { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when (item.category) {
                                            "Buku" -> "📚"
                                            "Fashion" -> "👕"
                                            "Elektronik" -> "💻"
                                            else -> "📦"
                                        },
                                        fontSize = 20.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReUseTextPrimary
                                )
                                Text(
                                    text = "Donasi • ${item.date}",
                                    fontSize = 11.sp,
                                    color = ReUseTextMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = "+${item.pointsEarned} Poin",
                                color = Color(0xFF16A34A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = ReUseTextPrimary
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = ReUseTextSecondary
        )
    }
}
