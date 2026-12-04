package com.example.contracts

import androidx.annotation.DrawableRes

enum class AppLanguage { VI, EN }

enum class DisplayCurrency { USD, VND }

enum class DemoRole { TRIAL, PAID, ADMIN }

enum class DemoNetworkState {
    NORMAL,
    LOADING,
    EMPTY,
    PARTIAL,
    STALE,
    RESTRICTED,
    ERROR,
    OFFLINE
}

enum class SourceClass { PUBLISHED, OBSERVED, ESTIMATED, DERIVED }

enum class DataState { AVAILABLE, MISSING, INSUFFICIENT_HISTORY, STALE }

enum class FreshnessState { FRESH, STALE, PARTIAL }

enum class EntityType { PRODUCT, NICHE, TREND, NEWS, SHOP, SEASON }

enum class Marketplace(val displayName: String) {
    ETSY("Etsy"),
    TIKTOK("TikTok Shop"),
    EBAY("eBay"),
    AMAZON("Amazon")
}

enum class BadgeTone { OPPORTUNITY, MOMENTUM, RISK, NEUTRAL }

enum class MetricUnit { COUNT, PERCENT, MONEY, RANK, DAYS, TEXT }

enum class WorkflowStatus { INBOX, RESEARCHING, SHORTLISTED, SENT_TO_INKICA, ARCHIVED }

enum class WorkspaceRole { OWNER, MANAGER, RESEARCHER, VIEWER }

enum class DiscoveryActionType { SAVE, SKIP, NOT_RELEVANT, FOLLOW, UNFOLLOW, SHARE }

enum class ListingFeedMode {
    ALL,
    BEST_SELLING,
    ACCELERATING,
    NEW_LISTING
}

enum class SortOption {
    BEST_SELLING,
    CARTS_DESC,
    RELEVANCE,
    GROWTH_DESC,
    SCORE_DESC,
    PRICE_ASC,
    PRICE_DESC,
    NEWEST,
    FRESHNESS
}

enum class TrendSource { GOOGLE, X, NEWS, SEASON }

enum class AlertChannel { IN_APP, EMAIL, TELEGRAM }

enum class AlertDeliveryStatus { GENERATED, DELIVERED, READ, MUTED, FAILED }

enum class RunStatus { QUEUED, RUNNING, PARTIAL, SUCCESS, FAILED, CANCELLED }

enum class KeywordLifecycleState { SUGGESTION, REVIEW, ACTIVE, PAUSED, OFF }

data class MetricValue(
    val key: String,
    val labelVi: String,
    val labelEn: String,
    val numericValue: Double? = null,
    val minorUnits: Long? = null,
    val textValue: String? = null,
    val unit: MetricUnit = MetricUnit.COUNT,
    val sourceCurrency: String? = null,
    val sourceClass: SourceClass,
    val state: DataState,
    val asOf: String,
    val definitionId: String,
    val definitionVi: String,
    val definitionEn: String,
    val directionPositive: Boolean? = null
)

data class SignalBadge(
    val key: String,
    val textVi: String,
    val textEn: String,
    val tone: BadgeTone,
    val detailVi: String = "",
    val detailEn: String = ""
)

data class FreshnessMeta(
    val asOf: String,
    val state: FreshnessState,
    val noteVi: String? = null,
    val noteEn: String? = null
)

data class RiskSignal(
    val level: String, // "NONE", "CAUTION"
    val summaryVi: String,
    val summaryEn: String,
    val source: String,
    val asOf: String
)

data class NewsTrendCardMeta(
    val keyword: String,
    val hasPodSamples: Boolean = true,
    val podFitLabelVi: String = "Có mẫu POD",
    val podFitLabelEn: String = "POD Samples",
    val sourceBadges: List<TrendSource> = listOf(TrendSource.GOOGLE, TrendSource.X),
    val categoryVi: String,
    val categoryEn: String,
    val googleTrendsUrl: String,
    val fbAdsUrl: String,
    val relatedQueries: List<String>,
    val marketplaceSampleCounts: Map<Marketplace, Int> = emptyMap(),
    val podScore: Int,
    val searchVolumeLabel: String,
    val searchGrowthPercentLabel: String,
    val startedTrendingVi: String,
    val startedTrendingEn: String
)

