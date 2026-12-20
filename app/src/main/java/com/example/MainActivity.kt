package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.CreateMode
import com.example.ui.LpMessageViewModel
import com.example.ui.components.LpBottomNavBar
import com.example.ui.components.LpNavigationRail
import com.example.ui.screens.ChatInboxScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.LPMessageTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalViolet
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            LPMessageTheme {
                LpMessageApp()
            }
        }
    }
}

@Composable
fun LpMessageApp(
    viewModel: LpMessageViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var createInitialMode by remember { mutableStateOf(CreateMode.POST) }

    val showToast: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Pressing system Back on a secondary tab returns to Home Feed
    BackHandler(
        enabled = state.activeStoryIndex == null &&
            state.activeConversation == null &&
            state.selectedTab != AppTab.HOME
    ) {
        viewModel.selectTab(AppTab.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                LpNavigationRail(
                    selectedTab = state.selectedTab,
                    unreadCount = state.totalUnreadMessages,
                    onSelectTab = { tab ->
                        if (tab == AppTab.CREATE) createInitialMode = CreateMode.POST
                        viewModel.selectTab(tab)
                    }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                Crossfade(
                    targetState = state.selectedTab,
                    label = "tabCrossfade"
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeFeedScreen(
                            stories = state.stories,
                            posts = state.feedPosts,
                            onStoryClick = viewModel::openStory,
                            onCreateStoryClick = {
                                createInitialMode = CreateMode.STORY
                                viewModel.selectTab(AppTab.CREATE)
                            },
                            onToggleLike = viewModel::togglePostLike,
                            onToggleBookmark = viewModel::togglePostBookmark,
                            onAddComment = viewModel::addPostComment,
                            onMessageCreator = viewModel::openConversationByCreator,
                            onOpenChatTab = { viewModel.selectTab(AppTab.CHAT) },
                            onShowMessage = showToast
                        )

                        AppTab.REELS -> ReelsScreen(
                            reels = state.reels,
                            onToggleLike = viewModel::toggleReelLike,
                            onToggleBookmark = viewModel::toggleReelBookmark,
                            onToggleFollow = viewModel::toggleReelFollow,
                            onAddComment = viewModel::addReelComment,
                            onShowMessage = showToast
                        )

                        AppTab.CREATE -> CreatePostScreen(
                            initialMode = createInitialMode,
                            onPublish = { mode, caption, location, tags, photoUri, backdrop, audio ->
                                viewModel.publishContent(
                                    mode = mode,
                                    caption = caption,
                                    location = location,
                                    tags = tags,
                                    pickedPhotoUri = photoUri,
                                    backdrop = backdrop,
                                    audioTrack = audio
                                )
                                createInitialMode = CreateMode.POST
                                showToast("${mode.label} published!")
                            }
                        )

                        AppTab.CHAT -> ChatInboxScreen(
                            conversations = state.conversations,
                            searchQuery = state.chatSearchQuery,
                            onSearchChange = viewModel::updateChatSearch,
                            onOpenConversation = viewModel::openConversation,
                            onShowCallNotice = {
                                showToast("Live audio & video calling arrives in the next phase.")
                            }
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            user = state.currentUser,
                            allPosts = state.feedPosts,
                            allReels = state.reels,
                            selectedTab = state.selectedProfileTab,
                            onSelectTab = viewModel::selectProfileTab,
                            onToggleOnlineStatus = viewModel::toggleOnlineStatus,
                            onSaveProfile = { name, handle, bio, loc, online, photo ->
                                viewModel.updateProfile(name, handle, bio, loc, online, photo)
                                showToast("Profile updated")
                            },
                            onTogglePostLike = { postId -> viewModel.togglePostLike(postId, false) },
                            onDeleteMyPost = { postId ->
                                viewModel.deleteMyPost(postId)
                                showToast("Post deleted")
                            },
                            onShowMessage = showToast
                        )
                    }
                }

                if (!useRail) {
                    LpBottomNavBar(
                        selectedTab = state.selectedTab,
                        unreadCount = state.totalUnreadMessages,
                        onSelectTab = { tab ->
                            if (tab == AppTab.CREATE) createInitialMode = CreateMode.POST
                            viewModel.selectTab(tab)
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                // Snackbar positioned safely above bottom bar
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (useRail) 20.dp else 86.dp, start = 16.dp, end = 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = ElevatedPlum,
                        contentColor = InkPrimary,
                        actionColor = RoyalViolet
                    )
                }
            }
        }

        // Private Chat Thread Overlay
        AnimatedVisibility(
            visible = state.activeConversation != null,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
        ) {
            state.activeConversation?.let { conversation ->
                ChatThreadScreen(
                    conversation = conversation,
                    onBack = viewModel::closeConversation,
                    onSendMessage = { msg -> viewModel.sendMessage(conversation.id, msg) },
                    onToggleReaction = { msgId, emoji ->
                        viewModel.toggleMessageReaction(conversation.id, msgId, emoji)
                    },
                    onShowCallNotice = {
                        showToast("Live audio & video calling arrives in the next phase.")
                    }
                )
            }
        }

        // Full-Screen Story Viewer Overlay
        val storyIdx = state.activeStoryIndex
        AnimatedVisibility(
            visible = storyIdx != null,
            enter = slideInVertically(initialOffsetY = { it / 4 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 4 }) + fadeOut()
        ) {
            if (storyIdx != null) {
                StoryViewerScreen(
                    stories = state.stories,
                    currentIndex = storyIdx,
                    onNavigate = viewModel::navigateStory,
                    onToggleLike = viewModel::toggleStoryLike,
                    onReply = { story, text ->
                        viewModel.replyToStory(story, text)
                        showToast("Reply sent to ${story.author.displayName.substringBefore(" ")}")
                    },
                    onClose = viewModel::closeStory
                )
            }
        }
    }
}
