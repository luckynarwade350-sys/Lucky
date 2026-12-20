package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatConversation
import com.example.data.ChatMessage
import com.example.ui.components.LpAvatar
import com.example.ui.components.VerifiedBadge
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
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.VelvetCard

@Composable
fun ChatInboxScreen(
    conversations: List<ChatConversation>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenConversation: (String) -> Unit,
    onShowCallNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(conversations, searchQuery) {
        if (searchQuery.isBlank()) conversations
        else conversations.filter { conv ->
            conv.contact.displayName.contains(searchQuery, ignoreCase = true) ||
                conv.contact.username.contains(searchQuery, ignoreCase = true) ||
                conv.messages.any { it.text.contains(searchQuery, ignoreCase = true) }
        }
    }

    val onlineContacts = remember(conversations) {
        conversations.filter { it.contact.isOnline }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF150B2B), ObsidianBg, ObsidianBg))
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            item(key = "chat_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = "${onlineContacts.size} contacts online now",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnlineEmerald
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onShowCallNotice,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VelvetCard)
                                .border(1.dp, GlassBorder, CircleShape)
                                .testTag("chat_inbox_audio_call")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = stringResource(R.string.cd_audio_call),
                                tint = SoftLavender,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onShowCallNotice,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VelvetCard)
                                .border(1.dp, GlassBorder, CircleShape)
                                .testTag("chat_inbox_video_call")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = stringResource(R.string.cd_video_call),
                                tint = SoftLavender,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            item(key = "chat_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search chats or people...", color = InkMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = InkMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("chat_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalViolet,
                        unfocusedBorderColor = SubtleDivider,
                        focusedContainerColor = VelvetCard,
                        unfocusedContainerColor = VelvetCard,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (onlineContacts.isNotEmpty() && searchQuery.isBlank()) {
                item(key = "online_strip") {
                    Text(
                        text = "Active Now",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(onlineContacts, key = { it.id }) { conv ->
                            Column(
                                modifier = Modifier
                                    .width(66.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenConversation(conv.id) }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                LpAvatar(
                                    initials = conv.contact.initials,
                                    gradientColors = conv.contact.avatarColors,
                                    size = 52.dp,
                                    isOnline = true
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = conv.contact.displayName.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = SubtleDivider.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (filtered.isEmpty()) {
                item(key = "chat_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No conversations match \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { conv ->
                    ConversationRow(
                        conversation = conv,
                        onClick = { onOpenConversation(conv.id) },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: ChatConversation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lastMessage = conversation.messages.lastOrNull()
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("conversation_row_${conversation.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (conversation.unreadCount > 0) ElevatedPlum.copy(alpha = 0.72f) else VelvetCard.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (conversation.unreadCount > 0) ElectricAmethyst.copy(alpha = 0.45f) else SubtleDivider
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LpAvatar(
                initials = conversation.contact.initials,
                gradientColors = conversation.contact.avatarColors,
                size = 50.dp,
                isOnline = conversation.contact.isOnline
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = conversation.contact.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (conversation.contact.isVerified) VerifiedBadge()
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = when {
                        conversation.isTyping -> "Typing..."
                        lastMessage != null -> (if (lastMessage.isFromMe) "You: " else "") + lastMessage.text
                        else -> "Start chatting"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        conversation.isTyping -> SoftLavender
                        conversation.unreadCount > 0 -> InkPrimary
                        else -> InkMuted
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = conversation.lastActiveLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (conversation.unreadCount > 0) SoftLavender else InkMuted
                )
                if (conversation.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoyalViolet, LuminousOrchid))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = conversation.unreadCount.toString(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatThreadScreen(
    conversation: ChatConversation,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onShowCallNotice: () -> Unit
) {
    var draft by remember(conversation.id) { mutableStateOf("") }
    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    LaunchedEffect(conversation.messages.size) {
        if (conversation.messages.isNotEmpty()) {
            listState.animateScrollToItem(conversation.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF150C2B), ObsidianBg))
            )
    ) {
        // Thread Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightSurface.copy(alpha = 0.94f))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chat_thread_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = InkPrimary
                )
            }
            LpAvatar(
                initials = conversation.contact.initials,
                gradientColors = conversation.contact.avatarColors,
                size = 40.dp,
                isOnline = conversation.contact.isOnline
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = conversation.contact.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (conversation.contact.isVerified) VerifiedBadge()
                }
                Text(
                    text = when {
                        conversation.isTyping -> "Typing..."
                        conversation.contact.isOnline -> stringResource(R.string.online_label)
                        else -> "Last seen ${conversation.lastActiveLabel} ago"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (conversation.contact.isOnline || conversation.isTyping) OnlineEmerald else InkMuted
                )
            }
            IconButton(
                onClick = onShowCallNotice,
                modifier = Modifier.testTag("thread_audio_call")
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = stringResource(R.string.cd_audio_call),
                    tint = SoftLavender
                )
            }
            IconButton(
                onClick = onShowCallNotice,
                modifier = Modifier.testTag("thread_video_call")
            ) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = stringResource(R.string.cd_video_call),
                    tint = SoftLavender
                )
            }
        }
        HorizontalDivider(color = SubtleDivider)

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(conversation.messages, key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    onDoubleTapHeart = { onToggleReaction(message.id, "💜") }
                )
            }
        }

        // Composer Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightSurface.copy(alpha = 0.96f))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Message ${conversation.contact.displayName.substringBefore(" ")}...", color = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input"),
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
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (draft.isNotBlank()) Brush.linearGradient(listOf(RoyalViolet, LuminousOrchid))
                        else Brush.linearGradient(listOf(ElevatedPlum, ElevatedPlum))
                    )
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.cd_send_message),
                    tint = if (draft.isNotBlank()) Color.White else InkMuted,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onDoubleTapHeart: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isFromMe) 20.dp else 6.dp,
                        bottomEnd = if (message.isFromMe) 6.dp else 20.dp
                    )
                )
                .background(
                    if (message.isFromMe) {
                        Brush.linearGradient(listOf(RoyalViolet, ElectricAmethyst))
                    } else {
                        Brush.linearGradient(listOf(VelvetCard, ElevatedPlum))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (message.isFromMe) Color.White.copy(alpha = 0.14f) else GlassBorder,
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isFromMe) 20.dp else 6.dp,
                        bottomEnd = if (message.isFromMe) 6.dp else 20.dp
                    )
                )
                .clickable(onClick = onDoubleTapHeart)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.isFromMe) Color.White else InkPrimary
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
        ) {
            if (!message.reaction.isNullOrBlank()) {
                Text(
                    text = message.reaction,
                    fontSize = 12.sp,
                    color = HeartCrimson
                )
            }
            Text(
                text = message.timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            if (message.isFromMe) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = "Read",
                    tint = SoftLavender,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
