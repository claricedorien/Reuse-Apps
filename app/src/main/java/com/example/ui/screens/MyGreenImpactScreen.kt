package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TreeContribution
import com.example.model.TreeTrackingStatus
import com.example.ui.components.*
import com.example.ui.theme.TreeEditorialFont
import com.example.ui.theme.TreeMonoFont
import com.example.ui.theme.TreeTrackerPalette
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyGreenImpactScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var showNotifSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.initTreeTracker(context)
    }

    val displayedTrees = if (uiState.isTreeDemoMode) {
        uiState.demoTreeContributions
    } else {
        uiState.realTreeContributions
    }

    val stats = if (uiState.isTreeDemoMode) {
        com.example.model.TreeTrackerStats(
            totalPointsRedeemed = displayedTrees.sumOf { it.redemption.pointsSpent },
            totalContributions = displayedTrees.size,
            verifiedPlantedCount = displayedTrees.count {
                it.redemption.status == TreeTrackingStatus.PLANTING_VERIFIED ||
                    it.redemption.status == TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE
            },
            pendingContributionsCount = displayedTrees.count {
                it.redemption.status != TreeTrackingStatus.PLANTING_VERIFIED &&
                    it.redemption.status != TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE
            }
        )
    } else {
        uiState.treeTrackerStats
    }

    val treeNotifications = uiState.donationNotifications.filter {
        it.type.startsWith("TREE_")
    }

    ForestGridBackground(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Editorial Top App Bar on Forest Canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_back_green_impact")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TreeTrackerPalette.WarmOffWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "My Green Impact",
                            fontFamily = TreeEditorialFont,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Text(
                            text = "Your Points. Real Trees. Real Impact.",
                            fontFamily = TreeEditorialFont,
                            fontSize = 11.sp,
                            color = TreeTrackerPalette.MintGlow
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { showNotifSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_tree_notifications")
                    ) {
                        BadgedBox(
                            badge = {
                                if (treeNotifications.isNotEmpty()) {
                                    Badge(containerColor = TreeTrackerPalette.EmeraldHighlight) {
                                        Text("${treeNotifications.size}", fontSize = 9.sp, color = TreeTrackerPalette.ForestCanvasDark)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Tree notifications",
                                tint = TreeTrackerPalette.SageGreen
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.openTreeAdmin() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_open_tree_admin")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Partner & Admin Verification Portal",
                            tint = TreeTrackerPalette.SageGreen
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mode Switcher: Real Account vs Interactive Demo Mode
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = TreeTrackerPalette.GlassSurface,
                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ModeTogglePill(
                                label = "My Account (${uiState.realTreeContributions.size})",
                                selected = !uiState.isTreeDemoMode,
                                onClick = { viewModel.setTreeDemoMode(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_tree_real_mode")
                            )
                            ModeTogglePill(
                                label = "Demo Sandbox (${uiState.demoTreeContributions.size})",
                                selected = uiState.isTreeDemoMode,
                                onClick = { viewModel.setTreeDemoMode(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_tree_demo_mode")
                            )
                        }
                    }
                }

                // Demo Mode Banner (explicitly labels all demo records)
                if (uiState.isTreeDemoMode) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = TreeTrackerPalette.AmberDemoBg,
                            border = BorderStroke(1.dp, TreeTrackerPalette.AmberDemo.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DemoLabelBadge(label = "DEMO MODE")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Interactive Tree Journey Sandbox",
                                        fontFamily = TreeEditorialFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TreeTrackerPalette.WarmOffWhite
                                    )
                                }
                                Text(
                                    text = "All records, locations, partners, and photos in Demo Mode are fictional examples labeled DEMO. No real ReUse Points are deducted and no real planting claims are created.",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 11.sp,
                                    color = TreeTrackerPalette.SageGreen,
                                    lineHeight = 16.sp
                                )
                                Button(
                                    onClick = { viewModel.redeemDemoTree(context) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TreeTrackerPalette.AmberDemo,
                                        contentColor = TreeTrackerPalette.DarkCharcoal
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_redeem_demo_tree")
                                ) {
                                    Icon(Icons.Default.Park, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Simulate Demo Point Redemption",
                                        fontFamily = TreeEditorialFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // A. Impact Hero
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
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0x2810B981),
                                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald)
                            ) {
                                Text(
                                    text = "REUSE TREE TRACKER",
                                    fontFamily = TreeMonoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.MintGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = TreeTrackerPalette.GlassSurface,
                                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder)
                            ) {
                                Text(
                                    text = "${String.format("%,d", uiState.userPoints).replace(',', '.')} Pts Available",
                                    fontFamily = TreeMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.WarmOffWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Your Points Are Growing Something Greater.",
                            fontFamily = TreeEditorialFont,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp,
                            color = TreeTrackerPalette.WarmOffWhite
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Follow the journey of every tree you help bring to life.",
                            fontFamily = TreeEditorialFont,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TreeTrackerPalette.SageGreen
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        TreeGrowthVisualizationCard(
                            stage = uiState.activeGrowthPreviewStage,
                            onStageSelected = { viewModel.setPreviewGrowthStage(it) },
                            isInteractiveSelector = true,
                            isVerifiedGrowth = displayedTrees.any { it.hasVerifiedEvidence }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.POINTS_REWARD) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TreeTrackerPalette.EmeraldHighlight,
                                    contentColor = TreeTrackerPalette.ForestCanvasDark
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_go_to_redeem_tree")
                            ) {
                                Icon(Icons.Default.Park, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Redeem (${uiState.treePointsRequired} Pts)",
                                    fontFamily = TreeEditorialFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.openTreeAdmin() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = TreeTrackerPalette.SageGreen
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_partner_portal_cta")
                            ) {
                                Text(
                                    text = "Partner Portal",
                                    fontFamily = TreeEditorialFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // B. Tree Statistics (strictly derived from stored records)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.isTreeDemoMode) "Demo Impact Metrics" else "Verified Impact Statistics",
                                fontFamily = TreeEditorialFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.WarmOffWhite
                            )
                            if (uiState.isTreeDemoMode) {
                                DemoLabelBadge()
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isWide = maxWidth >= 600.dp
                            if (isWide) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    StatGlassTile(
                                        label = "Points Redeemed",
                                        value = "${stats.totalPointsRedeemed}",
                                        accent = TreeTrackerPalette.MintGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatGlassTile(
                                        label = "Total Contributions",
                                        value = "${stats.totalContributions}",
                                        accent = TreeTrackerPalette.SageGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatGlassTile(
                                        label = "Verified Planted",
                                        value = "${stats.verifiedPlantedCount}",
                                        accent = TreeTrackerPalette.EmeraldHighlight,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatGlassTile(
                                        label = "Pending Planting",
                                        value = "${stats.pendingContributionsCount}",
                                        accent = Color(0xFFBAE6FD),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatGlassTile(
                                            label = "Total Points Redeemed",
                                            value = "${stats.totalPointsRedeemed}",
                                            accent = TreeTrackerPalette.MintGlow,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatGlassTile(
                                            label = "Total Contributions",
                                            value = "${stats.totalContributions}",
                                            accent = TreeTrackerPalette.SageGreen,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatGlassTile(
                                            label = "Trees Verified Planted",
                                            value = "${stats.verifiedPlantedCount}",
                                            accent = TreeTrackerPalette.EmeraldHighlight,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatGlassTile(
                                            label = "Pending Contributions",
                                            value = "${stats.pendingContributionsCount}",
                                            accent = Color(0xFFBAE6FD),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // C. My Trees Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isTreeDemoMode) "Demo Trees" else "My Trees",
                            fontFamily = TreeEditorialFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Text(
                            text = "${displayedTrees.size} tracked",
                            fontFamily = TreeMonoFont,
                            fontSize = 11.sp,
                            color = TreeTrackerPalette.TextOnForestMuted
                        )
                    }
                }

                // Empty State vs My Trees List
                if (displayedTrees.isEmpty()) {
                    item {
                        ForestGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0x2410B981),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Forest,
                                            contentDescription = null,
                                            tint = TreeTrackerPalette.MintGlow,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No tree contributions yet",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TreeTrackerPalette.WarmOffWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Redeem ${uiState.treePointsRequired} ReUse Points in Rewards to start your first traceable tree journey, or explore Demo Sandbox above.",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 12.sp,
                                    color = TreeTrackerPalette.SageGreen,
                                    lineHeight = 17.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { viewModel.navigateTo(AppScreen.POINTS_REWARD) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TreeTrackerPalette.EmeraldHighlight,
                                            contentColor = TreeTrackerPalette.ForestCanvasDark
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Plant a Tree", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.setTreeDemoMode(true) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.SageGreen),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Explore Demo", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(displayedTrees, key = { it.redemption.id }) { contribution ->
                        TreeContributionCard(
                            contribution = contribution,
                            onViewJourney = { viewModel.openTreeDetail(contribution) },
                            onAdvanceDemo = if (contribution.redemption.isDemo &&
                                contribution.redemption.status != TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE
                            ) {
                                { viewModel.advanceDemoTreeStep(context, contribution.redemption.id) }
                            } else null
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Tree Notifications Dialog
    if (showNotifSheet) {
        AlertDialog(
            onDismissRequest = { showNotifSheet = false },
            containerColor = TreeTrackerPalette.ForestPanel,
            titleContentColor = TreeTrackerPalette.WarmOffWhite,
            textContentColor = TreeTrackerPalette.SageGreen,
            title = {
                Text(
                    text = "Tree Tracker Notifications",
                    fontFamily = TreeEditorialFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (treeNotifications.isEmpty()) {
                    Text(
                        text = "No tree updates yet. Notifications appear only when real planting status updates occur.",
                        fontFamily = TreeEditorialFont,
                        fontSize = 12.sp,
                        color = TreeTrackerPalette.TextOnForestMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        treeNotifications.take(6).forEach { notif ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TreeTrackerPalette.GlassSurface,
                                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TreeTrackerPalette.WarmOffWhite)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(notif.message, fontSize = 11.sp, color = TreeTrackerPalette.SageGreen)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(notif.timestamp, fontSize = 10.sp, color = TreeTrackerPalette.TextOnForestMuted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifSheet = false }) {
                    Text("Close", color = TreeTrackerPalette.MintGlow)
                }
            }
        )
    }
}

@Composable
private fun ModeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) TreeTrackerPalette.EmeraldHighlight else Color.Transparent,
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                fontFamily = TreeEditorialFont,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) TreeTrackerPalette.ForestCanvasDark else TreeTrackerPalette.SageGreen
            )
        }
    }
}

@Composable
private fun StatGlassTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = TreeTrackerPalette.GlassSurface,
        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                fontFamily = TreeMonoFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = TreeEditorialFont,
                fontSize = 11.sp,
                color = TreeTrackerPalette.SageGreen,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun TreeContributionCard(
    contribution: TreeContribution,
    onViewJourney: () -> Unit,
    onAdvanceDemo: (() -> Unit)? = null
) {
    val r = contribution.redemption
    val p = contribution.plantingRecord
    val c = contribution.campaign

    ForestGlassCard(
        borderColor = if (r.isDemo) TreeTrackerPalette.AmberDemo.copy(alpha = 0.35f) else TreeTrackerPalette.GlassBorder,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tree_card_${r.treeId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = r.treeId,
                    fontFamily = TreeMonoFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TreeTrackerPalette.WarmOffWhite
                )
                Text(
                    text = "Redeemed ${r.redemptionDate} • ${r.pointsSpent} Pts",
                    fontFamily = TreeEditorialFont,
                    fontSize = 11.sp,
                    color = TreeTrackerPalette.TextOnForestMuted
                )
            }
            TreeStatusBadge(status = r.status, isDemo = r.isDemo)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Metadata Grid
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            MetadataLine(
                label = "Species",
                value = p?.species ?: "Assigned upon field planting"
            )
            MetadataLine(
                label = "Location",
                value = if (contribution.hasVerifiedLocation) {
                    p?.plantingRegion ?: "Planting location details are not yet available."
                } else {
                    "Planting location details are not yet available."
                }
            )
            MetadataLine(
                label = "Partner",
                value = p?.partnerName ?: c?.partnerName ?: "Pending partner assignment"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0x1E0E2118),
            border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = contribution.latestUpdateText,
                fontFamily = TreeEditorialFont,
                fontSize = 12.sp,
                color = TreeTrackerPalette.SageGreen,
                lineHeight = 16.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onViewJourney,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TreeTrackerPalette.EmeraldHighlight,
                    contentColor = TreeTrackerPalette.ForestCanvasDark
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_view_journey_${r.treeId}")
            ) {
                Text(
                    text = "View Journey",
                    fontFamily = TreeEditorialFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }

            if (onAdvanceDemo != null) {
                OutlinedButton(
                    onClick = onAdvanceDemo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TreeTrackerPalette.AmberDemo.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.AmberDemo),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_advance_demo_${r.treeId}")
                ) {
                    Text(
                        text = "Next Demo Step",
                        fontFamily = TreeEditorialFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MetadataLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = TreeEditorialFont,
            fontSize = 11.sp,
            color = TreeTrackerPalette.TextOnForestMuted,
            modifier = Modifier.width(74.dp)
        )
        Text(
            text = value,
            fontFamily = TreeEditorialFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TreeTrackerPalette.WarmOffWhite,
            modifier = Modifier.weight(1f)
        )
    }
}
