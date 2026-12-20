package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

object SampleData {

    val me = UserProfile(
        id = "me",
        displayName = "Lucky Patel",
        username = "@luckypatel",
        bio = "Building aesthetic products & late-night synth grooves. Always open for creative collabs.",
        location = "Mumbai, IN",
        isOnline = true,
        avatarColors = listOf(Color(0xFF7C3AED), Color(0xFFD946EF)),
        followersCount = 2480,
        followingCount = 318
    )

    val creators = listOf(
        CreatorIdentity(
            id = "c_aarav",
            displayName = "Aarav Mehta",
            username = "@aarav.lens",
            initials = "AM",
            avatarColors = listOf(Color(0xFF6366F1), Color(0xFFA855F7)),
            isOnline = true,
            isVerified = true
        ),
        CreatorIdentity(
            id = "c_ananya",
            displayName = "Ananya Verma",
            username = "@ananya.vibe",
            initials = "AV",
            avatarColors = listOf(Color(0xFFD946EF), Color(0xFFF43F5E)),
            isOnline = true,
            isVerified = true
        ),
        CreatorIdentity(
            id = "c_rohan",
            displayName = "Rohan Kulkarni",
            username = "@rohan.beats",
            initials = "RK",
            avatarColors = listOf(Color(0xFF8B5CF6), Color(0xFF06B6D4)),
            isOnline = false
        ),
        CreatorIdentity(
            id = "c_meera",
            displayName = "Meera Nair",
            username = "@meera.notes",
            initials = "MN",
            avatarColors = listOf(Color(0xFF9333EA), Color(0xFFF59E0B)),
            isOnline = true
        ),
        CreatorIdentity(
            id = "c_kabir",
            displayName = "Kabir Sharma",
            username = "@kabir.dev",
            initials = "KS",
            avatarColors = listOf(Color(0xFF4F46E5), Color(0xFFEC4899)),
            isOnline = false
        )
    )

    private val meIdentity: CreatorIdentity
        get() = CreatorIdentity(
            id = me.id,
            displayName = me.displayName,
            username = me.username,
            initials = "LP",
            avatarColors = me.avatarColors,
            isOnline = me.isOnline,
            isVerified = true
        )

    val initialStories = listOf(
        StoryItem(
            id = "s_me",
            author = meIdentity,
            media = MediaVisual(
                backdrop = CuratedBackdrop.MIDNIGHT_AURORA,
                overlayLabel = "Late night studio vibes"
            ),
            caption = "Mixing a fresh ambient intro tonight.",
            timeAgo = "Just now",
            isSeen = true,
            isMine = true
        ),
        StoryItem(
            id = "s_1",
            author = creators[0],
            media = MediaVisual(
                drawableRes = R.drawable.img_post_neon_city,
                backdrop = CuratedBackdrop.NEON_DUSK
            ),
            caption = "Violet skyline after the monsoon rain.",
            timeAgo = "12m ago"
        ),
        StoryItem(
            id = "s_2",
            author = creators[1],
            media = MediaVisual(
                drawableRes = R.drawable.img_post_concert,
                backdrop = CuratedBackdrop.OBSIDIAN_ORCHID
            ),
            caption = "Main stage lasers hit differently live.",
            timeAgo = "38m ago"
        ),
        StoryItem(
            id = "s_3",
            author = creators[2],
            media = MediaVisual(
                drawableRes = R.drawable.img_post_studio,
                backdrop = CuratedBackdrop.ROYAL_VELVET
            ),
            caption = "New analog synth patch ready to drop.",
            timeAgo = "1h ago"
        ),
        StoryItem(
            id = "s_4",
            author = creators[3],
            media = MediaVisual(
                backdrop = CuratedBackdrop.COSMIC_PLUM,
                overlayLabel = "Design sprint complete"
            ),
            caption = "Shipped the dark glassmorphism concept today!",
            timeAgo = "2h ago"
        ),
        StoryItem(
            id = "s_5",
            author = creators[4],
            media = MediaVisual(
                drawableRes = R.drawable.img_profile_banner,
                backdrop = CuratedBackdrop.MIDNIGHT_AURORA
            ),
            caption = "Weekend coffee and clean code.",
            timeAgo = "4h ago",
            isSeen = true
        )
    )