data class DiscoveryCard(
    val id: String,
    val canonicalId: String,
    val entityType: EntityType,
    val entityId: String,
    val title: String,
    val subtitleVi: String,
    val subtitleEn: String,
    val marketplace: Marketplace?,
    val market: String,
    @DrawableRes val imageRes: Int,
    val imageAlt: String,
    val labels: List<SignalBadge>,
    val metrics: List<MetricValue>,
    val reasonCodes: List<String>,
    val reasonSummaryVi: String,
    val reasonSummaryEn: String,
    val freshness: FreshnessMeta,
    val risk: RiskSignal,
    val productType: String,
    val saved: Boolean = false,
    val followed: Boolean = false,
    val buyerActivity2d: Int? = null,
    val buyerActivity7d: Int? = null,
    val cartsCount: Int? = null,
    val growth7dPercent: Double? = null,
    val listingAgeDays: Int? = null,
    val shopTotalSales: Int? = null,
    val priceMinorUnits: Long? = null,
    val opportunityScore: Int? = null,
    val tags: List<String> = emptyList(),
    val newsTrendMeta: NewsTrendCardMeta? = null,
    val videoUrl: String? = null,
    val videoDurationSec: Int? = null,
    val videoSourceLabel: String? = null
)

data class SearchResultItem(
    val id: String,
    val canonicalId: String,
    val entityType: EntityType,
    val entityId: String,
    val title: String,
    val marketplace: Marketplace,
    val market: String,
    val productType: String,
    val priceMinorUnits: Long?,
    val sourceCurrency: String,
    val buyerActivity7d: Int?,
    val growth7dPercent: Double?,
    val growthDataState: DataState,
    val opportunityScore: Int?,
    val scoringVersion: String,
    val listingAgeDays: Int?,
    val shopId: String,
    val shopName: String,
    val labels: List<SignalBadge>,
    val risk: RiskSignal,
    val freshness: FreshnessMeta,
    @DrawableRes val imageRes: Int,
    val tags: List<String>,
    val saved: Boolean = false,
    val followed: Boolean = false,
    val buyerActivity2d: Int? = null,
    val cartsCount: Int? = null,
    val shopTotalSales: Int? = null,
    val sourceListingId: String = entityId,
    val hasVideo: Boolean = false,
    val videoDurationSec: Int? = null
)

data class ResearchFilter(
    val query: String = "",
    val feedMode: ListingFeedMode = ListingFeedMode.ALL,
    val marketplace: Marketplace? = null, // null = All
    val timeframeDays: Int = 2,
    val productType: String? = null,
    val minPriceUsd: Int? = null,
    val maxPriceUsd: Int? = null,
    val minBuyerActivity: Int? = null,
    val minCarts: Int? = null,
    val maxListingAgeDays: Int? = null,
    val maxShopSales: Int? = null,
    val labelFilter: String? = null, // "rising", "winning", "carts_up", "safe"
    val excludeRisk: Boolean = false,
    val savedOrFollowedOnly: Boolean = false,
    val excludedTerms: String = "",
    val includeMissingValues: Boolean = true,
    val sort: SortOption = SortOption.BEST_SELLING
)

data class SavedView(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val filter: ResearchFilter,
    val isGridView: Boolean,
    val updatedAt: String
)

data class HistoryPoint(
    val dateLabel: String,
    val value: Int?
)

sealed class EntityDetail {
    abstract val entityId: String
    abstract val title: String
    abstract val entityType: EntityType
    abstract val freshness: FreshnessMeta
    abstract val risk: RiskSignal
    @get:DrawableRes abstract val imageRes: Int

