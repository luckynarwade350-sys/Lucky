package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppTab
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LuminousOrchid
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftLavender

private data class NavMeta(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavMeta(AppTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavMeta(AppTab.REELS, "Reels", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircleOutline, "nav_reels"),
    NavMeta(AppTab.CREATE, "Create", Icons.Filled.Add, Icons.Filled.Add, "nav_create"),
    NavMeta(AppTab.CHAT, "Chat", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
    NavMeta(AppTab.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun LpBottomNavBar(
    selectedTab: AppTab,
    unreadCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianBg.copy(alpha = 0.0f),
                        MidnightSurface.copy(alpha = 0.96f),
                        MidnightSurface
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MidnightSurface.copy(alpha = 0.94f))
                .border(1.dp, GlassBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = selectedTab == item.tab
                if (item.tab == AppTab.CREATE) {
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(RoyalViolet, ElectricAmethyst, LuminousOrchid)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = item.label,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                } else {
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) SoftLavender else InkMuted,
                        animationSpec = spring(),
                        label = "navTint"
                    )
                    Column(
                        modifier = Modifier
                            .size(width = 62.dp, height = 52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) RoyalViolet.copy(alpha = 0.20f) else Color.Transparent
                            )
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(23.dp)
                            )
                            if (item.tab == AppTab.CHAT && unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 7.dp, y = (-5).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(HeartCrimson)
                                        .border(1.5.dp, MidnightSurface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 10.sp
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LpNavigationRail(
    selectedTab: AppTab,
    unreadCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.border(width = 1.dp, color = GlassBorder),
        containerColor = MidnightSurface,
        contentColor = InkPrimary
    ) {
        navItems.forEach { item ->
            val isSelected = selectedTab == item.tab
            NavigationRailItem(
                selected = isSelected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label
                        )
                        if (item.tab == AppTab.CHAT && unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(HeartCrimson),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadCount.coerceAtMost(9).toString(),
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                label = { Text(item.label, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = SoftLavender,
                    selectedTextColor = SoftLavender,
                    unselectedIconColor = InkMuted,
                    unselectedTextColor = InkMuted,
                    indicatorColor = RoyalViolet.copy(alpha = 0.25f)
                ),
                modifier = Modifier.testTag("${item.testTag}_rail")
            )
        }
    }
}