    val initialPosts = listOf(
        FeedPost(
            id = "p_1",
            author = creators[0],
            media = MediaVisual(drawableRes = R.drawable.img_post_neon_city),
            caption = "Caught the exact five minutes when the whole skyline turned royal purple after the rain. Rooftop views never disappoint.",
            location = "Bandra Skydeck",
            tags = listOf("#NightCity", "#VioletHour", "#LPMessage"),
            timeAgo = "24m ago",
            likesCount = 1284,
            comments = listOf(
                CommentItem(
                    id = "cm_1",
                    authorName = "Ananya Verma",
                    username = "@ananya.vibe",
                    initials = "AV",
                    avatarColors = creators[1].avatarColors,
                    text = "That reflection on the glass railing is unreal.",
                    timeAgo = "15m ago",
                    likesCount = 18
                ),
                CommentItem(
                    id = "cm_2",
                    authorName = "Meera Nair",
                    username = "@meera.notes",
                    initials = "MN",
                    avatarColors = creators[3].avatarColors,
                    text = "Need this frame as my phone wallpaper!",
                    timeAgo = "8m ago",
                    likesCount = 9
                )
            ),
            sharesCount = 64
        ),
        FeedPost(
            id = "p_2",
            author = meIdentity,
            media = MediaVisual(drawableRes = R.drawable.img_post_studio),
            caption = "Rebuilt the night desk setup with warm amber accents and soft violet LEDs. Creativity jumps 10x after midnight.",
            location = "LP Studio",
            tags = listOf("#CreatorDesk", "#SynthWave", "#MinimalDark"),
            timeAgo = "2h ago",
            likesCount = 842,
            isLiked = true,
            isBookmarked = true,
            comments = listOf(
                CommentItem(
                    id = "cm_3",
                    authorName = "Rohan Kulkarni",
                    username = "@rohan.beats",
                    initials = "RK",
                    avatarColors = creators[2].avatarColors,
                    text = "Send the track demo when you wrap the mix!",
                    timeAgo = "1h ago",
                    likesCount = 12
                )
            ),
            sharesCount = 31,
            isMine = true
        ),
        FeedPost(
            id = "p_3",
            author = creators[1],
            media = MediaVisual(drawableRes = R.drawable.img_post_concert),
            caption = "Unforgettable energy tonight. When those violet beams dropped across the mist, the entire crowd went silent for a heartbeat.",
            location = "Electric Arena",
            tags = listOf("#LiveMusic", "#FestivalGlow", "#Midnight"),
            timeAgo = "5h ago",
            likesCount = 2491,
            comments = listOf(
                CommentItem(
                    id = "cm_4",
                    authorName = "Kabir Sharma",
                    username = "@kabir.dev",
                    initials = "KS",
                    avatarColors = creators[4].avatarColors,
                    text = "Count me in for the next show!",
                    timeAgo = "3h ago",
                    likesCount = 7
                )
            ),
            sharesCount = 112
        ),
        FeedPost(
            id = "p_4",
            author = creators[3],
            media = MediaVisual(
                drawableRes = R.drawable.img_profile_banner,
                backdrop = CuratedBackdrop.OBSIDIAN_ORCHID
            ),
            caption = "Experimenting with translucent silk layers and soft orchid light for our new social interface moodboard.",
            location = "Design Lab",
            tags = listOf("#UIDesign", "#DarkTheme", "#PurpleAesthetic"),
            timeAgo = "Yesterday",
            likesCount = 615,
            comments = emptyList(),
            sharesCount = 27
        )
    )

