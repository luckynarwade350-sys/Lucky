package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeedPost
import com.example.data.MediaVisual
import com.example.data.ProfileTab
import com.example.data.ReelItem
import com.example.data.UserProfile
import com.example.ui.components.AnimatedLikeButton
import com.example.ui.components.LpAvatar
import com.example.ui.components.MediaSurface
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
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

@Composable
fun ProfileScreen(
    user: UserProfile,
    allPosts: List<FeedPost>,
    allReels: List<ReelItem>,
    selectedTab: ProfileTab,
    onSelectTab: (ProfileTab) -> Unit,
    onToggleOnlineStatus: () -> Unit,
    onSaveProfile: (String, String, String, String, Boolean, String?) -> Unit,
    onTogglePostLike: (String) -> Unit,
    onDeleteMyPost: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var inspectedPost by remember { mutableStateOf<FeedPost?>(null) }

    val myPosts = remember(allPosts) { allPosts.filter { it.isMine } }
    val savedPosts = remember(allPosts) { allPosts.filter { it.isBookmarked } }
    val myReels = remember(allReels, user.id) { allReels.filter { it.author.id == user.id } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 116.dp)
        ) {
            // Cover Banner + Overlapping Avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_profile_banner),
                    contentDescription = "Profile banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.2f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = user.username,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { onShowMessage("Profile link copied!") },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.55f))
                            .border(1.dp, GlassBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Avatar + Status Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-42).dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LpAvatar(
                    initials = user.displayName.split(" ").filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercase() }.ifEmpty { "LP" },
                    gradientColors = user.avatarColors,
                    size = 86.dp,
                    photoUri = user.photoUri,
                    showStoryRing = true,
                    isOnline = user.isOnline
                )

                Surface(
                    onClick = onToggleOnlineStatus,
                    shape = RoundedCornerShape(50),
                    color = VelvetCard,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (user.isOnline) OnlineEmerald.copy(alpha = 0.55f) else GlassBorder
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_status_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (user.isOnline) OnlineEmerald else OfflineSlate)
                        )
                        Text(
                            text = if (user.isOnline) stringResource(R.string.online_label)
                            else stringResource(R.string.offline_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (user.isOnline) OnlineEmerald else InkSecondary
                        )
                    }
                }
            }

            // Name, Bio, Stats
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )
                    VerifiedBadge(modifier = Modifier.size(18.dp))
                }
                if (user.location.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = SoftLavender,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = user.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftLavender
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = user.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VelvetCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat(count = myPosts.size.toString(), label = "Posts")
                        ProfileStat(count = formatCompactCount(user.followersCount), label = "Followers")
                        ProfileStat(count = formatCompactCount(user.followingCount), label = "Following")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showEditSheet = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_edit_profile),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { onShowMessage("Login & Firebase cloud sync arrive in the next phase.") },
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sync_phase_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint = SoftLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cloud Soon", color = SoftLavender)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Grid Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(VelvetCard)
                        .border(1.dp, SubtleDivider, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProfileTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val icon = when (tab) {
                            ProfileTab.POSTS -> Icons.Filled.GridView
                            ProfileTab.REELS -> Icons.Filled.PlayCircle
                            ProfileTab.SAVED -> Icons.Filled.Bookmark
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) RoyalViolet.copy(alpha = 0.28f) else Color.Transparent
                                )
                                .clickable { onSelectTab(tab) }
                                .testTag("profile_tab_${tab.name.lowercase()}"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) SoftLavender else InkMuted,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) InkPrimary else InkMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Grid Content
                when (selectedTab) {
                    ProfileTab.POSTS -> PostGrid(
                        posts = myPosts,
                        emptyText = "No posts yet. Tap + to share your first moment!",
                        onPostClick = { inspectedPost = it }
                    )
                    ProfileTab.REELS -> ReelGrid(
                        reels = myReels,
                        emptyText = "No reels yet. Switch Create mode to Reel to post one!"
                    )
                    ProfileTab.SAVED -> PostGrid(
                        posts = savedPosts,
                        emptyText = "Bookmark favorite posts from the Home Feed to save them here.",
                        onPostClick = { inspectedPost = it }
                    )
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            user = user,
            onDismiss = { showEditSheet = false },
            onSave = { name, handle, bio, loc, online, photo ->
                onSaveProfile(name, handle, bio, loc, online, photo)
                showEditSheet = false
            }
        )
    }

    val currentInspected = inspectedPost?.let { target ->
        allPosts.firstOrNull { it.id == target.id }
    }
    if (currentInspected != null) {
        PostDetailSheet(
            post = currentInspected,
            onDismiss = { inspectedPost = null },
            onToggleLike = { onTogglePostLike(currentInspected.id) },
            onDelete = if (currentInspected.isMine) {
                {
                    onDeleteMyPost(currentInspected.id)
                    inspectedPost = null
                }
            } else null
        )
    }
}

