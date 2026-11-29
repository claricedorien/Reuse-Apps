package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.TreeUpdate
import com.example.model.VerificationStatus
import com.example.ui.components.*
import com.example.ui.theme.TreeEditorialFont
import com.example.ui.theme.TreeMonoFont
import com.example.ui.theme.TreeTrackerPalette
import com.example.viewmodel.ReUseViewModel

@Composable
fun TreeDetailScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val contribution = uiState.selectedTreeContribution

    ForestGridBackground(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (contribution == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tree tracking record not found.",
                        fontFamily = TreeEditorialFont,
                        color = TreeTrackerPalette.WarmOffWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.navigateBack() }) {
                        Text("Back")
                    }
                }
            }
            return@ForestGridBackground
        }

        val r = contribution.redemption
        val p = contribution.plantingRecord
        val c = contribution.campaign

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
                            .testTag("btn_back_tree_detail")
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
                            text = r.treeId,
                            fontFamily = TreeMonoFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Text(
                            text = "Tree Planting Journey",
                            fontFamily = TreeEditorialFont,
                            fontSize = 11.sp,
                            color = TreeTrackerPalette.MintGlow
                        )
                    }
                }
                TreeStatusBadge(status = r.status, isDemo = r.isDemo)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Card
                item {
                    ForestGlassCard(
                        borderColor = TreeTrackerPalette.GlassBorderEmerald,
                        containerColor = TreeTrackerPalette.GlassSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Evidence Status",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 11.sp,
                                    color = TreeTrackerPalette.TextOnForestMuted
                                )
                                Text(
                                    text = p?.verificationStatus?.label ?: VerificationStatus.PENDING.label,
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (p?.verificationStatus == VerificationStatus.VERIFIED) {
                                        TreeTrackerPalette.MintGlow
                                    } else {
                                        TreeTrackerPalette.WarmOffWhite
                                    }
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TreeTrackerPalette.GlassSurface,
                                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder)
                            ) {
                                Text(
                                    text = "${r.pointsSpent} Pts Redeemed",
                                    fontFamily = TreeMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.SageGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        DetailRow("Tracking ID", r.treeId, mono = true)
                        DetailRow("Redemption Date", r.redemptionDate)
                        DetailRow("Tree Species", p?.species ?: "Pending field planting")
                        DetailRow("Planting Date", p?.plantingDate ?: "Not yet planted")
                        DetailRow("Organization", p?.partnerName ?: c?.partnerName ?: "Pending partner assignment")
                    }
                }

                // Illustrative Growth Visualization synced with status
                item {
                    TreeGrowthVisualizationCard(
                        stage = uiState.activeGrowthPreviewStage,
                        onStageSelected = { viewModel.setPreviewGrowthStage(it) },
                        isInteractiveSelector = true,
                        isVerifiedGrowth = contribution.hasVerifiedEvidence
                    )
                }

                // Interactive Tracking Timeline (5 statuses)
                item {
                    ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Tracking Timeline",
                            fontFamily = TreeEditorialFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        TreeTrackingTimeline(
                            currentStatus = r.status,
                            hasPlantingEvidence = contribution.hasVerifiedEvidence,
                            redemptionDate = r.redemptionDate,
                            plantingDate = p?.plantingDate,
                            verifiedDate = p?.verifiedAt,
                            latestUpdateDate = contribution.updates.firstOrNull()?.updateDate
                        )
                    }
                }

                // Planting Region / Location & Real Coordinates Card
                item {
                    ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = TreeTrackerPalette.MintGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Planting Location",
                                fontFamily = TreeEditorialFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (contribution.hasVerifiedLocation && !p?.plantingRegion.isNullOrBlank()) {
                            Text(
                                text = p!!.plantingRegion!!,
                                fontFamily = TreeEditorialFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TreeTrackerPalette.SageGreen
                            )

                            if (p.latitude != null && p.longitude != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Coordinates: ${p.latitude}, ${p.longitude}",
                                    fontFamily = TreeMonoFont,
                                    fontSize = 11.sp,
                                    color = TreeTrackerPalette.SoftMint
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        val uri = Uri.parse("geo:${p.latitude},${p.longitude}?q=${p.latitude},${p.longitude}(${Uri.encode(r.treeId)})")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        try {
                                            context.startActivity(mapIntent)
                                        } catch (_: Exception) {
                                            val webUri = Uri.parse("https://maps.google.com/?q=${p.latitude},${p.longitude}")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.MintGlow),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("View Planting Area on Map", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Regional reserve verified. Exact GPS pin not attached.",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 11.sp,
                                    color = TreeTrackerPalette.TextOnForestMuted
                                )
                            }
                        } else {
                            Text(
                                text = "Planting location details are not yet available.",
                                fontFamily = TreeEditorialFont,
                                fontSize = 13.sp,
                                color = TreeTrackerPalette.TextOnForestMuted
                            )
                        }
                    }
                }

                // Photo Gallery & Growth Updates
                item {
                    ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Field Photos & Growth Updates",
                                fontFamily = TreeEditorialFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                            if (r.isDemo) {
                                DemoLabelBadge()
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        val photoUpdates = contribution.updates.filter {
                            !it.imageUrl.isNullOrBlank() || !it.drawableResName.isNullOrBlank()
                        }

                        if (photoUpdates.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(photoUpdates) { upd ->
                                    TreeEvidencePhotoCard(update = upd, isDemo = r.isDemo || upd.isDemo)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (contribution.updates.isEmpty()) {
                            Text(
                                text = "No field observations or photographs have been uploaded yet. Evidence appears here once submitted by an authorized planting partner.",
                                fontFamily = TreeEditorialFont,
                                fontSize = 12.sp,
                                color = TreeTrackerPalette.TextOnForestMuted,
                                lineHeight = 17.sp
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                contribution.updates.forEach { upd ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0x1E0E2118),
                                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = upd.growthStageLabel ?: "Field Observation",
                                                    fontFamily = TreeEditorialFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TreeTrackerPalette.MintGlow
                                                )
                                                Text(
                                                    text = upd.updateDate,
                                                    fontFamily = TreeMonoFont,
                                                    fontSize = 10.sp,
                                                    color = TreeTrackerPalette.TextOnForestMuted
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = upd.notes,
                                                fontFamily = TreeEditorialFont,
                                                fontSize = 12.sp,
                                                color = TreeTrackerPalette.SageGreen,
                                                lineHeight = 17.sp
                                            )
                                            if (!upd.verifiedBy.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Verified by ${upd.verifiedBy} (${upd.verificationDate ?: upd.updateDate})",
                                                    fontFamily = TreeEditorialFont,
                                                    fontSize = 10.sp,
                                                    color = TreeTrackerPalette.SoftMint
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = TreeEditorialFont,
            fontSize = 12.sp,
            color = TreeTrackerPalette.TextOnForestMuted
        )
        Text(
            text = value,
            fontFamily = if (mono) TreeMonoFont else TreeEditorialFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TreeTrackerPalette.WarmOffWhite
        )
    }
}

@Composable
private fun TreeEvidencePhotoCard(
    update: TreeUpdate,
    isDemo: Boolean
) {
    Box(
        modifier = Modifier
            .width(220.dp)
            .height(155.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(TreeTrackerPalette.ForestCanvasDark)
    ) {
        if (!update.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = update.imageUrl,
                contentDescription = update.growthStageLabel ?: "Planting evidence photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val drawableId = when (update.drawableResName) {
                "img_demo_tree_growth_1795954930152" -> R.drawable.img_demo_tree_growth_1795954930152
                else -> R.drawable.img_demo_tree_planting_1795954930492
            }
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = update.growthStageLabel ?: "Demo planting evidence photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isDemo) {
            DemoLabelBadge(
                label = "DEMO PHOTO",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
        }

        Surface(
            color = Color(0xB80E2118),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Text(
                text = "${update.growthStageLabel ?: "Evidence"} • ${update.updateDate}",
                fontFamily = TreeEditorialFont,
                fontSize = 10.sp,
                color = TreeTrackerPalette.WarmOffWhite,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}