    val initialReels = listOf(
        ReelItem(
            id = "r_1",
            author = creators[1],
            media = MediaVisual(drawableRes = R.drawable.img_post_concert),
            title = "Laser Drop at Midnight",
            caption = "POV: Front row when the synth bass meets violet sky beams. Wait for the chorus glow!",
            audioTrack = "Rohan Kulkarni • Ultraviolet Echo",
            likesCount = 18420,
            isFollowing = true,
            viewsLabel = "94.2K",
            comments = listOf(
                CommentItem(
                    id = "rc_1",
                    authorName = "Aarav Mehta",
                    username = "@aarav.lens",
                    initials = "AM",
                    avatarColors = creators[0].avatarColors,
                    text = "Goosebumps every time I replay this.",
                    timeAgo = "1h ago",
                    likesCount = 44
                )
            ),
            sharesCount = 918
        ),
        ReelItem(
            id = "r_2",
            author = creators[0],
            media = MediaVisual(drawableRes = R.drawable.img_post_neon_city),
            title = "Rooftop Rain Timelapse",
            caption = "Ten minutes above the glowing avenue right as dusk settles into deep indigo.",
            audioTrack = "Midnight Lo-Fi • Velvet City",
            likesCount = 11290,
            viewsLabel = "52.8K",
            comments = listOf(
                CommentItem(
                    id = "rc_2",
                    authorName = "Meera Nair",
                    username = "@meera.notes",
                    initials = "MN",
                    avatarColors = creators[3].avatarColors,
                    text = "The color grading is cinema level.",
                    timeAgo = "42m ago",
                    likesCount = 19
                )
            ),
            sharesCount = 406
        ),
        ReelItem(
            id = "r_3",
            author = meIdentity,
            media = MediaVisual(drawableRes = R.drawable.img_post_studio),
            title = "60-Second Beat Build",
            caption = "Layering warm Rhodes chords over a punchy analog bassline inside the purple room.",
            audioTrack = "Lucky Patel • Studio Session 04",
            likesCount = 6740,
            isLiked = true,
            isFollowing = false,
            viewsLabel = "28.4K",
            comments = listOf(
                CommentItem(
                    id = "rc_3",
                    authorName = "Kabir Sharma",
                    username = "@kabir.dev",
                    initials = "KS",
                    avatarColors = creators[4].avatarColors,
                    text = "Drop the full loop soon!",
                    timeAgo = "3h ago",
                    likesCount = 14
                )
            ),
            sharesCount = 215
        ),
        ReelItem(
            id = "r_4",
            author = creators[3],
            media = MediaVisual(
                drawableRes = R.drawable.img_profile_banner,
                backdrop = CuratedBackdrop.COSMIC_PLUM
            ),
            title = "Motion Silk Study",
            caption = "Flowing gradient ribbons crafted for the dark purple UI showcase.",
            audioTrack = "Ambient Works • Glass Horizon",
            likesCount = 4390,
            viewsLabel = "19.1K",
            comments = emptyList(),
            sharesCount = 132
        )
    )

    val initialConversations = listOf(
        ChatConversation(
            id = "ch_1",
            contact = creators[0],
            unreadCount = 2,
            lastActiveLabel = "2m",
            messages = listOf(
                ChatMessage("m_1", "Hey Lucky! Did you check the skyline shots?", "9:12 PM", false),
                ChatMessage("m_2", "Just saw them in the feed, that purple hue is insane!", "9:14 PM", true),
                ChatMessage("m_3", "Right? Saving the RAW file for the LP banner.", "9:15 PM", false),
                ChatMessage("m_4", "Drop it in our studio folder whenever ready.", "9:16 PM", false, reaction = "💜")
            )
        ),
        ChatConversation(
            id = "ch_2",
            contact = creators[1],
            unreadCount = 1,
            lastActiveLabel = "18m",
            isTyping = true,
            messages = listOf(
                ChatMessage("m_5", "Concert reel is already trending past 90K views!", "8:55 PM", false),
                ChatMessage("m_6", "Huge congrats! The laser shot is pure magic.", "8:58 PM", true, reaction = "🔥"),
                ChatMessage("m_7", "Are we planning another night shoot Friday?", "9:01 PM", false)
            )
        ),
        ChatConversation(
            id = "ch_3",
            contact = creators[3],
            unreadCount = 0,
            lastActiveLabel = "1h",
            messages = listOf(
                ChatMessage("m_8", "Love how clean the new dark theme feels.", "7:40 PM", false),
                ChatMessage("m_9", "Thanks Meera! Next phase adds live calls & sync.", "7:44 PM", true)
            )
        ),
        ChatConversation(
            id = "ch_4",
            contact = creators[2],
            unreadCount = 0,
            lastActiveLabel = "3h",
            messages = listOf(
                ChatMessage("m_10", "Sent over the analog drum pack notes.", "5:10 PM", false),
                ChatMessage("m_11", "Got it, testing it tonight!", "5:25 PM", true)
            )
        ),
        ChatConversation(
            id = "ch_5",
            contact = creators[4],
            unreadCount = 0,
            lastActiveLabel = "1d",
            messages = listOf(
                ChatMessage("m_12", "Ready for the Firebase & LiveKit phase next?", "Yesterday", false),
                ChatMessage("m_13", "Always! UI foundation is locked in first.", "Yesterday", true)
            )
        )
    )

    fun initialUiState(): MainUiState = MainUiState(
        selectedTab = AppTab.HOME,
        currentUser = me,
        stories = initialStories,
        feedPosts = initialPosts,
        reels = initialReels,
        conversations = initialConversations
    )
}
