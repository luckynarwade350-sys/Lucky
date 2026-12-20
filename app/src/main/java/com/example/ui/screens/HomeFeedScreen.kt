package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CreatorIdentity
import com.example.data.FeedPost
import com.example.data.StoryItem
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.FloatingHeartOverlay
import com.example.ui.components.LpAvatar
import com.example.ui.components.LpBrandLogo
import com.example.ui.components.MediaSurface
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.VelvetCard
import kotlinx.coroutines.delay

@Composable
fun HomeFeedScreen(
    stories: List<StoryItem>,
    posts: List<FeedPost>,
    onStoryClick: (String) -> Unit,
    onCreateStoryClick: () -> Unit,
    onToggleLike: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onMessageCreator: (CreatorIdentity) -> Unit,
    onOpenChatTab: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    val activeCommentPost = posts.firstOrNull { it.id == activeCommentPostId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF140B29), ObsidianBg, ObsidianBg)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            item(key = "header") {
                HomeTopBar(
                    onNotificationClick = { onShowMessage("You're all caught up on notifications!") },
                    onDirectClick = onOpenChatTab
                )
            }

            item(key = "stories") {
                StoriesRail(
                    stories = stories,
                    onStoryClick = onStoryClick,
                    onCreateStoryClick = onCreateStoryClick
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = SubtleDivider.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.height(14.dp))
            }

            items(posts, key = { it.id }) { post ->
                FeedPostCard(
                    post = post,
                    onLikeToggle = { force -> onToggleLike(post.id, force) },
                    onBookmarkToggle = { onToggleBookmark(post.id) },
                    onCommentClick = { activeCommentPostId = post.id },
                    onShareClick = { onShowMessage("Post link ready to share with friends") },
                    onMessageClick = { onMessageCreator(post.author) },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }

    if (activeCommentPost != null) {
        CommentsBottomSheet(
            title = "Comments (${activeCommentPost.comments.size})",
            comments = activeCommentPost.comments,
            onDismiss = { activeCommentPostId = null },
            onAddComment = { commentText ->
                onAddComment(activeCommentPost.id, commentText)
            }
        )
    }
}

@Composable
private fun HomeTopBar(
    onNotificationClick: () -> Unit,
    onDirectClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LpBrandLogo()

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(VelvetCard.copy(alpha = 0.85f))
                    .border(1.dp, GlassBorder, CircleShape)
                    .testTag("home_notifications_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = InkPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onDirectClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(VelvetCard.copy(alpha = 0.85f))
                    .border(1.dp, GlassBorder, CircleShape)
                    .testTag("home_dm_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Send,
                    contentDescription = stringResource(R.string.tab_chat),
                    tint = SoftLavender,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun StoriesRail(
    stories: List<StoryItem>,
    onStoryClick: (String) -> Unit,
    onCreateStoryClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stories",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Text(
                text = "${stories.count { !it.isSeen }} new",
                style = MaterialTheme.typography.labelMedium,
                color = SoftLavender
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(stories, key = { it.id }) { story ->
                Column(
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (story.isMine) onCreateStoryClick() else onStoryClick(story.id)
                        }
                        .padding(vertical = 4.dp)
                        .testTag("story_item_${story.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LpAvatar(
                        initials = story.author.initials,
                        gradientColors = story.author.avatarColors,
                        size = 58.dp,
                        photoUri = story.author.photoUri,
                        showStoryRing = !story.isMine,
                        isStorySeen = story.isSeen,
                        isOnline = if (story.isMine) null else story.author.isOnline,
                        showAddBadge = story.isMine
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (story.isMine) stringResource(R.string.your_story)
                        else story.author.displayName.substringBefore(" "),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (story.isSeen && !story.isMine) InkMuted else InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedPostCard(
    post: FeedPost,
    onLikeToggle: (Boolean) -> Unit,
    onBookmarkToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onMessageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHeartBurst by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(680)
            showHeartBurst = false
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feed_post_card_${post.id}"),
        shape = RoundedCornerShape(26.dp),
        color = VelvetCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LpAvatar(
                        initials = post.author.initials,
                        gradientColors = post.author.avatarColors,
                        size = 42.dp,
                        photoUri = post.author.photoUri,
                        isOnline = post.author.isOnline
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = post.author.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (post.author.isVerified) VerifiedBadge()
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (post.location.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = InkMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = post.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("•", color = InkMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = post.timeAgo,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }
                }

                if (!post.isMine) {
                    IconButton(
                        onClick = onMessageClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ElevatedPlum)
                            .testTag("message_author_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Send,
                            contentDescription = "Message ${post.author.displayName}",
                            tint = SoftLavender,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Media Surface with Double-Tap to Like
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
                    .pointerInput(post.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                showHeartBurst = true
                                onLikeToggle(true)
                            }
                        )
                    }
            ) {
                MediaSurface(
                    media = post.media,
                    contentDescription = post.caption,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.45f))
                            )
                        )
                )
                FloatingHeartOverlay(
                    visible = showHeartBurst,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedLikeButton(
                        isLiked = post.isLiked,
                        likesCount = post.likesCount,
                        onToggle = { onLikeToggle(false) },
                        modifier = Modifier.testTag("like_button_${post.id}")
                    )
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onCommentClick)
                            .padding(horizontal = 10.dp)
                            .testTag("comment_button_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = stringResource(R.string.cd_comment),
                            tint = InkSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = post.comments.size.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkSecondary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onShareClick)
                            .padding(horizontal = 10.dp)
                            .testTag("share_button_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = formatCompactCount(post.sharesCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onBookmarkToggle,
                    modifier = Modifier.testTag("bookmark_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (post.isBookmarked) SoftLavender else InkSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Caption + Tags
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkPrimary)) {
                            append(post.author.username.removePrefix("@"))
                            append("  ")
                        }
                        withStyle(SpanStyle(color = InkSecondary)) {
                            append(post.caption)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (post.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = post.tags.joinToString("  "),
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftLavender
                    )
                }
                if (post.comments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "View all ${post.comments.size} comments",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                        modifier = Modifier
                            .clickable(onClick = onCommentClick)
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
