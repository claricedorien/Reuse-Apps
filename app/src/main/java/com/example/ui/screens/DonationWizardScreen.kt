package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationWizardScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    BackHandler {
        viewModel.navigateBack()
    }

    var currentStep by remember { mutableIntStateOf(1) } // 1: Info & Foto, 2: AI Quality Check, 3: Jadwal Pengiriman
    var showSampleDialog by remember { mutableStateOf(false) }

    // Media pickers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        uris.forEach { uri ->
            viewModel.addDonationUploadedImageUri(context, uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.addDonationCameraImageBitmap(context, bitmap)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Izin kamera diperlukan untuk mengambil foto barang donasi.", Toast.LENGTH_SHORT).show()
        }
    }

    fun onLaunchCamera() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Ajukan Donasi Barang",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = when (currentStep) {
                                1 -> "Langkah 1 dari 3: Info & Foto Barang"
                                2 -> "Langkah 2 dari 3: AI Quality Check"
                                else -> "Langkah 3 dari 3: Jadwal Pengiriman"
                            },
                            fontSize = 11.sp,
                            color = ReUseTextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentStep > 1) {
                                currentStep--
                            } else {
                                viewModel.navigateBack()
                            }
                        },
                        modifier = Modifier.testTag("btn_back_donation_wizard")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step Progress Indicator
            item {
                WizardStepIndicator(currentStep = currentStep)
            }

            when (currentStep) {
                1 -> {
                    // STEP 1: Form Barang & Foto
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = ReUsePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Informasi Barang Donasi",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ReUseTextPrimary
                                    )
                                }

                                Text(
                                    text = "Pastikan barang yang didonasikan masih layak pakai, bersih, dan bermanfaat untuk penerima.",
                                    fontSize = 12.sp,
                                    color = ReUseTextSecondary,
                                    lineHeight = 16.sp
                                )

                                OutlinedTextField(
                                    value = uiState.currentDraftItemName,
                                    onValueChange = { viewModel.updateDraftItemName(it) },
                                    label = { Text("Nama Barang *") },
                                    placeholder = { Text("Contoh: Kemeja Flannel Bersih / Buku Cerita") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_donation_item_name")
                                )

                                // Kategori Dropdown / Selector
                                Column {
                                    Text("Kategori Barang *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(ELIGIBLE_DONATION_CATEGORIES) { cat ->
                                            val isSelected = uiState.currentDraftCategory == cat
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { viewModel.updateDraftCategory(cat) },
                                                label = { Text(cat, fontSize = 11.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = ReUsePrimary.copy(alpha = 0.15f),
                                                    selectedLabelColor = ReUsePrimary
                                                )
                                            )
                                        }
                                    }
                                }

                                // Kondisi Menurut Donatur
                                Column {
                                    Text("Kondisi Fisik Menurut Anda", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val conditions = listOf("Sangat Layak Pakai", "Masih Bagus (Ada Bekas Wajar)", "Butuh Pembersihan Ringan")
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(conditions) { cond ->
                                            val isSelected = uiState.currentDraftDeclaredCondition == cond
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { viewModel.updateDraftDeclaredCondition(cond) },
                                                label = { Text(cond, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = uiState.currentDraftQuantity.toString(),
                                        onValueChange = {
                                            val n = it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 1
                                            viewModel.updateDraftQuantity(n)
                                        },
                                        label = { Text("Jumlah (Pcs)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = uiState.currentDraftDescription,
                                    onValueChange = { viewModel.updateDraftDescription(it) },
                                    label = { Text("Keterangan & Catatan Kondisi") },
                                    placeholder = { Text("Jelaskan kondisi kelengkapan, riwayat pemakaian, atau catatan khusus...") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Photo Upload Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = ReUsePrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Foto Barang Wajib *",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ReUseTextPrimary
                                        )
                                    }
                                    Surface(
                                        color = if (uiState.donationUploadedImages.isNotEmpty()) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${uiState.donationUploadedImages.size}/5 Foto",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (uiState.donationUploadedImages.isNotEmpty()) Color(0xFF166534) else ReUseTextSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Unggah minimal 1 foto barang asli yang jelas. AI akan menganalisis kebersihan, keutuhan, dan kelayakan donasi.",
                                    fontSize = 12.sp,
                                    color = ReUseTextSecondary,
                                    lineHeight = 16.sp
                                )

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f).testTag("btn_donation_pick_gallery"),
                                        enabled = !uiState.isUploadingDonationImage && uiState.donationUploadedImages.size < 5
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Galeri", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }

                                    OutlinedButton(
                                        onClick = { onLaunchCamera() },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                        modifier = Modifier.weight(1f).testTag("btn_donation_take_camera"),
                                        enabled = !uiState.isUploadingDonationImage && uiState.donationUploadedImages.size < 5
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Kamera", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }

                                    FilledTonalButton(
                                        onClick = { showSampleDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFFEDE9FE),
                                            contentColor = Color(0xFF6D28D9)
                                        ),
                                        modifier = Modifier.weight(1.1f).testTag("btn_donation_sample_photo"),
                                        enabled = !uiState.isUploadingDonationImage && uiState.donationUploadedImages.size < 5
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Sampel", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                }

                                if (uiState.isUploadingDonationImage) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ReUsePrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Memproses dan memvalidasi foto...", fontSize = 12.sp, color = ReUseTextSecondary)
                                    }
                                }

                                if (uiState.donationImageUploadError != null) {
                                    Surface(
                                        color = Color(0xFFFEF2F2),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = uiState.donationImageUploadError ?: "",
                                            fontSize = 12.sp,
                                            color = Color(0xFFB91C1C),
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                // Uploaded Photos Horizontal Preview
                                if (uiState.donationUploadedImages.isNotEmpty()) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(uiState.donationUploadedImages, key = { it.id }) { img ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                                modifier = Modifier.size(90.dp)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    AsyncImage(
                                                        model = img.uriString,
                                                        contentDescription = img.angleLabel,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    IconButton(
                                                        onClick = { viewModel.removeDonationUploadedImage(img.id) },
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(24.dp)
                                                            .padding(2.dp)
                                                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = "Hapus", tint = Color.White, modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Surface(
                                        color = Color(0xFFF8FAFC),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(28.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Upload minimal 1 foto barang untuk memulai AI Quality Check.", fontSize = 12.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Ineligible items policy alert
                    item {
                        Surface(
                            color = Color(0xFFFFFBEB),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("⚠️ Kebijakan Barang yang Tidak Dapat Diterima:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                Spacer(modifier = Modifier.height(4.dp))
                                INELIGIBLE_DONATION_ITEMS.forEach { (item, reason) ->
                                    Text("• $item ($reason)", fontSize = 11.sp, color = Color(0xFFB45309))
                                }
                            }
                        }
                    }

                    // Action: Continue to AI Check
                    item {
                        val canProceed = uiState.currentDraftItemName.isNotBlank() && uiState.donationUploadedImages.isNotEmpty()
                        Button(
                            onClick = {
                                currentStep = 2
                                viewModel.runDonationAiInspection(context)
                            },
                            enabled = canProceed,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canProceed) Color(0xFF166534) else Color(0xFF94A3B8)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_to_step_2_ai")
                        ) {
                            Text("Lanjut ke AI Quality Check", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        }
                    }
                }

                2 -> {
                    // STEP 2: AI Quality Check & Points Estimate Review
                    val ai = uiState.currentDonationAiResult
                    val isScanning = uiState.isScanningDonationAI

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = if (ai != null) Color(0xFFF0FDF4) else Color(0xFFFAF5FF)),
                            border = BorderStroke(1.dp, if (ai != null) Color(0xFF86EFAC) else Color(0xFFD8B4FE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Header: Title and Score Badge cleanly spaced
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (ai != null) Color(0xFFDCFCE7) else Color(0xFFF3E8FF),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (ai != null) Color(0xFF16A34A) else Color(0xFF7C3AED),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "ReUse Vision AI",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ReUseTextPrimary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Text(
                                                text = "Pemeriksaan Kualitas",
                                                fontSize = 11.sp,
                                                color = ReUseTextSecondary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    if (ai != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = if (ai.isEligible) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (ai.isEligible) Color(0xFF86EFAC) else Color(0xFFFCA5A5))
                                        ) {
                                            Text(
                                                text = if (ai.isEligible) "Skor ${ai.conditionScore}/100" else "Tidak Layak",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (ai.isEligible) Color(0xFF15803D) else Color(0xFF991B1B),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (isScanning) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFF7C3AED), strokeWidth = 3.dp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Gemini 3.5 Flash sedang menganalisis piksel foto barang...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                                        Text("Mengevaluasi kebersihan fisik, keutuhan, dan kelayakan donasi...", fontSize = 11.sp, color = ReUseTextSecondary)
                                    }
                                } else if (ai != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        // Visual Condition Card (Vertical stacked layout - NEVER cramped or wrapping vertically)
                                        Surface(
                                            color = if (ai.isEligible) Color(0xFFF0FDF4) else Color(0xFFFEF2F2),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, if (ai.isEligible) Color(0xFFBBF7D0) else Color(0xFFFECACA)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Kondisi Visual Terdeteksi",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ReUseTextSecondary
                                                    )
                                                    Surface(
                                                        color = if (ai.isEligible) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                                        shape = RoundedCornerShape(6.dp),
                                                        border = BorderStroke(0.5.dp, if (ai.isEligible) Color(0xFF86EFAC) else Color(0xFFFCA5A5))
                                                    ) {
                                                        Text(
                                                            text = if (ai.isEligible) "✓ Lolos AI" else "✕ Tidak Lolos",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (ai.isEligible) Color(0xFF166534) else Color(0xFF991B1B),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Text(
                                                    text = ai.visibleCondition,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (ai.isEligible) Color(0xFF166534) else Color(0xFFDC2626)
                                                )

                                                if (ai.eligibilityRecommendation.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Surface(
                                                        color = if (ai.isEligible) Color(0xFFDCFCE7).copy(alpha = 0.7f) else Color(0xFFFEE2E2).copy(alpha = 0.7f),
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = if (ai.isEligible) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                                contentDescription = null,
                                                                tint = if (ai.isEligible) Color(0xFF16A34A) else Color(0xFFDC2626),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = ai.eligibilityRecommendation,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = if (ai.isEligible) Color(0xFF14532D) else Color(0xFF991B1B),
                                                                modifier = Modifier.fillMaxWidth()
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Highlights
                                        if (ai.observedHighlights.isNotEmpty()) {
                                            Surface(
                                                color = Color(0xFFF0FDF4),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Keunggulan Fisik Terdeteksi:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                                    }
                                                    ai.observedHighlights.forEach { hl ->
                                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                                            Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A), modifier = Modifier.padding(end = 6.dp))
                                                            Text(hl, fontSize = 12.sp, color = Color(0xFF14532D), lineHeight = 17.sp, modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Defects
                                        if (ai.observedDefects.isNotEmpty()) {
                                            Surface(
                                                color = Color(0xFFFEF2F2),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Cacat / Tanda Pakai Terdeteksi:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                                    }
                                                    ai.observedDefects.forEach { def ->
                                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                                            Text("•", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626), modifier = Modifier.padding(end = 6.dp))
                                                            Text(def, fontSize = 12.sp, color = Color(0xFF7F1D1D), lineHeight = 17.sp, modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Important Visual Limitations Disclaimer
                                        Surface(
                                            color = Color(0xFFF8FAFC),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Batasan Verifikasi Visual:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(ai.missingInformation, fontSize = 11.sp, color = Color(0xFF64748B), lineHeight = 16.sp)
                                            }
                                        }

                                        // Indicative Points Reward Card (CAPPED AT 200 PTS)
                                        Surface(
                                            color = Color(0xFFEFF6FF),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("Potensi Reward Poin:", fontSize = 12.sp, color = Color(0xFF1E40AF), fontWeight = FontWeight.SemiBold)
                                                        Text("Maksimal 200 Poin per barang", fontSize = 10.sp, color = Color(0xFF3B82F6))
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        color = Color(0xFFDBEAFE),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "+${ai.estimatedPoints} Poin",
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFF1E3A8A),
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(ai.pointsExplanation, fontSize = 11.sp, color = Color(0xFF1E40AF), lineHeight = 16.sp)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Surface(color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(8.dp)) {
                                                    Text(
                                                        text = "ℹ️ Poin bersifat estimasi dan HANYA dicairkan setelah barang diserahkan dan diverifikasi fisik di ReUse Hub.",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF1E3A8A),
                                                        fontWeight = FontWeight.Medium,
                                                        lineHeight = 15.sp,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Re-scan button
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                            TextButton(onClick = { viewModel.runDonationAiInspection(context) }) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Pindai Ulang AI", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                } else {
                                    // Error or not scanned yet
                                    if (uiState.donationAiError != null) {
                                        Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Gagal menganalisis foto: ${uiState.donationAiError}", fontSize = 12.sp, color = Color(0xFFB91C1C))
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Button(
                                                    onClick = { viewModel.runDonationAiInspection(context) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Coba Lagi", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Multi-Item Option: Tambah Barang Lain ke Paket Donasi
                    item {
                        OutlinedButton(
                            onClick = {
                                viewModel.addCurrentItemToDraftDonation()
                                currentStep = 1 // Return to step 1 to enter the next item!
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = ai != null && !isScanning
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Tambah Barang Lain ke Paket Donasi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Action: Proceed to Delivery Scheduling
                    item {
                        Button(
                            onClick = { currentStep = 3 },
                            enabled = ai != null && !isScanning,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_to_step_3_schedule")
                        ) {
                            Text("Lanjut ke Jadwal Pengiriman", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }

                3 -> {
                    // STEP 3: Delivery Scheduling
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                            border = BorderStroke(1.dp, ReUseCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Pilih Metode Pengiriman Donasi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)

                                // Method Options
                                DeliveryMethod.values().forEach { method ->
                                    val isSelected = uiState.selectedDeliveryMethod == method
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
                                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(0xFF166534) else Color(0xFFCBD5E1)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.updateSelectedDeliveryMethod(method) }
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(method.icon, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(method.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                                Text(method.subtitle, fontSize = 11.sp, color = ReUseTextSecondary)
                                            }
                                            RadioButton(selected = isSelected, onClick = { viewModel.updateSelectedDeliveryMethod(method) })
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // If Pickup: Address Input
                                if (uiState.selectedDeliveryMethod == DeliveryMethod.PICKUP) {
                                    OutlinedTextField(
                                        value = uiState.donationPickupAddress,
                                        onValueChange = { viewModel.updateDonationPickupAddress(it) },
                                        label = { Text("Alamat Penjemputan *") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth().testTag("input_pickup_address")
                                    )
                                } else {
                                    // If Drop-off: Choose Authorized Drop Point
                                    Text("Pilih ReUse Drop Hub Terdekat *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    AUTHORIZED_DROP_HUBS.forEach { hub ->
                                        val isSelected = uiState.donationSelectedDropHub.id == hub.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
                                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(0xFF166534) else Color(0xFFE2E8F0)),
                                            modifier = Modifier.fillMaxWidth().clickable { viewModel.updateDonationSelectedDropHub(hub) }
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(hub.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                                                    Text(hub.address, fontSize = 11.sp, color = ReUseTextSecondary)
                                                    Text("🕒 ${hub.operatingHours}", fontSize = 10.sp, color = Color(0xFF166534))
                                                }
                                                RadioButton(selected = isSelected, onClick = { viewModel.updateDonationSelectedDropHub(hub) })
                                            }
                                        }
                                    }
                                }

                                // Date Selection (chips for next 3 days)
                                Column {
                                    Text("Pilih Tanggal Pengiriman / Penyerahan *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val availableDates = listOf("13 Oktober 2026 (Besok)", "14 Oktober 2026", "15 Oktober 2026", "16 Oktober 2026")
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(availableDates) { dt ->
                                            val isSelected = uiState.donationScheduledDate == dt || (uiState.donationScheduledDate.isBlank() && dt == availableDates[0])
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { viewModel.updateDonationSchedule(dt, uiState.donationScheduledTimeSlot) },
                                                label = { Text(dt, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                // Time Slot Selection
                                Column {
                                    Text("Pilih Slot Waktu *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val slots = listOf("09:00 - 12:00 Pagi", "13:00 - 16:00 Siang", "16:00 - 19:00 Sore")
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(slots) { slot ->
                                            val isSelected = uiState.donationScheduledTimeSlot == slot
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { viewModel.updateDonationSchedule(uiState.donationScheduledDate, slot) },
                                                label = { Text(slot, fontSize = 11.sp, maxLines = 1, softWrap = false) }
                                            )
                                        }
                                    }
                                }

                                // Contact Info
                                OutlinedTextField(
                                    value = uiState.donationContactPhone,
                                    onValueChange = { viewModel.updateDonationContact(uiState.donationContactName, it, uiState.donationDeliveryNotes) },
                                    label = { Text("No. WhatsApp / Telepon *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("input_contact_phone")
                                )

                                OutlinedTextField(
                                    value = uiState.donationDeliveryNotes,
                                    onValueChange = { viewModel.updateDonationContact(uiState.donationContactName, uiState.donationContactPhone, it) },
                                    label = { Text("Catatan Tambahan untuk Kurir / Hub") },
                                    placeholder = { Text("Contoh: Barang sudah dikemas kardus tebal.") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Order Summary Banner
                    item {
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Ringkasan Pengajuan Donasi:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalItems = (uiState.donationDraftItems.size + if (uiState.currentDraftItemName.isNotBlank()) 1 else 0).coerceAtLeast(1)
                                val estPoints = uiState.donationDraftItems.sumOf { it.estimatedPoints } + (uiState.currentDonationAiResult?.estimatedPoints ?: 120)
                                Text("• Jumlah Barang: $totalItems item", fontSize = 12.sp, color = Color(0xFF14532D))
                                Text("• Potensi Reward: +$estPoints ReUse Points (Pending verifikasi)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF14532D))
                                Text("• Status Awal: Dijadwalkan (Awaiting Handover)", fontSize = 12.sp, color = Color(0xFF14532D))
                            }
                        }
                    }

                    // Final Submit Button
                    item {
                        Button(
                            onClick = {
                                viewModel.submitScheduledDonation()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_submit_scheduled_donation")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Konfirmasi & Buat Jadwal Donasi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Modal: Real Sample Photo Selector for instant emulator testing
    if (showSampleDialog) {
        SampleProductSelectorDialog(
            onDismiss = { showSampleDialog = false },
            onSelectSample = { resId, label ->
                viewModel.addDonationSampleImageResource(context, resId, label)
                showSampleDialog = false
            }
        )
    }
}

@Composable
private fun WizardStepIndicator(currentStep: Int) {
    val steps = listOf("Info & Foto", "AI Quality", "Jadwal")
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = BorderStroke(1.dp, ReUseCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, label ->
                val stepNumber = index + 1
                val isActive = currentStep == stepNumber
                val isCompleted = currentStep > stepNumber

                val circleBg by animateColorAsState(
                    targetValue = when {
                        isCompleted -> Color(0xFF166534)
                        isActive -> Color(0xFF166534)
                        else -> Color(0xFFE2E8F0)
                    },
                    label = "stepCircleBg"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = circleBg,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Text(
                                    text = "$stepNumber",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color.White else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = if (isActive) Color(0xFF166534) else if (isCompleted) ReUseTextPrimary else ReUseTextMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (index < steps.size - 1) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(2.dp)
                            .background(
                                if (currentStep > stepNumber) Color(0xFF166534) else Color(0xFFE2E8F0),
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

/**
 * Realistic test photo selector for instant testing on emulator without camera/local files.
 */
@Composable
private fun SampleProductSelectorDialog(
    onDismiss: () -> Unit,
    onSelectSample: (resId: Int, label: String) -> Unit
) {
    val samples = listOf(
        Triple(R.drawable.img_uniqlo_flannel_1791272364720, "Kemeja Flannel Bersih (Pakaian)", "Kemeja Flannel"),
        Triple(R.drawable.img_ergonomic_chair_1791272402380, "Kursi Kerja Mesh (Furniture)", "Kursi Belajar"),
        Triple(R.drawable.img_apple_watch_1791272320544, "Apple Watch Terawat (Aksesoris)", "Smartwatch"),
        Triple(R.drawable.img_sony_headphones_1791272304529, "Headphone ANC (Elektronik)", "Headphone"),
        Triple(R.drawable.img_thinkpad_laptop_1791272380177, "ThinkPad Laptop (Edukasi)", "Laptop Belajar"),
        Triple(R.drawable.img_logitech_mouse_1791272336385, "Mouse Wireless (Aksesoris PC)", "Mouse")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Pilih Sampel Foto Barang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ReUseTextPrimary)
                        Text("Gunakan foto barang asli untuk pengujian AI Vision", fontSize = 11.sp, color = ReUseTextSecondary)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                samples.forEach { (resId, title, label) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectSample(resId, label) }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(8.dp), modifier = Modifier.size(46.dp)) {
                                androidx.compose.foundation.Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ReUseTextPrimary)
                                Text("Pilih sebagai foto barang donasi", fontSize = 11.sp, color = ReUseTextSecondary)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ReUseTextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}
