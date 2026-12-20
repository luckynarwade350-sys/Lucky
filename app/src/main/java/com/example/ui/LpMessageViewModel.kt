package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.AppTab
import com.example.data.ChatConversation
import com.example.data.ChatMessage
import com.example.data.CommentItem
import com.example.data.CreateMode
import com.example.data.CreatorIdentity
import com.example.data.CuratedBackdrop
import com.example.data.FeedPost
import com.example.data.MainUiState
import com.example.data.MediaVisual
import com.example.data.ProfileTab
import com.example.data.ReelItem
import com.example.data.SampleData
import com.example.data.StoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LpMessageViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SampleData.initialUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectProfileTab(tab: ProfileTab) {
        _uiState.update { it.copy(selectedProfileTab = tab) }
    }

    fun togglePostLike(postId: String, forceLikeOnly: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                feedPosts = state.feedPosts.map { post ->
                    if (post.id != postId) post
                    else if (forceLikeOnly && post.isLiked) post
                    else {
                        val nowLiked = !post.isLiked
                        post.copy(
                            isLiked = nowLiked,
                            likesCount = if (nowLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                        )
                    }
                }
            )
        }
    }

    fun togglePostBookmark(postId: String) {
        _uiState.update { state ->
            state.copy(
                feedPosts = state.feedPosts.map { post ->
                    if (post.id == postId) post.copy(isBookmarked = !post.isBookmarked) else post
                }
            )
        }
    }

    fun addPostComment(postId: String, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { state ->
            val user = state.currentUser
            val newComment = CommentItem(
                id = "cm_${UUID.randomUUID()}",
                authorName = user.displayName,
                username = user.username,
                initials = user.displayName.initials(),
                avatarColors = user.avatarColors,
                text = cleaned,
                timeAgo = "Just now",
                likesCount = 0
            )
            state.copy(
                feedPosts = state.feedPosts.map { post ->
                    if (post.id == postId) post.copy(comments = post.comments + newComment) else post
                }
            )
        }
    }

    fun toggleReelLike(reelId: String, forceLikeOnly: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id != reelId) reel
                    else if (forceLikeOnly && reel.isLiked) reel
                    else {
                        val nowLiked = !reel.isLiked
                        reel.copy(
                            isLiked = nowLiked,
                            likesCount = if (nowLiked) reel.likesCount + 1 else (reel.likesCount - 1).coerceAtLeast(0)
                        )
                    }
                }
            )
        }
    }

    fun toggleReelBookmark(reelId: String) {
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) reel.copy(isBookmarked = !reel.isBookmarked) else reel
                }
            )
        }
    }

    fun toggleReelFollow(reelId: String) {
        _uiState.update { state ->
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) reel.copy(isFollowing = !reel.isFollowing) else reel
                }
            )
        }
    }

    fun addReelComment(reelId: String, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { state ->
            val user = state.currentUser
            val newComment = CommentItem(
                id = "rc_${UUID.randomUUID()}",
                authorName = user.displayName,
                username = user.username,
                initials = user.displayName.initials(),
                avatarColors = user.avatarColors,
                text = cleaned,
                timeAgo = "Just now"
            )
            state.copy(
                reels = state.reels.map { reel ->
                    if (reel.id == reelId) reel.copy(comments = reel.comments + newComment) else reel
                }
            )
        }
    }

    fun openStory(storyId: String) {
        _uiState.update { state ->
            state.copy(
                activeStoryId = storyId,
                stories = state.stories.map { if (it.id == storyId) it.copy(isSeen = true) else it }
            )
        }
    }

    fun closeStory() {
        _uiState.update { it.copy(activeStoryId = null) }
    }

    fun navigateStory(step: Int) {
        _uiState.update { state ->
            val currentIdx = state.activeStoryIndex ?: return@update state
            val nextIdx = currentIdx + step
            if (nextIdx !in state.stories.indices) {
                state.copy(activeStoryId = null)
            } else {
                val target = state.stories[nextIdx]
                state.copy(
                    activeStoryId = target.id,
                    stories = state.stories.mapIndexed { index, item ->
                        if (index == nextIdx) item.copy(isSeen = true) else item
                    }
                )
            }
        }
    }

    fun toggleStoryLike(storyId: String) {
        _uiState.update { state ->
            state.copy(
                stories = state.stories.map { story ->
                    if (story.id == storyId) story.copy(isLiked = !story.isLiked) else story
                }
            )
        }
    }

    fun replyToStory(story: StoryItem, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty() || story.isMine) return
        val formattedTime = currentTimeLabel()
        _uiState.update { state ->
            val existing = state.conversations.firstOrNull { it.contact.id == story.author.id }
            val replyMsg = ChatMessage(
                id = "m_${UUID.randomUUID()}",
                text = "Replied to story: \"$cleaned\"",
                timeLabel = formattedTime,
                isFromMe = true,
                isRead = true
            )
            val updatedConversations = if (existing != null) {
                state.conversations.map { conv ->
                    if (conv.id == existing.id) {
                        conv.copy(
                            lastActiveLabel = "Now",
                            messages = conv.messages + replyMsg
                        )
                    } else conv
                }
            } else {
                listOf(
                    ChatConversation(
                        id = "ch_${UUID.randomUUID()}",
                        contact = story.author,
                        unreadCount = 0,
                        lastActiveLabel = "Now",
                        messages = listOf(replyMsg)
                    )
                ) + state.conversations
            }
            state.copy(conversations = updatedConversations)
        }
    }

    fun publishContent(
        mode: CreateMode,
        caption: String,
        location: String,
        tags: List<String>,
        pickedPhotoUri: String?,
        backdrop: CuratedBackdrop,
        audioTrack: String
    ) {
        val cleanCaption = caption.trim().ifEmpty {
            when (mode) {
                CreateMode.POST -> "Fresh moment shared on LP Message."
                CreateMode.REEL -> "New vertical clip from tonight's session."
                CreateMode.STORY -> "Vibing right now."
            }
        }
        val media = MediaVisual(
            pickedUri = pickedPhotoUri,
            backdrop = backdrop,
            overlayLabel = if (pickedPhotoUri == null) cleanCaption.take(42) else null
        )

        _uiState.update { state ->
            val user = state.currentUser
            val meCreator = CreatorIdentity(
                id = user.id,
                displayName = user.displayName,
                username = user.username,
                initials = user.displayName.initials(),
                avatarColors = user.avatarColors,
                isOnline = user.isOnline,
                isVerified = true,
                photoUri = user.photoUri
            )
            when (mode) {
                CreateMode.POST -> {
                    val newPost = FeedPost(
                        id = "p_${UUID.randomUUID()}",
                        author = meCreator,
                        media = media,
                        caption = cleanCaption,
                        location = location.trim().ifEmpty { user.location },
                        tags = tags.ifEmpty { listOf("#LPMessage") },
                        timeAgo = "Just now",
                        likesCount = 1,
                        isLiked = true,
                        isMine = true
                    )
                    state.copy(
                        feedPosts = listOf(newPost) + state.feedPosts,
                        selectedTab = AppTab.HOME
                    )
                }
                CreateMode.REEL -> {
                    val newReel = ReelItem(
                        id = "r_${UUID.randomUUID()}",
                        author = meCreator,
                        media = media,
                        title = cleanCaption.take(28),
                        caption = cleanCaption,
                        audioTrack = audioTrack.trim().ifEmpty { "${user.displayName} • Original Audio" },
                        likesCount = 1,
                        isLiked = true,
                        viewsLabel = "New"
                    )
                    state.copy(
                        reels = listOf(newReel) + state.reels,
                        selectedTab = AppTab.REELS
                    )
                }
                CreateMode.STORY -> {
                    val newStory = StoryItem(
                        id = "s_${UUID.randomUUID()}",
                        author = meCreator,
                        media = media,
                        caption = cleanCaption,
                        timeAgo = "Just now",
                        isSeen = false,
                        isMine = true
                    )
                    val remaining = state.stories.filterNot { it.isMine }
                    state.copy(
                        stories = listOf(newStory) + remaining,
                        selectedTab = AppTab.HOME
                    )
                }
            }
        }
    }

    fun updateChatSearch(query: String) {
        _uiState.update { it.copy(chatSearchQuery = query) }
    }

    fun openConversation(conversationId: String) {
        _uiState.update { state ->
            state.copy(
                activeConversationId = conversationId,
                selectedTab = AppTab.CHAT,
                conversations = state.conversations.map { conv ->
                    if (conv.id == conversationId) conv.copy(unreadCount = 0) else conv
                }
            )
        }
    }

    fun openConversationByCreator(creator: CreatorIdentity) {
        _uiState.update { state ->
            val existing = state.conversations.firstOrNull { it.contact.id == creator.id }
            if (existing != null) {
                state.copy(
                    activeConversationId = existing.id,
                    selectedTab = AppTab.CHAT,
                    conversations = state.conversations.map {
                        if (it.id == existing.id) it.copy(unreadCount = 0) else it
                    }
                )
            } else {
                val newConv = ChatConversation(
                    id = "ch_${UUID.randomUUID()}",
                    contact = creator,
                    unreadCount = 0,
                    lastActiveLabel = "Now",
                    messages = listOf(
                        ChatMessage(
                            id = "m_${UUID.randomUUID()}",
                            text = "Say hello to ${creator.displayName}!",
                            timeLabel = currentTimeLabel(),
                            isFromMe = false
                        )
                    )
                )
                state.copy(
                    conversations = listOf(newConv) + state.conversations,
                    activeConversationId = newConv.id,
                    selectedTab = AppTab.CHAT
                )
            }
        }
    }

    fun closeConversation() {
        _uiState.update { it.copy(activeConversationId = null) }
    }

    fun sendMessage(conversationId: String, text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val time = currentTimeLabel()
        _uiState.update { state ->
            val newMsg = ChatMessage(
                id = "m_${UUID.randomUUID()}",
                text = cleaned,
                timeLabel = time,
                isFromMe = true,
                isRead = true
            )
            state.copy(
                conversations = state.conversations.map { conv ->
                    if (conv.id == conversationId) {
                        conv.copy(
                            lastActiveLabel = "Now",
                            isTyping = false,
                            messages = conv.messages + newMsg
                        )
                    } else conv
                }
            )
        }
    }

    fun toggleMessageReaction(conversationId: String, messageId: String, emoji: String) {
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.map { conv ->
                    if (conv.id != conversationId) conv
                    else conv.copy(
                        messages = conv.messages.map { msg ->
                            if (msg.id != messageId) msg
                            else msg.copy(reaction = if (msg.reaction == emoji) null else emoji)
                        }
                    )
                }
            )
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        location: String,
        isOnline: Boolean,
        photoUri: String?
    ) {
        val cleanName = displayName.trim().ifEmpty { _uiState.value.currentUser.displayName }
        val cleanHandle = username.trim().let {
            if (it.isEmpty()) _uiState.value.currentUser.username
            else if (it.startsWith("@")) it else "@$it"
        }
        _uiState.update { state ->
            val updatedUser = state.currentUser.copy(
                displayName = cleanName,
                username = cleanHandle,
                bio = bio.trim(),
                location = location.trim(),
                isOnline = isOnline,
                photoUri = photoUri
            )
            val newInitials = cleanName.initials()
            state.copy(
                currentUser = updatedUser,
                stories = state.stories.map { story ->
                    if (story.isMine) {
                        story.copy(
                            author = story.author.copy(
                                displayName = cleanName,
                                username = cleanHandle,
                                initials = newInitials,
                                isOnline = isOnline,
                                photoUri = photoUri
                            )
                        )
                    } else story
                },
                feedPosts = state.feedPosts.map { post ->
                    if (post.isMine) {
                        post.copy(
                            author = post.author.copy(
                                displayName = cleanName,
                                username = cleanHandle,
                                initials = newInitials,
                                isOnline = isOnline,
                                photoUri = photoUri
                            )
                        )
                    } else post
                }
            )
        }
    }

    fun toggleOnlineStatus() {
        _uiState.update { state ->
            val next = !state.currentUser.isOnline
            state.copy(
                currentUser = state.currentUser.copy(isOnline = next),
                stories = state.stories.map {
                    if (it.isMine) it.copy(author = it.author.copy(isOnline = next)) else it
                }
            )
        }
    }

    fun deleteMyPost(postId: String) {
        _uiState.update { state ->
            state.copy(feedPosts = state.feedPosts.filterNot { it.id == postId && it.isMine })
        }
    }

    private fun currentTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    private fun String.initials(): String =
        split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "LP" }
}
