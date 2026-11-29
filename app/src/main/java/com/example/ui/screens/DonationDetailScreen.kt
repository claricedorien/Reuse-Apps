package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationDetailScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val donation = uiState.selectedDonation

    BackHandler {
        viewModel.navigateBack()
    }

    if (donation == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Donasi tidak ditemukan.", fontSize = 14.sp, color = ReUseTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { viewModel.navigateBack() }) {
                    Text("Kembali")
                }
            }
        }
        return
    }

    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectionReasonText by remember { mutableStateOf("") }
    var coordinatorNotesText by remember { mutableStateOf("Barang sesuai foto, fisik bersih dan layak disalurkan.") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Detail Donasi",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = donation.id,
                            fontSize = 11.sp,
                            color = ReUseTextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_back_donation_detail")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ReUseTextPrimary
                        )
                    }
                },
                actions = {
                    // Quick Coordinator Mode Toggle
                    TextButton(
                        onClick = { viewModel.toggleCoordinatorMode() },
                        modifier = Modifier.testTag("btn_toggle_coordinator_mode")
                    ) {
                        Text(
                            text = if (uiState.isCoordinatorMode) "Mode Donatur" else "Mode Koordinator",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isCoordinatorMode) Color(0xFFDC2626) else Color(0xFF166534)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Banner & Stepper Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Status Saat Ini:", fontSize = 11.sp, color = ReUseTextSecondary)
                                Text(
                                    text = donation.status.label,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(donation.status.textColorHex)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(donation.status.badgeColorHex)
                            ) {
                                Text(
                                    text = donation.status.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(donation.status.textColorHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress Stepper Bar
                        DonationStatusStepper(status = donation.status)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Points Status Explanation
                        Surface(
                            color = if (donation.status == DonationStatus.POINTS_AWARDED) Color(0xFFDCFCE7) else Color(0xFFEFF6FF),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (donation.status == DonationStatus.POINTS_AWARDED) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (donation.status == DonationStatus.POINTS_AWARDED) Color(0xFF166534) else Color(0xFF1E40AF),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (donation.status == DonationStatus.POINTS_AWARDED) {
                                        "+${donation.totalAwardedPoints} Poin ReUse berhasil dicairkan ke saldo Anda!"
                                    } else if (donation.status == DonationStatus.REJECTED) {
                                        "Donasi ditolak: ${donation.rejectionReason ?: "Tidak memenuhi kriteria kelayakan"}. Poin tidak diberikan."
                                    } else {
                                        "Estimasi +${donation.totalEstimatedPoints} Poin berstatus PENDING. Poin dicairkan hanya setelah verifikasi fisik oleh koordinator ReUse."
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (donation.status == DonationStatus.POINTS_AWARDED) Color(0xFF14532D) else if (donation.status == DonationStatus.REJECTED) Color(0xFF991B1B) else Color(0xFF1E3A8A),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Donor Handover Action (When still Scheduled or Awaiting Handover)
            if (donation.status in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER)) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🚚", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Konfirmasi Penyerahan Barang",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Sudah menyerahkan barang donasi kepada kurir atau memasukkannya ke Drop Box? Klik tombol di bawah untuk mencatat serah terima.",
                                fontSize = 12.sp,
                                color = Color(0xFF15803D),
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.markDonationHandedOver(donation.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                                modifier = Modifier.fillMaxWidth().testTag("btn_mark_handed_over")
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Konfirmasi Sudah Diserahkan", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Coordinator / Admin Review & Acceptance Panel (Accessible in Coordinator Mode)
            if (uiState.isCoordinatorMode && donation.status != DonationStatus.POINTS_AWARDED && donation.status != DonationStatus.REJECTED) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF5FF)),
                        border = BorderStroke(1.dp, Color(0xFFD8B4FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🛡️", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Panel Verifikasi Koordinator ReUse", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6D28D9))
                                    Text("Pemeriksaan fisik langsung sebelum poin dicairkan", fontSize = 11.sp, color = ReUseTextSecondary)
                                }
                            }

                            Surface(color = Color.White, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Pemeriksaan Fisik Lapangan:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                    Text("✓ Barang fisik cocok dengan foto pengajuan", fontSize = 11.sp, color = Color(0xFF166534))
                                    Text("✓ Tidak mengandung barang berbahaya / dilarang", fontSize = 11.sp, color = Color(0xFF166534))
                                    Text("✓ Kondisi fisik layak pakai untuk penerima donasi", fontSize = 11.sp, color = Color(0xFF166534))
                                }
                            }

                            OutlinedTextField(
                                value = coordinatorNotesText,
                                onValueChange = { coordinatorNotesText = it },
                                label = { Text("Catatan Verifikasi Koordinator") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showRejectDialog = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("btn_coordinator_reject")
                                ) {
                                    Text("Tolak Donasi", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        viewModel.coordinatorVerifyAndAcceptDonation(
                                            donationId = donation.id,
                                            verifiedBy = "Koordinator ReUse (Hub Resmi)",
                                            notes = coordinatorNotesText
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1.4f).testTag("btn_coordinator_accept")
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Terima & Cairkan Poin", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Reward Points Receipt (When Points Awarded)
            if (donation.status == DonationStatus.POINTS_AWARDED) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Kuitansi Reward Poin ReUse", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                                    Text("LUNAS / CAIR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }

                            Divider(color = Color(0xFFBBF7D0))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Poin Diberikan:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text("+${donation.totalAwardedPoints} Poin", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ID Transaksi:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text(donation.rewardTransactionId ?: "-", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Diverifikasi Oleh:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text(donation.verifiedBy ?: "Koordinator ReUse", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
                            }

                            if (!donation.verificationNotes.isNullOrBlank()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Catatan:", fontSize = 12.sp, color = ReUseTextSecondary)
                                    Text(donation.verificationNotes, fontSize = 12.sp, color = ReUseTextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Items List & AI Condition Reports
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Daftar Barang Donasi (${donation.items.size} Barang):", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)

                        donation.items.forEachIndexed { index, item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Thumbnail
                                        val firstImg = item.imageUris.firstOrNull()
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFE2E8F0),
                                            modifier = Modifier.size(54.dp)
                                        ) {
                                            if (firstImg != null) {
                                                AsyncImage(
                                                    model = firstImg,
                                                    contentDescription = item.itemName,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("📦", fontSize = 24.sp)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.itemName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                            Text("${item.category} • ${item.quantity} Pcs", fontSize = 11.sp, color = ReUseTextSecondary)
                                            Text("Kondisi Donatur: ${item.declaredCondition}", fontSize = 11.sp, color = ReUseTextMuted)
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = "+${item.estimatedPoints} Poin",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF166534),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    // AI Condition Assessment Breakdown
                                    if (item.aiAssessedCondition != null) {
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "AI Assessment",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF166534)
                                                        )
                                                    }
                                                    Surface(
                                                        color = Color(0xFFDCFCE7),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "Skor ${item.aiConditionScore}/100",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF166534),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = item.aiAssessedCondition ?: "Layak Didonasikan",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ReUseTextPrimary
                                                )
                                                if (item.aiObservedHighlights.isNotEmpty()) {
                                                    Text("✓ ${item.aiObservedHighlights.joinToString("; ")}", fontSize = 10.sp, color = Color(0xFF15803D))
                                                }
                                                if (item.aiObservedDefects.isNotEmpty()) {
                                                    Text("• ${item.aiObservedDefects.joinToString("; ")}", fontSize = 10.sp, color = Color(0xFFB91C1C))
                                                }
                                                if (!item.aiMissingInformation.isNullOrBlank()) {
                                                    Text("ℹ️ ${item.aiMissingInformation}", fontSize = 10.sp, color = Color(0xFF64748B))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Delivery & Logistics Information
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                    border = BorderStroke(1.dp, ReUseCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Informasi Logistik & Pengiriman:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Metode:", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text(donation.deliveryMethod.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Jadwal:", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text("${donation.scheduledDate} (${donation.scheduledTimeSlot})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                        }

                        if (donation.deliveryMethod == DeliveryMethod.PICKUP) {
                            Column {
                                Text("Alamat Penjemputan:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text(donation.pickupAddress ?: "-", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
                            }
                        } else {
                            Column {
                                Text("Lokasi Drop Hub ReUse:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text(donation.dropOffHub?.name ?: "ReUse Drop Hub", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                Text(donation.dropOffHub?.address ?: "-", fontSize = 11.sp, color = ReUseTextSecondary)
                                Text("🕒 ${donation.dropOffHub?.operatingHours ?: "-"}", fontSize = 11.sp, color = Color(0xFF166534))
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kontak Donatur:", fontSize = 12.sp, color = ReUseTextSecondary)
                            Text("${donation.contactName} (${donation.contactPhone})", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ReUseTextPrimary)
                        }

                        if (donation.deliveryNotes.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Catatan Donatur:", fontSize = 12.sp, color = ReUseTextSecondary)
                                Text(donation.deliveryNotes, fontSize = 12.sp, color = ReUseTextPrimary)
                            }
                        }
                    }
                }
            }

            // Cancel Donation Option (Only allowed if still scheduled)
            if (donation.status in listOf(DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER)) {
                item {
                    TextButton(
                        onClick = { viewModel.cancelDonation(donation.id) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_cancel_donation")
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batalkan Jadwal Donasi", color = Color(0xFF64748B), fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // Modal Dialog: Rejection Reason
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Tolak Pengajuan Donasi", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pilih atau tulis alasan penolakan donasi:", fontSize = 12.sp, color = ReUseTextSecondary)
                    OutlinedTextField(
                        value = rejectionReasonText,
                        onValueChange = { rejectionReasonText = it },
                        placeholder = { Text("Contoh: Barang rusak parah / tidak sesuai foto pengajuan.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val reason = rejectionReasonText.ifBlank { "Barang tidak memenuhi standar kelayakan donasi." }
                        viewModel.coordinatorRejectDonation(donation.id, verifiedBy = "Koordinator ReUse", reason = reason)
                        showRejectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Konfirmasi Tolak")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DonationStatusStepper(status: DonationStatus) {
    val steps = listOf("Dijadwalkan", "Diserahkan", "Diterima", "Verifikasi", "Poin Cair")
    val activeIndex = when (status) {
        DonationStatus.SCHEDULED, DonationStatus.AWAITING_HANDOVER -> 0
        DonationStatus.IN_TRANSIT -> 1
        DonationStatus.RECEIVED -> 2
        DonationStatus.UNDER_REVIEW, DonationStatus.ACCEPTED -> 3
        DonationStatus.POINTS_AWARDED -> 4
        DonationStatus.REJECTED, DonationStatus.CANCELLED -> -1
        else -> 0
    }

    if (activeIndex == -1) {
        Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Pengajuan dihentikan (${status.label})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDC2626),
                modifier = Modifier.padding(8.dp)
            )
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, label ->
            val isDone = idx <= activeIndex
            val isCurrent = idx == activeIndex

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = if (isDone) Color(0xFF166534) else Color(0xFFE2E8F0),
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isDone) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        } else {
                            Text("${idx + 1}", fontSize = 9.sp, color = Color(0xFF64748B))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent) Color(0xFF166534) else Color(0xFF64748B)
                )
            }

            if (idx < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (idx < activeIndex) Color(0xFF166534) else Color(0xFFE2E8F0))
                        .offset(y = (-6).dp)
                )
            }
        }
    }
}