@Composable
private fun ProfileStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
    }
}

@Composable
private fun PostGrid(
    posts: List<FeedPost>,
    emptyText: String,
    onPostClick: (FeedPost) -> Unit
) {
    if (posts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(VelvetCard),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
        return
    }
    val rows = posts.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { post ->
                    GridTile(
                        media = post.media,
                        badgeText = formatCompactCount(post.likesCount),
                        showHeart = true,
                        onClick = { onPostClick(post) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReelGrid(
    reels: List<ReelItem>,
    emptyText: String
) {
    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(VelvetCard),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
        return
    }
    val rows = reels.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { reel ->
                    GridTile(
                        media = reel.media,
                        badgeText = reel.viewsLabel,
                        showHeart = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        aspect = 3f / 4f
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GridTile(
    media: MediaVisual,
    badgeText: String,
    showHeart: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aspect: Float = 1f
) {
    Box(
        modifier = modifier
            .aspectRatio(aspect)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SubtleDivider, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        MediaSurface(
            media = media,
            contentDescription = badgeText,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.85f)))
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (showHeart) Icons.Filled.Favorite else Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = if (showHeart) HeartCrimson else SoftLavender,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Boolean, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(user.displayName) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var location by remember { mutableStateOf(user.location) }
    var isOnline by remember { mutableStateOf(user.isOnline) }
    var photoUri by remember { mutableStateOf(user.photoUri) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
            HorizontalDivider(color = SubtleDivider)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LpAvatar(
                    initials = name.split(" ").filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercase() }.ifEmpty { "LP" },
                    gradientColors = user.avatarColors,
                    size = 64.dp,
                    photoUri = photoUri,
                    showStoryRing = true
                )
                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricAmethyst)
                ) {
                    Text("Change Photo", color = SoftLavender)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio / About") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Online Status", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    Text(
                        text = if (isOnline) "Visible as Online" else "Appear Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                Switch(
                    checked = isOnline,
                    onCheckedChange = { isOnline = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = OnlineEmerald,
                        uncheckedTrackColor = ElevatedPlum
                    )
                )
            }

            Button(
                onClick = { onSave(name, username, bio, location, isOnline, photoUri) },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(RoyalViolet, LuminousOrchid)))
                    .testTag("save_profile_button")
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostDetailSheet(
    post: FeedPost,
    onDismiss: () -> Unit,
    onToggleLike: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                MediaSurface(
                    media = post.media,
                    contentDescription = post.caption,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedLikeButton(
                    isLiked = post.isLiked,
                    likesCount = post.likesCount,
                    onToggle = onToggleLike
                )
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete post",
                            tint = HeartCrimson
                        )
                    }
                }
            }
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = post.timeAgo,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
    }
}

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RoyalViolet,
    unfocusedBorderColor = SubtleDivider,
    focusedContainerColor = VelvetCard,
    unfocusedContainerColor = VelvetCard,
    focusedTextColor = InkPrimary,
    unfocusedTextColor = InkPrimary,
    focusedLabelColor = SoftLavender,
    unfocusedLabelColor = InkMuted
)
