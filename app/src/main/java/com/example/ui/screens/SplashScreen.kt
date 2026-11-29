package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ReUseBrandLogo
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var progress by remember { mutableFloatStateOf(0.05f) }
    var statusText by remember { mutableStateOf("Menyiapkan AI Quality Scanner...") }

    val scaleAnim = remember { Animatable(0.85f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600)
        )
    }

    LaunchedEffect(Unit) {
        delay(450)
        progress = 0.38f
        statusText = "Memuat katalog barang bekas terverifikasi..."
        delay(550)
        progress = 0.74f
        statusText = "Mengaktifkan perlindungan ReUse Escrow..."
        delay(550)
        progress = 1.0f
        statusText = "Siap digunakan!"
        delay(300)
        onSplashFinished()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "SplashProgress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9F9F6),
                        Color(0xFFF1F7EE),
                        Color(0xFFE6F4EA)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("splash_screen")
    ) {
        // Center Logo & Tagline
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ReUseBrandLogo(
                width = 250.dp,
                height = 88.dp,
                showCardContainer = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "AI-Powered Secondhand Marketplace",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ReUsePrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Jual, Beli, Tukar & Donasi Barang Bekas Berkualitas",
                fontSize = 13.sp,
                color = ReUseTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Feature Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SplashFeatureBadge(
                    icon = Icons.Default.AutoAwesome,
                    label = "AI Check",
                    tint = ReUseAIPurple
                )
                SplashFeatureBadge(
                    icon = Icons.Default.Shield,
                    label = "Escrow Aman",
                    tint = ReUseGreenDark
                )
                SplashFeatureBadge(
                    icon = Icons.Default.VolunteerActivism,
                    label = "Eco Donate",
                    tint = ReUseDonateOrange
                )
            }
        }

        // Bottom Loading Indicator & Status
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 40.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = ReUseGreenDark,
                trackColor = Color(0xFFD1E7DD)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ReUseTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "v1.0 • ReUse Circular Economy Platform",
                fontSize = 11.sp,
                color = ReUseTextMuted
            )
        }
    }
}

@Composable
private fun SplashFeatureBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ReUseTextPrimary
            )
        }
    }
}
