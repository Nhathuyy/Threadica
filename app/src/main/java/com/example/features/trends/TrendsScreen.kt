package com.example.features.trends

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.contracts.BadgeTone
import com.example.contracts.EntityDetail
import com.example.contracts.TrendSource
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.FreshnessPill
import com.example.ui.components.MarketplaceLogoBadge
import com.example.ui.components.SignalPill
import com.example.ui.components.SkeletonCardPlaceholder
import com.example.ui.components.StateBannerCard
import com.example.ui.components.TrendSourceBadge
import com.example.ui.components.TrendSourceLogoMark
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendsScreen(
    state: ThreadicaUiState,
    onSelectSource: (TrendSource?) -> Unit,
    onOpenTrend: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenAlerts: () -> Unit = {}
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header with Alerts Quick Action
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ThreadicaStrings.t(lang, "Tín hiệu & Mùa vụ mới", "New Signal Matches"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.clickable(onClick = onOpenAlerts)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Text(
                            text = ThreadicaStrings.t(lang, "Cảnh báo (${state.alertRules.size})", "Alerts (${state.alertRules.size})"),
                            style = CodeMetaStyle,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Horizontal Story / Highlight Strip
        if (!state.trendsLoading && state.trends.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.trends, key = { _, it -> "story_${it.entityId}" }) { idx, trend ->
                        Column(
                            modifier = Modifier
                                .width(96.dp)
                                .clickable { onOpenTrend(trend.entityId) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 118.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                Image(
                                    painter = painterResource(id = trend.imageRes),
                                    contentDescription = trend.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xCC000000))
                                            )
                                        )
                                )
                                Surface(
                                    color = Color(0xCC111318),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, TinderGold.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        val logoSource = trend.newsTrendMeta?.sourceBadges?.firstOrNull() ?: trend.source
                                        TrendSourceLogoMark(source = logoSource, size = 11.dp)
                                        Text(
                                            text = trend.newsTrendMeta?.let { "#${idx + 1}" } ?: trend.source.name,
                                            style = CodeMetaStyle,
                                            color = TinderGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (trend.videoDurationSec != null) {
                                    Surface(
                                        color = Color(0xCCFF4458),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = ThreadicaStrings.t(lang, "Có video", "Has video"),
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = trend.newsTrendMeta?.searchVolumeLabel ?: trend.region,
                                    style = CodeMetaStyle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(7.dp)
                                )
                            }
                            Text(
                                text = trend.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Source Filter Capsules
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sources = listOf(
                    null to ThreadicaStrings.t(lang, "Tất cả", "All"),
                    TrendSource.GOOGLE to "Google",
                    TrendSource.X to "X",
                    TrendSource.NEWS to ThreadicaStrings.t(lang, "Tin tức", "News"),
                    TrendSource.SEASON to ThreadicaStrings.t(lang, "Mùa vụ", "Seasons")
                )
                items(sources) { (src, label) ->
                    val selected = state.trendSourceFilter == src
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (selected) Color.White else ext.inkMuted,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                        modifier = Modifier
                            .height(34.dp)
                            .clickable { onSelectSource(src) }
                            .testTag("trend_src_${src?.name?.lowercase() ?: "all"}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 13.dp)
                        ) {
                            if (src != null) {
                                TrendSourceLogoMark(source = src, size = 15.dp)
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        state.trendsBanner?.let { banner ->
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    StateBannerCard(banner = banner)
                }
            }
        }

        if (state.trendsLoading) {
            item {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    SkeletonCardPlaceholder()
                }
            }
        } else {
            item {
                Text(
                    text = ThreadicaStrings.t(lang, "Dòng tín hiệu chi tiết", "Signal Feed"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ext.inkMuted,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            itemsIndexed(state.trends, key = { _, it -> it.entityId }) { idx, trend ->
                val meta = trend.newsTrendMeta
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTrend(trend.entityId) }
                        .testTag("trend_card_${trend.entityId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Circular Avatar + Active Green Dot / Rank badge
                        Box {
                            Image(
                                painter = painterResource(id = trend.imageRes),
                                contentDescription = trend.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                            )
                            if (meta != null) {
                                Surface(
                                    color = Color(0xFF2563EB),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = CodeMetaStyle,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(ext.opportunity)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = trend.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(6.dp))
                                TrendSourceBadge(
                                    sources = meta?.sourceBadges ?: listOf(trend.source),
                                    darkOverlay = false
                                )
                            }
                            Text(
                                text = ThreadicaStrings.t(lang, trend.podFitVi, trend.podFitEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.inkMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (meta != null) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SignalPill(
                                        text = ThreadicaStrings.t(lang, "ĐIỂM POD ${meta.podScore}", "POD ${meta.podScore}"),
                                        tone = BadgeTone.OPPORTUNITY
                                    )
                                    SignalPill(
                                        text = "${meta.searchVolumeLabel} • ${meta.searchGrowthPercentLabel}",
                                        tone = BadgeTone.MOMENTUM
                                    )
                                    if (trend.videoDurationSec != null) {
                                        SignalPill(
                                            text = "▶ 0:${trend.videoDurationSec.toString().padStart(2, '0')}",
                                            tone = BadgeTone.NEUTRAL
                                        )
                                    }
                                    meta.marketplaceSampleCounts.forEach { (mp, count) ->
                                        MarketplaceLogoBadge(
                                            marketplace = mp,
                                            countLabel = count.toString(),
                                            darkOverlay = false,
                                            compact = true
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FreshnessPill(freshness = trend.freshness, lang = lang)
                                Text(
                                    text = meta?.let { "${ThreadicaStrings.t(lang, it.startedTrendingVi, it.startedTrendingEn)} • ${trend.region}" }
                                        ?: "${trend.detectedAt} • ${trend.region}",
                                    style = CodeMetaStyle,
                                    color = ext.inkMuted
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val related = meta?.relatedQueries ?: trend.relatedTerms
                                related.take(3).forEach { term ->
                                    SignalPill(text = "#$term", tone = BadgeTone.NEUTRAL)
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        color = ext.border.copy(alpha = 0.65f),
                        modifier = Modifier.padding(start = 90.dp, end = 14.dp)
                    )
                }
            }
        }
    }
}
