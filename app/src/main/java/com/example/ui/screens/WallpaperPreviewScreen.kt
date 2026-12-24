package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.WallpaperCacheManager
import com.example.data.WallpaperItem
import com.example.data.WallpaperTarget
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneOnPrimary
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.GalleryIvory
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.OfflineEmerald
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun WallpaperPreviewScreen(
    item: WallpaperItem,
    selectedTarget: WallpaperTarget,
    isApplying: Boolean,
    isCaching: Boolean,
    onSelectTarget: (WallpaperTarget) -> Unit,
    onApply: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOfflineCache: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showControls by remember { mutableStateOf(true) }
    var showClockOverlay by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current && item.localResId != null) {
        painterResource(item.localResId)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0D))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { showControls = !showControls },
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2f
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                    scale = newScale
                    if (newScale > 1f) {
                        offset = Offset(
                            x = (offset.x + pan.x).coerceIn(-600f, 600f),
                            y = (offset.y + pan.y).coerceIn(-900f, 900f)
                        )
                    } else {
                        offset = Offset.Zero
                    }
                }
            }
            .testTag("wallpaper_preview_screen")
    ) {
        // Full-bleed Wallpaper Image
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.fullImageModel)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )

        // Optional Lock Screen Clock Preview Overlay
        AnimatedVisibility(
            visible = showClockOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 84.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Thursday, Dec 24",
                    style = MaterialTheme.typography.titleMedium,
                    color = GalleryIvory.copy(alpha = 0.88f)
                )
                Text(
                    text = "09:41",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 86.sp,
                    lineHeight = 90.sp,
                    letterSpacing = (-3).sp,
                    color = GalleryIvory
                )
            }
        }

        // Top Bar Controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xA6080A0E), Color.Transparent)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("preview_back_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassPillDark)
                            .border(0.5.dp, GlassBorderLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = GalleryIvory,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Lock screen clock mockup toggle
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(if (showClockOverlay) ChampagneGold else GlassPillDark)
                        .border(
                            0.5.dp,
                            if (showClockOverlay) ChampagneGold else GlassBorderLight,
                            CircleShape
                        )
                        .clickable { showClockOverlay = !showClockOverlay }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("toggle_clock_preview_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = stringResource(R.string.cd_toggle_clock_preview),
                        tint = if (showClockOverlay) ChampagneOnPrimary else GalleryIvory,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (showClockOverlay) "Clock On" else "Clock",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (showClockOverlay) ChampagneOnPrimary else GalleryIvory
                    )
                }
            }
        }

        // Bottom Frosted Action Dock
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.35f to Color(0x990A0C10),
                            1.0f to Color(0xEB0A0C10)
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xD9151821))
                        .border(0.75.dp, GlassBorderLight, RoundedCornerShape(28.dp))
                        .padding(18.dp)
                ) {
                    // Metadata + Offline badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = GalleryIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${stringResource(R.string.artist_label_prefix, item.artist)}  ·  ${item.resolutionLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GalleryIvory.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (item.isBundled || item.isOfflineReady) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0x2863D2A2))
                                    .border(0.5.dp, OfflineEmerald.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isBundled) Icons.Outlined.AutoAwesome else Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = if (item.isBundled) ChampagneGold else OfflineEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (item.isBundled) {
                                        stringResource(R.string.bundled_badge)
                                    } else {
                                        WallpaperCacheManager.formatBytes(item.cachedBytes)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GalleryIvory
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Segmented Target Picker (Both / Home / Lock)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFF0D0F15))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        WallpaperTarget.entries.forEach { target ->
                            val isSelected = target == selectedTarget
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color(0xFF282D3A) else Color.Transparent
                                    )
                                    .clickable { onSelectTarget(target) }
                                    .padding(vertical = 10.dp)
                                    .testTag("target_chip_${target.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(target.labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) GalleryIvory else GalleryIvory.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Single-Tap Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onApply,
                            enabled = !isApplying,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ChampagneOnPrimary,
                                disabledContainerColor = ChampagneGold.copy(alpha = 0.65f),
                                disabledContentColor = ChampagneOnPrimary
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("apply_wallpaper_button")
                        ) {
                            if (isApplying) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ChampagneOnPrimary
                                )
                                Text(
                                    text = stringResource(R.string.action_applying),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Wallpaper,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(19.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_set_wallpaper),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        // Favorite IconButton (minimum 48dp touch target)
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("preview_favorite_btn")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF232734))
                                    .border(0.5.dp, GlassBorderLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = stringResource(
                                        if (item.isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
                                    ),
                                    tint = if (item.isFavorite) FavoriteRose else GalleryIvory,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Cache Offline IconButton
                        if (!item.isBundled) {
                            IconButton(
                                onClick = onToggleOfflineCache,
                                enabled = !isCaching,
                                modifier = Modifier.testTag("preview_cache_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.isOfflineReady) OfflineEmerald.copy(alpha = 0.2f)
                                            else Color(0xFF232734)
                                        )
                                        .border(
                                            0.5.dp,
                                            if (item.isOfflineReady) OfflineEmerald.copy(alpha = 0.55f)
                                            else GlassBorderLight,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCaching) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(19.dp),
                                            strokeWidth = 2.dp,
                                            color = ChampagneGold
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (item.isOfflineReady) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                            contentDescription = stringResource(
                                                if (item.isOfflineReady) R.string.cd_remove_cache else R.string.cd_download_offline
                                            ),
                                            tint = if (item.isOfflineReady) OfflineEmerald else GalleryIvory,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
