package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CommentItem
import com.example.data.MediaVisual
import com.example.ui.theme.ElectricAmethyst
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LuminousOrchid
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.VelvetCard
import kotlin.math.abs

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format("%.1fK", count / 1_000f).replace(".0K", "K")
    else -> count.toString()
}

@Composable
fun LpBrandLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(RoyalViolet, LuminousOrchid)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_lp_foreground),
                contentDescription = stringResource(R.string.cd_brand_logo),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(11.dp)),
                contentScale = ContentScale.Crop
            )
        }
        Column {
            Text(
                text = "LP Message",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        }
    }
}

@Composable
fun LpAvatar(
    initials: String,
    gradientColors: List<Color>,
    size: Dp,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    showStoryRing: Boolean = false,
    isStorySeen: Boolean = false,
    isOnline: Boolean? = null,
    showAddBadge: Boolean = false
) {
    val ringPadding = if (showStoryRing) 3.dp else 0.dp
    Box(
        modifier = modifier.size(size + ringPadding * 2),
        contentAlignment = Alignment.Center
    ) {
        if (showStoryRing) {
            val ringBrush = if (isStorySeen) {
                Brush.linearGradient(listOf(Color(0xFF4A3C6E), Color(0xFF2D2247)))
            } else {
                Brush.sweepGradient(listOf(RoyalViolet, LuminousOrchid, ElectricAmethyst, Color(0xFF6366F1), RoyalViolet))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(2.2.dp, ringBrush, CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = if (gradientColors.size >= 2) gradientColors else listOf(RoyalViolet, LuminousOrchid)
                    )
                )
                .border(
                    width = if (showStoryRing) 2.dp else 1.dp,
                    color = if (showStoryRing) ObsidianBg else GlassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = initials,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = (size.value * 0.34f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        if (showAddBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.34f).coerceAtLeast(20f).dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(RoyalViolet, LuminousOrchid)))
                    .border(2.dp, ObsidianBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        } else if (isOnline != null) {
            val dotSize = (size.value * 0.25f).coerceIn(11f, 16f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (isOnline) OnlineEmerald else OfflineSlate)
                    .border(2.dp, ObsidianBg, CircleShape)
            )
        }
    }
}

@Composable
fun VerifiedBadge(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified",
        tint = SoftLavender,
        modifier = modifier.size(15.dp)
    )
}

@Composable
fun MediaSurface(
    media: MediaVisual,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(modifier = modifier.background(VelvetCard)) {
        when {
            !media.pickedUri.isNullOrBlank() -> {
                AsyncImage(
                    model = media.pickedUri,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            media.drawableRes != null -> {
                Image(
                    painter = painterResource(id = media.drawableRes),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            else -> {
                val b = media.backdrop
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(b.startColor, b.midColor, b.endColor),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(b.accentGlow.copy(alpha = 0.45f), Color.Transparent),
                            center = Offset(size.width * 0.25f, size.height * 0.22f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(b.accentGlow.copy(alpha = 0.30f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.78f),
                            radius = size.maxDimension * 0.48f
                        )
                    )
                    // Subtle editorial light lines
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, size.height * 0.72f),
                        end = Offset(size.width, size.height * 0.32f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = Offset(0f, size.height * 0.84f),
                        end = Offset(size.width, size.height * 0.44f),
                        strokeWidth = 1.5f,
                        cap = StrokeCap.Round
                    )
                }
                if (!media.overlayLabel.isNullOrBlank()) {
                    Text(
                        text = media.overlayLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White.copy(alpha = 0.94f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedLikeButton(
    isLiked: Boolean,
    likesCount: Int,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    verticalLayout: Boolean = false,
    showCount: Boolean = true,
    tintUnliked: Color = InkPrimary
) {
    val scale = remember { Animatable(1f) }
    var firstRender by remember { mutableStateOf(true) }

    LaunchedEffect(isLiked) {
        if (firstRender) {
            firstRender = false
            return@LaunchedEffect
        }
        scale.snapTo(0.75f)
        scale.animateTo(
            targetValue = 1.28f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessHigh)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
        )
    }

    val iconTint = if (isLiked) HeartCrimson else tintUnliked
    val content: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_like_post),
                tint = iconTint,
                modifier = Modifier
                    .size(if (verticalLayout) 28.dp else 23.dp)
                    .scale(scale.value)
            )
        }
        if (showCount) {
            Text(
                text = formatCompactCount(likesCount),
                style = if (verticalLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                color = if (isLiked) HeartCrimson else tintUnliked,
                fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Medium
            )
        }
    }

    if (verticalLayout) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggle)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            content()
        }
    } else {
        Row(
            modifier = modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggle)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            content()
        }
    }
}

@Composable
fun FloatingHeartOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.35f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
        ) + fadeIn(animationSpec = tween(120)),
        exit = scaleOut(targetScale = 1.45f, animationSpec = tween(260)) + fadeOut(animationSpec = tween(240)),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = HeartCrimson,
            modifier = Modifier.size(92.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    title: String,
    comments: List<CommentItem>,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            HorizontalDivider(color = SubtleDivider)

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments yet. Start the conversation!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            LpAvatar(
                                initials = comment.initials,
                                gradientColors = comment.avatarColors,
                                size = 36.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = comment.timeAgo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = SubtleDivider)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a comment...", color = InkMuted) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                    shape = RoundedCornerShape(22.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalViolet,
                        unfocusedBorderColor = SubtleDivider,
                        focusedContainerColor = VelvetCard,
                        unfocusedContainerColor = VelvetCard,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    )
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddComment(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank()) Brush.linearGradient(listOf(RoyalViolet, LuminousOrchid))
                            else Brush.linearGradient(listOf(ElevatedPlum, ElevatedPlum))
                        )
                        .testTag("send_comment_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (draft.isNotBlank()) Color.White else InkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) RoyalViolet.copy(alpha = 0.25f) else VelvetCard,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) ElectricAmethyst else SubtleDivider
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) SoftLavender else InkSecondary,
                maxLines = 1
            )
        }
    }
}

fun stableSeed(value: String): Int = abs(value.hashCode())
