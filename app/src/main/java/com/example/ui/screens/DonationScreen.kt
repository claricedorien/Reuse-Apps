package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Notifications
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
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Panduan & Info, 1: Donasi Saya, 2: Leaderboard & Dampak
    var donationStatusFilter by remember { mutableStateOf("Semua") }
    var showNotifDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ReUse Donation Hub",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_donation")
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
                        onClick = { showNotifDialog = true },
                        modifier = Modifier.testTag("btn_donation_notifications")
                    ) {
                        BadgedBox(
                            badge = {
                                val unread = uiState.donationNotifications.count { !it.isRead }
                                if (unread > 0) {
                                    Badge(containerColor = Color(0xFFDC2626)) {
                                        Text("$unread", fontSize = 9.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi Donasi",
                                tint = ReUseTextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ReUseSurface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openDonationWizard() },
                containerColor = Color(0xFF166534),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_start_donation")
            ) {
                Icon(Icons.Default.VolunteerActivism, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mulai Donasi", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ReUseBackground)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Introduction Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF7E7)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_donation_hero),
                                contentDescription = "Donation Community",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Bantu Sesama, Dapatkan Poin",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Donasikan barang layak pakai, bantu orang lain, dan dapatkan Reuse Points setelah donasimu berhasil diterima.",
                                fontSize = 13.sp,
                                color = Color(0xFF15803D),
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { viewModel.openDonationWizard() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_mulai_donasi_primary")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mulai Donasi Sekarang", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Wallet & Points Status Card (Distinguishing Available vs Pending Points!)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dompet Poin Donasi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                            Text(
                                text = "Buka Rewards >",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF166534),
                                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.POINTS_REWARD) }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Available Points
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Poin Tersedia", fontSize = 11.sp, color = Color(0xFF166534), fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = String.format("%,d", uiState.userPoints).replace(',', '.'),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF14532D)
                                    )
                                    Text("Siap ditukar voucher", fontSize = 10.sp, color = Color(0xFF166534))
                                }
                            }

                            // Pending Points (Crucial Requirement!)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Pending Donasi", fontSize = 11.sp, color = Color(0xFF1E40AF), fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+${String.format("%,d", uiState.pendingDonationPoints).replace(',', '.')}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E3A8A)
                                    )
                                    Text("Menunggu verifikasi fisik", fontSize = 10.sp, color = Color(0xFF1E40AF))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ℹ️ Poin estimasi AI baru akan masuk saldo tersedia setelah donasimu diserahkan dan diverifikasi oleh tim ReUse.",
                            fontSize = 11.sp,
                            color = ReUseTextMuted,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Tab Navigation Row
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ReUseSurface,
                    contentColor = Color(0xFF166534),
                    modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Panduan & Info", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Donasi Saya", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(shape = CircleShape, color = Color(0xFFDCFCE7), modifier = Modifier.size(18.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${uiState.donations.size}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                    }
                                }
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Dampak & Rank", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Content for Selected Tab
            when (selectedTab) {
                0 -> {
                    // TAB 0: PANDUAN & ATURAN DONASI
                    item {
                        // 4 Steps How Donation Works
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Cara Kerja Donasi ReUse", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)

                                WorkflowStepItem(
                                    num = "1",
                                    icon = "📸",
                                    title = "Foto & AI Quality Check",
                                    desc = "Upload foto barang. Model AI Gemini memeriksa kelayakan fisik visual & memberikan estimasi poin."
                                )
                                WorkflowStepItem(
                                    num = "2",
                                    icon = "📅",
                                    title = "Jadwalkan Pengiriman",
                                    desc = "Pilih Kurir Jemput ke alamat Anda atau Drop-off Mandiri di ReUse Hub resmi terdekat."
                                )
                                WorkflowStepItem(
                                    num = "3",
                                    icon = "🚚",
                                    title = "Serahkan Barang",
                                    desc = "Serahkan ke kurir atau taruh di drop box. Status berubah menjadi Dalam Pengiriman / Diterima."
                                )
                                WorkflowStepItem(
                                    num = "4",
                                    icon = "🪙",
                                    title = "Verifikasi Fisik & Poin Cair",
                                    desc = "Koordinator memeriksa barang fisik. Poin resmi dicairkan ke dompet Anda (maks. 200 poin/barang)."
                                )
                            }
                        }
                    }

                    // Transparent Point Calculation Rules
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Scoreboard, contentDescription = null, tint = Color(0xFF166534), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Skema Reward Poin Transparan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                }
                                Text(
                                    text = "Maksimal reward adalah 200 Poin ReUse per barang layak pakai yang berhasil diverifikasi.",
                                    fontSize = 11.sp,
                                    color = ReUseTextSecondary
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                val tiers = listOf(
                                    Triple("Excellent (Sangat Mulus)", "180 – 200 Poin", Color(0xFF166534)),
                                    Triple("Very Good (Bagus Terawat)", "150 – 179 Poin", Color(0xFF15803D)),
                                    Triple("Good (Layak Pakai Normal)", "100 – 149 Poin", Color(0xFF1E40AF)),
                                    Triple("Fair (Ada Tanda Pakai)", "40 – 99 Poin", Color(0xFFB45309)),
                                    Triple("Poor (Kurang Layak)", "0 – 39 Poin", Color(0xFFDC2626)),
                                    Triple("Ineligible (Dilarang)", "0 Poin", Color(0xFF991B1B))
                                )

                                tiers.forEach { (cond, pts, col) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cond, fontSize = 11.sp, color = ReUseTextPrimary)
                                        Text(pts, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = col)
                                    }
                                }
                            }
                        }
                    }

                    // Accepted Categories vs Prohibited
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Kategori Barang Diterima:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                Text(
                                    text = ELIGIBLE_DONATION_CATEGORIES.joinToString(" • "),
                                    fontSize = 11.sp,
                                    color = ReUseTextSecondary,
                                    lineHeight = 16.sp
                                )

                                Divider(color = Color(0xFFE2E8F0))

                                Text("Barang yang TIDAK Diterima:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                INELIGIBLE_DONATION_ITEMS.forEach { (item, reason) ->
                                    Text("✕ $item ($reason)", fontSize = 11.sp, color = Color(0xFF991B1B))
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: DONASI SAYA (ACTIVE & HISTORY)
                    item {
                        // Filter Chips
                        val filters = listOf("Semua", "Dijadwalkan", "Dalam Pengiriman", "Poin Dicairkan")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filters) { f ->
                                FilterChip(
                                    selected = donationStatusFilter == f,
                                    onClick = { donationStatusFilter = f },
                                    label = { Text(f, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    val filteredList = uiState.donations.filter { don ->
                        when (donationStatusFilter) {
                            "Dijadwalkan" -> don.status in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER)
                            "Dalam Pengiriman" -> don.status in listOf(DonationStatus.IN_TRANSIT, DonationStatus.RECEIVED, DonationStatus.UNDER_REVIEW)
                            "Poin Dicairkan" -> don.status == DonationStatus.POINTS_AWARDED
                            else -> true
                        }
                    }

                    if (filteredList.isEmpty()) {
                        item {
                            Surface(
                                color = Color(0xFFF8FAFC),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Belum ada donasi dalam kategori ini.", fontSize = 13.sp, color = ReUseTextSecondary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = { viewModel.openDonationWizard() }) {
                                        Text("Mulai Donasi Baru")
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredList) { don ->
                            DonationRecordCard(
                                donation = don,
                                onClick = { viewModel.openDonationDetail(don) }
                            )
                        }
                    }
                }

                2 -> {
                    // TAB 2: DAMPAK & LEADERBOARD
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Dampak Donasi Anda", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    ImpactStatItem(value = "${uiState.totalDonatedItems}", unit = "Barang", desc = "Terdonasikan", color = Color(0xFF166534))
                                    ImpactStatItem(value = "${uiState.co2SavedKg}", unit = "Kg CO₂", desc = "Dihindari", color = Color(0xFF0284C7))
                                    ImpactStatItem(value = "${uiState.peopleHelped}", unit = "Orang", desc = "Terbantu", color = Color(0xFFD97706))
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Leaderboard Donasi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Peringkat kamu: #12 (${uiState.currentUserName}). Donasi lebih banyak untuk naik ke Top 10!", fontSize = 12.sp, color = Color(0xFFB45309), lineHeight = 16.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { viewModel.navigateTo(AppScreen.LEADERBOARD) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534))
                                    ) {
                                        Text("Lihat Leaderboard Lengkap", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                                Text("🏆", fontSize = 48.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Notifications Dialog
    if (showNotifDialog) {
        AlertDialog(
            onDismissRequest = { showNotifDialog = false },
            title = { Text("Notifikasi Donasi", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.donationNotifications.isEmpty()) {
                        item { Text("Belum ada notifikasi donasi.", color = ReUseTextMuted, fontSize = 12.sp) }
                    } else {
                        items(uiState.donationNotifications) { notif ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ReUseTextPrimary)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(notif.message, fontSize = 11.sp, color = ReUseTextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${notif.donationId} • ${notif.timestamp}", fontSize = 10.sp, color = ReUseTextMuted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun WorkflowStepItem(num: String, icon: String, title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(shape = CircleShape, color = Color(0xFFE8F5E9), modifier = Modifier.size(28.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 14.sp)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
            Text(desc, fontSize = 11.sp, color = ReUseTextSecondary, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun DonationRecordCard(
    donation: DonationRecord,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(donation.id, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(donation.status.badgeColorHex)
                ) {
                    Text(
                        text = donation.status.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(donation.status.textColorHex),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            val firstItem = donation.items.firstOrNull()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(46.dp)
                ) {
                    val img = firstItem?.imageUris?.firstOrNull()
                    if (img != null) {
                        AsyncImage(model = img, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📦", fontSize = 20.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(firstItem?.itemName ?: "Barang Donasi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                    Text("${donation.deliveryMethod.title} • ${donation.scheduledDate}", fontSize = 11.sp, color = ReUseTextSecondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (donation.status == DonationStatus.POINTS_AWARDED) {
                        Text(
                            text = "+${donation.totalAwardedPoints} Poin",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534),
                            maxLines = 1,
                            softWrap = false
                        )
                        Text("Dicairkan", fontSize = 10.sp, color = Color(0xFF166534), maxLines = 1)
                    } else {
                        Text(
                            text = "+${donation.totalEstimatedPoints} Poin",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E40AF),
                            maxLines = 1,
                            softWrap = false
                        )
                        Text("Pending", fontSize = 10.sp, color = Color(0xFF1E40AF), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactStatItem(value: String, unit: String, desc: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(unit, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
        Text(desc, fontSize = 10.sp, color = ReUseTextMuted)
    }
}
