package com.example.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ApplyResult
import com.example.data.CacheStats
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.data.WallpaperRepository
import com.example.data.WallpaperTarget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FolioTab(val route: String) {
    EXPLORE("explore"),
    FAVORITES("favorites"),
    OFFLINE("offline")
}

data class FolioUiMessage(
    @param:StringRes val messageRes: Int,
    val formatArg: String? = null
)

private data class FolioControlState(
    val activeTab: FolioTab = FolioTab.EXPLORE,
    val selectedCategory: WallpaperCategory = WallpaperCategory.ALL,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val isDarkTheme: Boolean = true,
    val selectedWallpaperId: String? = null,
    val selectedTarget: WallpaperTarget = WallpaperTarget.BOTH,
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val canLoadMore: Boolean = true,
    val applyingIds: Set<String> = emptySet(),
    val cachingIds: Set<String> = emptySet(),
    val isCachingAllFavorites: Boolean = false,
    val cacheStats: CacheStats = CacheStats(),
    val showCacheSheet: Boolean = false
)

data class FolioUiState(
    val activeTab: FolioTab = FolioTab.EXPLORE,
    val selectedCategory: WallpaperCategory = WallpaperCategory.ALL,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val isDarkTheme: Boolean = true,
    val exploreWallpapers: List<WallpaperItem> = emptyList(),
    val featuredWallpaper: WallpaperItem? = null,
    val favoriteWallpapers: List<WallpaperItem> = emptyList(),
    val offlineWallpapers: List<WallpaperItem> = emptyList(),
    val previewWallpaper: WallpaperItem? = null,
    val selectedTarget: WallpaperTarget = WallpaperTarget.BOTH,
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val canLoadMore: Boolean = true,
    val applyingIds: Set<String> = emptySet(),
    val cachingIds: Set<String> = emptySet(),
    val isCachingAllFavorites: Boolean = false,
    val cacheStats: CacheStats = CacheStats(),
    val showCacheSheet: Boolean = false
) {
    val uncachedFavoritesCount: Int
        get() = favoriteWallpapers.count { !it.isOfflineReady }
}

