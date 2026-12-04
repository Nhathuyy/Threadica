package com.example.services.mock

import com.example.contracts.ActionReceipt
import com.example.contracts.AdminKeyword
import com.example.contracts.AdminRun
import com.example.contracts.AlertRule
import com.example.contracts.ComparisonResult
import com.example.contracts.DataHealthIssue
import com.example.contracts.DataState
import com.example.contracts.DemoNetworkState
import com.example.contracts.DemoRole
import com.example.contracts.DiscoveryActionType
import com.example.contracts.DiscoveryCard
import com.example.contracts.EntitlementPolicy
import com.example.contracts.EntityDetail
import com.example.contracts.EntityType
import com.example.contracts.FollowItem
import com.example.contracts.FreshnessMeta
import com.example.contracts.FreshnessState
import com.example.contracts.HandoffDraft
import com.example.contracts.HandoffPreview
import com.example.contracts.HandoffReceipt
import com.example.contracts.KeywordLifecycleState
import com.example.contracts.ListingFeedMode
import com.example.contracts.Marketplace
import com.example.contracts.OnboardingPreferences
import com.example.contracts.RepoResult
import com.example.contracts.ResearchCollection
import com.example.contracts.ResearchFilter
import com.example.contracts.RiskSignal
import com.example.contracts.SavedResearchItem
import com.example.contracts.SavedView
import com.example.contracts.SearchResultItem
import com.example.contracts.SortOption
import com.example.contracts.TrendSource
import com.example.contracts.WorkflowStatus
import com.example.contracts.Workspace
import com.example.contracts.WorkspaceActivity
import com.example.contracts.WorkspaceMember
import com.example.contracts.WorkspaceRole
import com.example.services.AdminRepository
import com.example.services.AlertRepository
import com.example.services.DemoControlRepository
import com.example.services.DiscoveryRepository
import com.example.services.InkicaHandoffRepository
import com.example.services.ResearchRepository
import com.example.services.WorkspaceRepository
import kotlinx.coroutines.delay
import java.util.UUID

