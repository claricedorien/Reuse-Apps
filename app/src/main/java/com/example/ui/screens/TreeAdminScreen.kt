package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TreeContribution
import com.example.model.TreeTrackingStatus
import com.example.ui.components.DemoLabelBadge
import com.example.ui.components.ForestGlassCard
import com.example.ui.components.ForestGridBackground
import com.example.ui.components.TreeStatusBadge
import com.example.ui.theme.TreeEditorialFont
import com.example.ui.theme.TreeMonoFont
import com.example.ui.theme.TreeTrackerPalette
import com.example.util.ImageUploadHelper
import com.example.viewmodel.ReUseViewModel
import kotlinx.coroutines.launch

@Composable
fun TreeAdminScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.initTreeTracker(context)
    }

    var selectedRedemptionId by remember { mutableStateOf<String?>(null) }
    var configPointsInput by remember(uiState.treePointsRequired) { mutableStateOf(uiState.treePointsRequired.toString()) }
    var speciesInput by remember { mutableStateOf("") }
    var plantingDateInput by remember { mutableStateOf("") }
    var regionInput by remember { mutableStateOf("") }
    var partnerNameInput by remember { mutableStateOf("") }
    var latInput by remember { mutableStateOf("") }
    var lngInput by remember { mutableStateOf("") }
    var observationNotes by remember { mutableStateOf("") }
    var verificationNotes by remember { mutableStateOf("") }
    var growthStageInput by remember { mutableStateOf("6-Month Canopy Check") }
    var growthNotesInput by remember { mutableStateOf("") }
    var attachedPhotoUri by remember { mutableStateOf<String?>(null) }
    var useDemoSamplePhoto by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = ImageUploadHelper.processUriImage(context, uri, angleLabel = "Planting Evidence")
                if (res is ImageUploadHelper.ImageValidationResult.Success) {
                    attachedPhotoUri = res.uploadedImage.uriString
                    useDemoSamplePhoto = false
                }
            }
        }
    }

    val selectedTree: TreeContribution? = uiState.adminTreeContributions.find {
        it.redemption.id == selectedRedemptionId
    } ?: uiState.adminTreeContributions.firstOrNull()

    ForestGridBackground(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_back_tree_admin")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TreeTrackerPalette.WarmOffWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Partner & Admin Verification",
                            fontFamily = TreeEditorialFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Text(
                            text = "Authorized Tree Planting Operations",
                            fontFamily = TreeEditorialFont,
                            fontSize = 11.sp,
                            color = TreeTrackerPalette.MintGlow
                        )
                    }
                }
                DemoLabelBadge(label = "DEMO WORKFLOW")
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Honest Demonstration Disclaimer
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = TreeTrackerPalette.AmberDemoBg,
                        border = BorderStroke(1.dp, TreeTrackerPalette.AmberDemo.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Demonstration Partner Verification Workflow",
                                fontFamily = TreeEditorialFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                            Text(
                                text = "No external planting partner API is connected yet. This portal demonstrates how authorized administrators and verified partners assign campaigns, upload dated evidence, and maintain an immutable audit trail. Regular user accounts cannot mark their own trees as planted or verified.",
                                fontFamily = TreeEditorialFont,
                                fontSize = 11.sp,
                                color = TreeTrackerPalette.SageGreen,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Role Authorization Gate
                item {
                    ForestGlassCard(
                        borderColor = if (uiState.isTreeAdminAuthorized) TreeTrackerPalette.GlassBorderEmerald else TreeTrackerPalette.GlassBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiState.isTreeAdminAuthorized) "Authorized Admin / Partner Active" else "Standard User Role (Read-Only)",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.WarmOffWhite
                                )
                                Text(
                                    text = if (uiState.isTreeAdminAuthorized) {
                                        "Actions are recorded under ${uiState.currentUserHandle} in the audit log."
                                    } else {
                                        "Regular users cannot verify planting. Enable authorized partner role for demonstration."
                                    },
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 11.sp,
                                    color = TreeTrackerPalette.SageGreen,
                                    lineHeight = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = uiState.isTreeAdminAuthorized,
                                onCheckedChange = { viewModel.authorizeTreeAdminRole(context, it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TreeTrackerPalette.ForestCanvasDark,
                                    checkedTrackColor = TreeTrackerPalette.MintGlow
                                ),
                                modifier = Modifier.testTag("switch_admin_role")
                            )
                        }
                    }
                }

                if (uiState.isTreeAdminAuthorized) {
                    // Configurable Points Rule
                    item {
                        ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Redemption Rule Configuration",
                                fontFamily = TreeEditorialFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Default pitch rule: 500 ReUse Points = 1 Tree Planting Contribution (configurable).",
                                fontFamily = TreeEditorialFont,
                                fontSize = 11.sp,
                                color = TreeTrackerPalette.TextOnForestMuted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = configPointsInput,
                                    onValueChange = { configPointsInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Points / Tree", fontSize = 12.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = treeAdminFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val parsed = configPointsInput.toIntOrNull()
                                        if (parsed != null && parsed >= 50) {
                                            viewModel.adminUpdatePointsPerTree(parsed)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TreeTrackerPalette.EmeraldHighlight,
                                        contentColor = TreeTrackerPalette.ForestCanvasDark
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Save", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Select Redemption Request
                    item {
                        ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Redemption Queue (${uiState.adminTreeContributions.size})",
                                fontFamily = TreeEditorialFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (uiState.adminTreeContributions.isEmpty()) {
                                Text(
                                    text = "No redemption requests found.",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 12.sp,
                                    color = TreeTrackerPalette.TextOnForestMuted
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    uiState.adminTreeContributions.forEach { item ->
                                        val isSel = selectedTree?.redemption?.id == item.redemption.id
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSel) Color(0x2B10B981) else TreeTrackerPalette.GlassSurface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSel) TreeTrackerPalette.MintGlow else TreeTrackerPalette.GlassBorder
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { selectedRedemptionId = item.redemption.id }
                                                .testTag("admin_select_${item.redemption.treeId}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.redemption.treeId,
                                                        fontFamily = TreeMonoFont,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TreeTrackerPalette.WarmOffWhite
                                                    )
                                                    Text(
                                                        text = "${item.redemption.pointsSpent} Pts • ${item.redemption.redemptionDate}",
                                                        fontFamily = TreeEditorialFont,
                                                        fontSize = 11.sp,
                                                        color = TreeTrackerPalette.TextOnForestMuted
                                                    )
                                                }
                                                TreeStatusBadge(status = item.redemption.status, isDemo = item.redemption.isDemo)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Active Management Panel for Selected Contribution
                    if (selectedTree != null) {
                        val r = selectedTree.redemption
                        item {
                            ForestGlassCard(
                                borderColor = TreeTrackerPalette.GlassBorderEmerald,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Manage ${r.treeId}",
                                    fontFamily = TreeMonoFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.WarmOffWhite
                                )
                                Text(
                                    text = "Current Status: ${r.status.title}",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 12.sp,
                                    color = TreeTrackerPalette.MintGlow
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Step 1: Assign Campaign
                                Text(
                                    text = "1. Assign Planting Campaign",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.SageGreen
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                uiState.plantingCampaigns.forEach { camp ->
                                    OutlinedButton(
                                        onClick = { viewModel.adminAssignCampaign(r.id, camp.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.WarmOffWhite),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = "Assign: ${camp.campaignName}",
                                            fontFamily = TreeEditorialFont,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = TreeTrackerPalette.GlassBorder,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                )

                                // Step 2: Record Planting & Evidence
                                Text(
                                    text = "2. Record Field Planting & Upload Evidence",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.SageGreen
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = speciesInput,
                                        onValueChange = { speciesInput = it },
                                        label = { Text("Tree Species (e.g. Rhizophora mucronata)") },
                                        singleLine = true,
                                        colors = treeAdminFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = plantingDateInput,
                                        onValueChange = { plantingDateInput = it },
                                        label = { Text("Planting Date (e.g. 29 Nov 2026)") },
                                        singleLine = true,
                                        colors = treeAdminFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = regionInput,
                                        onValueChange = { regionInput = it },
                                        label = { Text("Planting Region / Reserve") },
                                        singleLine = true,
                                        colors = treeAdminFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = partnerNameInput,
                                        onValueChange = { partnerNameInput = it },
                                        label = { Text("Partner Organization") },
                                        singleLine = true,
                                        colors = treeAdminFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = latInput,
                                            onValueChange = { latInput = it },
                                            label = { Text("Lat (optional)") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            colors = treeAdminFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = lngInput,
                                            onValueChange = { lngInput = it },
                                            label = { Text("Lng (optional)") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            colors = treeAdminFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = observationNotes,
                                        onValueChange = { observationNotes = it },
                                        label = { Text("Field Observation Notes") },
                                        colors = treeAdminFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.MintGlow),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Pick Photo", fontSize = 12.sp)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                useDemoSamplePhoto = !useDemoSamplePhoto
                                                if (useDemoSamplePhoto) attachedPhotoUri = null
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, TreeTrackerPalette.AmberDemo.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.AmberDemo),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = if (useDemoSamplePhoto) "Demo Photo ✓" else "Use DEMO Photo",
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.adminRecordPlanting(
                                                redemptionId = r.id,
                                                species = speciesInput.ifBlank { "Rhizophora mucronata" },
                                                plantingDate = plantingDateInput.ifBlank { "29 Nov 2026" },
                                                plantingRegion = regionInput.ifBlank { selectedTree.campaign?.location ?: "Coastal Restoration Plot" },
                                                partnerName = partnerNameInput.ifBlank { selectedTree.campaign?.partnerName ?: "[DEMO] Partner Verification Team" },
                                                latitude = latInput.toDoubleOrNull(),
                                                longitude = lngInput.toDoubleOrNull(),
                                                observationNotes = observationNotes.ifBlank { "Sapling planted and staked; photo evidence uploaded." },
                                                imageUriString = attachedPhotoUri,
                                                demoDrawableName = if (useDemoSamplePhoto) "img_demo_tree_planting_1795954930492" else null
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TreeTrackerPalette.EmeraldHighlight,
                                            contentColor = TreeTrackerPalette.ForestCanvasDark
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_admin_record_planting")
                                    ) {
                                        Text("Submit Planting & Evidence", fontWeight = FontWeight.Bold)
                                    }
                                }

                                HorizontalDivider(
                                    color = TreeTrackerPalette.GlassBorder,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                )

                                // Step 3: Verify Planting
                                Text(
                                    text = "3. Verify & Approve Planting Evidence",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.SageGreen
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = verificationNotes,
                                    onValueChange = { verificationNotes = it },
                                    label = { Text("Verification Review Notes") },
                                    colors = treeAdminFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.adminVerifyPlanting(
                                            redemptionId = r.id,
                                            verificationNotes = verificationNotes.ifBlank { "Evidence photo and regional planting log verified." }
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TreeTrackerPalette.MintGlow,
                                        contentColor = TreeTrackerPalette.ForestCanvasDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_admin_verify_planting")
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve & Mark Planting Verified", fontWeight = FontWeight.Bold)
                                }

                                HorizontalDivider(
                                    color = TreeTrackerPalette.GlassBorder,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                )

                                // Step 4: Publish Growth Update
                                Text(
                                    text = "4. Publish Verified Growth Update",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.SageGreen
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = growthStageInput,
                                    onValueChange = { growthStageInput = it },
                                    label = { Text("Update Stage Title") },
                                    singleLine = true,
                                    colors = treeAdminFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = growthNotesInput,
                                    onValueChange = { growthNotesInput = it },
                                    label = { Text("Growth Observation") },
                                    colors = treeAdminFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        viewModel.adminPublishGrowthUpdate(
                                            redemptionId = r.id,
                                            notes = growthNotesInput.ifBlank { "Healthy foliage growth confirmed during partner site visit." },
                                            growthStageLabel = growthStageInput,
                                            imageUriString = attachedPhotoUri,
                                            demoDrawableName = if (useDemoSamplePhoto) "img_demo_tree_growth_1795954930152" else null
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TreeTrackerPalette.GlassSurfaceElevated,
                                        contentColor = TreeTrackerPalette.WarmOffWhite
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_admin_publish_growth")
                                ) {
                                    Text("Publish Growth Update", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Audit Trail for Selected Tree
                        if (selectedTree.auditLogs.isNotEmpty()) {
                            item {
                                ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Audit Trail (${selectedTree.auditLogs.size} events)",
                                        fontFamily = TreeEditorialFont,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TreeTrackerPalette.WarmOffWhite
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    selectedTree.auditLogs.forEach { log ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0x1C0E2118),
                                            border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "${log.action} • ${log.actorRole}",
                                                        fontFamily = TreeMonoFont,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TreeTrackerPalette.MintGlow
                                                    )
                                                    Text(
                                                        text = log.timestamp,
                                                        fontFamily = TreeMonoFont,
                                                        fontSize = 10.sp,
                                                        color = TreeTrackerPalette.TextOnForestMuted
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = log.details,
                                                    fontFamily = TreeEditorialFont,
                                                    fontSize = 11.sp,
                                                    color = TreeTrackerPalette.SageGreen
                                                )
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
    }
}

@Composable
private fun treeAdminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TreeTrackerPalette.WarmOffWhite,
    unfocusedTextColor = TreeTrackerPalette.SageGreen,
    focusedBorderColor = TreeTrackerPalette.MintGlow,
    unfocusedBorderColor = TreeTrackerPalette.GlassBorder,
    focusedLabelColor = TreeTrackerPalette.MintGlow,
    unfocusedLabelColor = TreeTrackerPalette.TextOnForestMuted,
    cursorColor = TreeTrackerPalette.MintGlow
)