class FolioViewModel(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val controls = MutableStateFlow(FolioControlState())
    private val _messages = MutableSharedFlow<FolioUiMessage>(extraBufferCapacity = 4)
    val messages: SharedFlow<FolioUiMessage> = _messages.asSharedFlow()

    private var currentRemotePage = 0

    val uiState: StateFlow<FolioUiState> = combine(
        repository.allWallpapers,
        repository.favoriteWallpapers,
        repository.offlineWallpapers,
        controls
    ) { allItems, favorites, offlineItems, state ->
        val trimmedQuery = state.searchQuery.trim()
        val filtered = allItems.filter { item ->
            val matchesCategory = when (state.selectedCategory) {
                WallpaperCategory.ALL -> true
                WallpaperCategory.CURATED -> item.isBundled
                else -> item.category == state.selectedCategory
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                item.title.contains(trimmedQuery, ignoreCase = true) ||
                item.artist.contains(trimmedQuery, ignoreCase = true) ||
                item.category.key.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        val featured = if (
            trimmedQuery.isEmpty() &&
            (state.selectedCategory == WallpaperCategory.ALL || state.selectedCategory == WallpaperCategory.CURATED)
        ) {
            filtered.firstOrNull { it.isBundled }
        } else {
            null
        }

        val gridItems = if (featured != null && state.selectedCategory == WallpaperCategory.ALL) {
            filtered.filterNot { it.id == featured.id }
        } else {
            filtered
        }

        val preview = state.selectedWallpaperId?.let { id ->
            allItems.firstOrNull { it.id == id }
        }

        FolioUiState(
            activeTab = state.activeTab,
            selectedCategory = state.selectedCategory,
            searchQuery = state.searchQuery,
            isSearchActive = state.isSearchActive,
            isDarkTheme = state.isDarkTheme,
            exploreWallpapers = gridItems,
            featuredWallpaper = featured,
            favoriteWallpapers = favorites,
            offlineWallpapers = offlineItems,
            previewWallpaper = preview,
            selectedTarget = state.selectedTarget,
            isInitialLoading = state.isInitialLoading,
            isLoadingMore = state.isLoadingMore,
            isOfflineFallback = state.isOfflineFallback,
            canLoadMore = state.canLoadMore,
            applyingIds = state.applyingIds,
            cachingIds = state.cachingIds,
            isCachingAllFavorites = state.isCachingAllFavorites,
            cacheStats = state.cacheStats,
            showCacheSheet = state.showCacheSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FolioUiState(isInitialLoading = true)
    )

    init {
        initializeGallery()
    }

    private fun initializeGallery() {
        viewModelScope.launch {
            controls.update { it.copy(isInitialLoading = true) }
            repository.ensureSeeded()
            refreshCacheStats()
            val nextPage = repository.getNextPageToFetch()
            currentRemotePage = nextPage - 1

            // Fetch first page only if we don't have remote images yet; otherwise keep offline-first instant start.
            if (currentRemotePage == 0) {
                fetchRemotePage(page = 1, isInitial = true)
            } else {
                controls.update { it.copy(isInitialLoading = false) }
            }
        }
    }

    fun refreshGallery() {
        if (controls.value.isLoadingMore || controls.value.isInitialLoading) return
        viewModelScope.launch {
            fetchRemotePage(page = 1, isInitial = true)
        }
    }

    fun loadMoreWallpapers() {
        val current = controls.value
        if (current.isLoadingMore || current.isInitialLoading || !current.canLoadMore) return
        val nextPage = (currentRemotePage + 1).coerceAtLeast(1)
        viewModelScope.launch {
            fetchRemotePage(page = nextPage, isInitial = false)
        }
    }

    private suspend fun fetchRemotePage(page: Int, isInitial: Boolean) {
        controls.update {
            it.copy(
                isInitialLoading = isInitial,
                isLoadingMore = !isInitial
            )
        }

        val result = repository.fetchPage(page = page, limit = 24)
        result.onSuccess { count ->
            currentRemotePage = maxOf(currentRemotePage, page)
            controls.update {
                it.copy(
                    isInitialLoading = false,
                    isLoadingMore = false,
                    isOfflineFallback = false,
                    canLoadMore = count >= 12 && page < 10
                )
            }
            refreshCacheStats()
        }.onFailure {
            controls.update {
                it.copy(
                    isInitialLoading = false,
                    isLoadingMore = false,
                    isOfflineFallback = true
                )
            }
        }
    }

    fun selectTab(tab: FolioTab) {
        controls.update { it.copy(activeTab = tab) }
        if (tab == FolioTab.OFFLINE) {
            refreshCacheStats()
        }
    }

    fun selectCategory(category: WallpaperCategory) {
        controls.update { it.copy(selectedCategory = category) }
    }

    fun setSearchActive(active: Boolean) {
        controls.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (!active) "" else it.searchQuery
            )
        }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun resetFilters() {
        controls.update {
            it.copy(
                selectedCategory = WallpaperCategory.ALL,
                searchQuery = "",
                isSearchActive = false
            )
        }
    }

    fun toggleTheme() {
        controls.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun openPreview(item: WallpaperItem) {
        controls.update { it.copy(selectedWallpaperId = item.id) }
    }

    fun closePreview() {
        controls.update { it.copy(selectedWallpaperId = null) }
    }

    fun selectTarget(target: WallpaperTarget) {
        controls.update { it.copy(selectedTarget = target) }
    }

    fun toggleFavorite(item: WallpaperItem) {
        viewModelScope.launch {
            val willCache = !item.isFavorite && !item.isBundled && !item.isOfflineReady
            if (willCache) {
                controls.update { it.copy(cachingIds = it.cachingIds + item.id) }
            }
            repository.toggleFavorite(item)
            if (willCache) {
                controls.update { it.copy(cachingIds = it.cachingIds - item.id) }
            }
            refreshCacheStats()
        }
    }

    fun toggleOfflineCache(item: WallpaperItem) {
        if (item.isBundled || item.id in controls.value.cachingIds) return
        viewModelScope.launch {
            if (item.isOfflineReady) {
                repository.removeCachedWallpaper(item)
                refreshCacheStats()
            } else {
                controls.update { it.copy(cachingIds = it.cachingIds + item.id) }
                val res = repository.cacheWallpaper(item)
                controls.update { it.copy(cachingIds = it.cachingIds - item.id) }
                if (res.isSuccess) {
                    _messages.tryEmit(FolioUiMessage(R.string.cache_saved))
                } else {
                    _messages.tryEmit(FolioUiMessage(R.string.action_apply_failed))
                }
                refreshCacheStats()
            }
        }
    }

    fun cacheAllFavorites() {
        if (controls.value.isCachingAllFavorites) return
        viewModelScope.launch {
            controls.update { it.copy(isCachingAllFavorites = true) }
            val count = repository.cacheAllUncachedFavorites()
            controls.update { it.copy(isCachingAllFavorites = false) }
            refreshCacheStats()
            if (count > 0) {
                _messages.tryEmit(FolioUiMessage(R.string.cache_saved))
            }
        }
    }

    fun applyWallpaper(item: WallpaperItem, target: WallpaperTarget = controls.value.selectedTarget) {
        if (item.id in controls.value.applyingIds) return
        viewModelScope.launch {
            controls.update { it.copy(applyingIds = it.applyingIds + item.id) }
            val result = repository.applyWallpaper(item, target)
            controls.update { it.copy(applyingIds = it.applyingIds - item.id) }
            when (result) {
                is ApplyResult.Success -> {
                    val msgRes = when (result.target) {
                        WallpaperTarget.HOME -> R.string.action_applied_home
                        WallpaperTarget.LOCK -> R.string.action_applied_lock
                        WallpaperTarget.BOTH -> R.string.action_applied_both
                    }
                    _messages.tryEmit(FolioUiMessage(msgRes))
                    refreshCacheStats()
                }
                is ApplyResult.Error -> {
                    _messages.tryEmit(FolioUiMessage(R.string.action_apply_failed))
                }
            }
        }
    }

    fun openCacheSheet() {
        refreshCacheStats()
        controls.update { it.copy(showCacheSheet = true) }
    }

    fun dismissCacheSheet() {
        controls.update { it.copy(showCacheSheet = false) }
    }

    fun clearDownloadedCache() {
        viewModelScope.launch {
            repository.clearDownloadedCache()
            refreshCacheStats()
            controls.update { it.copy(showCacheSheet = false) }
            _messages.tryEmit(FolioUiMessage(R.string.cache_cleared))
        }
    }

    private fun refreshCacheStats() {
        viewModelScope.launch {
            val stats = repository.getCacheStats()
            controls.update { it.copy(cacheStats = stats) }
        }
    }

    class Factory(private val repository: WallpaperRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FolioViewModel(repository) as T
        }
    }
}
