package com.example.features.research

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.ComparisonResult
import com.example.contracts.DataState
import com.example.contracts.DisplayCurrency
import com.example.contracts.ListingFeedMode
import com.example.contracts.Marketplace
import com.example.contracts.ResearchFilter
import com.example.contracts.SavedView
import com.example.contracts.SearchResultItem
import com.example.contracts.SortOption
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.MarketplaceLogoMark
import com.example.ui.components.ScoreGaugeBadge
import com.example.ui.components.SignalBadgeChip
import com.example.ui.components.SignalPill
import com.example.ui.components.SkeletonCardPlaceholder
import com.example.ui.components.StateBannerCard
import com.example.ui.components.ThreadicaCompactInputBox
import com.example.ui.components.ThreadicaFilterPill
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.MetricCompactStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderSuperBlue

private data class PodCategorySpec(
    val key: String?,
    val labelVi: String,
    val labelEn: String
)

private val podProductCategories = listOf(
    PodCategorySpec(null, "Tất cả", "All"),
    PodCategorySpec("T-Shirt", "Áo thun", "T-Shirt"),
    PodCategorySpec("Comfort Colors", "Comfort Colors", "Comfort Colors"),
    PodCategorySpec("Sweatshirt", "Sweatshirt", "Sweatshirt"),
    PodCategorySpec("Hoodie", "Hoodie", "Hoodie"),
    PodCategorySpec("Embroidery", "Hàng thêu", "Embroidery"),
    PodCategorySpec("Mug", "Cốc / ly", "Mug"),
    PodCategorySpec("Tote Bag", "Túi tote", "Tote Bag"),
    PodCategorySpec("Ornament", "Ornament", "Ornament"),
    PodCategorySpec("Poster", "Tranh / poster", "Poster"),
    PodCategorySpec("Digital", "File số", "Digital"),
    PodCategorySpec("Hat", "Mũ / nón", "Hat"),
    PodCategorySpec("Pillow", "Gối", "Pillow"),
    PodCategorySpec("Blanket", "Chăn", "Blanket"),
    PodCategorySpec("Doormat", "Thảm cửa", "Doormat"),
    PodCategorySpec("Phone Case", "Ốp điện thoại", "Phone Case"),
    PodCategorySpec("Keychain", "Móc khoá", "Keychain"),
    PodCategorySpec("Plaque", "Plaque / mica", "Plaque")
)

private data class FilterTemplateSpec(
    val id: String,
    val labelVi: String,
    val labelEn: String,
    val apply: (ResearchFilter) -> ResearchFilter
)