    data class ProductDetail(
        override val entityId: String,
        override val title: String,
        val marketplace: Marketplace,
        val market: String,
        val productType: String,
        val sourceListingId: String,
        val shopId: String,
        val shopName: String,
        val metrics: List<MetricValue>,
        val history: List<HistoryPoint>,
        val historyInsufficientReasonVi: String? = null,
        val historyInsufficientReasonEn: String? = null,
        val scoreReasonsVi: List<String>,
        val scoreReasonsEn: List<String>,
        val scoringVersion: String,
        val labels: List<SignalBadge>,
        val tags: List<String>,
        val similarItemIds: List<String>,
        override val freshness: FreshnessMeta,
        override val risk: RiskSignal,
        @DrawableRes override val imageRes: Int
    ) : EntityDetail() {
        override val entityType: EntityType = EntityType.PRODUCT
    }

    data class NicheDetail(
        override val entityId: String,
        override val title: String,
        val market: String,
        val marketplace: Marketplace?,
        val demandMetrics: List<MetricValue>,
        val competitionSummaryVi: String,
        val competitionSummaryEn: String,
        val smallShopSignalVi: String,
        val smallShopSignalEn: String,
        val seasonalityVi: String,
        val seasonalityEn: String,
        val verdictVi: String,
        val verdictEn: String,
        val scoringVersion: String,
        val suggestedTags: List<String>,
        val relatedProductIds: List<String>,
        override val freshness: FreshnessMeta,
        override val risk: RiskSignal,
        @DrawableRes override val imageRes: Int
    ) : EntityDetail() {
        override val entityType: EntityType = EntityType.NICHE
    }

    data class ShopDetail(
        override val entityId: String,
        override val title: String,
        val marketplace: Marketplace,
        val market: String,
        val observedListingCount: Int,
        val metrics: List<MetricValue>,
        val caveatVi: String,
        val caveatEn: String,
        val observedProductIds: List<String>,
        override val freshness: FreshnessMeta,
        override val risk: RiskSignal,
        @DrawableRes override val imageRes: Int
    ) : EntityDetail() {
        override val entityType: EntityType = EntityType.SHOP
    }

    data class TrendDetail(
        override val entityId: String,
        override val title: String,
        val source: TrendSource,
        val sourceAttribution: String,
        val region: String,
        val detectedAt: String,
        val podFitVi: String,
        val podFitEn: String,
        val relatedTerms: List<String>,
        val marketMatchSummaryVi: String,
        val marketMatchSummaryEn: String,
        val linkedEntityIds: List<String>,
        val metrics: List<MetricValue>,
        override val freshness: FreshnessMeta,
        override val risk: RiskSignal,
        @DrawableRes override val imageRes: Int,
        val newsTrendMeta: NewsTrendCardMeta? = null,
        val videoUrl: String? = null,
        val videoDurationSec: Int? = null,
        val videoSourceLabel: String? = null
    ) : EntityDetail() {
        override val entityType: EntityType = EntityType.TREND
    }
}

data class ResearchCollection(
    val id: String,
    val workspaceId: String?, // null = personal
    val name: String,
    val description: String,
    val isShared: Boolean,
    val itemCount: Int
)

data class SavedResearchItem(
    val id: String,
    val entityId: String,
    val entityType: EntityType,
    val title: String,
    val marketplace: Marketplace?,
    val market: String,
    val productType: String,
    @DrawableRes val imageRes: Int,
    val savedAt: String,
    val evidenceSnapshotVi: String,
    val evidenceSnapshotEn: String,
    val risk: RiskSignal,
    val collectionIds: List<String>,
    val note: String,
    val tags: List<String>,
    val assigneeName: String?,
    val status: WorkflowStatus,
    val workspaceId: String?
)

data class WorkspaceMember(
    val id: String,
    val name: String,
    val email: String,
    val role: WorkspaceRole,
    val isCurrentUser: Boolean = false
)

data class WorkspaceActivity(
    val id: String,
    val workspaceId: String,
    val actorName: String,
    val actionVi: String,
    val actionEn: String,
    val targetTitle: String,
    val timestamp: String
)

data class Workspace(
    val id: String,
    val name: String,
    val market: String,
    val planLabel: String,
    val currentUserRole: WorkspaceRole,
    val members: List<WorkspaceMember>
)

data class FollowItem(
    val id: String,
    val entityId: String,
    val entityType: EntityType,
    val title: String,
    val marketplace: Marketplace?,
    val lastSignalVi: String,
    val lastSignalEn: String,
    val updatedAt: String
)

