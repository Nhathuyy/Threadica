package com.example.features.discovery

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDownOffAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.DiscoveryActionType
import com.example.contracts.DiscoveryCard
import com.example.contracts.DisplayCurrency
import com.example.contracts.EntityType
import com.example.contracts.ListingFeedMode
import com.example.contracts.Marketplace
import com.example.contracts.NewsTrendCardMeta
import com.example.contracts.ResearchFilter
import com.example.contracts.SortOption
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.DiscoveryVideoControlsPill
import com.example.ui.components.DiscoveryVideoMediaLayer
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.EvidenceMetricTile
import com.example.ui.components.FreshnessPill
import com.example.ui.components.MarketplaceLogoBadge
import com.example.ui.components.MarketplaceLogoMark
import com.example.ui.components.RiskCautionCard
import com.example.ui.components.SignalBadgeChip
import com.example.ui.components.SignalPill
import com.example.ui.components.SkeletonCardPlaceholder
import com.example.ui.components.StateBannerCard
import com.example.ui.components.ThreadicaCompactInputBox
import com.example.ui.components.ThreadicaFilterGroupCard
import com.example.ui.components.ThreadicaFilterPill
import com.example.ui.components.TrendSourceBadge
import com.example.ui.state.MainTab
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.MetricCompactStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderGold
import com.example.ui.theme.TinderSuperBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class BurstOverlayType { SAVE, SKIP, FOLLOW }

private data class DiscoveryPodCategorySpec(
    val key: String?,
    val labelVi: String,
    val labelEn: String
)

private val discoveryPodCategories = listOf(
    DiscoveryPodCategorySpec(null, "Tất cả", "All"),
    DiscoveryPodCategorySpec("T-Shirt", "Áo thun", "T-Shirt"),
    DiscoveryPodCategorySpec("Comfort Colors", "Comfort Colors", "Comfort Colors"),
    DiscoveryPodCategorySpec("Sweatshirt", "Sweatshirt", "Sweatshirt"),
    DiscoveryPodCategorySpec("Hoodie", "Hoodie", "Hoodie"),
    DiscoveryPodCategorySpec("Embroidery", "Hàng thêu", "Embroidery"),
    DiscoveryPodCategorySpec("Mug", "Cốc / ly", "Mug"),
    DiscoveryPodCategorySpec("Tote Bag", "Túi tote", "Tote Bag"),
    DiscoveryPodCategorySpec("Ornament", "Ornament", "Ornament"),
    DiscoveryPodCategorySpec("Poster", "Tranh / poster", "Poster"),
    DiscoveryPodCategorySpec("Digital", "File số", "Digital"),
    DiscoveryPodCategorySpec("Hat", "Mũ / nón", "Hat"),
    DiscoveryPodCategorySpec("Pillow", "Gối", "Pillow"),
    DiscoveryPodCategorySpec("Blanket", "Chăn", "Blanket"),
    DiscoveryPodCategorySpec("Doormat", "Thảm cửa", "Doormat"),
    DiscoveryPodCategorySpec("Phone Case", "Ốp điện thoại", "Phone Case"),
    DiscoveryPodCategorySpec("Keychain", "Móc khoá", "Keychain"),
    DiscoveryPodCategorySpec("Plaque", "Plaque / mica", "Plaque")
)

private data class DiscoveryFilterTemplateSpec(
    val id: String,
    val labelVi: String,
    val labelEn: String,
    val apply: (ResearchFilter) -> ResearchFilter
)

private val discoveryPresetTemplates = listOf(
    DiscoveryFilterTemplateSpec(
        id = "new_with_demand",
        labelVi = "Hàng mới có cầu",
        labelEn = "New w/ Demand"
    ) { base ->
        base.copy(
            feedMode = ListingFeedMode.NEW_LISTING,
            maxListingAgeDays = 14,
            minBuyerActivity = 15,
            minCarts = null,
            maxShopSales = null,
            labelFilter = null,
            sort = SortOption.BEST_SELLING
        )
    },
    DiscoveryFilterTemplateSpec(
        id = "rising_designs",
        labelVi = "Mẫu đang lên",
        labelEn = "Rising Designs"
    ) { base ->
        base.copy(
            feedMode = ListingFeedMode.ACCELERATING,
            labelFilter = "rising",
            maxListingAgeDays = null,
            minCarts = null,
            maxShopSales = null,
            sort = SortOption.GROWTH_DESC
        )
    },
    DiscoveryFilterTemplateSpec(
        id = "winning_designs",
        labelVi = "Mẫu đang thắng",
        labelEn = "Winning"
    ) { base ->
        base.copy(
            feedMode = ListingFeedMode.BEST_SELLING,
            labelFilter = "winning",
            maxListingAgeDays = null,
            minCarts = null,
            maxShopSales = null,
            sort = SortOption.BEST_SELLING
        )
    },
    DiscoveryFilterTemplateSpec(
        id = "carts_rising",
        labelVi = "Giỏ đang tăng",
        labelEn = "Rising Carts"
    ) { base ->
        base.copy(
            feedMode = ListingFeedMode.ALL,
            minCarts = 30,
            labelFilter = "carts_up",
            maxListingAgeDays = null,
            maxShopSales = null,
            sort = SortOption.CARTS_DESC
        )
    },
    DiscoveryFilterTemplateSpec(
        id = "small_shop_bestseller",
        labelVi = "Shop nhỏ bán chạy",
        labelEn = "Small Shop Hits"
    ) { base ->
        base.copy(
            feedMode = ListingFeedMode.BEST_SELLING,
            maxShopSales = 3000,
            minBuyerActivity = if (base.timeframeDays <= 2) 15 else 30,
            labelFilter = null,
            sort = SortOption.BEST_SELLING
        )
    }
)

private fun countDiscoveryFilters(filter: ResearchFilter): Int {
    var count = 0
    if (filter.feedMode != ListingFeedMode.ALL) count++
    if (filter.marketplace != null) count++
    if (filter.productType != null) count++
    if (filter.maxListingAgeDays != null) count++
    if (filter.minPriceUsd != null || filter.maxPriceUsd != null) count++
    if (filter.minBuyerActivity != null) count++
    if (filter.minCarts != null) count++
    if (filter.maxShopSales != null) count++
    if (filter.labelFilter != null) count++
    if (filter.excludeRisk) count++
    if (filter.excludedTerms.isNotBlank()) count++
    return count
}

