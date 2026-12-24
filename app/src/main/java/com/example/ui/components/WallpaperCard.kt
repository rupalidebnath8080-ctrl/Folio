package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.WallpaperItem
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.GalleryIvory
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.ImageScrimEnd
import com.example.ui.theme.ImageScrimMid
import com.example.ui.theme.ImageScrimStart
import com.example.ui.theme.OfflineEmerald

@Composable
fun WallpaperCard(
    item: WallpaperItem,
    isApplying: Boolean,
    isCaching: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartScale by animateFloatAsState(
        targetValue = if (item.isFavorite) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
        label = "favorite_scale"
    )
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current && item.localResId != null) {
        painterResource(item.localResId)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4.1f)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onCardClick)
            .testTag("wallpaper_card_${item.id}")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.gridImageModel)
                .crossfade(true)
                .build(),
            contentDescription = item.title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric scrim for bottom typography legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ImageScrimStart,
                        0.45f to ImageScrimStart,
                        0.72f to ImageScrimMid,
                        1.0f to ImageScrimEnd
                    )
                )
        )

        // Top row: Offline / Signature status pill + Favorite toggle button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(start = 10.dp, end = 4.dp, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.isBundled || item.isOfflineReady || isCaching) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GlassPillDark)
                        .border(0.5.dp, GlassBorderLight, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        isCaching -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                strokeWidth = 1.5.dp,
                                color = ChampagneGold
                            )
                        }
                        item.isBundled -> {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = stringResource(R.string.bundled_badge),
                                tint = ChampagneGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.bundled_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = GalleryIvory
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = stringResource(R.string.status_cached),
                                tint = OfflineEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.status_cached),
                                style = MaterialTheme.typography.labelSmall,
                                color = GalleryIvory
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.size(1.dp))
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_btn_${item.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GlassPillDark)
                        .border(0.5.dp, GlassBorderLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (item.isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
                        ),
                        tint = if (item.isFavorite) FavoriteRose else GalleryIvory,
                        modifier = Modifier
                            .size(18.dp)
                            .scale(heartScale)
                    )
                }
            }
        }

        // Bottom row: Title & artist + single-tap quick apply button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 6.dp, end = 4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = GalleryIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = GalleryIvory.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onQuickApply,
                modifier = Modifier.testTag("quick_apply_${item.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isApplying) GlassPillDark
                            else ChampagneGold.copy(alpha = 0.92f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = ChampagneGold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Wallpaper,
                            contentDescription = stringResource(R.string.cd_quick_apply),
                            tint = Color(0xFF1B1406),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
