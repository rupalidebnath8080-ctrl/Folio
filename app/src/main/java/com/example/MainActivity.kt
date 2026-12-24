package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FolioTab
import com.example.ui.FolioViewModel
import com.example.ui.components.CacheManagerSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.WallpaperPreviewScreen
import com.example.ui.theme.FolioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as FolioApplication

        setContent {
            val viewModel: FolioViewModel = viewModel(
                factory = FolioViewModel.Factory(app.container.repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            FolioTheme(darkTheme = uiState.isDarkTheme) {
                FolioAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun FolioAppRoot(viewModel: FolioViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text = if (message.formatArg != null) {
                context.getString(message.messageRes, message.formatArg)
            } else {
                context.getString(message.messageRes)
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = text,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Return to Explore when pressing back from secondary tabs
    BackHandler(enabled = uiState.previewWallpaper == null && uiState.activeTab != FolioTab.EXPLORE) {
        viewModel.selectTab(FolioTab.EXPLORE)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            if (useNavigationRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        FolioTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        favoriteCount = uiState.favoriteWallpapers.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes()),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        MainTabContent(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 0.dp
                        ) {
                            FolioTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        NavTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            favoriteCount = uiState.favoriteWallpapers.size
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes()),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${tab.route}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MainTabContent(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }

        // Full-Screen Edge-to-Edge Wallpaper Preview Overlay
        AnimatedVisibility(
            visible = uiState.previewWallpaper != null,
            enter = fadeIn() + scaleIn(initialScale = 0.96f),
            exit = fadeOut() + scaleOut(targetScale = 0.96f)
        ) {
            val previewItem = uiState.previewWallpaper
            if (previewItem != null) {
                WallpaperPreviewScreen(
                    item = previewItem,
                    selectedTarget = uiState.selectedTarget,
                    isApplying = previewItem.id in uiState.applyingIds,
                    isCaching = previewItem.id in uiState.cachingIds,
                    onSelectTarget = viewModel::selectTarget,
                    onApply = { viewModel.applyWallpaper(previewItem, uiState.selectedTarget) },
                    onToggleFavorite = { viewModel.toggleFavorite(previewItem) },
                    onToggleOfflineCache = { viewModel.toggleOfflineCache(previewItem) },
                    onBack = viewModel::closePreview
                )
            }
        }

        // Offline Cache Manager Modal Sheet
        if (uiState.showCacheSheet) {
            CacheManagerSheet(
                stats = uiState.cacheStats,
                uncachedFavoritesCount = uiState.uncachedFavoritesCount,
                isCachingAllFavorites = uiState.isCachingAllFavorites,
                onCacheAllFavorites = viewModel::cacheAllFavorites,
                onClearCache = viewModel::clearDownloadedCache,
                onDismiss = viewModel::dismissCacheSheet
            )
        }

        // Unified Snackbar Host floating above bottom controls
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    bottom = if (uiState.previewWallpaper != null) 216.dp else 92.dp,
                    start = 16.dp,
                    end = 16.dp
                )
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
    }
}

@Composable
private fun MainTabContent(
    uiState: com.example.ui.FolioUiState,
    viewModel: FolioViewModel
) {
    Crossfade(
        targetState = uiState.activeTab,
        label = "tab_crossfade"
    ) { tab ->
        when (tab) {
            FolioTab.EXPLORE -> ExploreScreen(
                uiState = uiState,
                onSelectCategory = viewModel::selectCategory,
                onSearchActiveChange = viewModel::setSearchActive,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onResetFilters = viewModel::resetFilters,
                onToggleTheme = viewModel::toggleTheme,
                onOpenCacheSheet = viewModel::openCacheSheet,
                onWallpaperClick = viewModel::openPreview,
                onToggleFavorite = viewModel::toggleFavorite,
                onQuickApply = { item -> viewModel.applyWallpaper(item, uiState.selectedTarget) },
                onLoadMore = viewModel::loadMoreWallpapers,
                onRetry = viewModel::refreshGallery
            )
            FolioTab.FAVORITES -> FavoritesScreen(
                uiState = uiState,
                onWallpaperClick = viewModel::openPreview,
                onToggleFavorite = viewModel::toggleFavorite,
                onQuickApply = { item -> viewModel.applyWallpaper(item, uiState.selectedTarget) },
                onCacheAllFavorites = viewModel::cacheAllFavorites,
                onExploreClick = { viewModel.selectTab(FolioTab.EXPLORE) }
            )
            FolioTab.OFFLINE -> OfflineScreen(
                uiState = uiState,
                onWallpaperClick = viewModel::openPreview,
                onToggleFavorite = viewModel::toggleFavorite,
                onQuickApply = { item -> viewModel.applyWallpaper(item, uiState.selectedTarget) },
                onOpenCacheSheet = viewModel::openCacheSheet,
                onExploreClick = { viewModel.selectTab(FolioTab.EXPLORE) }
            )
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: FolioTab,
    selected: Boolean,
    favoriteCount: Int
) {
    when (tab) {
        FolioTab.EXPLORE -> Icon(
            imageVector = if (selected) Icons.Filled.Explore else Icons.Outlined.Explore,
            contentDescription = stringResource(R.string.nav_explore)
        )
        FolioTab.FAVORITES -> BadgedBox(
            badge = {
                if (favoriteCount > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(text = if (favoriteCount > 99) "99+" else favoriteCount.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.nav_favorites)
            )
        }
        FolioTab.OFFLINE -> Icon(
            imageVector = if (selected) Icons.Filled.CloudDone else Icons.Outlined.CloudDone,
            contentDescription = stringResource(R.string.nav_offline)
        )
    }
}

private fun FolioTab.labelRes(): Int = when (this) {
    FolioTab.EXPLORE -> R.string.nav_explore
    FolioTab.FAVORITES -> R.string.nav_favorites
    FolioTab.OFFLINE -> R.string.nav_offline
}
