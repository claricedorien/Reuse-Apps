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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Reward
import com.example.model.RewardType
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointsRewardScreen(
    viewModel: ReUseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState = viewModel.uiState.collectAsState().value
    val tabs = listOf("Voucher", "Produk", "Donasi")

    var showPlantTreeConfirmModal by remember { mutableStateOf(false) }
    var pendingIdempotencyKey by remember { mutableStateOf("") }
    var insufficientPointsBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.initTreeTracker(context)
    }

    LaunchedEffect(uiState.treeRedeemError) {
        if (uiState.treeRedeemError != null) {
            insufficientPointsBanner = uiState.treeRedeemError
            showPlantTreeConfirmModal = false
        }
    }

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
                .padding(innerPadding)
                .testTag("points_reward_list"),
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

            // Plant a Tree Featured Reward Card + Tree Tracker Entry
            item {
                PlantATreeRewardCard(
                    requiredPoints = uiState.treePointsRequired,
                    userPoints = uiState.userPoints,
                    trackedCount = uiState.realTreeContributions.size,
                    insufficientMessage = insufficientPointsBanner,
                    onRedeemClick = {
                        insufficientPointsBanner = null
                        viewModel.clearTreeRedeemFeedback()
                        if (!uiState.isLoggedIn) {
                            insufficientPointsBanner = "Please sign in to redeem ReUse Points for tree planting."
                        } else if (uiState.userPoints < uiState.treePointsRequired) {
                            insufficientPointsBanner = "Not enough ReUse Points. Keep reusing to grow your impact!"
                        } else {
                            pendingIdempotencyKey = UUID.randomUUID().toString()
                            showPlantTreeConfirmModal = true
                        }
                    },
                    onOpenTracker = { viewModel.openMyGreenImpact() }
                )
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
                val voucherCount = uiState.rewards.count { it.type == RewardType.VOUCHER }
                val produkCount = uiState.rewards.count { it.type == RewardType.PRODUK }
                val donasiCount = uiState.rewards.count { it.type == RewardType.DONASI }

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = "Tukar Poin Kamu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReUseTextPrimary
                    )
                    Text(
                        text = "Pilih voucher belanja, shopping bag, produk eco-friendly, atau donasi sosial.",
                        fontSize = 12.sp,
                        color = ReUseTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = uiState.pointsTab == tab
                            val count = when (tab) {
                                "Voucher" -> voucherCount
                                "Produk" -> produkCount
                                "Donasi" -> donasiCount
                                else -> 0
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectPointsTab(tab) },
                                label = { Text("$tab ($count)", fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ReUseGreenDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = ReUseSurface,
                                    labelColor = ReUseTextSecondary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("tab_points_$tab")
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

            items(filteredRewards, key = { it.id }) { reward ->
                RewardItemCard(
                    reward = reward,
                    userPoints = uiState.userPoints,
                    onRedeem = { viewModel.redeemReward(reward) }
                )
            }
        }
    }

    // Redemption Confirmation Modal (Explains request vs instantly planted tree)
    if (showPlantTreeConfirmModal) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isRedeemingTree) showPlantTreeConfirmModal = false
            },
            containerColor = TreeTrackerPalette.ForestPanel,
            titleContentColor = TreeTrackerPalette.WarmOffWhite,
            textContentColor = TreeTrackerPalette.SageGreen,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Park,
                        contentDescription = null,
                        tint = TreeTrackerPalette.MintGlow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm Plant a Tree",
                        fontFamily = TreeEditorialFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "You are about to redeem ${uiState.treePointsRequired} ReUse Points from your balance (${uiState.userPoints} Points available).",
                        fontFamily = TreeEditorialFont,
                        fontSize = 13.sp,
                        color = TreeTrackerPalette.WarmOffWhite
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x2210B981),
                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald)
                    ) {
                        Text(
                            text = "Important: Redeeming points creates a traceable tree-planting request and assigns a unique tracking ID. It does not mean the tree is already planted—actual planting is confirmed only after verified partner evidence.",
                            fontFamily = TreeEditorialFont,
                            fontSize = 12.sp,
                            color = TreeTrackerPalette.SageGreen,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.redeemPointsForTree(context, pendingIdempotencyKey)
                        showPlantTreeConfirmModal = false
                    },
                    enabled = !uiState.isRedeemingTree,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TreeTrackerPalette.EmeraldHighlight,
                        contentColor = TreeTrackerPalette.ForestCanvasDark
                    ),
                    modifier = Modifier.testTag("btn_confirm_plant_tree")
                ) {
                    Text(
                        text = if (uiState.isRedeemingTree) "Processing..." else "Confirm & Redeem",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPlantTreeConfirmModal = false },
                    enabled = !uiState.isRedeemingTree
                ) {
                    Text("Cancel", color = TreeTrackerPalette.SageGreen)
                }
            }
        )
    }

    // Success Confirmation Modal -> Redirect to Tree Tracker
    uiState.lastRedeemedTreeSuccess?.let { redeemed ->
        AlertDialog(
            onDismissRequest = {
                viewModel.clearTreeRedeemFeedback()
                viewModel.openMyGreenImpact(demoMode = false)
            },
            containerColor = TreeTrackerPalette.ForestPanel,
            titleContentColor = TreeTrackerPalette.WarmOffWhite,
            textContentColor = TreeTrackerPalette.SageGreen,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = TreeTrackerPalette.MintGlow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tree Request Created!",
                        fontFamily = TreeEditorialFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your tree planting redemption was successful!",
                        fontFamily = TreeEditorialFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TreeTrackerPalette.WarmOffWhite
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TreeTrackerPalette.GlassSurface,
                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Tracking ID",
                                fontSize = 11.sp,
                                color = TreeTrackerPalette.TextOnForestMuted
                            )
                            Text(
                                text = redeemed.redemption.treeId,
                                fontFamily = TreeMonoFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TreeTrackerPalette.MintGlow
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Status: ${redeemed.redemption.status.title}",
                                fontSize = 12.sp,
                                color = TreeTrackerPalette.SageGreen
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearTreeRedeemFeedback()
                        viewModel.openMyGreenImpact(demoMode = false)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TreeTrackerPalette.EmeraldHighlight,
                        contentColor = TreeTrackerPalette.ForestCanvasDark
                    ),
                    modifier = Modifier.testTag("btn_go_to_my_green_impact")
                ) {
                    Text("Open My Green Impact", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PlantATreeRewardCard(
    requiredPoints: Int,
    userPoints: Int,
    trackedCount: Int,
    insufficientMessage: String?,
    onRedeemClick: () -> Unit,
    onOpenTracker: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("reward_card_plant_a_tree")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            TreeTrackerPalette.ForestCanvasDark,
                            TreeTrackerPalette.ForestGreenDeep
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = "MY GREEN IMPACT",
                            fontFamily = TreeMonoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.MintGlow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "Tree Tracker ($trackedCount) >",
                        fontFamily = TreeEditorialFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TreeTrackerPalette.MintGlow,
                        modifier = Modifier
                            .clickable { onOpenTracker() }
                            .padding(vertical = 4.dp)
                            .testTag("btn_open_tree_tracker_from_rewards")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x2410B981),
                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Park,
                                contentDescription = "Plant a Tree",
                                tint = TreeTrackerPalette.MintGlow,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Plant a Tree",
                            fontFamily = TreeEditorialFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.WarmOffWhite
                        )
                        Text(
                            text = "Turn your ReUse Points into a greener future.",
                            fontFamily = TreeEditorialFont,
                            fontSize = 12.sp,
                            color = TreeTrackerPalette.SageGreen,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$requiredPoints Points",
                            fontFamily = TreeMonoFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TreeTrackerPalette.MintGlow
                        )
                    }
                }

                if (!insufficientMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0x33EF4444),
                        border = BorderStroke(1.dp, Color(0x88F87171)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = insufficientMessage,
                            fontFamily = TreeEditorialFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFEE2E2),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onRedeemClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (userPoints >= requiredPoints) TreeTrackerPalette.EmeraldHighlight else TreeTrackerPalette.NeutralPending,
                            contentColor = if (userPoints >= requiredPoints) TreeTrackerPalette.ForestCanvasDark else TreeTrackerPalette.WarmOffWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_redeem_and_plant")
                    ) {
                        Text(
                            text = "Redeem & Plant",
                            fontFamily = TreeEditorialFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenTracker,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TreeTrackerPalette.SageGreen),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_view_tree_tracker")
                    ) {
                        Text(
                            text = "Tree Tracker",
                            fontFamily = TreeEditorialFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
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

    val badgeBg = when (reward.badge) {
        "10RB", "15RB", "25RB", "50RB" -> Color(0xFFDCFCE7)
        "FREE" -> Color(0xFFE0F2FE)
        "BAG", "POUCH" -> Color(0xFFFFEDD5)
        "TWS", "ECO", "SOLAR" -> Color(0xFFFEF3C7)
        "BOOK", "CARE" -> Color(0xFFFCE7F3)
        "TREE", "CLEAN" -> Color(0xFFD1FAE5)
        else -> Color(0xFFEDE9FE)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReUseSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (reward.isRedeemed) Color(0xFF86EFAC) else ReUseCardBorder
        ),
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
                    color = badgeBg,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = reward.badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🪙 ${reward.formattedPoints}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                        if (reward.isRedeemed && reward.type == RewardType.VOUCHER) {
                            Text(
                                text = "• Aktif di Keranjang",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onRedeem,
                enabled = canAfford && !reward.isRedeemed,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        reward.isRedeemed -> Color(0xFF94A3B8)
                        canAfford -> Color(0xFF166534)
                        else -> Color(0xFFE2E8F0)
                    },
                    disabledContainerColor = if (reward.isRedeemed) Color(0xFF94A3B8) else Color(0xFFE2E8F0),
                    disabledContentColor = if (reward.isRedeemed) Color.White else ReUseTextMuted
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_redeem_reward_${reward.id}")
            ) {
                Text(
                    text = when {
                        reward.isRedeemed -> "Ditukar"
                        canAfford -> "Tukar"
                        else -> "Kurang"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        reward.isRedeemed -> Color.White
                        canAfford -> Color.White
                        else -> ReUseTextMuted
                    }
                )
            }
        }
    }
}