class MockThreadicaRepository :
    DiscoveryRepository,
    ResearchRepository,
    WorkspaceRepository,
    AlertRepository,
    InkicaHandoffRepository,
    AdminRepository,
    DemoControlRepository {

    private var demoRole: DemoRole = DemoRole.PAID
    private var networkState: DemoNetworkState = DemoNetworkState.NORMAL
    private var onboardingPrefs: OnboardingPreferences = OnboardingPreferences()
    private var dailyQuotaUsed: Int = 3

    private var cards: MutableList<DiscoveryCard> = MockFixtures.initialDiscoveryCards().toMutableList()
    private val dismissedCardIds: MutableSet<String> = mutableSetOf()
    private val seenCanonicalIds: MutableSet<String> = mutableSetOf()
    private var searchItems: MutableList<SearchResultItem> = MockFixtures.initialSearchResults().toMutableList()
    private var savedViews: MutableList<SavedView> = MockFixtures.initialSavedViews().toMutableList()
    private val detailsMap: Map<String, EntityDetail> = MockFixtures.initialDetails()

    private var workspaces: MutableList<Workspace> = MockFixtures.initialWorkspaces().toMutableList()
    private var activeWorkspaceId: String = "ws-team-vn"
    private var collections: MutableList<ResearchCollection> = MockFixtures.initialCollections().toMutableList()
    private var savedItems: MutableList<SavedResearchItem> = MockFixtures.initialSavedItems().toMutableList()
    private var activities: MutableList<WorkspaceActivity> = MockFixtures.initialActivities().toMutableList()

    private var follows: MutableList<FollowItem> = MockFixtures.initialFollows().toMutableList()
    private var alertRules: MutableList<AlertRule> = MockFixtures.initialAlertRules().toMutableList()
    private var adminRuns: MutableList<AdminRun> = MockFixtures.initialAdminRuns().toMutableList()
    private var adminKeywords: MutableList<AdminKeyword> = MockFixtures.initialAdminKeywords().toMutableList()
    private var dataHealthIssues: MutableList<DataHealthIssue> = MockFixtures.initialDataHealthIssues().toMutableList()

    private suspend fun simulateLatency(ms: Long = 280L) {
        delay(if (networkState == DemoNetworkState.LOADING) 600L else ms)
    }

    private fun <T> applySimulatedEnvelope(
        data: T,
        emptyData: T,
        allowRestricted: Boolean = true
    ): RepoResult<T> = when (networkState) {
        DemoNetworkState.EMPTY -> RepoResult.Success(emptyData)
        DemoNetworkState.PARTIAL -> RepoResult.Success(
            data = data,
            partialBannerVi = "Chế độ Một phần: Một số nguồn Etsy đang bị giới hạn tỷ lệ; kết quả khả dụng vẫn được giữ nguyên.",
            partialBannerEn = "Partial source mode: Some Etsy endpoints are rate-limited; available results remain visible."
        )
        DemoNetworkState.STALE -> RepoResult.Success(
            data = data,
            partialBannerVi = "Dữ liệu cũ: Đang hiển thị bản chụp gần nhất (29/11) — không tự động xóa dữ liệu.",
            partialBannerEn = "Stale snapshot: Showing last usable capture (Nov 29) — items are never silently removed.",
            isStale = true
        )
        DemoNetworkState.RESTRICTED -> if (allowRestricted) {
            RepoResult.Restricted(
                reasonVi = "Tính năng này yêu cầu gói Paid Seller hoặc quyền thành viên cao hơn. Ngữ cảnh tìm kiếm của bạn vẫn được giữ nguyên.",
                reasonEn = "This capability requires a Paid Seller plan or higher role. Your active query and selections are preserved.",
                requiredPlan = "Paid Seller"
            )
        } else {
            RepoResult.Success(data)
        }
        DemoNetworkState.ERROR -> RepoResult.Error(
            messageVi = "Không thể tải dữ liệu từ bộ điều hợp mô phỏng. Nhấn Thử lại — thay đổi của bạn vẫn được giữ.",
            messageEn = "Simulated adapter failure. Tap Retry — your notes and context remain preserved."
        )
        DemoNetworkState.OFFLINE -> RepoResult.Offline(
            cachedHintVi = "Đang ngoại tuyến: Hiển thị dữ liệu đệm cục bộ. Thao tác chia sẻ workspace cần kết nối lại.",
            cachedHintEn = "Offline mode: Showing cached content. Shared workspace mutations require reconnection."
        )
        DemoNetworkState.NORMAL, DemoNetworkState.LOADING -> RepoResult.Success(data)
    }

    override fun getDemoRole(): DemoRole = demoRole

    override fun setDemoRole(role: DemoRole) {
        demoRole = role
        dailyQuotaUsed = if (role == DemoRole.TRIAL) 4 else 2
    }

    override fun getNetworkState(): DemoNetworkState = networkState

    override fun setNetworkState(state: DemoNetworkState) {
        networkState = state
    }

    override fun getEntitlement(): EntitlementPolicy = when (demoRole) {
        DemoRole.TRIAL -> EntitlementPolicy(
            role = DemoRole.TRIAL,
            planNameVi = "Trial Seller (Dùng thử)",
            planNameEn = "Trial Seller",
            canCompareAdvanced = false,
            canExport = false,
            canShareWorkspaceCollections = false,
            canAccessAdmin = false,
            dailyResearchQuotaUsed = dailyQuotaUsed,
            dailyResearchQuotaLimit = 5,
            quotaResetLabel = "00:00 UTC"
        )
        DemoRole.PAID -> EntitlementPolicy(
            role = DemoRole.PAID,
            planNameVi = "Paid Seller (Pro)",
            planNameEn = "Paid Seller (Pro)",
            canCompareAdvanced = true,
            canExport = true,
            canShareWorkspaceCollections = true,
            canAccessAdmin = false,
            dailyResearchQuotaUsed = dailyQuotaUsed,
            dailyResearchQuotaLimit = 100,
            quotaResetLabel = "00:00 UTC"
        )
        DemoRole.ADMIN -> EntitlementPolicy(
            role = DemoRole.ADMIN,
            planNameVi = "Admin / Operator",
            planNameEn = "Admin / Operator",
            canCompareAdvanced = true,
            canExport = true,
            canShareWorkspaceCollections = true,
            canAccessAdmin = true,
            dailyResearchQuotaUsed = dailyQuotaUsed,
            dailyResearchQuotaLimit = 999,
            quotaResetLabel = "Không giới hạn"
        )
    }

    override fun getOnboardingPreferences(): OnboardingPreferences = onboardingPrefs

    override fun updateOnboardingPreferences(prefs: OnboardingPreferences) {
        onboardingPrefs = prefs
    }

    override fun consumeResearchQuota(): Boolean {
        val policy = getEntitlement()
        if (dailyQuotaUsed >= policy.dailyResearchQuotaLimit) return false
        dailyQuotaUsed += 1
        return true
    }

    override fun resetDemo() {
        demoRole = DemoRole.PAID
        networkState = DemoNetworkState.NORMAL
        onboardingPrefs = OnboardingPreferences()
        dailyQuotaUsed = 3
        cards = MockFixtures.initialDiscoveryCards().toMutableList()
        dismissedCardIds.clear()
        seenCanonicalIds.clear()
        searchItems = MockFixtures.initialSearchResults().toMutableList()
        savedViews = MockFixtures.initialSavedViews().toMutableList()
        workspaces = MockFixtures.initialWorkspaces().toMutableList()
        activeWorkspaceId = "ws-team-vn"
        collections = MockFixtures.initialCollections().toMutableList()
        savedItems = MockFixtures.initialSavedItems().toMutableList()
        activities = MockFixtures.initialActivities().toMutableList()
        follows = MockFixtures.initialFollows().toMutableList()
        alertRules = MockFixtures.initialAlertRules().toMutableList()
        adminRuns = MockFixtures.initialAdminRuns().toMutableList()
        adminKeywords = MockFixtures.initialAdminKeywords().toMutableList()
        dataHealthIssues = MockFixtures.initialDataHealthIssues().toMutableList()
    }

    // --- Discovery ---
    private fun discoverySalesForTimeframe(card: DiscoveryCard, timeframeDays: Int): Int? {
        return when (timeframeDays) {
            2 -> card.buyerActivity2d
            7 -> card.buyerActivity7d
            14 -> card.buyerActivity7d?.let { (it * 1.85).toInt() }
            30 -> card.buyerActivity7d?.let { (it * 3.6).toInt() }
            else -> card.buyerActivity7d
        }
    }

    override suspend fun getFeed(entityFilter: EntityType?, filter: ResearchFilter): RepoResult<List<DiscoveryCard>> {
        simulateLatency(260L)
        val savedEntityIds = savedItems.map { it.entityId }.toSet()
        val followedEntityIds = follows.map { it.entityId }.toSet()
        val queryLower = filter.query.trim().lowercase()
        val excludedTokens = filter.excludedTerms
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }

        // FR-013 + AD-4: Suppress canonical duplicates/dismissed items and apply structured filters before sorting
        val uniqueCanonicals = mutableSetOf<String>()
        val filtered = cards
            .asSequence()
            .filter { it.id !in dismissedCardIds }
            .filter { entityFilter == null || it.entityType == entityFilter }
            .filter { card ->
                when (filter.feedMode) {
                    ListingFeedMode.ALL -> true
                    ListingFeedMode.BEST_SELLING -> {
                        val sales = discoverySalesForTimeframe(card, filter.timeframeDays)
                        if (sales == null) filter.includeMissingValues
                        else sales >= (if (filter.timeframeDays <= 2) 15 else 40)
                    }
                    ListingFeedMode.ACCELERATING -> {
                        val hasRising = card.labels.any { it.key == "rising" || it.key == "winning" }
                        val highGrowth = (card.growth7dPercent ?: 0.0) >= 35.0
                        hasRising || highGrowth
                    }
                    ListingFeedMode.NEW_LISTING -> {
                        val age = card.listingAgeDays
                        if (age == null) filter.includeMissingValues else age <= 15
                    }
                }
            }
            .filter { card ->
                filter.marketplace == null ||
                    card.marketplace == filter.marketplace ||
                    (card.entityType == EntityType.NEWS && card.newsTrendMeta?.marketplaceSampleCounts?.containsKey(filter.marketplace) == true)
            }
            .filter { card ->
                if (filter.productType == null) true
                else {
                    card.productType.equals(filter.productType, ignoreCase = true) ||
                        (filter.productType.equals("Embroidery", ignoreCase = true) &&
                            card.tags.any { it.contains("embroidery", ignoreCase = true) || it.contains("embroidered", ignoreCase = true) })
                }
            }
            .filter { card ->
                if (filter.maxListingAgeDays == null) true
                else card.listingAgeDays?.let { it <= filter.maxListingAgeDays } ?: filter.includeMissingValues
            }
            .filter { card ->
                if (filter.minPriceUsd == null) true
                else card.priceMinorUnits?.let { it >= filter.minPriceUsd * 100L } ?: filter.includeMissingValues
            }
            .filter { card ->
                if (filter.maxPriceUsd == null) true
                else card.priceMinorUnits?.let { it <= filter.maxPriceUsd * 100L } ?: filter.includeMissingValues
            }
            .filter { card ->
                if (filter.minBuyerActivity == null) true
                else discoverySalesForTimeframe(card, filter.timeframeDays)?.let { it >= filter.minBuyerActivity } ?: filter.includeMissingValues
            }
            .filter { card ->
                if (filter.minCarts == null) true
                else card.cartsCount?.let { it >= filter.minCarts } ?: filter.includeMissingValues
            }
            .filter { card ->
                if (filter.maxShopSales == null) true
                else card.shopTotalSales?.let { it <= filter.maxShopSales } ?: filter.includeMissingValues
            }
            .filter { card ->
                when (filter.labelFilter) {
                    "rising" -> card.labels.any { it.key == "rising" || it.key == "winning" }
                    "winning" -> card.labels.any { it.key == "winning" }
                    "carts_up" -> (card.cartsCount ?: 0) >= 30
                    "safe" -> card.risk.level == "NONE"
                    else -> true
                }
            }
            .filter { card -> !filter.excludeRisk || card.risk.level == "NONE" }
            .filter { card ->
                !filter.savedOrFollowedOnly || (card.entityId in savedEntityIds || card.entityId in followedEntityIds)
            }
            .filter { card ->
                excludedTokens.none { token ->
                    card.title.lowercase().contains(token) || card.tags.any { it.lowercase().contains(token) }
                }
            }
            .filter { card ->
                if (queryLower.isEmpty()) true
                else {
                    val searchable = (
                        card.title + " " +
                            card.tags.joinToString(" ") + " " +
                            (card.newsTrendMeta?.relatedQueries?.joinToString(" ") ?: "") + " " +
                            (card.newsTrendMeta?.categoryVi ?: "") + " " +
                            (card.newsTrendMeta?.categoryEn ?: "") + " " +
                            card.productType + " " +
                            card.entityId
                        ).lowercase()
                    queryLower.split(" ").filter { it.isNotBlank() }.any { searchable.contains(it) }
                }
            }
            .filter { uniqueCanonicals.add(it.canonicalId) }
            .map { card ->
                val adjustedFreshness = if (networkState == DemoNetworkState.STALE) {
                    FreshnessMeta("29/11 18:00 UTC", FreshnessState.STALE, "Bản chụp cũ mô phỏng.", "Simulated stale snapshot.")
                } else card.freshness
                card.copy(
                    saved = card.entityId in savedEntityIds,
                    followed = card.entityId in followedEntityIds,
                    freshness = adjustedFreshness
                )
            }
            .toList()

        val sorted = when (filter.sort) {
            SortOption.BEST_SELLING -> filtered.sortedByDescending {
                discoverySalesForTimeframe(it, filter.timeframeDays) ?: Int.MIN_VALUE // BR-001: Missing never coerced to 0
            }
            SortOption.CARTS_DESC -> filtered.sortedByDescending { it.cartsCount ?: Int.MIN_VALUE }
            SortOption.GROWTH_DESC -> filtered.sortedByDescending { it.growth7dPercent ?: Double.NEGATIVE_INFINITY }
            SortOption.SCORE_DESC -> filtered.sortedByDescending { it.opportunityScore ?: Int.MIN_VALUE }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.priceMinorUnits ?: Long.MAX_VALUE }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.priceMinorUnits ?: Long.MIN_VALUE }
            SortOption.NEWEST -> filtered.sortedBy { it.listingAgeDays ?: Int.MAX_VALUE }
            SortOption.FRESHNESS -> filtered.sortedBy { it.freshness.state.ordinal }
            SortOption.RELEVANCE -> filtered
        }

        return applySimulatedEnvelope(sorted, emptyList())
    }

    override suspend fun performAction(cardId: String, action: DiscoveryActionType): RepoResult<ActionReceipt> {
        simulateLatency(180L)
        if (networkState == DemoNetworkState.ERROR) {
            return RepoResult.Error(
                "Lỗi mạng mô phỏng khi lưu hành động. Nhấn Thử lại.",
                "Simulated error performing action. Tap Retry."
            )
        }
        val card = cards.find { it.id == cardId }
            ?: return RepoResult.Error("Không tìm thấy thẻ.", "Card not found.", retryable = false)

        val actionId = "act-${UUID.randomUUID().toString().take(8)}"
        return when (action) {
            DiscoveryActionType.SAVE -> {
                saveEntityInternal(card.entityId, "", "col-personal-ideas")
                dismissedCardIds.add(card.id)
                RepoResult.Success(
                    ActionReceipt(
                        actionId, action, cardId,
                        "Đã lưu \"${card.title}\" vào Đã lưu.",
                        "Saved \"${card.title}\" to Saved items.",
                        undoable = true
                    )
                )
            }
            DiscoveryActionType.SKIP -> {
                dismissedCardIds.add(card.id)
                RepoResult.Success(
                    ActionReceipt(
                        actionId, action, cardId,
                        "Đã bỏ qua (ẩn 30 ngày trong mô phỏng).",
                        "Skipped (suppressed 30d in demo).",
                        undoable = true
                    )
                )
            }
            DiscoveryActionType.NOT_RELEVANT -> {
                dismissedCardIds.add(card.id)
                RepoResult.Success(
                    ActionReceipt(
                        actionId, action, cardId,
                        "Đã ghi nhận \"Không phù hợp\" để điều chỉnh gợi ý.",
                        "Recorded \"Not relevant\" feedback for future ranking.",
                        undoable = true
                    )
                )
            }
            DiscoveryActionType.FOLLOW, DiscoveryActionType.UNFOLLOW -> {
                val nowFollowed = toggleFollowInternal(card.entityId)
                RepoResult.Success(
                    ActionReceipt(
                        actionId,
                        if (nowFollowed) DiscoveryActionType.FOLLOW else DiscoveryActionType.UNFOLLOW,
                        cardId,
                        if (nowFollowed) "Đang theo dõi ${card.title}." else "Đã bỏ theo dõi.",
                        if (nowFollowed) "Following ${card.title}." else "Unfollowed item.",
                        undoable = false
                    )
                )
            }
            DiscoveryActionType.SHARE -> RepoResult.Success(
                ActionReceipt(
                    actionId, action, cardId,
                    "Đã sao chép liên kết mô phỏng cho \"${card.title}\".",
                    "Copied demo share link for \"${card.title}\".",
                    undoable = false
                )
            )
        }
    }

    override suspend fun undoLastAction(cardId: String, action: DiscoveryActionType): RepoResult<Unit> {
        simulateLatency(150L)
        dismissedCardIds.remove(cardId)
        if (action == DiscoveryActionType.SAVE) {
            val card = cards.find { it.id == cardId }
            if (card != null) {
                savedItems.removeAll { it.entityId == card.entityId }
            }
        }
        return RepoResult.Success(Unit)
    }

    // --- Research ---
    override suspend fun findExactEntityId(rawQuery: String): Pair<EntityType, String>? {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return null
        val detail = detailsMap[trimmed]
        if (detail != null) return detail.entityType to detail.entityId

        val numericToken = Regex("\\b\\d{6,12}\\b").find(trimmed)?.value
        val byListing = searchItems.find { item ->
            item.sourceListingId.equals(trimmed, ignoreCase = true) ||
                (numericToken != null && item.sourceListingId.contains(numericToken))
        }
        if (byListing != null) return byListing.entityType to byListing.entityId
        return null
    }

    private fun salesForTimeframe(item: SearchResultItem, timeframeDays: Int): Int? {
        return when (timeframeDays) {
            2 -> item.buyerActivity2d
            7 -> item.buyerActivity7d
            14 -> item.buyerActivity7d?.let { (it * 1.85).toInt() }
            30 -> item.buyerActivity7d?.let { (it * 3.6).toInt() }
            else -> item.buyerActivity7d
        }
    }

    override suspend fun search(filter: ResearchFilter): RepoResult<List<SearchResultItem>> {
        simulateLatency(280L)
        val savedIds = savedItems.map { it.entityId }.toSet()
        val followedIds = follows.map { it.entityId }.toSet()
        val queryLower = filter.query.trim().lowercase()
        val excludedTokens = filter.excludedTerms
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }

        // AD-4: Structured filters ALWAYS precede lexical/semantic ranking
        val filtered = searchItems
            .asSequence()
            .filter { item ->
                when (filter.feedMode) {
                    ListingFeedMode.ALL -> true
                    ListingFeedMode.BEST_SELLING -> {
                        val sales = salesForTimeframe(item, filter.timeframeDays)
                        if (sales == null) filter.includeMissingValues
                        else sales >= (if (filter.timeframeDays <= 2) 15 else 40)
                    }
                    ListingFeedMode.ACCELERATING -> {
                        val hasRisingBadge = item.labels.any { it.key == "rising" || it.key == "winning" }
                        val highGrowth = item.growthDataState == DataState.AVAILABLE && (item.growth7dPercent ?: 0.0) >= 35.0
                        hasRisingBadge || highGrowth
                    }
                    ListingFeedMode.NEW_LISTING -> {
                        val age = item.listingAgeDays
                        if (age == null) filter.includeMissingValues else age <= 15
                    }
                }
            }
            .filter { item -> filter.marketplace == null || item.marketplace == filter.marketplace }
            .filter { item ->
                if (filter.productType == null) true
                else {
                    item.productType.equals(filter.productType, ignoreCase = true) ||
                        (filter.productType.equals("Embroidery", ignoreCase = true) &&
                            item.tags.any { it.contains("embroidery", ignoreCase = true) || it.contains("embroidered", ignoreCase = true) })
                }
            }
            .filter { item ->
                if (filter.maxListingAgeDays == null) true
                else {
                    val age = item.listingAgeDays
                    if (age == null) filter.includeMissingValues else age <= filter.maxListingAgeDays
                }
            }
            .filter { item ->
                if (filter.minPriceUsd == null) true
                else {
                    val price = item.priceMinorUnits
                    if (price == null) filter.includeMissingValues else price >= filter.minPriceUsd * 100L
                }
            }
            .filter { item ->
                if (filter.maxPriceUsd == null) true
                else {
                    val price = item.priceMinorUnits
                    if (price == null) filter.includeMissingValues else price <= filter.maxPriceUsd * 100L
                }
            }
            .filter { item ->
                if (filter.minBuyerActivity == null) true
                else {
                    val act = salesForTimeframe(item, filter.timeframeDays)
                    if (act == null) filter.includeMissingValues else act >= filter.minBuyerActivity
                }
            }
            .filter { item ->
                if (filter.minCarts == null) true
                else {
                    val carts = item.cartsCount
                    if (carts == null) filter.includeMissingValues else carts >= filter.minCarts
                }
            }
            .filter { item ->
                if (filter.maxShopSales == null) true
                else {
                    val shopSales = item.shopTotalSales
                    if (shopSales == null) filter.includeMissingValues else shopSales <= filter.maxShopSales
                }
            }
            .filter { item ->
                when (filter.labelFilter) {
                    "rising" -> item.labels.any { it.key == "rising" || it.key == "winning" }
                    "winning" -> item.labels.any { it.key == "winning" }
                    "carts_up" -> (item.cartsCount ?: 0) >= 30
                    "safe" -> item.risk.level == "NONE"
                    else -> true
                }
            }
            .filter { item -> !filter.excludeRisk || item.risk.level == "NONE" }
            .filter { item ->
                !filter.savedOrFollowedOnly || (item.entityId in savedIds || item.entityId in followedIds)
            }
            .filter { item ->
                excludedTokens.none { token ->
                    item.title.lowercase().contains(token) || item.tags.any { it.lowercase().contains(token) }
                }
            }
            .filter { item ->
                if (queryLower.isEmpty()) true
                else {
                    val searchable = (
                        item.title + " " +
                            item.tags.joinToString(" ") + " " +
                            item.shopName + " " +
                            item.entityId + " " +
                            item.sourceListingId + " " +
                            item.productType
                        ).lowercase()
                    // Simulate hybrid lexical + light semantic synonym expansion (still after structured filters)
                    val expandedTokens = queryLower.split(" ").filter { it.isNotBlank() }
                    expandedTokens.any { token ->
                        searchable.contains(token) ||
                            (token == "aviation" && searchable.contains("flight")) ||
                            (token == "cozy" && searchable.contains("winter")) ||
                            (token == "dog" && searchable.contains("retriever"))
                    }
                }
            }
            .map { item ->
                item.copy(
                    saved = item.entityId in savedIds,
                    followed = item.entityId in followedIds
                )
            }
            .toList()

        val sorted = when (filter.sort) {
            SortOption.BEST_SELLING -> filtered.sortedByDescending {
                salesForTimeframe(it, filter.timeframeDays) ?: Int.MIN_VALUE // BR-001: Missing never coerced to 0
            }
            SortOption.CARTS_DESC -> filtered.sortedByDescending { it.cartsCount ?: Int.MIN_VALUE }
            SortOption.RELEVANCE -> filtered.sortedByDescending { it.opportunityScore ?: -1 }
            SortOption.GROWTH_DESC -> filtered.sortedByDescending {
                if (it.growthDataState == DataState.AVAILABLE) it.growth7dPercent ?: Double.NEGATIVE_INFINITY
                else Double.NEGATIVE_INFINITY // BR-001: Missing/insufficient never ranked as 0 above negatives or real values
            }
            SortOption.SCORE_DESC -> filtered.sortedByDescending { it.opportunityScore ?: Int.MIN_VALUE }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.priceMinorUnits ?: Long.MAX_VALUE }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.priceMinorUnits ?: Long.MIN_VALUE }
            SortOption.NEWEST -> filtered.sortedBy { it.listingAgeDays ?: Int.MAX_VALUE }
            SortOption.FRESHNESS -> filtered.sortedBy { it.freshness.state.ordinal }
        }

        return applySimulatedEnvelope(sorted, emptyList())
    }

    override suspend fun getDetail(entityId: String): RepoResult<EntityDetail> {
        simulateLatency(240L)
        val detail = detailsMap[entityId]
            ?: return RepoResult.Error("Không tìm thấy thực thể $entityId.", "Entity $entityId not found.", retryable = false)
        return applySimulatedEnvelope(detail, detail, allowRestricted = false)
    }

    override suspend fun compare(entityIds: List<String>): RepoResult<ComparisonResult> {
        simulateLatency(220L)
        if (!getEntitlement().canCompareAdvanced && entityIds.size > 2) {
            return RepoResult.Restricted(
                reasonVi = "Gói Trial chỉ so sánh tối đa 2 mục. Nâng cấp Paid Seller để so sánh nhiều sản phẩm cùng lúc (lựa chọn của bạn được giữ nguyên).",
                reasonEn = "Trial plan compares up to 2 items. Upgrade to Paid Seller for multi-item comparison (your selection is preserved).",
                requiredPlan = "Paid Seller"
            )
        }
        val items = searchItems.filter { it.entityId in entityIds }
        val markets = items.map { it.marketplace }.distinct()
        if (markets.size > 1 || items.size < 2) {
            return RepoResult.Error(
                "Chỉ có thể so sánh ít nhất 2 sản phẩm thuộc cùng một sàn (BR-003).",
                "Select at least 2 compatible items from the same marketplace (BR-003).",
                retryable = false
            )
        }
        val mp = markets.first()
        val result = ComparisonResult(
            marketplace = mp,
            items = items,
            limitationNoteVi = "Giới hạn chỉ số (${mp.displayName}): Chỉ số hoạt động mua là dữ liệu quan sát/ước tính đặc thù sàn, không phải số đơn bán chính xác và không quy đổi ngang sang sàn khác (BR-003).",
            limitationNoteEn = "Metric limitation (${mp.displayName}): Activity indicators are marketplace-native observed/estimated signals, not exact confirmed orders and not directly equivalent across marketplaces (BR-003)."
        )
        return applySimulatedEnvelope(result, result)
    }

    override suspend fun listSavedViews(): List<SavedView> = savedViews.toList()

    override suspend fun saveView(nameVi: String, nameEn: String, filter: ResearchFilter, isGrid: Boolean): RepoResult<SavedView> {
        simulateLatency(180L)
        val created = SavedView(
            id = "view-${UUID.randomUUID().toString().take(6)}",
            nameVi = nameVi,
            nameEn = nameEn,
            filter = filter,
            isGridView = isGrid,
            updatedAt = "02/12 08:30"
        )
        savedViews.add(0, created)
        return RepoResult.Success(created)
    }

    override suspend fun listTrends(source: TrendSource?): RepoResult<List<EntityDetail.TrendDetail>> {
        simulateLatency(240L)
        val trends = detailsMap.values
            .filterIsInstance<EntityDetail.TrendDetail>()
            .filter { detail ->
                source == null ||
                    detail.source == source ||
                    (detail.newsTrendMeta?.sourceBadges?.contains(source) == true) ||
                    (source == TrendSource.NEWS && detail.newsTrendMeta != null)
            }
        return applySimulatedEnvelope(trends, emptyList())
    }

    // --- Workspace & Saved ---
    override suspend fun listWorkspaces(): List<Workspace> = workspaces.toList()

    override suspend fun getActiveWorkspace(): Workspace =
        workspaces.find { it.id == activeWorkspaceId } ?: workspaces.first()

    override suspend fun switchWorkspace(workspaceId: String): Workspace {
        if (workspaces.any { it.id == workspaceId }) {
            activeWorkspaceId = workspaceId
        }
        return getActiveWorkspace()
    }

    override suspend fun setDemoWorkspaceRole(role: WorkspaceRole): Workspace {
        workspaces = workspaces.map { ws ->
            if (ws.id == activeWorkspaceId) {
                ws.copy(
                    currentUserRole = role,
                    members = ws.members.map { m -> if (m.isCurrentUser) m.copy(role = role) else m }
                )
            } else ws
        }.toMutableList()
        return getActiveWorkspace()
    }

    override suspend fun inviteMember(email: String, role: WorkspaceRole): RepoResult<Workspace> {
        simulateLatency(220L)
        val ws = getActiveWorkspace()
        if (ws.currentUserRole != WorkspaceRole.OWNER && ws.currentUserRole != WorkspaceRole.MANAGER) {
            return RepoResult.Restricted(
                "Vai trò ${ws.currentUserRole.name} không có quyền mời thành viên vào workspace.",
                "Role ${ws.currentUserRole.name} cannot invite members to this workspace.",
                "Owner / Manager"
            )
        }
        val newMember = WorkspaceMember(
            id = "m-${UUID.randomUUID().toString().take(5)}",
            name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
            email = email,
            role = role
        )
        workspaces = workspaces.map {
            if (it.id == ws.id) it.copy(members = it.members + newMember) else it
        }.toMutableList()
        recordActivity("đã mời $email với vai trò ${role.name}", "invited $email as ${role.name}", ws.name)
        return RepoResult.Success(getActiveWorkspace())
    }

    override suspend fun listCollections(workspaceId: String): List<ResearchCollection> {
        return collections
            .filter { !it.isShared || it.workspaceId == workspaceId }
            .map { col ->
                col.copy(itemCount = savedItems.count { col.id in it.collectionIds })
            }
    }

    override suspend fun createCollection(name: String, isShared: Boolean): RepoResult<ResearchCollection> {
        simulateLatency(180L)
        val ws = getActiveWorkspace()
        if (isShared && !getEntitlement().canShareWorkspaceCollections) {
            return RepoResult.Restricted(
                "Bộ sưu tập dùng chung yêu cầu gói Paid Seller. Bạn vẫn có thể tạo bộ sưu tập cá nhân.",
                "Shared workspace collections require Paid Seller. You can still create a personal collection.",
                "Paid Seller"
            )
        }
        if (isShared && ws.currentUserRole == WorkspaceRole.VIEWER) {
            return RepoResult.Restricted(
                "Vai trò Viewer chỉ được xem bộ sưu tập dùng chung.",
                "Viewer role has read-only access to shared collections.",
                "Researcher+"
            )
        }
        val col = ResearchCollection(
            id = "col-${UUID.randomUUID().toString().take(6)}",
            workspaceId = if (isShared) ws.id else null,
            name = name,
            description = if (isShared) "Bộ sưu tập dùng chung trong ${ws.name}" else "Bộ sưu tập cá nhân",
            isShared = isShared,
            itemCount = 0
        )
        collections.add(0, col)
        if (isShared) {
            recordActivity("đã tạo bộ sưu tập dùng chung", "created shared collection", name)
        }
        return RepoResult.Success(col)
    }

    override suspend fun listSavedItems(workspaceId: String): RepoResult<List<SavedResearchItem>> {
        simulateLatency(220L)
        val visible = savedItems.filter { it.workspaceId == null || it.workspaceId == workspaceId }
        return applySimulatedEnvelope(visible, emptyList(), allowRestricted = false)
    }

    private fun saveEntityInternal(entityId: String, note: String, collectionId: String?): SavedResearchItem {
        val existing = savedItems.find { it.entityId == entityId }
        if (existing != null) {
            val updatedCols = if (collectionId != null && collectionId !in existing.collectionIds) {
                existing.collectionIds + collectionId
            } else existing.collectionIds
            val updated = existing.copy(
                note = if (note.isNotBlank()) note else existing.note,
                collectionIds = updatedCols
            )
            savedItems[savedItems.indexOf(existing)] = updated
            return updated
        }
        val card = cards.find { it.entityId == entityId }
        val search = searchItems.find { it.entityId == entityId }
        val detail = detailsMap[entityId]
        val title = card?.title ?: search?.title ?: detail?.title ?: entityId
        val type = card?.entityType ?: search?.entityType ?: detail?.entityType ?: EntityType.PRODUCT
        val mp = card?.marketplace ?: search?.marketplace
        val market = card?.market ?: search?.market ?: "US"
        val productType = card?.productType ?: search?.productType ?: "POD"
        val img = card?.imageRes ?: search?.imageRes ?: detail?.imageRes ?: com.example.R.drawable.img_pod_winter_mug_1796203225001
        val risk = card?.risk ?: search?.risk ?: detail?.risk ?: RiskSignal("NONE", "Chưa có cảnh báo.", "No caution.", "Mock", "02/12")
        val evVi = card?.reasonSummaryVi ?: "Bản chụp bằng chứng lưu lúc 02/12 08:30."
        val evEn = card?.reasonSummaryEn ?: "Evidence snapshot captured at Dec 2 08:30."

        val created = SavedResearchItem(
            id = "saved-${UUID.randomUUID().toString().take(6)}",
            entityId = entityId,
            entityType = type,
            title = title,
            marketplace = mp,
            market = market,
            productType = productType,
            imageRes = img,
            savedAt = "02/12 08:30",
            evidenceSnapshotVi = evVi,
            evidenceSnapshotEn = evEn,
            risk = risk,
            collectionIds = listOfNotNull(collectionId ?: "col-personal-ideas"),
            note = note,
            tags = listOf(productType),
            assigneeName = null,
            status = WorkflowStatus.INBOX,
            workspaceId = activeWorkspaceId
        )
        savedItems.add(0, created)
        return created
    }

    override suspend fun saveEntity(entityId: String, note: String, collectionId: String?): RepoResult<SavedResearchItem> {
        simulateLatency(180L)
        if (networkState == DemoNetworkState.ERROR) {
            return RepoResult.Error("Lỗi mô phỏng khi lưu mục. Ghi chú vẫn được giữ nguyên.", "Simulated error saving item. Note preserved.")
        }
        val item = saveEntityInternal(entityId, note, collectionId)
        recordActivity("đã lưu mục nghiên cứu", "saved research item", item.title)
        return RepoResult.Success(item)
    }

    override suspend fun unsaveItem(savedItemId: String): RepoResult<SavedResearchItem> {
        simulateLatency(160L)
        val item = savedItems.find { it.id == savedItemId }
            ?: return RepoResult.Error("Không tìm thấy mục đã lưu.", "Saved item not found.", retryable = false)
        savedItems.remove(item)
        return RepoResult.Success(item)
    }

    override suspend fun restoreUnsavedItem(item: SavedResearchItem): RepoResult<SavedResearchItem> {
        simulateLatency(140L)
        if (savedItems.none { it.id == item.id }) {
            savedItems.add(0, item)
        }
        return RepoResult.Success(item)
    }

    override suspend fun updateSavedItem(
        savedItemId: String,
        note: String?,
        status: WorkflowStatus?,
        assignee: String?,
        collectionIds: List<String>?
    ): RepoResult<SavedResearchItem> {
        simulateLatency(180L)
        val ws = getActiveWorkspace()
        val idx = savedItems.indexOfFirst { it.id == savedItemId }
        if (idx < 0) return RepoResult.Error("Không tìm thấy mục.", "Item not found.", retryable = false)
        val current = savedItems[idx]

        // AD-7 & FR-041: Enforce workspace role authorization in repository layer
        val isSharedItem = current.collectionIds.any { cid -> collections.find { it.id == cid }?.isShared == true }
        if (isSharedItem && ws.currentUserRole == WorkspaceRole.VIEWER) {
            return RepoResult.Restricted(
                "Vai trò Viewer chỉ được xem mục trong bộ sưu tập dùng chung. Thay đổi của bạn không được ghi.",
                "Viewer role has read-only access on shared workspace items.",
                "Researcher+"
            )
        }
        if (networkState == DemoNetworkState.OFFLINE && isSharedItem) {
            return RepoResult.Offline(
                "Đang ngoại tuyến: Không thể cập nhật mục chia sẻ workspace. Ghi chú của bạn vẫn được giữ.",
                "Offline: Shared workspace edits require reconnection. Your note is preserved."
            )
        }
        if (networkState == DemoNetworkState.ERROR) {
            return RepoResult.Error(
                "Lỗi lưu cập nhật (mô phỏng). Ghi chú và trạng thái đã chọn vẫn được giữ để Thử lại.",
                "Simulated mutation failure. Your note and pending status are kept for Retry."
            )
        }

        val updated = current.copy(
            note = note ?: current.note,
            status = status ?: current.status,
            assigneeName = assignee ?: current.assigneeName,
            collectionIds = collectionIds ?: current.collectionIds
        )
        savedItems[idx] = updated

        if (status != null && status != current.status) {
            recordActivity("đã đổi trạng thái sang ${status.name}", "changed status to ${status.name}", updated.title)
        } else if (note != null && note != current.note) {
            recordActivity("đã cập nhật ghi chú bằng chứng", "updated evidence note", updated.title)
        }
        return RepoResult.Success(updated)
    }

    override suspend fun listActivity(workspaceId: String): List<WorkspaceActivity> =
        activities.filter { it.workspaceId == workspaceId }

    private fun recordActivity(actionVi: String, actionEn: String, targetTitle: String) {
        val ws = workspaces.find { it.id == activeWorkspaceId } ?: workspaces.first()
        val actor = ws.members.find { it.isCurrentUser }?.name ?: "An Nguyễn"
        activities.add(
            0,
            WorkspaceActivity(
                id = "act-${UUID.randomUUID().toString().take(6)}",
                workspaceId = ws.id,
                actorName = actor,
                actionVi = actionVi,
                actionEn = actionEn,
                targetTitle = targetTitle,
                timestamp = "Vừa xong"
            )
        )
    }

    // --- Follow & Alerts ---
    private fun toggleFollowInternal(entityId: String): Boolean {
        val existing = follows.find { it.entityId == entityId }
        if (existing != null) {
            follows.remove(existing)
            return false
        }
        val detail = detailsMap[entityId]
        val card = cards.find { it.entityId == entityId }
        follows.add(
            0,
            FollowItem(
                id = "fol-${UUID.randomUUID().toString().take(6)}",
                entityId = entityId,
                entityType = detail?.entityType ?: card?.entityType ?: EntityType.PRODUCT,
                title = detail?.title ?: card?.title ?: entityId,
                marketplace = card?.marketplace,
                lastSignalVi = "Bắt đầu theo dõi tín hiệu thay đổi mới.",
                lastSignalEn = "Started monitoring for new signal changes.",
                updatedAt = "Vừa xong"
            )
        )
        return true
    }

    override suspend fun listFollows(): List<FollowItem> = follows.toList()

    override suspend fun toggleFollow(entityId: String): RepoResult<Boolean> {
        simulateLatency(160L)
        return RepoResult.Success(toggleFollowInternal(entityId))
    }

    override suspend fun listAlertRules(): List<AlertRule> = alertRules.toList()

    override suspend fun addAlertRule(rule: AlertRule): RepoResult<AlertRule> {
        simulateLatency(180L)
        alertRules.add(0, rule)
        return RepoResult.Success(rule)
    }

    override suspend fun toggleAlertRule(ruleId: String): RepoResult<AlertRule> {
        simulateLatency(140L)
        val idx = alertRules.indexOfFirst { it.id == ruleId }
        if (idx < 0) return RepoResult.Error("Không tìm thấy quy tắc cảnh báo.", "Alert rule not found.")
        val updated = alertRules[idx].copy(enabled = !alertRules[idx].enabled)
        alertRules[idx] = updated
        return RepoResult.Success(updated)
    }

    // --- Inkica Handoff ---
    override suspend fun buildPreview(draft: HandoffDraft): RepoResult<HandoffPreview> {
        simulateLatency(200L)
        val saved = savedItems.find { it.id == draft.itemId || it.entityId == draft.itemId }
        val detail = detailsMap[saved?.entityId ?: draft.itemId]
        val missingVi = mutableListOf<String>()
        val missingEn = mutableListOf<String>()

        if (draft.targetMarket.isBlank()) {
            missingVi.add("Chọn thị trường mục tiêu (VD: US, UK, EU).")
            missingEn.add("Select a target market (e.g., US, UK, EU).")
        }
        if (draft.targetProductType.isBlank()) {
            missingVi.add("Chọn loại sản phẩm POD mục tiêu.")
            missingEn.add("Select a target POD product type.")
        }
        if (draft.note.trim().length < 8) {
            missingVi.add("Thêm ghi chú ngắn về góc thiết kế / lý do chọn (≥ 8 ký tự) để Inkica nhận đủ ngữ cảnh.")
            missingEn.add("Add a short design/research note (≥ 8 chars) so Inkica receives actionable context.")
        }
        val ws = getActiveWorkspace()
        if (ws.currentUserRole == WorkspaceRole.VIEWER) {
            missingVi.add("Vai trò Viewer không thể gửi gói nghiên cứu sang Inkica.")
            missingEn.add("Viewer role cannot send handoff packages to Inkica.")
        }

        val risk = saved?.risk ?: detail?.risk ?: RiskSignal("NONE", "Chưa có cảnh báo.", "No caution.", "Mock", "02/12")
        val preview = HandoffPreview(
            draft = draft,
            evidenceSummaryVi = saved?.evidenceSnapshotVi ?: "Dữ liệu bằng chứng lấy từ bản chụp 02/12 UTC.",
            evidenceSummaryEn = saved?.evidenceSnapshotEn ?: "Evidence package captured from Dec 2 UTC snapshot.",
            risk = risk,
            sourceLinkLabel = "threadica://entity/${saved?.entityId ?: draft.itemId}",
            mediaRefCount = if (draft.includeMediaRefs) 2 else 0,
            missingRequirementsVi = missingVi,
            missingRequirementsEn = missingEn,
            canSend = missingVi.isEmpty()
        )
        return RepoResult.Success(preview)
    }

    override suspend fun sendHandoff(draft: HandoffDraft): RepoResult<HandoffReceipt> {
        simulateLatency(320L)
        if (networkState == DemoNetworkState.ERROR) {
            return RepoResult.Error(
                "Lỗi kết nối mô phỏng đến cổng Inkica. Gói ngữ cảnh vẫn được giữ nguyên.",
                "Simulated Inkica port error. Your handoff draft is preserved."
            )
        }
        val saved = savedItems.find { it.id == draft.itemId || it.entityId == draft.itemId }
        if (saved != null) {
            val idx = savedItems.indexOf(saved)
            savedItems[idx] = saved.copy(status = WorkflowStatus.SENT_TO_INKICA, note = draft.note)
        }
        val receipt = HandoffReceipt(
            receiptId = "INK-DEMO-${UUID.randomUUID().toString().take(6).uppercase()}",
            sentAt = "02/12 08:35 UTC",
            itemTitle = draft.title,
            targetMarket = draft.targetMarket,
            targetProductType = draft.targetProductType
        )
        recordActivity("đã gửi gói nghiên cứu mô phỏng sang Inkica (${receipt.receiptId})", "sent demo handoff package to Inkica (${receipt.receiptId})", draft.title)
        return RepoResult.Success(receipt)
    }

    // --- Admin ---
    override suspend fun listRuns(marketplace: Marketplace?): RepoResult<List<AdminRun>> {
        simulateLatency(220L)
        if (!getEntitlement().canAccessAdmin) {
            return RepoResult.Restricted(
                "Chỉ vai trò Admin mới được truy cập màn hình vận hành thu thập dữ liệu.",
                "Only the Admin role can access collector run operations.",
                "Admin"
            )
        }
        val list = adminRuns.filter { marketplace == null || it.marketplace == marketplace }
        return RepoResult.Success(list)
    }

    override suspend fun listKeywords(marketplace: Marketplace?): RepoResult<List<AdminKeyword>> {
        simulateLatency(200L)
        if (!getEntitlement().canAccessAdmin) {
            return RepoResult.Restricted("Yêu cầu quyền Admin.", "Admin role required.", "Admin")
        }
        val list = adminKeywords.filter { marketplace == null || it.marketplace == marketplace }
        return RepoResult.Success(list)
    }

    override suspend fun updateKeywordState(keywordId: String, state: KeywordLifecycleState): RepoResult<AdminKeyword> {
        simulateLatency(160L)
        if (!getEntitlement().canAccessAdmin) {
            return RepoResult.Restricted("Yêu cầu quyền Admin.", "Admin role required.", "Admin")
        }
        val idx = adminKeywords.indexOfFirst { it.id == keywordId }
        if (idx < 0) return RepoResult.Error("Không tìm thấy từ khóa.", "Keyword not found.")
        val updated = adminKeywords[idx].copy(state = state)
        adminKeywords[idx] = updated
        return RepoResult.Success(updated)
    }

    override suspend fun listDataHealth(): RepoResult<List<DataHealthIssue>> {
        simulateLatency(220L)
        if (!getEntitlement().canAccessAdmin) {
            return RepoResult.Restricted("Yêu cầu quyền Admin.", "Admin role required.", "Admin")
        }
        return RepoResult.Success(dataHealthIssues.toList())
    }
}
