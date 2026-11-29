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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MarketplaceCategory
import com.example.model.CategoryRegistry
import com.example.model.Product
import com.example.model.UploadedProductImage
import com.example.ui.theme.*
import com.example.viewmodel.ReUseViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    BackHandler {
        viewModel.navigateBack()
    }

    // Form states
    var productName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Elektronik") }
    var subcategory by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Jakarta Selatan") }
    var description by remember { mutableStateOf("") }
    var showSampleDialog by remember { mutableStateOf(false) }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    // Auto-fill from AI inspection when inspection succeeds
    LaunchedEffect(uiState.aiInspectionResult) {
        uiState.aiInspectionResult?.let { result ->
            productName = result.productName
            category = result.category
            priceText = result.recommendedPrice.toString()
            description = result.description
        }
    }

    // Photo picker launcher (Multiple media)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        uris.forEach { uri ->
            viewModel.addUploadedImageUri(context, uri)
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.addCameraImageBitmap(context, bitmap)
        }
    }

    // Camera permission request launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(context, "Izin kamera diperlukan untuk mengambil foto langsung.", Toast.LENGTH_SHORT).show()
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

    val uploadedImages = uiState.uploadedImages
    val isScanningAI = uiState.isScanningAI
    val aiScanCompleted = uiState.aiScanCompleted
    val aiResult = uiState.aiInspectionResult

    val isFormReadyToPublish = uploadedImages.isNotEmpty() &&
            aiScanCompleted &&
            productName.isNotBlank() &&
            (priceText.toLongOrNull() ?: 0L) > 0L &&
            !isScanningAI

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ReUseBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { viewModel.navigateBack() },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("btn_back_sell")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ReUseTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Jual Barang Bekas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = "Verifikasi kondisi fisik dengan ReUse Vision AI",
                        fontSize = 12.sp,
                        color = ReUseTextSecondary
                    )
                }
            }
        }

        // Section 1: Photo Upload Box
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ReUseSurface),
                border = BorderStroke(1.dp, ReUseCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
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
                                text = "Foto Barang dari Berbagai Sudut",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextPrimary
                            )
                        }

                        Surface(
                            color = if (uploadedImages.isNotEmpty()) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${uploadedImages.size}/5 Foto",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uploadedImages.isNotEmpty()) Color(0xFF166534) else ReUseTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Unggah minimal 1 foto barang asli. AI akan menganalisis keausan fisik, goresan, dan memverifikasi kelayakan.",
                        fontSize = 12.sp,
                        color = ReUseTextSecondary,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action buttons to add photos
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
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_pick_gallery"),
                            enabled = !uiState.isUploadingImage && !isScanningAI && uploadedImages.size < 5
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Galeri",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = { onLaunchCamera() },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_take_camera"),
                            enabled = !uiState.isUploadingImage && !isScanningAI && uploadedImages.size < 5
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kamera",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        FilledTonalButton(
                            onClick = { showSampleDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFEDE9FE),
                                contentColor = ReUseAIPurple
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("btn_pick_sample"),
                            enabled = !uiState.isUploadingImage && !isScanningAI && uploadedImages.size < 5
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sampel Uji",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Upload Progress Indicator
                    if (uiState.isUploadingImage) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = ReUsePrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Menyimpan dan mengoptimalkan foto...",
                                fontSize = 12.sp,
                                color = ReUseTextSecondary
                            )
                        }
                    }

                    // Upload Error Banner
                    if (uiState.imageUploadError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.imageUploadError ?: "",
                                    fontSize = 12.sp,
                                    color = Color(0xFFB91C1C),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Display Uploaded Photo Previews
                    if (uploadedImages.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Foto Terunggah (${uploadedImages.size}):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReUseTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(uploadedImages, key = { it.id }) { img ->
                                UploadedPhotoItem(
                                    image = img,
                                    onDelete = { viewModel.removeUploadedImage(img.id) },
                                    onSetPrimary = { viewModel.setPrimaryUploadedImage(img.id) }
                                )
                            }
                        }
                    } else {
                        // Empty state placeholder
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Belum ada foto yang diunggah",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ReUseTextSecondary
                                )
                                Text(
                                    text = "Upload minimal 1 foto untuk memulai AI Quality Check",
                                    fontSize = 11.sp,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: AI Quality Check Card
        item {
            val cardBg by animateColorAsState(
                targetValue = if (aiScanCompleted) Color(0xFFF0FDF4) else Color(0xFFFAF5FF),
                label = "aiCardBg"
            )
            val cardBorder by animateColorAsState(
                targetValue = if (aiScanCompleted) Color(0xFF86EFAC) else Color(0xFFD8B4FE),
                label = "aiCardBorder"
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (aiScanCompleted) Color(0xFF16A34A) else ReUseAIPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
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

                        if (aiScanCompleted && aiResult != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${aiResult.conditionScore}/100 Lolos",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!aiScanCompleted && !isScanningAI) {
                        Text(
                            text = "Model Gemini Vision AI akan memproses piksel foto secara multimodal untuk mengenali jenis barang, menghitung skor fisik, dan mengestimasi harga pasar IDR yang adil.",
                            fontSize = 12.sp,
                            color = ReUseTextSecondary,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Trigger scan button
                        Button(
                            onClick = {
                                if (uploadedImages.isEmpty()) {
                                    Toast.makeText(context, "Upload minimal 1 foto barang untuk memulai AI Quality Check.", Toast.LENGTH_LONG).show()
                                } else {
                                    viewModel.runAiQualityInspection(context)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uploadedImages.isNotEmpty()) ReUsePrimary else Color(0xFF94A3B8)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_run_ai_scan")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uploadedImages.isNotEmpty()) "Mulai AI Quality Check (${uploadedImages.size} Foto)" else "Upload Foto Terlebih Dahulu",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        if (uploadedImages.isEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "⚠️ Upload minimal 1 foto barang untuk memulai AI Quality Check.",
                                fontSize = 11.sp,
                                color = Color(0xFFDC2626),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else if (isScanningAI) {
                        // Live AI Scanning Animation
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = ReUseAIPurple,
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Gemini Vision AI sedang menganalisis piksel foto...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseAIPurple
                            )
                            Text(
                                text = "Mendeteksi keausan fisik, goresan, kategori, dan estimasi harga pasar...",
                                fontSize = 11.sp,
                                color = ReUseTextSecondary
                            )
                        }
                    } else if (aiResult != null) {
                        // Scan Results Details
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Hasil Inspeksi AI:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534)
                                )
                                Text(
                                    text = "Grade: ${aiResult.conditionGrade}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534)
                                )
                            }

                            // Highlights
                            if (aiResult.highlights.isNotEmpty()) {
                                Surface(
                                    color = Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Keunggulan Fisik Terdeteksi:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                        aiResult.highlights.forEach { hl ->
                                            Text(
                                                text = "✓ $hl",
                                                fontSize = 11.sp,
                                                color = Color(0xFF14532D)
                                            )
                                        }
                                    }
                                }
                            }

                            // Defects
                            if (aiResult.defects.isNotEmpty()) {
                                Surface(
                                    color = Color(0xFFFEF2F2),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Temuan Cacat / Keausan:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB91C1C)
                                        )
                                        aiResult.defects.forEach { defect ->
                                            Text(
                                                text = "• $defect",
                                                fontSize = 11.sp,
                                                color = Color(0xFF7F1D1D)
                                            )
                                        }
                                    }
                                }
                            }

                            // Price recommendation banner
                            Surface(
                                color = Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Rekomendasi Harga Pasar:",
                                            fontSize = 11.sp,
                                            color = Color(0xFF1E40AF),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Rp${String.format("%,d", aiResult.suggestedPriceMin).replace(',', '.')} - Rp${String.format("%,d", aiResult.suggestedPriceMax).replace(',', '.')}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E3A8A)
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            priceText = aiResult.recommendedPrice.toString()
                                            Toast.makeText(context, "Harga diterapkan: Rp${String.format("%,d", aiResult.recommendedPrice).replace(',', '.')}", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Pakai", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Re-scan action
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { viewModel.runAiQualityInspection(context) }
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pindai Ulang AI", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Scan Error Banner
                    if (uiState.aiScanError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI Quality Check Gagal",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB91C1C)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = uiState.aiScanError ?: "",
                                    fontSize = 11.sp,
                                    color = Color(0xFF7F1D1D),
                                    lineHeight = 15.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.runAiQualityInspection(context) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Coba Lagi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Product Form Fields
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
                    Text(
                        text = "Informasi & Detail Penjualan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )

                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Nama Barang") },
                        placeholder = { Text("Contoh: Kursi Kerja Ergonomis Mesh Hitam") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_product_name")
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            // Numeric only
                            priceText = input.filter { it.isDigit() }
                        },
                        label = { Text("Harga Jual (Rp)") },
                        placeholder = { Text("Contoh: 1250000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_price")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = { Text("Brand / Merek") },
                            placeholder = { Text("Contoh: Apple, Sony") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_brand")
                        )

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Model / Seri") },
                            placeholder = { Text("Contoh: WH-1000XM4") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_model")
                        )
                    }

                    // Category dropdown with available categories
                    ExposedDropdownMenuBox(
                        expanded = isCategoryDropdownExpanded,
                        onExpandedChange = { isCategoryDropdownExpanded = !isCategoryDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori Marketplace") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryDropdownExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("input_category")
                        )
                        ExposedDropdownMenu(
                            expanded = isCategoryDropdownExpanded,
                            onDismissRequest = { isCategoryDropdownExpanded = false }
                        ) {
                            CategoryRegistry.categories.filter { it.name != "Semua" }.forEach { catItem ->
                                DropdownMenuItem(
                                    text = { Text("${catItem.iconEmoji} ${catItem.name}") },
                                    onClick = {
                                        category = catItem.name
                                        subcategory = catItem.subcategories.firstOrNull { it != "Semua" } ?: ""
                                        isCategoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Lokasi Penjual") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_location")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi Barang") },
                        placeholder = { Text("Jelaskan kondisi fisik, kelengkapan, dan riwayat pemakaian...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_description")
                    )
                }
            }
        }

        // Section 4: Submit Button & Validation Status
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val priceLong = priceText.toLongOrNull() ?: 500000L
                        val primaryImage = uploadedImages.firstOrNull { it.isPrimary } ?: uploadedImages.firstOrNull()
                        val otherImages = uploadedImages.filterNot { it.id == primaryImage?.id }.map { it.uriString }

                        val newProduct = Product(
                            id = "prod_${UUID.randomUUID()}",
                            name = productName.trim(),
                            price = priceLong,
                            category = category.trim(),
                            subcategory = subcategory.takeIf { it.isNotBlank() },
                            brand = brand.takeIf { it.isNotBlank() },
                            model = model.takeIf { it.isNotBlank() },
                            conditionScore = aiResult?.conditionScore ?: 90,
                            conditionGrade = aiResult?.conditionGrade ?: "Excellent",
                            aiMatch = 95,
                            isAiVerified = true,
                            location = location.trim(),
                            imageUri = primaryImage?.uriString,
                            additionalImageUris = otherImages,
                            overallCondition = aiResult?.overallCondition ?: "Kondisi Fisik Baik",
                            batteryHealth = aiResult?.batteryHealth,
                            screenCondition = aiResult?.screenCondition,
                            bodyCondition = aiResult?.bodyCondition ?: "Fisik terawat",
                            aiRecommendation = aiResult?.aiRecommendation ?: "Lolos verifikasi ReUse Vision AI",
                            defects = aiResult?.defects ?: emptyList(),
                            highlights = aiResult?.highlights ?: emptyList(),
                            suggestedPriceMin = aiResult?.suggestedPriceMin,
                            suggestedPriceMax = aiResult?.suggestedPriceMax,
                            diagnosticAttributes = aiResult?.diagnosticAttributes ?: emptyMap(),
                            description = description.ifBlank { "Barang bekas terawat lulus inspeksi ReUse AI." }
                        )

                        viewModel.addNewProduct(newProduct)
                        viewModel.openProductDetail(newProduct)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormReadyToPublish) Color(0xFF166534) else Color(0xFF94A3B8)
                    ),
                    enabled = isFormReadyToPublish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_publish_product")
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Terbitkan Barang Sekarang",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Helpful validation hint if not yet ready
                if (!isFormReadyToPublish) {
                    val missingRequirements = buildList {
                        if (uploadedImages.isEmpty()) add("Upload minimal 1 foto barang")
                        if (!aiScanCompleted) add("Selesaikan AI Quality Check")
                        if (productName.isBlank()) add("Isi nama barang")
                        if ((priceText.toLongOrNull() ?: 0L) <= 0L) add("Masukkan harga jual yang valid")
                    }

                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Langkah tersisa sebelum dapat menerbitkan:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ReUseTextSecondary
                            )
                            missingRequirements.forEach { req ->
                                Text(
                                    text = "• $req",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog for Instant Sample Selection
    if (showSampleDialog) {
        SampleProductSelectorDialog(
            onDismiss = { showSampleDialog = false },
            onSelectSample = { resId, label ->
                viewModel.addSampleImageResource(context, resId, label)
                showSampleDialog = false
            }
        )
    }
}

@Composable
private fun UploadedPhotoItem(
    image: UploadedProductImage,
    onDelete: () -> Unit,
    onSetPrimary: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (image.isPrimary) 2.dp else 1.dp,
            color = if (image.isPrimary) ReUsePrimary else Color(0xFFCBD5E1)
        ),
        color = Color.White,
        modifier = Modifier
            .width(110.dp)
            .height(130.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = image.uriString,
                contentDescription = image.angleLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Primary Badge
            if (image.isPrimary) {
                Surface(
                    color = ReUsePrimary,
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = "Utama",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            } else {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clickable { onSetPrimary() }
                ) {
                    Text(
                        text = "Set Utama",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(26.dp)
                    .padding(2.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Hapus Foto",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }

            // Bottom label
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Text(
                    text = image.angleLabel,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Dialog allowing the user to select real test secondhand goods across varied categories.
 * Ensures instant testing on emulator with real image pixels.
 */
@Composable
private fun SampleProductSelectorDialog(
    onDismiss: () -> Unit,
    onSelectSample: (resId: Int, label: String) -> Unit
) {
    val samples = listOf(
        Triple(R.drawable.img_ergonomic_chair_1791272402380, "Kursi Kerja Mesh (Furniture)", "Kursi"),
        Triple(R.drawable.img_uniqlo_flannel_1791272364720, "Kemeja Flannel (Fashion)", "Kemeja"),
        Triple(R.drawable.img_apple_watch_1791272320544, "Apple Watch (Aksesoris)", "Smartwatch"),
        Triple(R.drawable.img_logitech_mouse_1791272336385, "Mouse Wireless (Elektronik)", "Mouse"),
        Triple(R.drawable.img_sony_headphones_1791272304529, "Headphone ANC (Audio)", "Headphone"),
        Triple(R.drawable.img_thinkpad_laptop_1791272380177, "ThinkPad Laptop (Komputer)", "Laptop")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ReUseSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pilih Sampel Foto Uji",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReUseTextPrimary
                        )
                        Text(
                            text = "Gunakan foto barang asli untuk menguji AI Vision",
                            fontSize = 11.sp,
                            color = ReUseTextSecondary
                        )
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSample(resId, label) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(46.dp)
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = resId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ReUseTextPrimary
                                )
                                Text(
                                    text = "Klik untuk memasukkan sebagai foto barang",
                                    fontSize = 11.sp,
                                    color = ReUseTextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = ReUseTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