private fun discoverySortShortLabel(lang: AppLanguage, sort: SortOption, timeframeDays: Int): String = when (sort) {
    SortOption.RELEVANCE -> ThreadicaStrings.t(lang, "Đề xuất", "For You")
    SortOption.BEST_SELLING -> ThreadicaStrings.t(lang, "Bán chạy (${timeframeDays}N)", "Top Sold (${timeframeDays}d)")
    SortOption.CARTS_DESC -> ThreadicaStrings.t(lang, "Giỏ nhiều", "Most Carts")
    SortOption.GROWTH_DESC -> ThreadicaStrings.t(lang, "Tăng trưởng", "Growth")
    SortOption.SCORE_DESC -> ThreadicaStrings.t(lang, "Điểm cao", "Top Score")
    SortOption.NEWEST -> ThreadicaStrings.t(lang, "Mới đăng", "Newest")
    SortOption.PRICE_ASC -> ThreadicaStrings.t(lang, "Giá tăng", "Price ↑")
    SortOption.PRICE_DESC -> ThreadicaStrings.t(lang, "Giá giảm", "Price ↓")
    SortOption.FRESHNESS -> ThreadicaStrings.t(lang, "Mới cập nhật", "Fresh")
}

@Composable
fun DiscoveryScreen(
    state: ThreadicaUiState,
    onSelectEntityFilter: (EntityType?) -> Unit,
    onAction: (DiscoveryCard, DiscoveryActionType) -> Unit,
    onOpenDetail: (String) -> Unit,
    onShowEvidence: (DiscoveryCard?) -> Unit,
    onRetry: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    onUpdateDiscoveryFilter: ((ResearchFilter) -> ResearchFilter) -> Unit = {},
    onResetDiscoveryFilters: () -> Unit = {},
    onUndo: () -> Unit = {},
    onSendToInkica: (DiscoveryCard) -> Unit = {}
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors
    val filter = state.discoveryFilter
    val activeFilterCount = remember(filter) { countDiscoveryFilters(filter) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 4.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Tinder-style horizontal capsule filter bar: Filter tune + Sort + Bestseller modes + Entity pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                val hasFilters = activeFilterCount > 0
                Surface(
                    color = if (hasFilters) ext.primarySubtle else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, if (hasFilters) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .height(38.dp)
                        .clickable { showFilterSheet = true }
                        .testTag("disc_preferences_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = ThreadicaStrings.t(lang, "Bộ lọc quẹt & bán chạy", "Swipe & Bestseller Filters"),
                            tint = if (hasFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                        if (hasFilters) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$activeFilterCount",
                                        style = CodeMetaStyle,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val isCustomSort = filter.sort != SortOption.RELEVANCE
                Surface(
                    color = if (isCustomSort) ext.primarySubtle else MaterialTheme.colorScheme.surface,
                    contentColor = if (isCustomSort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, if (isCustomSort) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .height(38.dp)
                        .clickable { showSortSheet = true }
                        .testTag("disc_sort_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Sort,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = discoverySortShortLabel(lang, filter.sort, filter.timeframeDays),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            val feedModes = listOf(
                ListingFeedMode.BEST_SELLING to ThreadicaStrings.t(lang, "Bán chạy", "Best Selling"),
                ListingFeedMode.ACCELERATING to ThreadicaStrings.t(lang, "Tăng tốc", "Accelerating"),
                ListingFeedMode.NEW_LISTING to ThreadicaStrings.t(lang, "Mới đăng", "New")
            )
            items(feedModes) { (mode, label) ->
                val selected = filter.feedMode == mode
                Surface(
                    color = if (selected) ext.opportunitySubtle else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) ext.opportunity else ext.inkMuted,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selected) ext.opportunity else ext.border
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .clickable {
                            onUpdateDiscoveryFilter { cur ->
                                if (cur.feedMode == mode) {
                                    cur.copy(feedMode = ListingFeedMode.ALL)
                                } else {
                                    cur.copy(
                                        feedMode = mode,
                                        sort = when (mode) {
                                            ListingFeedMode.BEST_SELLING -> SortOption.BEST_SELLING
                                            ListingFeedMode.ACCELERATING -> SortOption.GROWTH_DESC
                                            ListingFeedMode.NEW_LISTING -> SortOption.NEWEST
                                            ListingFeedMode.ALL -> cur.sort
                                        }
                                    )
                                }
                            }
                        }
                        .testTag("disc_mode_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (mode == ListingFeedMode.BEST_SELLING) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (selected) ext.opportunity else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            item {
                val activeMp = filter.marketplace
                Surface(
                    color = if (activeMp != null) ext.primarySubtle else MaterialTheme.colorScheme.surface,
                    contentColor = if (activeMp != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, if (activeMp != null) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .height(38.dp)
                        .clickable { showFilterSheet = true }
                        .testTag("disc_marketplaces_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (activeMp == null) {
                            listOf(Marketplace.ETSY, Marketplace.EBAY, Marketplace.TIKTOK, Marketplace.AMAZON).forEach { mp ->
                                MarketplaceLogoMark(marketplace = mp, size = 15.dp)
                            }
                            Text(
                                text = ThreadicaStrings.t(lang, "4 Sàn", "All"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        } else {
                            MarketplaceLogoMark(marketplace = activeMp, size = 16.dp)
                            Text(
                                text = activeMp.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(20.dp)
                        .background(ext.border)
                )
            }

            val filters = listOf(null, EntityType.NEWS, EntityType.PRODUCT, EntityType.NICHE, EntityType.TREND, EntityType.SHOP)
            items(filters) { type ->
                val selected = state.discoveryEntityFilter == type
                val label = if (type == null) {
                    ThreadicaStrings.t(lang, "Tất cả", "All")
                } else {
                    ThreadicaStrings.entityTypeLabel(lang, type)
                }
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) Color.White else ext.inkMuted,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .clickable { onSelectEntityFilter(type) }
                        .testTag("disc_filter_${type?.name?.lowercase() ?: "all"}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 13.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Compact active-filter summary bar when structured filters or custom sort are active
        if (activeFilterCount > 0 || filter.sort != SortOption.RELEVANCE) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "${state.discoveryCards.size} thẻ • Khung ${filter.timeframeDays}N",
                            "${state.discoveryCards.size} cards • ${filter.timeframeDays}d window"
                        ),
                        style = CodeMetaStyle,
                        color = ext.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    filter.marketplace?.let { mp ->
                        SignalPill(text = mp.displayName, tone = BadgeTone.NEUTRAL)
                    }
                    filter.productType?.let { pt ->
                        SignalPill(text = pt, tone = BadgeTone.OPPORTUNITY)
                    }
                }
                Text(
                    text = ThreadicaStrings.t(lang, "Xóa lọc", "Reset"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onResetDiscoveryFilters)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .testTag("disc_clear_filters_btn")
                )
            }
        }

        // Banners (Partial / Stale / Restricted / Offline)
        state.discoveryBanner?.let { banner ->
            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                StateBannerCard(banner = banner)
            }
        }

        when {
            state.discoveryLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    SkeletonCardPlaceholder(modifier = Modifier.fillMaxWidth())
                }
            }
            state.discoveryError != null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateCard(
                        message = state.discoveryError,
                        retryLabel = ThreadicaStrings.t(lang, "Thử lại", "Retry"),
                        onRetry = onRetry
                    )
                }
            }
            state.discoveryCards.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyDiscoveryState(
                        lang = lang,
                        hasActiveFilters = activeFilterCount > 0 || state.discoveryEntityFilter != null,
                        onOpenOnboarding = onOpenOnboarding,
                        onNavigateTab = onNavigateTab,
                        onResetAllFilters = onResetDiscoveryFilters,
                        onReload = { onSelectEntityFilter(null) }
                    )
                }
            }
            else -> {
                val safeIndex = state.discoveryIndex.coerceIn(state.discoveryCards.indices)
                val activeCard = state.discoveryCards[safeIndex]
                val nextCard = state.discoveryCards.getOrNull(safeIndex + 1)

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    val isWide = maxWidth >= 760.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TinderCardDeckAndDock(
                                card = activeCard,
                                nextCard = nextCard,
                                currentIndex = safeIndex,
                                totalCount = state.discoveryCards.size,
                                canUndo = state.undoPrompt != null,
                                lang = lang,
                                currency = state.currency,
                                onAction = onAction,
                                onUndo = onUndo,
                                onOpenOnboarding = onOpenOnboarding,
                                onOpenDetail = onOpenDetail,
                                onShowEvidence = { onShowEvidence(activeCard) },
                                onSendToInkica = { onSendToInkica(activeCard) },
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxSize()
                            )
                            DesktopEvidenceRail(
                                card = activeCard,
                                lang = lang,
                                currency = state.currency,
                                onOpenDetail = { onOpenDetail(activeCard.entityId) },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .verticalScroll(rememberScrollState())
                            )
                        }
                    } else {
                        TinderCardDeckAndDock(
                            card = activeCard,
                            nextCard = nextCard,
                            currentIndex = safeIndex,
                            totalCount = state.discoveryCards.size,
                            canUndo = state.undoPrompt != null,
                            lang = lang,
                            currency = state.currency,
                            onAction = onAction,
                            onUndo = onUndo,
                            onOpenOnboarding = onOpenOnboarding,
                            onOpenDetail = onOpenDetail,
                            onShowEvidence = { onShowEvidence(activeCard) },
                            onSendToInkica = { onSendToInkica(activeCard) },
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }

    state.evidenceCard?.let { card ->
        EvidenceDrawerSheet(
            card = card,
            lang = lang,
            currency = state.currency,
            onDismiss = { onShowEvidence(null) },
            onOpenDetail = {
                onShowEvidence(null)
                onOpenDetail(card.entityId)
            }
        )
    }

    if (showSortSheet) {
        DiscoverySortSheet(
            currentSort = filter.sort,
            timeframeDays = filter.timeframeDays,
            lang = lang,
            onSelectSort = { selectedSort ->
                onUpdateDiscoveryFilter { it.copy(sort = selectedSort) }
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showFilterSheet) {
        DiscoveryFilterSheet(
            currentFilter = filter,
            lang = lang,
            onOpenOnboarding = {
                showFilterSheet = false
                onOpenOnboarding()
            },
            onApply = { updated ->
                onUpdateDiscoveryFilter { updated }
                showFilterSheet = false
            },
            onReset = {
                onResetDiscoveryFilters()
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TinderCardDeckAndDock(
    card: DiscoveryCard,
    nextCard: DiscoveryCard?,
    currentIndex: Int,
    totalCount: Int,
    canUndo: Boolean,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onAction: (DiscoveryCard, DiscoveryActionType) -> Unit,
    onUndo: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onShowEvidence: () -> Unit,
    onSendToInkica: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    val animX = remember(card.id) { Animatable(0f) }
    val animY = remember(card.id) { Animatable(0f) }
    var activeSlide by remember(card.id) { mutableIntStateOf(0) } // 0 = Hero Visual, 1 = Evidence Breakdown
    var isVideoPlaying by remember(card.id) { mutableStateOf(true) }
    var isVideoMuted by remember(card.id) { mutableStateOf(true) }
    var isDismissing by remember(card.id) { mutableStateOf(false) }
    var burstOverlay by remember(card.id) { mutableStateOf<BurstOverlayType?>(null) }

    val swipeThreshold = 155f
    val dragProgress = (abs(animX.value) / swipeThreshold).coerceIn(0f, 1f)

    fun triggerAnimatedDecision(action: DiscoveryActionType) {
        if (isDismissing) return
        isDismissing = true
        scope.launch {
            when (action) {
                DiscoveryActionType.SAVE -> {
                    burstOverlay = BurstOverlayType.SAVE
                    launch { animY.animateTo(-45f, tween(210)) }
                    animX.animateTo(920f, tween(230))
                }
                DiscoveryActionType.SKIP, DiscoveryActionType.NOT_RELEVANT -> {
                    burstOverlay = BurstOverlayType.SKIP
                    launch { animY.animateTo(40f, tween(210)) }
                    animX.animateTo(-920f, tween(230))
                }
                DiscoveryActionType.FOLLOW -> {
                    burstOverlay = BurstOverlayType.FOLLOW
                    animY.animateTo(-560f, tween(250))
                }
                else -> Unit
            }
            delay(40)
            onAction(card, action)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Full-bleed Tinder Card Stack
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Next peeking card underneath with scale-up reveal on swipe
            if (nextCard != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 6.dp)
                        .scale(0.94f + (dragProgress * 0.06f))
                        .alpha(0.62f + (dragProgress * 0.38f)),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ext.border)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = nextCard.imageRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x55000000), Color(0xEE000000))
                                    )
                                )
                        )
                    }
                }
            }

            // Active Interactive Card
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(animX.value.roundToInt(), animY.value.roundToInt()) }
                    .graphicsLayer {
                        rotationZ = (animX.value / 34f).coerceIn(-12f, 12f)
                    }
                    .pointerInput(card.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (isDismissing) return@detectHorizontalDragGestures
                                when {
                                    animX.value > swipeThreshold -> triggerAnimatedDecision(DiscoveryActionType.SAVE)
                                    animX.value < -swipeThreshold -> triggerAnimatedDecision(DiscoveryActionType.SKIP)
                                    else -> scope.launch {
                                        animX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f))
                                    }
                                }
                            },
                            onDragCancel = {
                                if (!isDismissing) {
                                    scope.launch { animX.animateTo(0f, spring()) }
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                if (!isDismissing) {
                                    scope.launch {
                                        animX.snapTo((animX.value + dragAmount).coerceIn(-540f, 540f))
                                    }
                                }
                            }
                        )
                    }
                    .testTag("discovery_card_${card.id}"),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = if (dragProgress > 0.15f) 2.dp else 1.dp,
                    color = when {
                        animX.value > 35f -> ext.opportunity
                        animX.value < -35f -> ext.risk
                        else -> ext.border
                    }
                ),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(card.id) {
                            detectTapGestures { offset ->
                                // Tap left/right edges switches story slides like Tinder (00:30)
                                if (offset.x < size.width * 0.35f) {
                                    activeSlide = 0
                                } else if (offset.x > size.width * 0.65f) {
                                    activeSlide = 1
                                } else {
                                    onOpenDetail(card.entityId)
                                }
                            }
                        }
                ) {
                    // Background Hero Image or Video Showcase Layer
                    val hasVideo = card.videoDurationSec != null || !card.videoUrl.isNullOrBlank()
                    if (hasVideo) {
                        DiscoveryVideoMediaLayer(
                            fallbackImageRes = card.imageRes,
                            imageAlt = card.imageAlt,
                            videoUrl = card.videoUrl,
                            durationSec = card.videoDurationSec ?: 15,
                            sourceLabel = card.videoSourceLabel,
                            isPlaying = isVideoPlaying && activeSlide == 0,
                            isMuted = isVideoMuted,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = card.imageRes),
                            contentDescription = card.imageAlt,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Rich Tinder dark gradient scrim (deeper when viewing Slide 1 Evidence Breakdown or News card)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = if (activeSlide == 0 && card.newsTrendMeta == null) {
                                        arrayOf(
                                            0.0f to Color(0x99000000),
                                            0.22f to Color.Transparent,
                                            0.48f to Color(0x22000000),
                                            0.72f to Color(0xD9050608),
                                            1.0f to Color(0xFA050608)
                                        )
                                    } else if (activeSlide == 0) {
                                        arrayOf(
                                            0.0f to Color(0xB806080E),
                                            0.28f to Color(0x7006080E),
                                            0.55f to Color(0xCC06080E),
                                            1.0f to Color(0xFA06080E)
                                        )
                                    } else {
                                        arrayOf(
                                            0.0f to Color(0xE6080A0E),
                                            1.0f to Color(0xF5080A0E)
                                        )
                                    }
                                )
                            )
                    )

                    // Top Tinder Segmented Slide Bars + Card Counter + Action Icons
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top 2-segment photo/evidence story bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf(0, 1).forEach { seg ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(
                                            if (activeSlide == seg) Color.White else Color.White.copy(alpha = 0.32f)
                                        )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Branded Marketplace Logo Badge or Google+X News Source Badge + Deck Index
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                val mp = card.marketplace
                                val newsMeta = card.newsTrendMeta
                                if (mp != null) {
                                    MarketplaceLogoBadge(
                                        marketplace = mp,
                                        darkOverlay = true,
                                        modifier = Modifier.testTag("card_marketplace_logo_${mp.name.lowercase()}")
                                    )
                                } else if (newsMeta != null) {
                                    TrendSourceBadge(
                                        sources = newsMeta.sourceBadges,
                                        darkOverlay = true,
                                        modifier = Modifier.testTag("card_news_source_badge")
                                    )
                                }
                                Surface(
                                    color = Color(0xB8111318),
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                                ) {
                                    Text(
                                        text = "${ThreadicaStrings.entityTypeLabel(lang, card.entityType)} • ${currentIndex + 1}/$totalCount",
                                        style = CodeMetaStyle,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                // Not relevant pill button (FR-011)
                                Surface(
                                    color = Color(0xB8111318),
                                    contentColor = Color.White,
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clickable { triggerAnimatedDecision(DiscoveryActionType.NOT_RELEVANT) }
                                        .testTag("discovery_not_relevant_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ThumbDownOffAlt,
                                            contentDescription = ThreadicaStrings.t(lang, "Không phù hợp", "Not relevant"),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Share button
                                Surface(
                                    color = Color(0xB8111318),
                                    contentColor = Color.White,
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clickable { onAction(card, DiscoveryActionType.SHARE) }
                                        .testTag("discovery_share_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = ThreadicaStrings.t(lang, "Chia sẻ", "Share"),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Evidence Drawer button
                                Surface(
                                    color = Color(0xE6FFFFFF),
                                    contentColor = Color(0xFF0A0C10),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clickable(onClick = onShowEvidence)
                                        .testTag("discovery_evidence_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = ThreadicaStrings.t(lang, "Xem giải thích bằng chứng", "Open evidence drawer"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Slide Content Area
                    AnimatedContent(
                        targetState = activeSlide,
                        transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(130)) },
                        modifier = Modifier.fillMaxSize(),
                        label = "cardSlideSwitch"
                    ) { slide ->
                        if (slide == 0) {
                            // SLIDE 0: Authentic Tinder Hero Overlay (News/Trend Table Layout OR Listing Hero Overlay + Video Controls)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                val newsMeta = card.newsTrendMeta
                                if (newsMeta != null) {
                                    NewsTrendHeroOverlay(
                                        rank = currentIndex + 1,
                                        meta = newsMeta,
                                        card = card,
                                        lang = lang,
                                        isVideoPlaying = isVideoPlaying,
                                        isVideoMuted = isVideoMuted,
                                        onToggleVideoPlay = { isVideoPlaying = !isVideoPlaying },
                                        onToggleVideoMute = { isVideoMuted = !isVideoMuted },
                                        onOpenUri = { url -> runCatching { uriHandler.openUri(url) } },
                                        onShowEvidence = onShowEvidence,
                                        onOpenDetail = { onOpenDetail(card.entityId) },
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Video Controls Pill when card has video
                                        if (card.videoDurationSec != null) {
                                            DiscoveryVideoControlsPill(
                                                durationSec = card.videoDurationSec,
                                                sourceLabel = card.videoSourceLabel,
                                                isPlaying = isVideoPlaying,
                                                isMuted = isVideoMuted,
                                                lang = lang,
                                                onTogglePlay = { isVideoPlaying = !isVideoPlaying },
                                                onToggleMute = { isVideoMuted = !isVideoMuted }
                                            )
                                        }

                                        // Status & Freshness row
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            card.labels.firstOrNull()?.let { firstBadge ->
                                                SignalBadgeChip(badge = firstBadge, lang = lang, onClick = onShowEvidence)
                                            }
                                            FreshnessPill(freshness = card.freshness, lang = lang)
                                        }

                                        // Title + Verified Checkmark + Up-Arrow Expand Button
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = card.title,
                                                        style = MaterialTheme.typography.headlineSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 22.sp,
                                                            lineHeight = 27.sp
                                                        ),
                                                        color = Color.White,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Filled.Verified,
                                                        contentDescription = null,
                                                        tint = TinderSuperBlue,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Text(
                                                    text = ThreadicaStrings.t(lang, card.reasonSummaryVi, card.reasonSummaryEn),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFD7DCE6),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            // Signature Tinder Expand Up-Arrow Button
                                            Surface(
                                                color = Color.White,
                                                contentColor = Color(0xFF0A0C10),
                                                shape = CircleShape,
                                                shadowElevation = 4.dp,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clickable { onOpenDetail(card.entityId) }
                                                    .testTag("discovery_open_detail_btn")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.ArrowUpward,
                                                        contentDescription = ThreadicaStrings.t(lang, "Mở chi tiết", "Open Details"),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Compact 3-Column Evidence Pill Strip right on the Tinder Card Footer
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            card.metrics.take(3).forEach { m ->
                                                val valText = ThreadicaStrings.formatMetricValue(m, lang, currency)
                                                val stateHint = ThreadicaStrings.dataStateHint(lang, m.state)
                                                Surface(
                                                    color = Color(0xCC161920),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable(onClick = onShowEvidence)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                                    ) {
                                                        Text(
                                                            text = ThreadicaStrings.t(lang, m.labelVi, m.labelEn),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color(0xFFA0A7B5),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = valText,
                                                            style = MetricCompactStyle,
                                                            color = if (stateHint != null) ext.momentum else if (m.directionPositive == true) ext.opportunity else Color.White,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Caution Pill if TM caution present
                                        if (card.risk.level == "CAUTION") {
                                            SignalPill(
                                                text = ThreadicaStrings.t(lang, "Tín hiệu nhãn hiệu • Chạm xem chi tiết", "TM Caution signal • Tap for details"),
                                                tone = BadgeTone.RISK,
                                                onClick = onShowEvidence
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // SLIDE 1: Evidence Breakdown View inside the Card (toggled by tapping right side of card)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 62.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    card.labels.forEach { badge ->
                                        SignalBadgeChip(badge = badge, lang = lang, onClick = onShowEvidence)
                                    }
                                    FreshnessPill(freshness = card.freshness, lang = lang)
                                }
                                Surface(
                                    color = Color(0xFF1A1D24),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = ThreadicaStrings.t(lang, "Vì sao Threadica gợi ý", "Why recommended"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = ThreadicaStrings.t(lang, card.reasonSummaryVi, card.reasonSummaryEn),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = card.reasonCodes.joinToString(" • "),
                                            style = CodeMetaStyle,
                                            color = ext.inkMuted
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    card.metrics.take(3).forEach { metric ->
                                        EvidenceMetricTile(
                                            metric = metric,
                                            lang = lang,
                                            currency = currency,
                                            modifier = Modifier.weight(1f),
                                            onClick = onShowEvidence
                                        )
                                    }
                                }
                                RiskCautionCard(risk = card.risk, lang = lang)
                            }
                        }
                    }

                    // Real-time Directional Swipe Stamp Overlay
                    if (dragProgress > 0.16f && burstOverlay == null) {
                        val isRight = animX.value > 0f
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(3.5.dp, if (isRight) ext.opportunity else ext.risk),
                            modifier = Modifier
                                .align(if (isRight) Alignment.TopStart else Alignment.TopEnd)
                                .padding(top = 68.dp, start = 22.dp, end = 22.dp)
                                .graphicsLayer {
                                    rotationZ = if (isRight) -16f else 16f
                                    alpha = dragProgress
                                }
                        ) {
                            Text(
                                text = if (isRight) {
                                    ThreadicaStrings.t(lang, "LƯU", "SAVE")
                                } else {
                                    ThreadicaStrings.t(lang, "BỎ QUA", "NOPE")
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isRight) ext.opportunity else ext.risk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Tinder Button Tap Center Icon Burst Overlay (matches 00:26 Blue Star / 00:40 Coral X)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = burstOverlay != null,
                        enter = scaleIn(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f)) + fadeIn(tween(110)),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        burstOverlay?.let { burst ->
                            val (icon, tint) = when (burst) {
                                BurstOverlayType.SAVE -> Icons.Filled.Favorite to ext.opportunity
                                BurstOverlayType.SKIP -> Icons.Filled.Close to ext.risk
                                BurstOverlayType.FOLLOW -> Icons.Filled.Star to TinderSuperBlue
                            }
                            Surface(
                                color = Color(0xCC0D0F14),
                                shape = CircleShape,
                                border = BorderStroke(2.dp, tint.copy(alpha = 0.65f)),
                                modifier = Modifier.size(112.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tinder 5-Button Circular Floating Action Dock (Undo ↺ | Skip ✕ | Follow ★ | Save ♥ | Inkica ⚡)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TinderCircleActionButton(
                icon = Icons.Filled.Replay,
                tint = if (canUndo) TinderGold else ext.inkMuted,
                size = 48.dp,
                iconSize = 22.dp,
                contentDescription = ThreadicaStrings.t(lang, "Hoàn tác", "Rewind"),
                testTag = "discovery_undo_button",
                onClick = {
                    if (canUndo) onUndo() else onOpenOnboarding()
                }
            )
            TinderCircleActionButton(
                icon = Icons.Filled.Close,
                tint = ext.risk,
                size = 62.dp,
                iconSize = 31.dp,
                contentDescription = ThreadicaStrings.t(lang, "Bỏ qua", "Skip"),
                testTag = "discovery_skip_button",
                onClick = { triggerAnimatedDecision(DiscoveryActionType.SKIP) }
            )
            TinderCircleActionButton(
                icon = Icons.Filled.Star,
                tint = if (card.followed) TinderGold else TinderSuperBlue,
                size = 50.dp,
                iconSize = 24.dp,
                contentDescription = ThreadicaStrings.t(lang, "Theo dõi", "Follow"),
                testTag = "discovery_follow_btn",
                onClick = { triggerAnimatedDecision(DiscoveryActionType.FOLLOW) }
            )
            TinderCircleActionButton(
                icon = Icons.Filled.Favorite,
                tint = ext.opportunity,
                size = 62.dp,
                iconSize = 30.dp,
                contentDescription = ThreadicaStrings.t(lang, "Lưu nghiên cứu", "Save Idea"),
                testTag = "discovery_save_button",
                onClick = { triggerAnimatedDecision(DiscoveryActionType.SAVE) }
            )
            TinderCircleActionButton(
                icon = Icons.Filled.Bolt,
                tint = TinderBoostPurple,
                size = 48.dp,
                iconSize = 23.dp,
                contentDescription = ThreadicaStrings.t(lang, "Gửi Inkica", "Send to Inkica"),
                testTag = "discovery_inkica_btn",
                onClick = onSendToInkica
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewsTrendHeroOverlay(
    rank: Int,
    meta: NewsTrendCardMeta,
    card: DiscoveryCard,
    lang: AppLanguage,
    isVideoPlaying: Boolean,
    isVideoMuted: Boolean,
    onToggleVideoPlay: () -> Unit,
    onToggleVideoMute: () -> Unit,
    onOpenUri: (String) -> Unit,
    onShowEvidence: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (card.videoDurationSec != null) {
            DiscoveryVideoControlsPill(
                durationSec = card.videoDurationSec,
                sourceLabel = card.videoSourceLabel,
                isPlaying = isVideoPlaying,
                isMuted = isVideoMuted,
                lang = lang,
                onTogglePlay = onToggleVideoPlay,
                onToggleMute = onToggleVideoMute
            )
        }

        // Main News/Trend Data Card Panel (mirrors screenshot table parameters in crisp dark glass)
        Surface(
            color = Color(0xD90E1118),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Rank circle (#1) + Keyword + Up-Arrow Expand Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF3B6EF5),
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$rank",
                                style = CodeMetaStyle,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = meta.keyword,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Color.White,
                        contentColor = Color(0xFF0A0C10),
                        shape = CircleShape,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable(onClick = onOpenDetail)
                            .testTag("discovery_open_detail_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = ThreadicaStrings.t(lang, "Mở chi tiết", "Open Details"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Row 2: "Có mẫu POD" pill + "Google + X" badge
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (meta.hasPodSamples) {
                        Surface(
                            color = Color(0x3310B981),
                            contentColor = Color(0xFF34D399),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(0.9.dp, Color(0xFF34D399).copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = ThreadicaStrings.t(lang, meta.podFitLabelVi, meta.podFitLabelEn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    TrendSourceBadge(sources = meta.sourceBadges, darkOverlay = true)
                }

                // Row 3: Category + Google Trends ↗ + Quảng cáo FB ↗
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = ThreadicaStrings.t(lang, meta.categoryVi, meta.categoryEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Text("•", color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenUri(meta.googleTrendsUrl) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Google Trends",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF60A5FA),
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text("•", color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenUri(meta.fbAdsUrl) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = ThreadicaStrings.t(lang, "Quảng cáo FB", "FB Ads"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF60A5FA),
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Row 4: Related queries ("Liên quan: ...")
                if (meta.relatedQueries.isNotEmpty()) {
                    Text(
                        text = ThreadicaStrings.t(lang, "Liên quan: ", "Related: ") +
                            meta.relatedQueries.take(7).joinToString(", "),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        color = Color(0xFF94A3B8),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Row 5: Active POD samples ("Mẫu đang bán: [E] Etsy 2 ...")
                if (meta.marketplaceSampleCounts.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = ThreadicaStrings.t(lang, "Mẫu đang bán:", "Active samples:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        meta.marketplaceSampleCounts.forEach { (mp, count) ->
                            MarketplaceLogoBadge(
                                marketplace = mp,
                                countLabel = count.toString(),
                                darkOverlay = true,
                                compact = true
                            )
                        }
                    }
                }
            }
        }

        // Bottom 3-Column Metrics matching screenshot columns: ĐIỂM POD | LƯỢT TÌM | BẮT ĐẦU NỔI
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Column 1: ĐIỂM POD
            Surface(
                color = Color(0xD912161F),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .weight(0.85f)
                    .clickable(onClick = onShowEvidence)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = ThreadicaStrings.t(lang, "ĐIỂM POD", "POD SCORE"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA0A7B5),
                        maxLines = 1
                    )
                    Surface(
                        color = Color(0x3310B981),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${meta.podScore}",
                            style = MetricCompactStyle,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Column 2: LƯỢT TÌM (e.g., 2M+ / ▲ 1,000%)
            Surface(
                color = Color(0xD912161F),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .weight(1.05f)
                    .clickable(onClick = onShowEvidence)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = ThreadicaStrings.t(lang, "LƯỢT TÌM", "SEARCHES"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA0A7B5),
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = meta.searchVolumeLabel,
                            style = MetricCompactStyle,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = meta.searchGrowthPercentLabel,
                            style = CodeMetaStyle,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Column 3: BẮT ĐẦU NỔI (e.g., 38 giờ trước)
            Surface(
                color = Color(0xD912161F),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .weight(1.1f)
                    .clickable(onClick = onShowEvidence)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = ThreadicaStrings.t(lang, "BẮT ĐẦU NỔI", "STARTED"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA0A7B5),
                        maxLines = 1
                    )
                    Text(
                        text = ThreadicaStrings.t(lang, meta.startedTrendingVi, meta.startedTrendingEn),
                        style = MetricCompactStyle,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (card.risk.level == "CAUTION") {
            SignalPill(
                text = ThreadicaStrings.t(lang, "Lưu ý bản quyền/người nổi tiếng • Chạm xem chi tiết", "Public-figure / TM caution • Tap for details"),
                tone = BadgeTone.RISK,
                onClick = onShowEvidence
            )
        }
    }
}

@Composable
private fun TinderCircleActionButton(
    icon: ImageVector,
    tint: Color,
    size: Dp,
    iconSize: Dp,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = CircleShape,
        border = BorderStroke(1.2.dp, ext.border),
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun DesktopEvidenceRail(
    card: DiscoveryCard,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = ThreadicaStrings.t(lang, "Ngữ cảnh & Nguồn dữ liệu", "Evidence & Lineage Rail"),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = card.reasonCodes.joinToString(" • "),
                style = CodeMetaStyle,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = ext.border)
            card.metrics.forEach { m ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ThreadicaStrings.t(lang, m.labelVi, m.labelEn), style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${ThreadicaStrings.formatMetricValue(m, lang, currency)} (${ThreadicaStrings.sourceClassLabel(lang, m.sourceClass)})",
                            style = CodeMetaStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = ThreadicaStrings.t(lang, m.definitionVi, m.definitionEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                }
            }
            RiskCautionCard(risk = card.risk, lang = lang)
            Button(
                onClick = onOpenDetail,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(ThreadicaStrings.t(lang, "Mở chi tiết nghiên cứu đầy đủ", "Open Full Research Detail"))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvidenceDrawerSheet(
    card: DiscoveryCard,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onDismiss: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = ThreadicaStrings.t(lang, "Nguồn gốc & Giải thích bằng chứng", "Evidence & Lineage Explanation"),
                style = MaterialTheme.typography.titleLarge
            )
            FreshnessPill(freshness = card.freshness, lang = lang)
            card.freshness.noteVi?.let { note ->
                Text(
                    text = ThreadicaStrings.t(lang, note, card.freshness.noteEn ?: note),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.momentum
                )
            }
            Surface(
                color = ext.surfaceSubtle,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = ThreadicaStrings.t(lang, "Mã lý do đề xuất", "Recommendation Reason Codes"),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.inkMuted
                    )
                    Text(
                        text = card.reasonCodes.joinToString(" • "),
                        style = CodeMetaStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            card.metrics.forEach { metric ->
                Surface(
                    color = ext.surfaceSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ThreadicaStrings.t(lang, metric.labelVi, metric.labelEn), style = MaterialTheme.typography.titleSmall)
                            SignalPill(
                                text = ThreadicaStrings.sourceClassLabel(lang, metric.sourceClass),
                                tone = BadgeTone.NEUTRAL
                            )
                        }
                        Text(
                            text = "${ThreadicaStrings.formatMetricValue(metric, lang, currency)}  •  As-of ${metric.asOf}",
                            style = CodeMetaStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = ThreadicaStrings.t(lang, metric.definitionVi, metric.definitionEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.inkMuted
                        )
                    }
                }
            }

            RiskCautionCard(risk = card.risk, lang = lang)

            Button(
                onClick = onOpenDetail,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(ThreadicaStrings.t(lang, "Xem chi tiết thực thể", "Open Entity Details"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverySortSheet(
    currentSort: SortOption,
    timeframeDays: Int,
    lang: AppLanguage,
    onSelectSort: (SortOption) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    val options = listOf(
        SortOption.RELEVANCE to ThreadicaStrings.t(lang, "Đề xuất cho bạn (Mặc định)", "Recommended for you (Default)"),
        SortOption.BEST_SELLING to ThreadicaStrings.t(lang, "Bán nhiều nhất ($timeframeDays ngày)", "Best selling (${timeframeDays}d)"),
        SortOption.CARTS_DESC to ThreadicaStrings.t(lang, "Nhiều giỏ hàng nhất", "Most carts"),
        SortOption.GROWTH_DESC to ThreadicaStrings.t(lang, "Tăng trưởng 7N cao nhất", "Highest 7d growth"),
        SortOption.SCORE_DESC to ThreadicaStrings.t(lang, "Điểm cơ hội cao nhất", "Highest opportunity score"),
        SortOption.NEWEST to ThreadicaStrings.t(lang, "Mới đăng gần đây", "Newest listings"),
        SortOption.PRICE_ASC to ThreadicaStrings.t(lang, "Giá tăng dần", "Price: Low to High"),
        SortOption.PRICE_DESC to ThreadicaStrings.t(lang, "Giá giảm dần", "Price: High to Low")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ThreadicaStrings.t(lang, "Sắp xếp bộ thẻ quẹt", "Sort Swipe Deck"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = ThreadicaStrings.t(
                    lang,
                    "Thiếu dữ liệu tăng trưởng/bán vẫn hiển thị '—' và xếp sau dữ liệu hợp lệ (BR-001).",
                    "Missing metrics remain '—' and rank after valid values (BR-001)."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ext.inkMuted
            )
            options.forEach { (option, label) ->
                val selected = currentSort == option
                Surface(
                    color = if (selected) ext.primarySubtle else ext.surfaceSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { onSelectSort(option) }
                        .testTag("disc_sort_opt_${option.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DiscoveryFilterSheet(
    currentFilter: ResearchFilter,
    lang: AppLanguage,
    onOpenOnboarding: () -> Unit,
    onApply: (ResearchFilter) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    var draft by remember(currentFilter) { mutableStateOf(currentFilter) }
    var activePresetId by remember(currentFilter) { mutableStateOf<String?>(null) }
    var ageText by remember(currentFilter) { mutableStateOf(currentFilter.maxListingAgeDays?.toString() ?: "") }
    var maxShopText by remember(currentFilter) { mutableStateOf(currentFilter.maxShopSales?.toString() ?: "") }
    var minSalesText by remember(currentFilter) { mutableStateOf(currentFilter.minBuyerActivity?.toString() ?: "") }
    var minCartsText by remember(currentFilter) { mutableStateOf(currentFilter.minCarts?.toString() ?: "") }
    var minPriceText by remember(currentFilter) { mutableStateOf(currentFilter.minPriceUsd?.toString() ?: "") }
    var maxPriceText by remember(currentFilter) { mutableStateOf(currentFilter.maxPriceUsd?.toString() ?: "") }
    var excludedText by remember(currentFilter) { mutableStateOf(currentFilter.excludedTerms) }

    fun syncTextsFromFilter(f: ResearchFilter) {
        ageText = f.maxListingAgeDays?.toString() ?: ""
        maxShopText = f.maxShopSales?.toString() ?: ""
        minSalesText = f.minBuyerActivity?.toString() ?: ""
        minCartsText = f.minCarts?.toString() ?: ""
        minPriceText = f.minPriceUsd?.toString() ?: ""
        maxPriceText = f.maxPriceUsd?.toString() ?: ""
        excludedText = f.excludedTerms
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = ThreadicaStrings.t(lang, "Bộ lọc Quẹt & Bán chạy", "Swipe & Bestseller Filters"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "Lọc có cấu trúc trước khi xếp hạng thẻ (AD-4)",
                            "Structured filters apply before ranking (AD-4)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                }
                ThreadicaFilterPill(
                    label = ThreadicaStrings.t(lang, "Sở thích", "Onboarding"),
                    selected = false,
                    onClick = onOpenOnboarding,
                    modifier = Modifier.testTag("disc_open_onboarding_btn")
                )
            }

            // Group 1: Timeframe + Marketplace (equal-sized boxes & wrapped chips, no right clipping)
            ThreadicaFilterGroupCard(
                title = ThreadicaStrings.t(lang, "Khung thời gian & Sàn", "Timeframe & Marketplace")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 7, 14, 30).forEach { days ->
                        ThreadicaFilterPill(
                            label = ThreadicaStrings.t(lang, "$days ngày", "${days}d"),
                            selected = draft.timeframeDays == days,
                            onClick = { draft = draft.copy(timeframeDays = days) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("disc_timeframe_$days")
                        )
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val mps = listOf(null, Marketplace.ETSY, Marketplace.TIKTOK, Marketplace.EBAY, Marketplace.AMAZON)
                    mps.forEach { mp ->
                        ThreadicaFilterPill(
                            label = mp?.displayName ?: ThreadicaStrings.t(lang, "Tất cả sàn", "All Markets"),
                            selected = draft.marketplace == mp,
                            onClick = { draft = draft.copy(marketplace = mp) },
                            showCheckWhenSelected = mp == null,
                            leadingContent = mp?.let {
                                { MarketplaceLogoMark(marketplace = it, size = 15.dp) }
                            }
                        )
                    }
                }
            }

            // Group 2: 5 Seller Preset Filter Templates
            ThreadicaFilterGroupCard(
                title = ThreadicaStrings.t(lang, "Bộ lọc mẫu cho Seller", "Seller Filter Presets")
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    discoveryPresetTemplates.forEach { preset ->
                        ThreadicaFilterPill(
                            label = ThreadicaStrings.t(lang, preset.labelVi, preset.labelEn),
                            selected = activePresetId == preset.id,
                            onClick = {
                                val next = preset.apply(draft)
                                draft = next
                                activePresetId = preset.id
                                syncTextsFromFilter(next)
                            },
                            showCheckWhenSelected = true,
                            modifier = Modifier.testTag("disc_preset_${preset.id}")
                        )
                    }
                }
            }

            // Group 3: Bestseller numeric thresholds (uniform 2-column grid + external labels)
            ThreadicaFilterGroupCard(
                title = ThreadicaStrings.t(lang, "Ngưỡng chỉ số bán chạy", "Bestseller Thresholds")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Tuổi listing (≤ ngày)", "Listing Age (≤ days)"),
                        value = ageText,
                        placeholder = "vd 14",
                        onValueChange = { raw ->
                            ageText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(maxListingAgeDays = ageText.toIntOrNull())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("disc_age_input")
                    )
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Sales shop tối đa", "Max Shop Sales"),
                        value = maxShopText,
                        placeholder = "vd 3000",
                        onValueChange = { raw ->
                            maxShopText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(maxShopSales = maxShopText.toIntOrNull())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("disc_max_shop_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Bán ≥ (${draft.timeframeDays} ngày)", "Min Sold (${draft.timeframeDays}d)"),
                        value = minSalesText,
                        placeholder = "vd 15",
                        onValueChange = { raw ->
                            minSalesText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(minBuyerActivity = minSalesText.toIntOrNull())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("disc_min_sales_input")
                    )
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Giỏ tối thiểu", "Min Carts"),
                        value = minCartsText,
                        placeholder = "vd 30",
                        onValueChange = { raw ->
                            minCartsText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(minCarts = minCartsText.toIntOrNull())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("disc_min_carts_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Giá từ ($)", "Min Price ($)"),
                        value = minPriceText,
                        placeholder = ThreadicaStrings.t(lang, "từ", "from"),
                        onValueChange = { raw ->
                            minPriceText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(minPriceUsd = minPriceText.toIntOrNull())
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThreadicaCompactInputBox(
                        label = ThreadicaStrings.t(lang, "Giá đến ($)", "Max Price ($)"),
                        value = maxPriceText,
                        placeholder = ThreadicaStrings.t(lang, "đến", "to"),
                        onValueChange = { raw ->
                            maxPriceText = raw.filter { it.isDigit() }
                            activePresetId = null
                            draft = draft.copy(maxPriceUsd = maxPriceText.toIntOrNull())
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                ThreadicaCompactInputBox(
                    label = ThreadicaStrings.t(lang, "Loại trừ từ (tiêu đề)", "Exclude Terms (Title)"),
                    value = excludedText,
                    placeholder = "vd disney, png, svg",
                    onValueChange = { raw ->
                        excludedText = raw
                        draft = draft.copy(excludedTerms = raw)
                    },
                    keyboardType = KeyboardType.Text,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Group 4: 18 POD Product Categories (consistent pill height, shape, and color)
            ThreadicaFilterGroupCard(
                title = ThreadicaStrings.t(lang, "Loại sản phẩm POD", "POD Product Type")
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    discoveryPodCategories.forEach { cat ->
                        val selected = draft.productType == cat.key
                        ThreadicaFilterPill(
                            label = ThreadicaStrings.t(lang, cat.labelVi, cat.labelEn),
                            selected = selected,
                            onClick = {
                                draft = draft.copy(
                                    productType = if (selected && cat.key != null) null else cat.key
                                )
                            },
                            showCheckWhenSelected = cat.key == null
                        )
                    }
                }
            }

            // Group 5: Signal Label & TM Caution Toggle
            ThreadicaFilterGroupCard(
                title = ThreadicaStrings.t(lang, "Nhãn tín hiệu & An toàn TM", "Signal Label & TM Safety")
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to ThreadicaStrings.t(lang, "Mọi thẻ", "Any"),
                        "rising" to ThreadicaStrings.t(lang, "Đang lên", "Rising"),
                        "winning" to ThreadicaStrings.t(lang, "Đang thắng", "Winning"),
                        "carts_up" to ThreadicaStrings.t(lang, "Giỏ ≥ 30", "Carts ≥ 30"),
                        "safe" to ThreadicaStrings.t(lang, "An toàn TM", "No TM caution")
                    ).forEach { (key, lbl) ->
                        ThreadicaFilterPill(
                            label = lbl,
                            selected = draft.labelFilter == key,
                            onClick = { draft = draft.copy(labelFilter = key) },
                            showCheckWhenSelected = true
                        )
                    }
                }

                HorizontalDivider(color = ext.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ThreadicaStrings.t(lang, "Chỉ hiện thẻ không có cảnh báo TM", "Exclude trademark caution cards"),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = draft.excludeRisk,
                        onCheckedChange = { draft = draft.copy(excludeRisk = it) }
                    )
                }
            }

            // Sticky-style Action Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("disc_reset_filters_btn")
                ) {
                    Text(ThreadicaStrings.t(lang, "Đặt lại", "Reset"))
                }
                Button(
                    onClick = { onApply(draft) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("disc_apply_filters_btn")
                ) {
                    Text(
                        ThreadicaStrings.t(lang, "Áp dụng lên bộ thẻ", "Apply to Deck"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyDiscoveryState(
    lang: AppLanguage,
    hasActiveFilters: Boolean,
    onOpenOnboarding: () -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onResetAllFilters: () -> Unit,
    onReload: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = ext.primarySubtle, shape = CircleShape, modifier = Modifier.size(64.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = if (hasActiveFilters) {
                    ThreadicaStrings.t(lang, "Không có thẻ khớp bộ lọc quẹt", "No cards match current swipe filters")
                } else {
                    ThreadicaStrings.t(lang, "Bạn đã quẹt hết thẻ hôm nay", "You're caught up on today's deck")
                },
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = ThreadicaStrings.t(
                    lang,
                    "Mở rộng tiêu chí hoặc khám phá sâu tại tab Khám phá, Xu hướng hay danh sách Đã lưu.",
                    "Adjust discovery criteria or continue researching in Explore, Trends, or Saved."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.inkMuted
            )
            if (hasActiveFilters) {
                Button(
                    onClick = onResetAllFilters,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("disc_empty_reset_filters_btn")
                ) {
                    Text(
                        ThreadicaStrings.t(lang, "Xóa bộ lọc quẹt", "Reset Swipe Filters"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenOnboarding, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ThreadicaStrings.t(lang, "Sở thích", "Preferences"))
                }
                OutlinedButton(onClick = { onNavigateTab(MainTab.TRENDS) }, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ThreadicaStrings.t(lang, "Xu hướng", "Trends"))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onNavigateTab(MainTab.RESEARCH) }, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ThreadicaStrings.t(lang, "Khám phá", "Explore"))
                }
                OutlinedButton(onClick = { onNavigateTab(MainTab.SAVED) }, shape = RoundedCornerShape(999.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(ThreadicaStrings.t(lang, "Đã lưu", "Saved"))
                }
            }
            TextButton(onClick = onReload) {
                Text(ThreadicaStrings.t(lang, "Hiện tất cả loại thực thể", "Show all entity types"))
            }
        }
    }
}
