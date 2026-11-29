package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TreeTrackingStatus
import com.example.ui.theme.TreeEditorialFont
import com.example.ui.theme.TreeMonoFont
import com.example.ui.theme.TreeTrackerPalette

@Composable
fun ForestGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        TreeTrackerPalette.ForestCanvasDark,
                        TreeTrackerPalette.ForestGreenDeep,
                        TreeTrackerPalette.ForestCanvasMid
                    )
                )
            )
            .drawBehind {
                val step = 44.dp.toPx()
                val lineColor = Color(0x10DCE8D8)
                var x = 0f
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x2810B981),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.14f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.82f, size.height * 0.14f)
                )
            },
        content = content
    )
}

@Composable
fun ForestGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = TreeTrackerPalette.GlassBorder,
    containerColor: Color = TreeTrackerPalette.GlassSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun TreeStatusBadge(
    status: TreeTrackingStatus,
    isDemo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        TreeTrackingStatus.POINTS_REDEEMED -> Color(0x2BDCE8D8) to TreeTrackerPalette.SageGreen
        TreeTrackingStatus.PLANTING_SCHEDULED -> Color(0x2B38BDF8) to Color(0xFFBAE6FD)
        TreeTrackingStatus.TREE_PLANTED -> Color(0x2B34D399) to TreeTrackerPalette.SoftMint
        TreeTrackingStatus.PLANTING_VERIFIED -> Color(0x3810B981) to Color(0xFFA7F3D0)
        TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE -> Color(0x4210B981) to Color(0xFFECFDF5)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isDemo) {
            DemoLabelBadge()
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = bg,
            border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
        ) {
            Text(
                text = status.title,
                fontFamily = TreeEditorialFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun DemoLabelBadge(
    label: String = "DEMO",
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = TreeTrackerPalette.AmberDemoBg,
        border = BorderStroke(1.dp, TreeTrackerPalette.AmberDemo.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontFamily = TreeMonoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TreeTrackerPalette.AmberDemo,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TreeTrackingTimeline(
    currentStatus: TreeTrackingStatus,
    hasPlantingEvidence: Boolean,
    redemptionDate: String,
    plantingDate: String?,
    verifiedDate: String?,
    latestUpdateDate: String?,
    modifier: Modifier = Modifier
) {
    val steps = TreeTrackingStatus.entries

    Column(modifier = modifier.fillMaxWidth()) {
        if (!hasPlantingEvidence) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0x1E10B981),
                border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TreeTrackerPalette.MintGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Your planting contribution is being processed. We'll update your journey once planting is confirmed.",
                        fontFamily = TreeEditorialFont,
                        fontSize = 12.sp,
                        color = TreeTrackerPalette.SageGreen,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        steps.forEachIndexed { index, step ->
            val isCompleted = step.stepIndex <= currentStatus.stepIndex
            val isCurrent = step == currentStatus
            val isLast = index == steps.lastIndex

            val stepTimestamp = when (step) {
                TreeTrackingStatus.POINTS_REDEEMED -> redemptionDate
                TreeTrackingStatus.PLANTING_SCHEDULED -> if (isCompleted) "Scheduled" else null
                TreeTrackingStatus.TREE_PLANTED -> if (isCompleted) plantingDate else null
                TreeTrackingStatus.PLANTING_VERIFIED -> if (isCompleted) verifiedDate else null
                TreeTrackingStatus.GROWTH_UPDATE_AVAILABLE -> if (isCompleted) latestUpdateDate else null
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Timeline Node + Glowing Emerald Connector
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) {
                                    Brush.radialGradient(
                                        colors = listOf(
                                            TreeTrackerPalette.MintGlow,
                                            TreeTrackerPalette.EmeraldHighlight
                                        )
                                    )
                                } else {
                                    Brush.radialGradient(
                                        colors = listOf(
                                            TreeTrackerPalette.NeutralPending.copy(alpha = 0.55f),
                                            TreeTrackerPalette.NeutralPending.copy(alpha = 0.35f)
                                        )
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = if (step == TreeTrackingStatus.PLANTING_VERIFIED) Icons.Default.Verified else Icons.Default.Check,
                                contentDescription = "${step.title} completed",
                                tint = TreeTrackerPalette.ForestCanvasDark,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TreeTrackerPalette.TextOnForestMuted)
                            )
                        }
                    }

                    if (!isLast) {
                        val nextCompleted = steps[index + 1].stepIndex <= currentStatus.stepIndex
                        Box(
                            modifier = Modifier
                                .width(if (nextCompleted) 3.dp else 2.dp)
                                .fillMaxHeight()
                                .padding(vertical = 3.dp)
                                .background(
                                    if (nextCompleted) {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                TreeTrackerPalette.MintGlow,
                                                TreeTrackerPalette.EmeraldHighlight
                                            )
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                TreeTrackerPalette.NeutralPending.copy(alpha = 0.5f),
                                                TreeTrackerPalette.NeutralPending.copy(alpha = 0.25f)
                                            )
                                        )
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Step Details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 0.dp else 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = step.title,
                            fontFamily = TreeEditorialFont,
                            fontSize = 14.sp,
                            fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCompleted) TreeTrackerPalette.WarmOffWhite else TreeTrackerPalette.TextOnForestMuted
                        )
                        if (!stepTimestamp.isNullOrBlank()) {
                            Text(
                                text = stepTimestamp,
                                fontFamily = TreeMonoFont,
                                fontSize = 10.sp,
                                color = if (isCompleted) TreeTrackerPalette.SoftMint else TreeTrackerPalette.TextOnForestMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = step.description,
                        fontFamily = TreeEditorialFont,
                        fontSize = 12.sp,
                        color = if (isCompleted) TreeTrackerPalette.SageGreen.copy(alpha = 0.88f) else TreeTrackerPalette.TextOnForestMuted.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