private val presetFilterTemplates = listOf(
    FilterTemplateSpec(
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
    FilterTemplateSpec(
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
    FilterTemplateSpec(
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
    FilterTemplateSpec(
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
    FilterTemplateSpec(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResearchScreen(
    state: ThreadicaUiState,
    onSubmitQuery: (String) -> Unit,
    onUpdateFilter: ((ResearchFilter) -> ResearchFilter) -> Unit,
    onResetFilters: () -> Unit,
    onToggleViewMode: () -> Unit,
    onApplySavedView: (SavedView) -> Unit,
    onSaveCurrentView: (String) -> Unit,
    onToggleCompare: (SearchResultItem) -> Unit,
    onOpenCompare: () -> Unit,
    onCloseCompare: () -> Unit,
    onClearCompare: () -> Unit,
    onSaveEntity: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onExport: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors
    var queryDraft by remember(state.researchFilter.query) { mutableStateOf(state.researchFilter.query) }
    var filterDraft by remember(state.researchFilter) { mutableStateOf(state.researchFilter) }
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showSaveViewDialog by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showTimeframeMenu by remember { mutableStateOf(false) }

    val marketplaces = listOf(null, Marketplace.ETSY, Marketplace.TIKTOK, Marketplace.EBAY, Marketplace.AMAZON)
    val activeFilterCount = remember(state.researchFilter) {
        countActiveFilters(state.researchFilter)
    }
    val showExploreBento = state.researchFilter.query.isBlank() &&
        state.researchFilter.marketplace == null &&
        state.researchFilter.feedMode == ListingFeedMode.ALL &&
        activeFilterCount == 0 &&
        !showAdvancedFilters

    val commitSearchAndFilter = {
        val trimmed = queryDraft.trim()
        val looksLikeDirectIdOrLink = trimmed.contains("://") ||
            trimmed.startsWith("prod-") ||
            trimmed.startsWith("niche-") ||
            trimmed.startsWith("shop-") ||
            trimmed.startsWith("trend-") ||
            Regex("^\\d{6,12}$").matches(trimmed) ||
            trimmed.contains("etsy:", ignoreCase = true) ||
            trimmed.contains("tiktok:", ignoreCase = true)

        if (looksLikeDirectIdOrLink) {
            onSubmitQuery(trimmed)
        } else {
            onUpdateFilter { filterDraft.copy(query = trimmed) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Toolbar 1: Feed Mode Segmented Tabs (Tất cả | Bán chạy | Tăng tốc | Mới đăng) + Export CSV
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(
                        ListingFeedMode.ALL to ThreadicaStrings.t(lang, "Tất cả", "All"),
                        ListingFeedMode.BEST_SELLING to ThreadicaStrings.t(lang, "Bán chạy", "Best Selling"),
                        ListingFeedMode.ACCELERATING to ThreadicaStrings.t(lang, "Tăng tốc", "Accelerating"),
                        ListingFeedMode.NEW_LISTING to ThreadicaStrings.t(lang, "Mới đăng", "New")
                    ).forEach { (mode, label) ->
                        val selected = state.researchFilter.feedMode == mode
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (selected) Color.White else ext.inkMuted,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier
                                .clickable {
                                    val nextSort = when (mode) {
                                        ListingFeedMode.BEST_SELLING -> SortOption.BEST_SELLING
                                        ListingFeedMode.ACCELERATING -> SortOption.GROWTH_DESC
                                        ListingFeedMode.NEW_LISTING -> SortOption.NEWEST
                                        ListingFeedMode.ALL -> state.researchFilter.sort
                                    }
                                    onUpdateFilter { it.copy(feedMode = mode, sort = nextSort) }
                                }
                                .testTag("feed_mode_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .height(38.dp)
                    .clickable(onClick = onExport)
                    .testTag("research_export_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.opportunity)
                    Text(
                        text = ThreadicaStrings.t(lang, "CSV", "CSV"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Top Toolbar 2: Sort Dropdown Pill + View Mode Toggle (Bảng | Lưới ảnh)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clickable { showSortSheet = true }
                    .testTag("research_sort_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = ThreadicaStrings.t(lang, "Sắp xếp: ", "Sort: ") + sortLabel(state.researchFilter.sort, lang),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = ext.inkMuted)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("research_view_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (!state.isGridView) ext.primarySubtle else Color.Transparent,
                        contentColor = if (!state.isGridView) MaterialTheme.colorScheme.primary else ext.inkMuted,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.clickable { if (state.isGridView) onToggleViewMode() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ViewList, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(ThreadicaStrings.t(lang, "Bảng", "Table"), style = CodeMetaStyle, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        color = if (state.isGridView) ext.primarySubtle else Color.Transparent,
                        contentColor = if (state.isGridView) MaterialTheme.colorScheme.primary else ext.inkMuted,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.clickable { if (!state.isGridView) onToggleViewMode() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.GridView, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(ThreadicaStrings.t(lang, "Lưới ảnh", "Grid"), style = CodeMetaStyle, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Search Row + Timeframe Selector + Advanced Filter Toggle + Apply
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Khoảng (2 ngày / 7 ngày / 14 ngày / 30 ngày)
            Box {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { showTimeframeMenu = true }
                        .testTag("research_timeframe_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = ThreadicaStrings.t(lang, "${state.researchFilter.timeframeDays}N", "${state.researchFilter.timeframeDays}d"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = ThreadicaStrings.t(lang, "Chọn khoảng ngày", "Select timeframe"), modifier = Modifier.size(16.dp), tint = ext.inkMuted)
                    }
                }
                DropdownMenu(
                    expanded = showTimeframeMenu,
                    onDismissRequest = { showTimeframeMenu = false }
                ) {
                    listOf(2, 7, 14, 30).forEach { days ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    ThreadicaStrings.t(lang, "$days ngày", "$days days"),
                                    fontWeight = if (state.researchFilter.timeframeDays == days) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = if (state.researchFilter.timeframeDays == days) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            onClick = {
                                showTimeframeMenu = false
                                filterDraft = filterDraft.copy(timeframeDays = days)
                                onUpdateFilter { it.copy(timeframeDays = days) }
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = queryDraft,
                onValueChange = { queryDraft = it },
                placeholder = {
                    Text(
                        ThreadicaStrings.t(lang, "vd dog mom, TrendyGifts, 180...", "e.g. dog mom, TrendyGifts, 180..."),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ext.inkMuted, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (queryDraft.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                queryDraft = ""
                                filterDraft = filterDraft.copy(query = "")
                                onUpdateFilter { it.copy(query = "") }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = ThreadicaStrings.t(lang, "Xóa truy vấn", "Clear query"), modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = ext.border,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { commitSearchAndFilter() }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("research_search_input")
            )

            // Bộ lọc nâng cao button + badge
            Box {
                Surface(
                    color = if (showAdvancedFilters) ext.primarySubtle else MaterialTheme.colorScheme.surface,
                    contentColor = if (showAdvancedFilters || activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.2.dp,
                        if (showAdvancedFilters || activeFilterCount > 0) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { showAdvancedFilters = !showAdvancedFilters }
                        .testTag("research_filter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Outlined.Tune, contentDescription = ThreadicaStrings.t(lang, "Bộ lọc nâng cao", "Advanced filters"), modifier = Modifier.size(18.dp))
                        Icon(
                            imageVector = if (showAdvancedFilters) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (activeFilterCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = activeFilterCount.toString(),
                                style = CodeMetaStyle,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Áp dụng CTA
            Button(
                onClick = commitSearchAndFilter,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("filter_apply_btn")
            ) {
                Text(
                    text = ThreadicaStrings.t(lang, "Áp dụng", "Apply"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        // Sleek Marketplace Capsule Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(marketplaces) { mp ->
                val selected = state.researchFilter.marketplace == mp
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) Color.White else ext.inkMuted,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .height(32.dp)
                        .clickable {
                            filterDraft = filterDraft.copy(marketplace = mp)
                            onUpdateFilter { it.copy(marketplace = mp) }
                        }
                        .testTag("research_tab_${mp?.name?.lowercase() ?: "all"}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (mp != null) {
                                MarketplaceLogoMark(marketplace = mp, size = 15.dp)
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                                    MarketplaceLogoMark(marketplace = Marketplace.ETSY, size = 13.dp)
                                    MarketplaceLogoMark(marketplace = Marketplace.EBAY, size = 13.dp)
                                    MarketplaceLogoMark(marketplace = Marketplace.TIKTOK, size = 13.dp)
                                    MarketplaceLogoMark(marketplace = Marketplace.AMAZON, size = 13.dp)
                                }
                            }
                            Text(
                                text = mp?.displayName ?: ThreadicaStrings.t(lang, "Tất cả sàn", "All Markets"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Compact Result Count, Visual Quota Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ext.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ThreadicaStrings.t(
                        lang,
                        "${state.researchResults.size} listing (${state.researchFilter.timeframeDays}N)",
                        "${state.researchResults.size} listings (${state.researchFilter.timeframeDays}d)"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quotaRatio = (state.entitlement.dailyResearchQuotaUsed.toFloat() / state.entitlement.dailyResearchQuotaLimit.coerceAtLeast(1)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { quotaRatio },
                        modifier = Modifier.width(46.dp).height(4.dp).clip(RoundedCornerShape(99.dp))
                    )
                    Text(
                        text = "${state.entitlement.dailyResearchQuotaUsed}/${state.entitlement.dailyResearchQuotaLimit}",
                        style = CodeMetaStyle,
                        color = ext.inkMuted
                    )
                    Surface(
                        color = ext.surfaceSubtle,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clickable { showSaveViewDialog = true }
                            .testTag("research_save_view_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(ThreadicaStrings.t(lang, "Lưu lọc", "Save"), style = CodeMetaStyle, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        ActiveFilterBar(
            filter = state.researchFilter,
            lang = lang,
            onUpdateFilter = { transform ->
                val next = transform(state.researchFilter)
                filterDraft = next
                onUpdateFilter { next }
            },
            onClearAll = {
                queryDraft = ""
                filterDraft = ResearchFilter()
                onResetFilters()
            }
        )

        // Floating Compare Dock
        if (state.compareIds.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "So sánh: ${state.compareIds.size} sản phẩm",
                            "Comparing: ${state.compareIds.size} items"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onClearCompare) {
                            Text(ThreadicaStrings.t(lang, "Bỏ chọn", "Clear"))
                        }
                        Button(
                            onClick = onOpenCompare,
                            enabled = state.compareIds.size >= 2,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.testTag("research_open_compare_btn")
                        ) {
                            Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(ThreadicaStrings.t(lang, "So sánh", "Compare"))
                        }
                    }
                }
            }
        }

        state.researchBanner?.let { banner ->
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                StateBannerCard(banner = banner)
            }
        }

        // Main Scrollable Content (Advanced Filter Panel + Explore Bento + Table or Photo Grid Results)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Inline Expandable "Bộ lọc nâng cao" matching the user's screenshot
            item(key = "advanced_filter_panel") {
                AnimatedVisibility(
                    visible = showAdvancedFilters,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    AdvancedFilterPanel(
                        draft = filterDraft,
                        savedViews = state.savedViews,
                        lang = lang,
                        onDraftChange = { filterDraft = it },
                        onApply = { applied ->
                            filterDraft = applied.copy(query = queryDraft.trim())
                            onUpdateFilter { filterDraft }
                            showAdvancedFilters = false
                        },
                        onApplyTemplate = { template ->
                            val next = template.apply(filterDraft.copy(query = queryDraft.trim()))
                            filterDraft = next
                            onUpdateFilter { next }
                        },
                        onApplySavedView = { view ->
                            queryDraft = view.filter.query
                            filterDraft = view.filter
                            onApplySavedView(view)
                        },
                        onOpenSaveDialog = { showSaveViewDialog = true },
                        onReset = {
                            queryDraft = ""
                            filterDraft = ResearchFilter()
                            onResetFilters()
                        }
                    )
                }
            }

            when {
                state.researchLoading -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SkeletonCardPlaceholder()
                            SkeletonCardPlaceholder()
                        }
                    }
                }
                state.researchError != null -> {
                    item {
                        ErrorStateCard(
                            message = state.researchError,
                            retryLabel = ThreadicaStrings.t(lang, "Thử lại", "Retry"),
                            onRetry = onRetry
                        )
                    }
                }
                state.researchResults.isEmpty() -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ext.border)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = ThreadicaStrings.t(lang, "Không có kết quả khớp bộ lọc hiện tại", "No results match active filters"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = ThreadicaStrings.t(
                                        lang,
                                        "Threadica không tự bịa kết quả thay thế. Hãy nới lỏng mức bán/giỏ tối thiểu hoặc xóa từ loại trừ.",
                                        "Threadica never invents fallback listings. Try loosening min sales/carts or clearing excluded terms."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.inkMuted
                                )
                                OutlinedButton(
                                    onClick = {
                                        queryDraft = ""
                                        filterDraft = ResearchFilter()
                                        onResetFilters()
                                    },
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(ThreadicaStrings.t(lang, "Xóa toàn bộ bộ lọc", "Clear all filters"))
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (showExploreBento) {
                        item(key = "explore_bento") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = ThreadicaStrings.t(lang, "Khám phá nhanh listing bán chạy", "Explore Bestselling Signals"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExploreBentoCard(
                                        title = ThreadicaStrings.t(lang, "Top Bán chạy\n(2 ngày)", "Top Bestsellers\n(2 Days)"),
                                        badgeText = "Hot",
                                        accent = MaterialTheme.colorScheme.primary,
                                        icon = Icons.Filled.LocalFireDepartment,
                                        onClick = {
                                            val next = ResearchFilter(
                                                feedMode = ListingFeedMode.BEST_SELLING,
                                                timeframeDays = 2,
                                                sort = SortOption.BEST_SELLING
                                            )
                                            filterDraft = next
                                            onUpdateFilter { next }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ExploreBentoCard(
                                        title = ThreadicaStrings.t(lang, "Shop nhỏ\nbán chạy", "Small Shop\nHits"),
                                        badgeText = "≤3k Sales",
                                        accent = ext.opportunity,
                                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                                        onClick = {
                                            val next = ResearchFilter(
                                                feedMode = ListingFeedMode.BEST_SELLING,
                                                maxShopSales = 3000,
                                                minBuyerActivity = 15,
                                                sort = SortOption.BEST_SELLING
                                            )
                                            filterDraft = next
                                            onUpdateFilter { next }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExploreBentoCard(
                                        title = ThreadicaStrings.t(lang, "Ngách Flight\nAttendant", "Flight Attendant\nNiche"),
                                        badgeText = "Crew",
                                        accent = TinderBoostPurple,
                                        icon = Icons.Outlined.FlightTakeoff,
                                        onClick = { onSubmitQuery("flight attendant") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ExploreBentoCard(
                                        title = ThreadicaStrings.t(lang, "Giỏ đang tăng\n& An toàn TM", "Rising Carts\n& TM Clean"),
                                        badgeText = "Carts+",
                                        accent = TinderSuperBlue,
                                        icon = Icons.Outlined.ShoppingCart,
                                        onClick = {
                                            val next = ResearchFilter(
                                                minCarts = 30,
                                                excludeRisk = true,
                                                sort = SortOption.CARTS_DESC
                                            )
                                            filterDraft = next
                                            onUpdateFilter { next }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (state.isGridView) {
                        val rows = state.researchResults.chunked(2)
                        items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { item ->
                                    ResearchPhotoGridCard(
                                        item = item,
                                        timeframeDays = state.researchFilter.timeframeDays,
                                        lang = lang,
                                        currency = state.currency,
                                        isSelectedForCompare = item.entityId in state.compareIds,
                                        onToggleCompare = { onToggleCompare(item) },
                                        onSave = { onSaveEntity(item.entityId) },
                                        onOpenDetail = { onOpenDetail(item.entityId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(state.researchResults, key = { it.id }) { item ->
                            ResearchResultCard(
                                item = item,
                                timeframeDays = state.researchFilter.timeframeDays,
                                lang = lang,
                                currency = state.currency,
                                isSelectedForCompare = item.entityId in state.compareIds,
                                onToggleCompare = { onToggleCompare(item) },
                                onSave = { onSaveEntity(item.entityId) },
                                onOpenDetail = { onOpenDetail(item.entityId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortPickerSheet(
            current = state.researchFilter.sort,
            timeframeDays = state.researchFilter.timeframeDays,
            lang = lang,
            onSelect = { sort ->
                filterDraft = filterDraft.copy(sort = sort)
                onUpdateFilter { it.copy(sort = sort) }
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showSaveViewDialog) {
        var viewName by remember { mutableStateOf(state.researchFilter.query.ifBlank { ThreadicaStrings.t(lang, "Bộ lọc bán chạy", "Bestseller Filter") }) }
        AlertDialog(
            onDismissRequest = { showSaveViewDialog = false },
            title = { Text(ThreadicaStrings.t(lang, "Lưu bộ lọc nghiên cứu", "Save Research Filter")) },
            text = {
                OutlinedTextField(
                    value = viewName,
                    onValueChange = { viewName = it },
                    label = { Text(ThreadicaStrings.t(lang, "Tên bộ lọc", "Filter name")) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCurrentView(viewName)
                    showSaveViewDialog = false
                }) {
                    Text(ThreadicaStrings.t(lang, "Lưu", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveViewDialog = false }) {
                    Text(ThreadicaStrings.t(lang, "Hủy", "Cancel"))
                }
            }
        )
    }

    state.comparisonResult?.let { cmp ->
        ComparisonModalSheet(
            comparison = cmp,
            timeframeDays = state.researchFilter.timeframeDays,
            lang = lang,
            currency = state.currency,
            onDismiss = onCloseCompare,
            onOpenDetail = { id ->
                onCloseCompare()
                onOpenDetail(id)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdvancedFilterPanel(
    draft: ResearchFilter,
    savedViews: List<SavedView>,
    lang: AppLanguage,
    onDraftChange: (ResearchFilter) -> Unit,
    onApply: (ResearchFilter) -> Unit,
    onApplyTemplate: (FilterTemplateSpec) -> Unit,
    onApplySavedView: (SavedView) -> Unit,
    onOpenSaveDialog: () -> Unit,
    onReset: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    var ageInput by remember(draft.maxListingAgeDays) { mutableStateOf(draft.maxListingAgeDays?.toString() ?: "") }
    var shopSalesInput by remember(draft.maxShopSales) { mutableStateOf(draft.maxShopSales?.toString() ?: "") }
    var minPriceInput by remember(draft.minPriceUsd) { mutableStateOf(draft.minPriceUsd?.toString() ?: "") }
    var maxPriceInput by remember(draft.maxPriceUsd) { mutableStateOf(draft.maxPriceUsd?.toString() ?: "") }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("advanced_filter_panel"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ThreadicaStrings.t(lang, "Bộ lọc nâng cao", "Advanced Filters"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ThreadicaStrings.t(lang, "AD-4: Lọc trước xếp hạng", "AD-4: Filter before rank"),
                    style = CodeMetaStyle,
                    color = ext.inkMuted
                )
            }

            // Row A: Tuổi listing + Sales shop tối đa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThreadicaCompactInputBox(
                    label = ThreadicaStrings.t(lang, "Tuổi listing (≤ ngày)", "Listing Age (≤ days)"),
                    value = ageInput,
                    placeholder = "≤ N ngày",
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }
                        ageInput = clean
                        onDraftChange(draft.copy(maxListingAgeDays = clean.toIntOrNull()))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_age_input")
                )
                ThreadicaCompactInputBox(
                    label = ThreadicaStrings.t(lang, "Sales shop tối đa", "Max Shop Sales"),
                    value = shopSalesInput,
                    placeholder = "vd 3000",
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }
                        shopSalesInput = clean
                        onDraftChange(draft.copy(maxShopSales = clean.toIntOrNull()))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_shop_sales_input")
                )
            }

            // Row B: Bán tối thiểu (N ngày)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = ThreadicaStrings.t(lang, "Bán tối thiểu (${draft.timeframeDays} ngày)", "Min Sales (${draft.timeframeDays}d)"),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.inkMuted
                )
                val salesSteps = if (draft.timeframeDays <= 2) listOf(null, 10, 20, 35, 50) else listOf(null, 30, 60, 100, 150)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    salesSteps.forEach { step ->
                        ThreadicaFilterPill(
                            label = step?.let { "≥ $it" } ?: ThreadicaStrings.t(lang, "Bất kỳ", "Any"),
                            selected = draft.minBuyerActivity == step,
                            onClick = { onDraftChange(draft.copy(minBuyerActivity = step)) }
                        )
                    }
                }
            }

            // Row C: Giỏ tối thiểu
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ThreadicaStrings.t(lang, "Giỏ tối thiểu", "Min Carts"), style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null, 15, 25, 40, 60).forEach { carts ->
                        ThreadicaFilterPill(
                            label = carts?.let { "≥ $it" } ?: ThreadicaStrings.t(lang, "Bất kỳ", "Any"),
                            selected = draft.minCarts == carts,
                            onClick = { onDraftChange(draft.copy(minCarts = carts)) }
                        )
                    }
                }
            }

            // Row D: Giá ($) từ - đến + Loại trừ từ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThreadicaCompactInputBox(
                    label = ThreadicaStrings.t(lang, "Giá ($) từ", "Price ($) Min"),
                    value = minPriceInput,
                    placeholder = ThreadicaStrings.t(lang, "từ", "from"),
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }
                        minPriceInput = clean
                        onDraftChange(draft.copy(minPriceUsd = clean.toIntOrNull()))
                    },
                    modifier = Modifier.weight(1f)
                )
                ThreadicaCompactInputBox(
                    label = ThreadicaStrings.t(lang, "Giá ($) đến", "Price ($) Max"),
                    value = maxPriceInput,
                    placeholder = ThreadicaStrings.t(lang, "đến", "to"),
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }
                        maxPriceInput = clean
                        onDraftChange(draft.copy(maxPriceUsd = clean.toIntOrNull()))
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            ThreadicaCompactInputBox(
                label = ThreadicaStrings.t(lang, "Loại trừ từ (tiêu đề)", "Exclude title terms"),
                value = draft.excludedTerms,
                placeholder = "vd disney, png, svg, airline",
                onValueChange = { onDraftChange(draft.copy(excludedTerms = it)) },
                keyboardType = KeyboardType.Text,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("filter_excluded_terms_input")
            )

            // Nhãn (Labels)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ThreadicaStrings.t(lang, "Nhãn", "Labels"), style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to ThreadicaStrings.t(lang, "Mọi listing", "All listings"),
                        "winning" to ThreadicaStrings.t(lang, "Mẫu đang thắng", "Winning"),
                        "rising" to ThreadicaStrings.t(lang, "Đang lên", "Rising"),
                        "carts_up" to ThreadicaStrings.t(lang, "Giỏ đang tăng", "High Carts"),
                        "safe" to ThreadicaStrings.t(lang, "An toàn TM", "TM Safe")
                    ).forEach { (key, label) ->
                        ThreadicaFilterPill(
                            label = label,
                            selected = draft.labelFilter == key,
                            onClick = { onDraftChange(draft.copy(labelFilter = key)) }
                        )
                    }
                }
            }

            HorizontalDivider(color = ext.border)

            // Loại sản phẩm (18 POD categories matching screenshot)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ThreadicaStrings.t(lang, "Loại sản phẩm", "Product Types"), style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    podProductCategories.forEach { cat ->
                        val selected = draft.productType == cat.key
                        ThreadicaFilterPill(
                            label = ThreadicaStrings.t(lang, cat.labelVi, cat.labelEn),
                            selected = selected,
                            onClick = {
                                onDraftChange(draft.copy(productType = if (selected && cat.key != null) null else cat.key))
                            },
                            showCheckWhenSelected = cat.key == null,
                            modifier = Modifier.testTag("filter_type_${cat.key?.lowercase()?.replace(" ", "_") ?: "all"}")
                        )
                    }
                }
            }

            // Bộ lọc mẫu (Quick Seller Preset Templates)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ThreadicaStrings.t(lang, "Bộ lọc mẫu", "Preset Templates"), style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetFilterTemplates.forEach { tpl ->
                        ThreadicaFilterPill(
                            label = ThreadicaStrings.t(lang, tpl.labelVi, tpl.labelEn),
                            selected = false,
                            onClick = { onApplyTemplate(tpl) },
                            modifier = Modifier.testTag("preset_${tpl.id}")
                        )
                    }
                }
            }

            // Đã lưu (Saved Views)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(ThreadicaStrings.t(lang, "Đã lưu", "Saved"), style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
                    Surface(
                        color = ext.primarySubtle,
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.clickable(onClick = onOpenSaveDialog)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(13.dp))
                            Text(ThreadicaStrings.t(lang, "Lưu bộ lọc", "Save Filter"), style = CodeMetaStyle, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (savedViews.isEmpty()) {
                    Text(
                        text = ThreadicaStrings.t(lang, "Chưa có bộ lọc nào", "No saved filters yet"),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        savedViews.forEach { view ->
                            val isSelected = draft == view.filter
                            Surface(
                                color = if (isSelected) ext.primarySubtle else ext.surfaceSubtle,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.border),
                                modifier = Modifier
                                    .clickable { onApplySavedView(view) }
                                    .testTag("saved_view_${view.id}")
                            ) {
                                Text(
                                    text = ThreadicaStrings.t(lang, view.nameVi, view.nameEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.border)

            // Risk & Missing Policy toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    ThreadicaStrings.t(lang, "Loại trừ mục có rủi ro nhãn hiệu (TM)", "Exclude trademark caution items"),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = draft.excludeRisk, onCheckedChange = { onDraftChange(draft.copy(excludeRisk = it)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        ThreadicaStrings.t(lang, "Giữ mục thiếu chỉ số (Null policy)", "Include missing-metric items"),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        ThreadicaStrings.t(lang, "Giá trị thiếu hiển thị '—', không quy thành 0.", "Missing displays '—', never coerced to 0."),
                        style = CodeMetaStyle,
                        color = ext.inkMuted
                    )
                }
                Switch(checked = draft.includeMissingValues, onCheckedChange = { onDraftChange(draft.copy(includeMissingValues = it)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1f).height(46.dp).testTag("filter_reset_btn")
                ) {
                    Text(ThreadicaStrings.t(lang, "Đặt lại", "Reset"))
                }
                Button(
                    onClick = { onApply(draft) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.weight(1.3f).height(46.dp)
                ) {
                    Text(ThreadicaStrings.t(lang, "Áp dụng bộ lọc", "Apply Filters"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ExploreBentoCard(
    title: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(accent.copy(alpha = 0.28f), MaterialTheme.colorScheme.surface)
                    )
                )
                .padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent.copy(alpha = 0.35f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(40.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.BottomStart)
            )
            Surface(
                color = accent.copy(alpha = 0.22f),
                contentColor = accent,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    text = badgeText,
                    style = CodeMetaStyle,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveFilterBar(
    filter: ResearchFilter,
    lang: AppLanguage,
    onUpdateFilter: ((ResearchFilter) -> ResearchFilter) -> Unit,
    onClearAll: () -> Unit
) {
    val hasActive = countActiveFilters(filter) > 0 || filter.feedMode != ListingFeedMode.ALL
    if (!hasActive) return

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (filter.feedMode != ListingFeedMode.ALL) {
            val modeLabel = when (filter.feedMode) {
                ListingFeedMode.BEST_SELLING -> ThreadicaStrings.t(lang, "Bán chạy", "Best Selling")
                ListingFeedMode.ACCELERATING -> ThreadicaStrings.t(lang, "Tăng tốc", "Accelerating")
                ListingFeedMode.NEW_LISTING -> ThreadicaStrings.t(lang, "Mới đăng", "New")
                ListingFeedMode.ALL -> ""
            }
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(feedMode = ListingFeedMode.ALL) } },
                label = { Text(modeLabel) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.productType?.let { pt ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(productType = null) } },
                label = { Text(pt) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.maxListingAgeDays?.let { age ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(maxListingAgeDays = null) } },
                label = { Text(ThreadicaStrings.t(lang, "Tuổi ≤ ${age}N", "Age ≤ ${age}d")) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.minBuyerActivity?.let { min ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(minBuyerActivity = null) } },
                label = { Text(ThreadicaStrings.t(lang, "Bán ≥ $min (${filter.timeframeDays}N)", "Sales ≥ $min (${filter.timeframeDays}d)")) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.minCarts?.let { minC ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(minCarts = null) } },
                label = { Text(ThreadicaStrings.t(lang, "Giỏ ≥ $minC", "Carts ≥ $minC")) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.maxShopSales?.let { maxShop ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(maxShopSales = null) } },
                label = { Text(ThreadicaStrings.t(lang, "Shop ≤ $maxShop", "Shop ≤ $maxShop")) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        if (filter.minPriceUsd != null || filter.maxPriceUsd != null) {
            val priceLabel = when {
                filter.minPriceUsd != null && filter.maxPriceUsd != null -> "$${filter.minPriceUsd}–$${filter.maxPriceUsd}"
                filter.minPriceUsd != null -> "≥ $${filter.minPriceUsd}"
                else -> "≤ $${filter.maxPriceUsd}"
            }
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(minPriceUsd = null, maxPriceUsd = null) } },
                label = { Text(priceLabel) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        filter.labelFilter?.let { lbl ->
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(labelFilter = null) } },
                label = { Text(lbl.replaceFirstChar { it.uppercase() }) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        if (filter.excludeRisk) {
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(excludeRisk = false) } },
                label = { Text(ThreadicaStrings.t(lang, "An toàn TM", "TM Safe")) },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        if (filter.excludedTerms.isNotBlank()) {
            InputChip(
                selected = true,
                onClick = { onUpdateFilter { it.copy(excludedTerms = "") } },
                label = { Text("- ${filter.excludedTerms}") },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
        }
        TextButton(onClick = onClearAll) {
            Text(ThreadicaStrings.t(lang, "Xóa hết", "Clear all"))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResearchResultCard(
    item: SearchResultItem,
    timeframeDays: Int,
    lang: AppLanguage,
    currency: DisplayCurrency,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onSave: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val ext = ThreadicaTheme.colors
    val windowSales = salesForWindow(item, timeframeDays)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("research_item_${item.entityId}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isSelectedForCompare) 1.6.dp else 1.dp,
            color = if (isSelectedForCompare) MaterialTheme.colorScheme.primary else ext.border
        ),
        shadowElevation = if (isSelectedForCompare) 3.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    if (item.hasVideo) {
                        Surface(
                            color = Color(0xCCFF4458),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = ThreadicaStrings.t(lang, "Có video", "Has video"),
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = item.videoDurationSec?.let { "0:${it.toString().padStart(2, '0')}" } ?: "VID",
                                    style = CodeMetaStyle,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Surface(
                        color = Color(0xCC0F172A),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MarketplaceLogoMark(marketplace = item.marketplace, size = 12.dp)
                            Text(
                                text = item.marketplace.displayName.take(6),
                                style = CodeMetaStyle,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shopMeta = buildString {
                            append(item.productType)
                            append(" • ")
                            append(item.shopName)
                            item.shopTotalSales?.let { append(" (${it} sales)") }
                        }
                        Text(
                            text = shopMeta,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreGaugeBadge(score = item.opportunityScore, size = 36.dp)
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item.labels.forEach { badge ->
                            SignalBadgeChip(badge = badge, lang = lang)
                        }
                        if (item.risk.level == "CAUTION") {
                            SignalPill(
                                text = ThreadicaStrings.t(lang, "Cần kiểm tra TM", "TM Caution"),
                                tone = BadgeTone.RISK,
                                icon = Icons.Outlined.WarningAmber
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricMiniCell(
                    label = ThreadicaStrings.t(lang, "Giá", "Price"),
                    value = ThreadicaStrings.formatMoney(item.priceMinorUnits, currency),
                    hint = item.listingAgeDays?.let { ThreadicaStrings.t(lang, "${it}N tuổi", "${it}d age") } ?: "—",
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCell(
                    label = ThreadicaStrings.t(lang, "Bán ${timeframeDays}N", "${timeframeDays}d Sold"),
                    value = windowSales?.toString() ?: "—",
                    hint = if (windowSales == null) ThreadicaStrings.t(lang, "Thiếu DL", "Missing") else item.marketplace.displayName,
                    isPositive = (windowSales ?: 0) >= 25,
                    isMissing = windowSales == null,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCell(
                    label = ThreadicaStrings.t(lang, "Giỏ", "Carts"),
                    value = item.cartsCount?.toString() ?: "—",
                    hint = if (item.cartsCount == null) ThreadicaStrings.t(lang, "Thiếu DL", "Missing") else ThreadicaStrings.t(lang, "Đang giữ", "Active"),
                    isMissing = item.cartsCount == null,
                    modifier = Modifier.weight(0.85f)
                )
                MetricMiniCell(
                    label = ThreadicaStrings.t(lang, "Tăng 7N", "7d Gr"),
                    value = if (item.growthDataState == DataState.AVAILABLE && item.growth7dPercent != null) {
                        "+${item.growth7dPercent.toInt()}%"
                    } else "—",
                    hint = if (item.growthDataState == DataState.INSUFFICIENT_HISTORY) {
                        ThreadicaStrings.t(lang, "<2 ảnh", "<2 snaps")
                    } else item.scoringVersion,
                    isPositive = item.growthDataState == DataState.AVAILABLE && (item.growth7dPercent ?: 0.0) > 0,
                    isMissing = item.growthDataState != DataState.AVAILABLE,
                    modifier = Modifier.weight(0.95f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Checkbox(
                        checked = isSelectedForCompare,
                        onCheckedChange = { onToggleCompare() },
                        modifier = Modifier.size(32.dp).testTag("compare_check_${item.entityId}")
                    )
                    IconButton(
                        onClick = onSave,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (item.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkAdd,
                            contentDescription = ThreadicaStrings.t(lang, "Lưu sản phẩm", "Save product"),
                            tint = if (item.saved) MaterialTheme.colorScheme.primary else ext.inkMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResearchPhotoGridCard(
    item: SearchResultItem,
    timeframeDays: Int,
    lang: AppLanguage,
    currency: DisplayCurrency,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onSave: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    val windowSales = salesForWindow(item, timeframeDays)

    Surface(
        modifier = modifier
            .clickable(onClick = onOpenDetail)
            .testTag("research_grid_${item.entityId}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelectedForCompare) 1.6.dp else 1.dp,
            color = if (isSelectedForCompare) MaterialTheme.colorScheme.primary else ext.border
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp)
            ) {
                Image(
                    painter = painterResource(id = item.imageRes),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x44000000), Color.Transparent, Color(0xCC000000))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xCC0F172A),
                        contentColor = Color.White,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MarketplaceLogoMark(marketplace = item.marketplace, size = 13.dp)
                            Text(
                                text = "${item.marketplace.displayName.take(6)} • ${ThreadicaStrings.formatMoney(item.priceMinorUnits, currency)}",
                                style = CodeMetaStyle,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (item.hasVideo) {
                        Surface(
                            color = Color(0xCCFF4458),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(11.dp))
                                Text(
                                    text = item.videoDurationSec?.let { "0:${it.toString().padStart(2, '0')}" } ?: "VID",
                                    style = CodeMetaStyle,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    ScoreGaugeBadge(score = item.opportunityScore, size = 32.dp)
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "Bán ${timeframeDays}N: ${windowSales?.toString() ?: "—"}",
                            "${timeframeDays}d: ${windowSales?.toString() ?: "—"}"
                        ),
                        style = CodeMetaStyle,
                        color = if (windowSales != null) ext.opportunity else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "Giỏ: ${item.cartsCount?.toString() ?: "—"}",
                            "Carts: ${item.cartsCount?.toString() ?: "—"}"
                        ),
                        style = CodeMetaStyle,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.productType} • ${item.listingAgeDays ?: "—"}d",
                    style = CodeMetaStyle,
                    color = ext.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isSelectedForCompare,
                            onCheckedChange = { onToggleCompare() },
                            modifier = Modifier.size(28.dp).testTag("compare_check_${item.entityId}")
                        )
                        Text(
                            text = ThreadicaStrings.t(lang, "So sánh", "Cmp"),
                            style = CodeMetaStyle,
                            color = ext.inkMuted
                        )
                    }
                    IconButton(
                        onClick = onSave,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (item.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkAdd,
                            contentDescription = ThreadicaStrings.t(lang, "Lưu sản phẩm", "Save product"),
                            tint = if (item.saved) MaterialTheme.colorScheme.primary else ext.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniCell(
    label: String,
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    isPositive: Boolean = false,
    isMissing: Boolean = false
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier,
        color = ext.surfaceSubtle,
        shape = RoundedCornerShape(11.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = ext.inkMuted, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MetricCompactStyle,
                color = when {
                    isMissing -> ext.inkMuted
                    isPositive -> ext.opportunity
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1
            )
            Text(
                text = hint,
                style = CodeMetaStyle,
                color = if (isMissing) ext.momentum else ext.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortPickerSheet(
    current: SortOption,
    timeframeDays: Int,
    lang: AppLanguage,
    onSelect: (SortOption) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(ThreadicaStrings.t(lang, "Sắp xếp kết quả", "Sort Results"), style = MaterialTheme.typography.titleLarge)
            val options = listOf(
                SortOption.BEST_SELLING to ThreadicaStrings.t(lang, "Bán nhiều nhất (${timeframeDays} ngày)", "Best Selling (${timeframeDays}d)"),
                SortOption.CARTS_DESC to ThreadicaStrings.t(lang, "Giỏ hàng nhiều nhất", "Most Carts"),
                SortOption.GROWTH_DESC to ThreadicaStrings.t(lang, "Tăng trưởng (cao → thấp)", "Growth (high → low)"),
                SortOption.SCORE_DESC to ThreadicaStrings.t(lang, "Điểm cơ hội (cao → thấp)", "Opportunity score (high → low)"),
                SortOption.NEWEST to ThreadicaStrings.t(lang, "Mới đăng nhất", "Newest listing"),
                SortOption.PRICE_ASC to ThreadicaStrings.t(lang, "Giá (thấp → cao)", "Price (low → high)"),
                SortOption.PRICE_DESC to ThreadicaStrings.t(lang, "Giá (cao → thấp)", "Price (high → low)"),
                SortOption.RELEVANCE to ThreadicaStrings.t(lang, "Độ liên quan & điểm cơ hội", "Relevance & opportunity"),
                SortOption.FRESHNESS to ThreadicaStrings.t(lang, "Độ mới dữ liệu", "Data freshness")
            )
            options.forEach { (opt, label) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(opt) }
                        .testTag("sort_opt_${opt.name.lowercase()}"),
                    color = if (opt == current) MaterialTheme.colorScheme.primaryContainer else ThreadicaTheme.colors.surfaceSubtle,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (opt == current) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComparisonModalSheet(
    comparison: ComparisonResult,
    timeframeDays: Int,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onDismiss: () -> Unit,
    onOpenDetail: (String) -> Unit
) {
    val ext = ThreadicaTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = ThreadicaStrings.t(
                    lang,
                    "So sánh sản phẩm (${comparison.marketplace.displayName})",
                    "Product Comparison (${comparison.marketplace.displayName})"
                ),
                style = MaterialTheme.typography.titleLarge
            )

            Surface(
                color = ext.momentumSubtle,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.momentum.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = ThreadicaStrings.t(lang, comparison.limitationNoteVi, comparison.limitationNoteEn),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }

            comparison.items.forEach { item ->
                val windowSales = salesForWindow(item, timeframeDays)
                Surface(
                    color = ext.surfaceSubtle,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(item.entityId) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            ScoreGaugeBadge(score = item.opportunityScore, size = 36.dp)
                        }
                        Text(
                            "${item.productType} • ${item.shopName} (${item.shopTotalSales ?: "—"} sales) • ${ThreadicaStrings.t(lang, "Tuổi", "Age")}: ${item.listingAgeDays ?: "—"}d",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.inkMuted
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ThreadicaStrings.t(lang, "Giá", "Price")}: ${ThreadicaStrings.formatMoney(item.priceMinorUnits, currency)}", style = MetricCompactStyle)
                            Text("${ThreadicaStrings.t(lang, "Bán ${timeframeDays}N", "${timeframeDays}d Sold")}: ${windowSales ?: "—"}", style = MetricCompactStyle)
                            Text("${ThreadicaStrings.t(lang, "Giỏ", "Carts")}: ${item.cartsCount ?: "—"}", style = MetricCompactStyle)
                            Text(
                                "${ThreadicaStrings.t(lang, "Tăng 7N", "7d Gr")}: " + if (item.growthDataState == DataState.AVAILABLE && item.growth7dPercent != null) "+${item.growth7dPercent.toInt()}%" else "—",
                                style = MetricCompactStyle,
                                color = ext.opportunity
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun salesForWindow(item: SearchResultItem, timeframeDays: Int): Int? = when (timeframeDays) {
    2 -> item.buyerActivity2d
    7 -> item.buyerActivity7d
    14 -> item.buyerActivity7d?.let { (it * 1.85).toInt() }
    30 -> item.buyerActivity7d?.let { (it * 3.6).toInt() }
    else -> item.buyerActivity7d
}

private fun sortLabel(sort: SortOption, lang: AppLanguage): String = when (sort) {
    SortOption.BEST_SELLING -> ThreadicaStrings.t(lang, "Bán nhiều nhất", "Best Selling")
    SortOption.CARTS_DESC -> ThreadicaStrings.t(lang, "Giỏ nhiều nhất", "Most Carts")
    SortOption.GROWTH_DESC -> ThreadicaStrings.t(lang, "Tăng trưởng cao", "Top Growth")
    SortOption.SCORE_DESC -> ThreadicaStrings.t(lang, "Điểm cơ hội", "Opportunity Score")
    SortOption.NEWEST -> ThreadicaStrings.t(lang, "Mới đăng nhất", "Newest")
    SortOption.PRICE_ASC -> ThreadicaStrings.t(lang, "Giá tăng dần", "Price Low → High")
    SortOption.PRICE_DESC -> ThreadicaStrings.t(lang, "Giá giảm dần", "Price High → Low")
    SortOption.RELEVANCE -> ThreadicaStrings.t(lang, "Độ liên quan", "Relevance")
    SortOption.FRESHNESS -> ThreadicaStrings.t(lang, "Độ mới dữ liệu", "Freshness")
}

private fun countActiveFilters(f: ResearchFilter): Int {
    var count = 0
    if (f.productType != null) count++
    if (f.minPriceUsd != null || f.maxPriceUsd != null) count++
    if (f.minBuyerActivity != null) count++
    if (f.minCarts != null) count++
    if (f.maxListingAgeDays != null) count++
    if (f.maxShopSales != null) count++
    if (f.labelFilter != null) count++
    if (f.excludeRisk) count++
    if (f.savedOrFollowedOnly) count++
    if (f.excludedTerms.isNotBlank()) count++
    return count
}
