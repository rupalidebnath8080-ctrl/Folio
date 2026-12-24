package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.ChampagneOnPrimary
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.GalleryIvory
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassPillDark
import com.example.ui.theme.ImageScrimEnd
import com.example.ui.theme.ImageScrimMid
import com.example.ui.theme.ImageScrimStart

@Composable
fun FeaturedSpotlightCard(
    item: WallpaperItem,
    isApplying: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current && item.localResId != null) {
        painterResource(item.localResId)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10.5f)
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(onClick = onCardClick)
            .testTag("featured_spotlight_card")
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(item.fullImageModel)
                .crossfade(true)
                .build(),
            contentDescription = item.title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x280A0C10),
                        0.4f to ImageScrimStart,
                        0.65f to ImageScrimMid,
                        1.0f to ImageScrimEnd
                    )
                )
        )

        // Top badge + favorite action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(start = 16.dp, end = 6.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GlassPillDark)
                    .border(0.5.dp, GlassBorderLight, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = stringResource(R.string.featured_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("featured_favorite_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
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
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Bottom info + single-tap Apply CTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GalleryIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.artist}  ·  ${item.resolutionLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GalleryIvory.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onQuickApply,
                enabled = !isApplying,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ChampagneOnPrimary,
                    disabledContainerColor = ChampagneGold.copy(alpha = 0.65f),
                    disabledContentColor = ChampagneOnPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier.testTag("featured_apply_btn")
            ) {
                if (isApplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = ChampagneOnPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Wallpaper,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(17.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_apply),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
