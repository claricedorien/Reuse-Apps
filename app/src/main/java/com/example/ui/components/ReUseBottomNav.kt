package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen

@Composable
fun ReUseBottomNavBar(
    currentScreen: AppScreen,
    onTabSelected: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bottom Navigation Bar Background Surface
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            color = ReUseSurface,
            shadowElevation = 12.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, ReUseCardBorder.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home
                BottomNavItem(
                    label = "Home",
                    selected = currentScreen == AppScreen.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    tag = "tab_home",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(AppScreen.HOME) }
                )

                // Explore
                BottomNavItem(
                    label = "Explore",
                    selected = currentScreen == AppScreen.EXPLORE,
                    selectedIcon = Icons.Filled.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    tag = "tab_explore",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(AppScreen.EXPLORE) }
                )

                // Gap for the center floating AI button
                Spacer(modifier = Modifier.weight(1.2f))

                // Sell
                BottomNavItem(
                    label = "Sell",
                    selected = currentScreen == AppScreen.SELL,
                    selectedIcon = Icons.Filled.Sell,
                    unselectedIcon = Icons.Outlined.Sell,
                    tag = "tab_sell",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(AppScreen.SELL) }
                )

                // Profile
                BottomNavItem(
                    label = "Profile",
                    selected = currentScreen == AppScreen.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    tag = "tab_profile",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(AppScreen.PROFILE) }
                )
            }
        }

        // Elevated Center AI Button (Fully contained in parent Box, will not get clipped)
        val isAiActive = currentScreen == AppScreen.AI_ASSISTANT
        Box(
            modifier = Modifier
                .padding(bottom = 14.dp)
                .size(56.dp)
                .shadow(10.dp, CircleShape, spotColor = Color(0x66000000))
                .border(3.5.dp, Color.White, CircleShape)
                .clip(CircleShape)
                .background(
                    brush = if (isAiActive) {
                        Brush.verticalGradient(
                            colors = listOf(ReUsePrimary, Color(0xFF15803D))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                        )
                    }
                )
                .clickable { onTabSelected(AppScreen.AI_ASSISTANT) }
                .testTag("tab_ai_center"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "AI Assistant",
                    tint = if (isAiActive) Color(0xFF86EFAC) else Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "AI",
                    color = if (isAiActive) Color(0xFF86EFAC) else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val color = if (selected) ReUsePrimary else ReUseTextMuted

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color
        )
    }
}