data class AlertRule(
    val id: String,
    val targetTitle: String,
    val signalType: String,
    val thresholdLabel: String,
    val channel: AlertChannel,
    val frequency: String,
    val quietHours: String,
    val isWorkspaceScope: Boolean,
    val enabled: Boolean,
    val lastDeliveryStatus: AlertDeliveryStatus
)

data class HandoffDraft(
    val itemId: String,
    val title: String,
    val targetMarket: String,
    val targetProductType: String,
    val note: String,
    val includeMediaRefs: Boolean = true,
    val includeSourceLinks: Boolean = true
)

data class HandoffPreview(
    val draft: HandoffDraft,
    val evidenceSummaryVi: String,
    val evidenceSummaryEn: String,
    val risk: RiskSignal,
    val sourceLinkLabel: String,
    val mediaRefCount: Int,
    val missingRequirementsVi: List<String>,
    val missingRequirementsEn: List<String>,
    val canSend: Boolean
)

data class HandoffReceipt(
    val receiptId: String,
    val sentAt: String,
    val itemTitle: String,
    val targetMarket: String,
    val targetProductType: String,
    val payloadVersion: String = "v1-demo"
)

data class RunStage(
    val name: String,
    val status: RunStatus,
    val processedCount: Int,
    val errorCount: Int,
    val noteVi: String,
    val noteEn: String
)

data class AdminRun(
    val id: String,
    val marketplace: Marketplace,
    val status: RunStatus,
    val startedAt: String,
    val lastUsableSnapshot: String,
    val summaryVi: String,
    val summaryEn: String,
    val stages: List<RunStage>
)

data class AdminKeyword(
    val id: String,
    val keyword: String,
    val marketplace: Marketplace,
    val market: String,
    val state: KeywordLifecycleState,
    val schedule: String,
    val lastRunAt: String
)

data class DataHealthIssue(
    val id: String,
    val marketplace: Marketplace,
    val category: String, // "missing_field", "anomalous_delta", "duplicate", "rate_limit"
    val affectedCount: Int,
    val summaryVi: String,
    val summaryEn: String,
    val asOf: String,
    val severity: BadgeTone
)

data class EntitlementPolicy(
    val role: DemoRole,
    val planNameVi: String,
    val planNameEn: String,
    val canCompareAdvanced: Boolean,
    val canExport: Boolean,
    val canShareWorkspaceCollections: Boolean,
    val canAccessAdmin: Boolean,
    val dailyResearchQuotaUsed: Int,
    val dailyResearchQuotaLimit: Int,
    val quotaResetLabel: String
)

data class OnboardingPreferences(
    val completed: Boolean = false,
    val language: AppLanguage = AppLanguage.VI,
    val targetMarkets: Set<String> = setOf("US"),
    val marketplaces: Set<Marketplace> = setOf(Marketplace.ETSY, Marketplace.TIKTOK),
    val productTypes: Set<String> = setOf("Sweatshirt", "T-Shirt", "Mug"),
    val goal: String = "find_niches",
    val riskPosture: String = "cautious"
)

data class ActionReceipt(
    val actionId: String,
    val actionType: DiscoveryActionType,
    val cardId: String,
    val messageVi: String,
    val messageEn: String,
    val undoable: Boolean
)

data class ComparisonResult(
    val marketplace: Marketplace,
    val items: List<SearchResultItem>,
    val limitationNoteVi: String,
    val limitationNoteEn: String
)

sealed class RepoResult<out T> {
    data class Success<T>(val data: T, val partialBannerVi: String? = null, val partialBannerEn: String? = null, val isStale: Boolean = false) : RepoResult<T>()
    data class Restricted(val reasonVi: String, val reasonEn: String, val requiredPlan: String) : RepoResult<Nothing>()
    data class Offline(val cachedHintVi: String, val cachedHintEn: String) : RepoResult<Nothing>()
    data class Error(val messageVi: String, val messageEn: String, val retryable: Boolean = true) : RepoResult<Nothing>()
}
