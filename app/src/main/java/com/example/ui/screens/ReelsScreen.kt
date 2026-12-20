package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReelItem
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.FloatingHeartOverlay
import com.example.ui.components.LpAvatar
import com.example.ui.components.MediaSurface
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.LuminousOrchid
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftLavender
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reels: List<ReelItem>,
    onToggleLike: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { reels.size })
    var activeCommentReelId by remember { mutableStateOf<String?>(null) }
    val activeCommentReel = reels.firstOrNull { it.id == activeCommentReelId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val reel = reels[page]
            ReelPage(
                reel = reel,
                onToggleLike = { force -> onToggleLike(reel.id, force) },
                onToggleBookmark = { onToggleBookmark(reel.id) },
                onToggleFollow = { onToggleFollow(reel.id) },
                onCommentClick = { activeCommentReelId = reel.id },
                onShareClick = { onShowMessage("Reel link copied to share") }
            )
        }

        // Top Reels Header Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reels",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianBg.copy(alpha = 0.55f),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                onClick = { onShowMessage("Live streaming arrives in the next phase.") },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reels_live_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LuminousOrchid)
                    )
                    Text(
                        text = "LIVE Soon",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftLavender
                    )
                }
            }
        }
    }

    if (activeCommentReel != null) {
        CommentsBottomSheet(
            title = "Reel Comments (${activeCommentReel.comments.size})",
            comments = activeCommentReel.comments,
            onDismiss = { activeCommentReelId = null },
            onAddComment = { text -> onAddComment(activeCommentReel.id, text) }
        )
    }
}

@Composable
private fun ReelPage(
    reel: ReelItem,
    onToggleLike: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleFollow: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    var isPaused by remember(reel.id) { mutableStateOf(false) }
    var showHeartBurst by remember(reel.id) { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(700)
            showHeartBurst = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "discSpin")
    val discAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id) {
                detectTapGestures(
                    onTap = { isPaused = !isPaused },
                    onDoubleTap = {
                        showHeartBurst = true
                        onToggleLike(true)
                    }
                )
            }
    ) {
        MediaSurface(
            media = reel.media,
            contentDescription = reel.title,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric purple vignette scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(ObsidianBg.copy(alpha = 0.72f), Color.Transparent))
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.76f), ObsidianBg.copy(alpha = 0.96f))
                    )
                )
        )

        // Pause indicator overlay
        if (isPaused) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg.copy(alpha = 0.65f))
                    .border(1.dp, GlassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Paused",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        FloatingHeartOverlay(
            visible = showHeartBurst,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom content row: Info on left + Action Rail on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 12.dp, bottom = 104.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LpAvatar(
                        initials = reel.author.initials,
                        gradientColors = reel.author.avatarColors,
                        size = 40.dp,
                        photoUri = reel.author.photoUri,
                        isOnline = reel.author.isOnline
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = reel.author.username,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            if (reel.author.isVerified) VerifiedBadge()
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${reel.viewsLabel} views",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        onClick = onToggleFollow,
                        shape = RoundedCornerShape(50),
                        color = if (reel.isFollowing) Color.White.copy(alpha = 0.16f) else RoyalViolet,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (reel.isFollowing) Color.White.copy(alpha = 0.35f) else SoftLavender.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reel_follow_button_${reel.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (reel.isFollowing) "Following" else "Follow",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = reel.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.55f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.Pause else Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = SoftLavender,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = reel.audioTrack,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right Action Rail
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedLikeButton(
                    isLiked = reel.isLiked,
                    likesCount = reel.likesCount,
                    onToggle = { onToggleLike(false) },
                    verticalLayout = true,
                    tintUnliked = Color.White,
                    modifier = Modifier.testTag("reel_like_button_${reel.id}")
                )

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onCommentClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("reel_comment_button_${reel.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.cd_comment),
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                    Text(
                        text = reel.comments.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onShareClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = formatCompactCount(reel.sharesCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleBookmark)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("reel_bookmark_button_${reel.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (reel.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (reel.isBookmarked) SoftLavender else Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }

                // Rotating Audio Disc
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .rotate(if (isPaused) 0f else discAngle)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(listOf(RoyalViolet, LuminousOrchid, Color(0xFF1E103B), RoyalViolet))
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg)
                            .border(1.dp, SoftLavender, CircleShape)
                    )
                }
            }
        }
    }
}
