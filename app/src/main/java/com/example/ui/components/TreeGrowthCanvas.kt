package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MotionPhotosOff
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TreeGrowthStage
import com.example.ui.theme.TreeEditorialFont
import com.example.ui.theme.TreeTrackerPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TreeGrowthVisualizationCard(
    stage: TreeGrowthStage,
    onStageSelected: (TreeGrowthStage) -> Unit,
    isInteractiveSelector: Boolean = true,
    isVerifiedGrowth: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val systemReducedMotion = remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
    var userReducedMotion by remember { mutableStateOf(systemReducedMotion) }

    val targetProgress = (stage.stageNumber - 1) / 4f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (userReducedMotion) tween(0) else tween(800, easing = FastOutSlowInEasing),
        label = "TreeStageProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "BotanicalMotion")
    val swayPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SwayPhase"
    )
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticlePhase"
    )

    val effectiveSway = if (userReducedMotion) 0f else sin(swayPhase)
    val effectiveParticle = if (userReducedMotion) 0.35f else particlePhase

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = TreeTrackerPalette.ForestPanel.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald),
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Illustrative Tree Growth Journey: Stage ${stage.stageNumber}, ${stage.title}. ${stage.subtitle}"
            }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top badges: Illustrative disclaimer + Reduced Motion toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = TreeTrackerPalette.GlassSurfaceElevated,
                    border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorderEmerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = TreeTrackerPalette.MintGlow,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Illustrative Tree Growth Journey",
                            fontFamily = TreeEditorialFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TreeTrackerPalette.SageGreen
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (userReducedMotion) TreeTrackerPalette.EmeraldHighlight.copy(alpha = 0.25f) else TreeTrackerPalette.GlassSurface,
                    border = BorderStroke(1.dp, TreeTrackerPalette.GlassBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { userReducedMotion = !userReducedMotion }
                        .testTag("btn_toggle_reduced_motion")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MotionPhotosOff,
                            contentDescription = "Toggle reduced motion",
                            tint = if (userReducedMotion) TreeTrackerPalette.MintGlow else TreeTrackerPalette.TextOnForestMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (userReducedMotion) "Static" else "Motion",
                            fontFamily = TreeEditorialFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = TreeTrackerPalette.TextOnForestSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2.5D Botanical Canvas Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0B1C14),
                                Color(0xFF132D21),
                                Color(0xFF1B3B2B)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawBotanicalTreeStage(
                        progress = animatedProgress,
                        sway = effectiveSway,
                        particlePhase = effectiveParticle,
                        reducedMotion = userReducedMotion
                    )
                }

                // Stage label overlay in top-left of canvas
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "StageCaption",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) { currentStage ->
                    Column {
                        Text(
                            text = "STAGE ${currentStage.stageNumber} OF 5 — ${currentStage.title.uppercase()}",
                            fontFamily = TreeEditorialFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            color = TreeTrackerPalette.MintGlow
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentStage.subtitle,
                            fontFamily = TreeEditorialFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TreeTrackerPalette.WarmOffWhite.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isVerifiedGrowth) {
                Text(
                    text = "Symbolic stage preview only. Verified biological growth appears only with dated field partner evidence.",
                    fontFamily = TreeEditorialFont,
                    fontSize = 11.sp,
                    color = TreeTrackerPalette.TextOnForestMuted,
                    lineHeight = 15.sp
                )
            } else {
                Text(
                    text = "Paired with verified partner planting evidence below.",
                    fontFamily = TreeEditorialFont,
                    fontSize = 11.sp,
                    color = TreeTrackerPalette.SoftMint,
                    lineHeight = 15.sp
                )
            }

            if (isInteractiveSelector) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TreeGrowthStage.entries.forEach { item ->
                        val selected = item == stage
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) TreeTrackerPalette.EmeraldHighlight else TreeTrackerPalette.GlassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) TreeTrackerPalette.MintGlow else TreeTrackerPalette.GlassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onStageSelected(item) }
                                .testTag("tree_stage_chip_${item.stageNumber}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) TreeTrackerPalette.ForestCanvasDark
                                            else TreeTrackerPalette.MintGlow.copy(alpha = 0.6f)
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${item.stageNumber}. ${item.title}",
                                    fontFamily = TreeEditorialFont,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) TreeTrackerPalette.ForestCanvasDark else TreeTrackerPalette.SageGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBotanicalTreeStage(
    progress: Float, // 0f (Seed) -> 1f (Growing Tree)
    sway: Float,
    particlePhase: Float,
    reducedMotion: Boolean
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val soilTopY = h * 0.78f

    // 1. Soft atmospheric emerald radial halo behind tree
    val haloRadius = w * (0.28f + 0.16f * progress)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x4534D399),
                Color(0x1810B981),
                Color.Transparent
            ),
            center = Offset(cx, soilTopY - h * (0.14f + 0.25f * progress)),
            radius = haloRadius
        ),
        radius = haloRadius,
        center = Offset(cx, soilTopY - h * (0.14f + 0.25f * progress))
    )

    // 2. Subtle architectural grid lines in background
    val gridStep = 36f
    val gridColor = Color(0x14DCE8D8)
    var gx = 0f
    while (gx < w) {
        drawLine(gridColor, Offset(gx, 0f), Offset(gx, soilTopY), strokeWidth = 1f)
        gx += gridStep
    }
    var gy = 0f
    while (gy < soilTopY) {
        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        gy += gridStep
    }

    // 3. Soft floating light particles (gentle emerald motes)
    val particleCount = if (reducedMotion) 5 else 10
    for (i in 0 until particleCount) {
        val seedAngle = i * 1.37f
        val px = w * (0.15f + 0.70f * ((sin(seedAngle) + 1f) * 0.5f)) +
            sin((particlePhase * 2 * PI + i).toFloat()) * 10f
        val pyBase = soilTopY * (0.2f + 0.65f * ((cos(seedAngle * 1.5f) + 1f) * 0.5f))
        val py = (pyBase - particlePhase * 24f + soilTopY) % (soilTopY * 0.92f)
        val alpha = 0.20f + 0.25f * sin((particlePhase * 2 * PI + i).toFloat()).let { (it + 1f) * 0.5f }
        drawCircle(
            color = TreeTrackerPalette.SoftMint.copy(alpha = alpha),
            radius = 2.2f + (i % 3) * 1.1f,
            center = Offset(px, py)
        )
    }

    // 4. Rich 2.5D Soil Mound & Cross-section
    val soilPath = Path().apply {
        moveTo(0f, soilTopY + 12f)
        quadraticTo(cx, soilTopY - 18f, w, soilTopY + 12f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = soilPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                TreeTrackerPalette.SoilRich,
                TreeTrackerPalette.SoilDark
            ),
            startY = soilTopY - 14f,
            endY = h
        )
    )
    // Grass/moss rim highlight along soil mound
    val rimPath = Path().apply {
        moveTo(0f, soilTopY + 12f)
        quadraticTo(cx, soilTopY - 18f, w, soilTopY + 12f)
    }
    drawPath(
        path = rimPath,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0x2210B981),
                Color(0x7734D399),
                Color(0x2210B981)
            )
        ),
        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
    )

    // 5. Stage 1: Seed resting in soil (fades gently as trunk takes over)
    val seedVisibility = (1f - (progress - 0.15f).coerceIn(0f, 0.35f) / 0.35f).coerceIn(0f, 1f)
    if (seedVisibility > 0.02f) {
        val seedCenter = Offset(cx, soilTopY + 14f)
        drawCircle(
            color = TreeTrackerPalette.MintGlow.copy(alpha = 0.24f * seedVisibility),
            radius = 22f,
            center = seedCenter
        )
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFA3E635).copy(alpha = seedVisibility),
                    Color(0xFF65A30D).copy(alpha = seedVisibility)
                ),
                start = Offset(seedCenter.x - 10f, seedCenter.y - 8f),
                end = Offset(seedCenter.x + 10f, seedCenter.y + 8f)
            ),
            topLeft = Offset(seedCenter.x - 10f, seedCenter.y - 7f),
            size = Size(20f, 14f)
        )
    }

    // 6. Root tendrils under soil as growth increases
    if (progress > 0.12f) {
        val rootFactor = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
        val rootColor = Color(0xFF785A45).copy(alpha = 0.65f * rootFactor)
        drawLine(rootColor, Offset(cx, soilTopY + 2f), Offset(cx - 28f * rootFactor, soilTopY + 28f * rootFactor), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(rootColor, Offset(cx, soilTopY + 2f), Offset(cx + 30f * rootFactor, soilTopY + 26f * rootFactor), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(rootColor, Offset(cx, soilTopY + 4f), Offset(cx + 4f, soilTopY + 34f * rootFactor), strokeWidth = 2f, cap = StrokeCap.Round)
    }

    // 7. Stem / Trunk growth from Stage 2 (progress >= 0.18) onward
    val growthNorm = ((progress - 0.08f) / 0.92f).coerceIn(0f, 1f)
    if (growthNorm > 0.02f) {
        val trunkHeight = h * (0.14f + 0.44f * growthNorm)
        val swayOffset = sway * (4f + 8f * growthNorm)
        val topX = cx + swayOffset
        val topY = soilTopY - trunkHeight
        val trunkWidth = 4f + 13f * (growthNorm * growthNorm)

        // Tapered organic trunk path
        val trunkPath = Path().apply {
            moveTo(cx - trunkWidth * 0.65f, soilTopY + 2f)
            quadraticTo(
                cx - trunkWidth * 0.25f + swayOffset * 0.4f,
                soilTopY - trunkHeight * 0.5f,
                topX - trunkWidth * 0.22f,
                topY
            )
            lineTo(topX + trunkWidth * 0.22f, topY)
            quadraticTo(
                cx + trunkWidth * 0.25f + swayOffset * 0.4f,
                soilTopY - trunkHeight * 0.5f,
                cx + trunkWidth * 0.65f,
                soilTopY + 2f
            )
            close()
        }
        drawPath(
            path = trunkPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (progress < 0.48f) Color(0xFF4ADE80) else Color(0xFF6B4F3B),
                    if (progress < 0.48f) Color(0xFF15803D) else Color(0xFF4A3425)
                ),
                startY = topY,
                endY = soilTopY
            )
        )

        // Stage 2-3: Cotyledon & Seedling leaves
        if (progress < 0.65f) {
            val leafAlpha = (1f - ((progress - 0.45f) / 0.20f).coerceIn(0f, 1f)) *
                ((progress - 0.10f) / 0.15f).coerceIn(0f, 1f)
            val leafSize = 16f + 18f * ((progress - 0.15f).coerceIn(0f, 0.35f) / 0.35f)
            drawLeaf(
                base = Offset(topX, topY + 4f),
                tip = Offset(topX - leafSize, topY - leafSize * 0.45f + sway * 2f),
                color = Color(0xFF34D399).copy(alpha = leafAlpha),
                highlight = Color(0xFFA7F3D0).copy(alpha = leafAlpha * 0.7f)
            )
            drawLeaf(
                base = Offset(topX, topY + 4f),
                tip = Offset(topX + leafSize, topY - leafSize * 0.45f + sway * 2f),
                color = Color(0xFF10B981).copy(alpha = leafAlpha),
                highlight = Color(0xFF6EE7B7).copy(alpha = leafAlpha * 0.7f)
            )
            if (progress > 0.36f) {
                val midAlpha = ((progress - 0.36f) / 0.15f).coerceIn(0f, 1f) * leafAlpha
                drawLeaf(
                    base = Offset(cx + swayOffset * 0.5f, soilTopY - trunkHeight * 0.55f),
                    tip = Offset(cx - leafSize * 0.9f, soilTopY - trunkHeight * 0.72f),
                    color = Color(0xFF22C55E).copy(alpha = midAlpha),
                    highlight = Color(0xFF86EFAC).copy(alpha = midAlpha * 0.6f)
                )
            }
        }

        // Stage 4-5: Branches + Layered 2.5D Canopy Foliage
        if (progress > 0.52f) {
            val canopyScale = ((progress - 0.52f) / 0.48f).coerceIn(0f, 1f)
            val branchY = soilTopY - trunkHeight * 0.62f
            val branchColor = Color(0xFF5D4332).copy(alpha = canopyScale)

            val leftBranchEnd = Offset(cx - 38f * canopyScale + swayOffset * 0.7f, branchY - 26f * canopyScale)
            val rightBranchEnd = Offset(cx + 40f * canopyScale + swayOffset * 0.7f, branchY - 24f * canopyScale)

            drawLine(branchColor, Offset(cx + swayOffset * 0.5f, branchY), leftBranchEnd, strokeWidth = 4.5f * canopyScale, cap = StrokeCap.Round)
            drawLine(branchColor, Offset(cx + swayOffset * 0.5f, branchY + 4f), rightBranchEnd, strokeWidth = 4.5f * canopyScale, cap = StrokeCap.Round)

            // Back shadow foliage layer
            val baseCanopyR = 26f + 30f * canopyScale
            drawCircle(
                color = Color(0xFF134E36).copy(alpha = 0.9f * canopyScale),
                radius = baseCanopyR * 0.92f,
                center = Offset(leftBranchEnd.x - 6f, leftBranchEnd.y - 6f)
            )
            drawCircle(
                color = Color(0xFF134E36).copy(alpha = 0.9f * canopyScale),
                radius = baseCanopyR * 0.92f,
                center = Offset(rightBranchEnd.x + 6f, rightBranchEnd.y - 6f)
            )

            // Mid-tone lush emerald canopy clusters
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF22C55E), Color(0xFF166534)),
                    center = Offset(leftBranchEnd.x, leftBranchEnd.y - 8f),
                    radius = baseCanopyR
                ),
                radius = baseCanopyR * 0.85f,
                center = Offset(leftBranchEnd.x, leftBranchEnd.y - 8f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF22C55E), Color(0xFF166534)),
                    center = Offset(rightBranchEnd.x, rightBranchEnd.y - 8f),
                    radius = baseCanopyR
                ),
                radius = baseCanopyR * 0.85f,
                center = Offset(rightBranchEnd.x, rightBranchEnd.y - 8f)
            )

            // Crown canopy cluster with sunlit mint rim highlight
            val crownCenter = Offset(topX, topY - 12f * canopyScale)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4ADE80).copy(alpha = canopyScale),
                        Color(0xFF10B981).copy(alpha = canopyScale),
                        Color(0xFF14532D).copy(alpha = canopyScale)
                    ),
                    center = Offset(crownCenter.x - 8f, crownCenter.y - 12f),
                    radius = baseCanopyR * 1.15f
                ),
                radius = baseCanopyR * 1.05f,
                center = crownCenter
            )

            // Stage 5 extra upper-left and upper-right sunlit foliage accents
            if (progress > 0.78f) {
                val stage5Norm = ((progress - 0.78f) / 0.22f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFF6EE7B7).copy(alpha = 0.35f * stage5Norm),
                    radius = 18f * stage5Norm,
                    center = Offset(crownCenter.x - 16f, crownCenter.y - 16f)
                )
                drawRoundRect(
                    color = Color(0xFF34D399).copy(alpha = 0.16f * stage5Norm),
                    topLeft = Offset(cx - 56f, soilTopY - 4f),
                    size = Size(112f, 8f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

private fun DrawScope.drawLeaf(
    base: Offset,
    tip: Offset,
    color: Color,
    highlight: Color
) {
    val mid = Offset((base.x + tip.x) * 0.5f, (base.y + tip.y) * 0.5f)
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val perpX = -dy * 0.32f
    val perpY = dx * 0.32f

    val path = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(mid.x + perpX, mid.y + perpY, tip.x, tip.y)
        quadraticTo(mid.x - perpX, mid.y - perpY, base.x, base.y)
        close()
    }
    drawPath(path = path, color = color)
    drawLine(
        color = highlight,
        start = base,
        end = Offset(base.x + dx * 0.75f, base.y + dy * 0.75f),
        strokeWidth = 1.5f,
        cap = StrokeCap.Round
    )
}
