package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class AppTab {
    HOME,
    REELS,
    CREATE,
    CHAT,
    PROFILE
}

enum class CreateMode(val label: String) {
    POST("Post"),
    REEL("Reel"),
    STORY("Story")
}

enum class ProfileTab(val label: String) {
    POSTS("Posts"),
    REELS("Reels"),
    SAVED("Saved")
}

enum class CuratedBackdrop(
    val id: String,
    val title: String,
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val accentGlow: Color
) {
    MIDNIGHT_AURORA(
        id = "midnight_aurora",
        title = "Aurora",
        startColor = Color(0xFF1A0B3D),
        midColor = Color(0xFF4C1D95),
        endColor = Color(0xFF86198F),
        accentGlow = Color(0xFFE879F9)
    ),
    NEON_DUSK(
        id = "neon_dusk",
        title = "Neon Dusk",
        startColor = Color(0xFF0F172A),
        midColor = Color(0xFF3730A3),
        endColor = Color(0xFF7E22CE),
        accentGlow = Color(0xFF38BDF8)
    ),
    OBSIDIAN_ORCHID(
        id = "obsidian_orchid",
        title = "Orchid",
        startColor = Color(0xFF140826),
        midColor = Color(0xFF581C87),
        endColor = Color(0xFFBE185D),
        accentGlow = Color(0xFFF472B6)
    ),
    COSMIC_PLUM(
        id = "cosmic_plum",
        title = "Cosmic",
        startColor = Color(0xFF1E103B),
        midColor = Color(0xFF6D28D9),
        endColor = Color(0xFF0F766E),
        accentGlow = Color(0xFF5EEAD4)
    ),
    ROYAL_VELVET(
        id = "royal_velvet",
        title = "Velvet",
        startColor = Color(0xFF0C0A1D),
        midColor = Color(0xFF3B0764),
        endColor = Color(0xFFB45309),
        accentGlow = Color(0xFFFCD34D)
    )
}

data class MediaVisual(
    @DrawableRes val drawableRes: Int? = null,
    val pickedUri: String? = null,
    val backdrop: CuratedBackdrop = CuratedBackdrop.MIDNIGHT_AURORA,
    val overlayLabel: String? = null
)

data class CreatorIdentity(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val avatarColors: List<Color>,
    val isOnline: Boolean,
    val isVerified: Boolean = false,
    val photoUri: String? = null
)

data class UserProfile(
    val id: String,
    val displayName: String,
    val username: String,
    val bio: String,
    val location: String,
    val isOnline: Boolean,
    val avatarColors: List<Color>,
    val photoUri: String? = null,
    val followersCount: Int,
    val followingCount: Int
)

data class StoryItem(
    val id: String,
    val author: CreatorIdentity,
    val media: MediaVisual,
    val caption: String,
    val timeAgo: String,
    val isSeen: Boolean = false,
    val isLiked: Boolean = false,
    val isMine: Boolean = false
)

data class CommentItem(
    val id: String,
    val authorName: String,
    val username: String,
    val initials: String,
    val avatarColors: List<Color>,
    val text: String,
    val timeAgo: String,
    val likesCount: Int = 0
)

data class FeedPost(
    val id: String,
    val author: CreatorIdentity,
    val media: MediaVisual,
    val caption: String,
    val location: String,
    val tags: List<String>,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val comments: List<CommentItem> = emptyList(),
    val sharesCount: Int = 0,
    val isMine: Boolean = false
)

data class ReelItem(
    val id: String,
    val author: CreatorIdentity,
    val media: MediaVisual,
    val title: String,
    val caption: String,
    val audioTrack: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val isFollowing: Boolean = false,
    val comments: List<CommentItem> = emptyList(),
    val sharesCount: Int = 0,
    val viewsLabel: String = "12.4K"
)

data class ChatMessage(
    val id: String,
    val text: String,
    val timeLabel: String,
    val isFromMe: Boolean,
    val isRead: Boolean = true,
    val reaction: String? = null
)

data class ChatConversation(
    val id: String,
    val contact: CreatorIdentity,
    val unreadCount: Int,
    val lastActiveLabel: String,
    val isTyping: Boolean = false,
    val messages: List<ChatMessage>
)

data class MainUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val currentUser: UserProfile,
    val stories: List<StoryItem>,
    val feedPosts: List<FeedPost>,
    val reels: List<ReelItem>,
    val conversations: List<ChatConversation>,
    val activeStoryId: String? = null,
    val activeConversationId: String? = null,
    val chatSearchQuery: String = "",
    val selectedProfileTab: ProfileTab = ProfileTab.POSTS
) {
    val totalUnreadMessages: Int
        get() = conversations.sumOf { it.unreadCount }

    val activeConversation: ChatConversation?
        get() = conversations.firstOrNull { it.id == activeConversationId }

    val activeStoryIndex: Int?
        get() = activeStoryId?.let { id -> stories.indexOfFirst { it.id == id }.takeIf { it >= 0 } }
}
