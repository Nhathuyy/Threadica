package com.example.services.mock

import com.example.R
import com.example.contracts.AdminKeyword
import com.example.contracts.AdminRun
import com.example.contracts.AlertChannel
import com.example.contracts.AlertDeliveryStatus
import com.example.contracts.AlertRule
import com.example.contracts.BadgeTone
import com.example.contracts.DataHealthIssue
import com.example.contracts.DataState
import com.example.contracts.DiscoveryCard
import com.example.contracts.EntityDetail
import com.example.contracts.EntityType
import com.example.contracts.FollowItem
import com.example.contracts.FreshnessMeta
import com.example.contracts.FreshnessState
import com.example.contracts.HistoryPoint
import com.example.contracts.KeywordLifecycleState
import com.example.contracts.Marketplace
import com.example.contracts.MetricUnit
import com.example.contracts.MetricValue
import com.example.contracts.ResearchCollection
import com.example.contracts.ResearchFilter
import com.example.contracts.RiskSignal
import com.example.contracts.RunStage
import com.example.contracts.RunStatus
import com.example.contracts.SavedResearchItem
import com.example.contracts.SavedView
import com.example.contracts.SearchResultItem
import com.example.contracts.SignalBadge
import com.example.contracts.SortOption
import com.example.contracts.SourceClass
import com.example.contracts.TrendSource
import com.example.contracts.WorkflowStatus
import com.example.contracts.Workspace
import com.example.contracts.WorkspaceActivity
import com.example.contracts.WorkspaceMember
import com.example.contracts.WorkspaceRole

object MockFixtures {

    private val riskNone = RiskSignal(
        level = "NONE",
        summaryVi = "Chưa ghi nhận tín hiệu nhãn hiệu nổi bật — vẫn cần tự kiểm tra trước khi đăng bán.",
        summaryEn = "No notable trademark signal observed — still verify independently before publishing.",
        source = "USPTO / EUIPO watch (mock)",
        asOf = "02/12 08:15 UTC"
    )

    private val riskCautionAirline = RiskSignal(
        level = "CAUTION",
        summaryVi = "Có tín hiệu nhãn hiệu liên quan cụm từ hàng không/hãng bay — hãy tự kiểm tra trước khi sử dụng. Đây không phải kết luận pháp lý.",
        summaryEn = "Trademark caution observed on airline-adjacent phrases — verify independently before use. Not a legal verdict.",
        source = "USPTO class 25 watch (mock)",
        asOf = "02/12 07:40 UTC"
    )

    private val riskCautionWinter = RiskSignal(
        level = "CAUTION",
        summaryVi = "Cụm từ lễ hội có thể trùng thương hiệu địa phương — kiểm tra lại tiêu đề và tag.",
        summaryEn = "Seasonal phrasing may overlap local marks — double-check listing title and tags.",
        source = "Keyword caution heuristics",
        asOf = "01/12 22:00 UTC"
    )

    fun initialDiscoveryCards(): List<DiscoveryCard> {
        val newsCards = MockExtraFixtures.extraNewsTrendCards()
        val extraMarketCards = MockExtraFixtures.extraMarketplaceCards()
        val coreCards = listOf(
        DiscoveryCard(
            id = "disc-01",
            canonicalId = "canon-niche-winter-cabin",
            entityType = EntityType.NICHE,
            entityId = "niche-winter-cabin-mug",
            title = "Nordic Winter Cabin Ceramic Mug",
            subtitleVi = "Ngách quà tặng mùa đông đang tăng lượt mua tại Mỹ",
            subtitleEn = "Seasonal winter giftware niche rising in US market",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            imageAlt = "Speckled ceramic mug with Nordic winter cabin illustration",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY, "Tăng trưởng 7 ngày +42% từ 4 bản chụp hợp lệ", "7d growth +42% across 4 valid snapshots"),
                SignalBadge("season", "Mùa Q4", "Q4 Peak", BadgeTone.MOMENTUM, "Nhu cầu tìm kiếm đạt đỉnh tháng 11–12", "Search demand peaks Nov–Dec")
            ),
            metrics = listOf(
                MetricValue(
                    key = "buyer_activity_7d",
                    labelVi = "Người mua 7 ngày",
                    labelEn = "7d Buyer Activity",
                    numericValue = 184.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.OBSERVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 08:10",
                    definitionId = "etsy_buyer_7d_v2",
                    definitionVi = "Tổng tín hiệu giỏ hàng & đánh giá mới quan sát trên nhóm listing mẫu Etsy trong 7 ngày.",
                    definitionEn = "Observed cart & fresh review signals across sampled Etsy listings over 7 days.",
                    directionPositive = true
                ),
                MetricValue(
                    key = "growth_7d",
                    labelVi = "Tăng trưởng 7N",
                    labelEn = "7d Growth",
                    numericValue = 42.0,
                    unit = MetricUnit.PERCENT,
                    sourceClass = SourceClass.DERIVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 08:10",
                    definitionId = "delta_7d_v3",
                    definitionVi = "Tính từ 4 bản chụp liên tiếp (25/11 → 02/12).",
                    definitionEn = "Computed from 4 sequential snapshots (Nov 25 → Dec 2).",
                    directionPositive = true
                ),
                MetricValue(
                    key = "median_price",
                    labelVi = "Giá trung vị",
                    labelEn = "Median Price",
                    minorUnits = 2295,
                    unit = MetricUnit.MONEY,
                    sourceCurrency = "USD",
                    sourceClass = SourceClass.PUBLISHED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 08:10",
                    definitionId = "price_median_v1",
                    definitionVi = "Giá niêm yết công bố của các listing hoạt động trong ngách.",
                    definitionEn = "Published listing price median across active niche items."
                )
            ),
            reasonCodes = listOf("SEASONAL_MOMENTUM", "SMALL_SHOP_WINS", "HIGH_POD_FIT"),
            reasonSummaryVi = "Đang lên vì người mua 7 ngày tăng +42% và 6/10 shop bán chạy có dưới 300 đơn; dữ liệu tới 02/12.",
            reasonSummaryEn = "Rising as 7d buyer activity grew +42% and 6/10 active shops have under 300 sales; as of Dec 2.",
            freshness = FreshnessMeta("02/12 08:10 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Mug",
            buyerActivity2d = 58,
            buyerActivity7d = 184,
            cartsCount = 76,
            growth7dPercent = 42.0,
            listingAgeDays = 31,
            shopTotalSales = 285,
            priceMinorUnits = 2295,
            opportunityScore = 91,
            tags = listOf("winter cabin", "ceramic mug", "christmas gift", "cozy")
        ),
        DiscoveryCard(
            id = "disc-02",
            canonicalId = "canon-prod-fa-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-fa-01",
            title = "Embroidered Cabin Crew Compass Crewneck Sweatshirt",
            subtitleVi = "Listing mới 19 ngày trên Etsy có tín hiệu mua lặp lại",
            subtitleEn = "19-day-old Etsy listing with steady buyer velocity",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            imageAlt = "Heather cream crewneck sweatshirt with aviation compass emblem",
            labels = listOf(
                SignalBadge("winning", "Tín hiệu tốt", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("new_listing", "Listing mới", "Fresh Listing", BadgeTone.MOMENTUM)
            ),
            metrics = listOf(
                MetricValue(
                    key = "buyer_activity_7d",
                    labelVi = "Hoạt động mua 7N",
                    labelEn = "7d Activity",
                    numericValue = 96.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.OBSERVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 07:50",
                    definitionId = "etsy_buyer_7d_v2",
                    definitionVi = "Số tín hiệu quan tâm & mua quan sát trong 7 ngày trên Etsy (không đồng nhất với đơn hàng TikTok/Amazon).",
                    definitionEn = "Observed Etsy buyer/cart signals in 7 days (not directly comparable to Amazon/TikTok orders).",
                    directionPositive = true
                ),
                MetricValue(
                    key = "growth_7d",
                    labelVi = "Tăng trưởng 7N",
                    labelEn = "7d Growth",
                    numericValue = 68.0,
                    unit = MetricUnit.PERCENT,
                    sourceClass = SourceClass.DERIVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 07:50",
                    definitionId = "delta_7d_v3",
                    definitionVi = "So sánh 2 bản chụp cách nhau 7 ngày (score_v2.4).",
                    definitionEn = "Compared across 2 eligible snapshots 7 days apart (score_v2.4).",
                    directionPositive = true
                ),
                MetricValue(
                    key = "price",
                    labelVi = "Giá bán",
                    labelEn = "Price",
                    minorUnits = 4200,
                    unit = MetricUnit.MONEY,
                    sourceCurrency = "USD",
                    sourceClass = SourceClass.PUBLISHED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 07:50",
                    definitionId = "listing_price",
                    definitionVi = "Giá niêm yết cơ bản (size M, chưa tính phí ship).",
                    definitionEn = "Published base listing price (size M, excluding shipping)."
                )
            ),
            reasonCodes = listOf("RECENT_LISTING_TRACTION", "HIGH_MARGIN_APPAREL", "EMBROIDERY_TREND"),
            reasonSummaryVi = "Listing tạo 19 ngày trước nhưng đã có 96 tín hiệu mua/7N, biên lợi nhuận áo nỉ thêu cao.",
            reasonSummaryEn = "Created 19 days ago with 96 observed 7d buyer signals; strong embroidered sweatshirt margin.",
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.PARTIAL, "Etsy run #482 bị giới hạn tỷ lệ ở nhánh tags phụ; dữ liệu sản phẩm vẫn hợp lệ.", "Etsy run #482 hit partial rate limit on secondary tags; listing metrics remain valid."),
            risk = riskNone,
            productType = "Sweatshirt",
            buyerActivity2d = 31,
            buyerActivity7d = 96,
            cartsCount = 42,
            growth7dPercent = 68.0,
            listingAgeDays = 19,
            shopTotalSales = 1840,
            priceMinorUnits = 4200,
            opportunityScore = 88,
            tags = listOf("flight attendant", "cabin crew gift", "embroidered sweatshirt", "embroidery"),
            videoDurationSec = 14,
            videoSourceLabel = "Etsy Video"
        ),
        DiscoveryCard(
            id = "disc-03",
            canonicalId = "canon-prod-botanical-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-tiktok-bot-01",
            title = "Sage Organic Botanical Fern Minimalist Tee",
            subtitleVi = "Áo thun in lụa phong cách thiên nhiên tối giản trên TikTok Shop",
            subtitleEn = "Minimalist botanical screen-print tee gaining TikTok Shop clips",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            imageAlt = "Sage green cotton t-shirt with minimalist botanical line art",
            labels = listOf(
                SignalBadge("insufficient", "Chưa đủ lịch sử", "New Snapshot", BadgeTone.NEUTRAL),
                SignalBadge("pod_fit", "Phù hợp DTG", "DTG Fit", BadgeTone.OPPORTUNITY)
            ),
            metrics = listOf(
                MetricValue(
                    key = "tiktok_est_units",
                    labelVi = "Ước tính bán 7N",
                    labelEn = "Est. 7d Units",
                    numericValue = 135.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.ESTIMATED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 06:30",
                    definitionId = "tiktok_est_7d_v1",
                    definitionVi = "Sản lượng ước tính từ biến động tổng đơn hiển thị trên TikTok Shop (chỉ dùng so sánh nội bộ TikTok).",
                    definitionEn = "Estimated volume from TikTok Shop displayed sold delta (compare within TikTok only)."
                ),
                MetricValue(
                    key = "growth_7d",
                    labelVi = "Tăng trưởng 7N",
                    labelEn = "7d Growth",
                    numericValue = null,
                    unit = MetricUnit.PERCENT,
                    sourceClass = SourceClass.DERIVED,
                    state = DataState.INSUFFICIENT_HISTORY,
                    asOf = "02/12 06:30",
                    definitionId = "delta_7d_v3",
                    definitionVi = "Chưa đủ 2 lần chụp hợp lệ để tính tăng trưởng (hiện có 1 bản chụp).",
                    definitionEn = "Insufficient history: needs at least 2 valid snapshots (currently 1)."
                ),
                MetricValue(
                    key = "price",
                    labelVi = "Giá niêm yết",
                    labelEn = "List Price",
                    minorUnits = 2499,
                    unit = MetricUnit.MONEY,
                    sourceCurrency = "USD",
                    sourceClass = SourceClass.PUBLISHED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 06:30",
                    definitionId = "listing_price",
                    definitionVi = "Giá hiển thị công khai trên TikTok Shop US.",
                    definitionEn = "Published US TikTok Shop price."
                )
            ),
            reasonCodes = listOf("CREATOR_VIDEO_SPIKE", "SINGLE_COLOR_PRINT"),
            reasonSummaryVi = "Tăng đột biến video affiliate trong 48 giờ; in 1 màu kem dễ sản xuất POD. Chưa đủ 2 lần chụp cho % tăng trưởng.",
            reasonSummaryEn = "Creator affiliate clips rose in last 48h; single-ink print fits POD cleanly. Growth awaits 2nd snapshot.",
            freshness = FreshnessMeta("02/12 06:30 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "T-Shirt",
            buyerActivity2d = 46,
            buyerActivity7d = 135,
            cartsCount = 54,
            growth7dPercent = null,
            listingAgeDays = 11,
            shopTotalSales = 910,
            priceMinorUnits = 2499,
            opportunityScore = 84,
            tags = listOf("botanical", "fern tee", "minimalist", "nature gift"),
            videoDurationSec = 15,
            videoSourceLabel = "TikTok Clip"
        ),
        DiscoveryCard(
            id = "disc-04",
            canonicalId = "canon-trend-pet-retro",
            entityType = EntityType.TREND,
            entityId = "trend-retro-pet-70s",
            title = "Retro 70s Sunset Pet Portrait Tote & Tee",
            subtitleVi = "Xu hướng tìm kiếm Google & X cho quà cá nhân hóa thú cưng",
            subtitleEn = "Google & X search trend for personalized retro pet gifts",
            marketplace = null,
            market = "US / UK",
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            imageAlt = "Canvas tote bag with retro 70s golden retriever sunset illustration",
            labels = listOf(
                SignalBadge("trend_up", "Xu hướng Google", "Google Rising", BadgeTone.MOMENTUM),
                SignalBadge("evergreen", "Quanh năm", "Evergreen", BadgeTone.OPPORTUNITY)
            ),
            metrics = listOf(
                MetricValue(
                    key = "search_index",
                    labelVi = "Chỉ số tìm kiếm",
                    labelEn = "Search Index",
                    numericValue = 84.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.OBSERVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 05:00",
                    definitionId = "google_interest_v1",
                    definitionVi = "Chỉ số quan tâm tương đối (0–100) từ Google Trends US.",
                    definitionEn = "Relative interest index (0–100) observed from Google Trends US.",
                    directionPositive = true
                ),
                MetricValue(
                    key = "matched_listings",
                    labelVi = "Listing liên quan",
                    labelEn = "Matched Items",
                    numericValue = 28.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.DERIVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 05:00",
                    definitionId = "market_match_v1",
                    definitionVi = "Số sản phẩm POD khớp cụm từ khóa trên Etsy & Amazon.",
                    definitionEn = "POD listings matched across Etsy & Amazon."
                ),
                MetricValue(
                    key = "avg_margin",
                    labelVi = "Giá trung bình",
                    labelEn = "Avg Price",
                    minorUnits = 1950,
                    unit = MetricUnit.MONEY,
                    sourceCurrency = "USD",
                    sourceClass = SourceClass.ESTIMATED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 05:00",
                    definitionId = "avg_tote_price",
                    definitionVi = "Ước tính giá bán túi vải canvas in 2 mặt.",
                    definitionEn = "Estimated canvas tote selling price."
                )
            ),
            reasonCodes = listOf("GOOGLE_TRENDS_BREAKOUT", "PERSONALIZATION_UPSELL"),
            reasonSummaryVi = "Tín hiệu tìm kiếm từ Google US tăng mạnh cho túi tote thú cưng phong cách thập niên 70; dễ cá nhân hóa tên pet.",
            reasonSummaryEn = "US Google search interest climbing for 70s-style pet portrait totes; easy name personalization.",
            freshness = FreshnessMeta("02/12 05:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Tote Bag",
            buyerActivity2d = 22,
            buyerActivity7d = 78,
            cartsCount = 34,
            growth7dPercent = 56.0,
            listingAgeDays = 18,
            shopTotalSales = 620,
            priceMinorUnits = 1950,
            opportunityScore = 85,
            tags = listOf("golden retriever", "retro 70s", "dog mom", "tote bag")
        ),
        DiscoveryCard(
            id = "disc-05",
            canonicalId = "canon-shop-skyline",
            entityType = EntityType.SHOP,
            entityId = "shop-skyline-stitch",
            title = "SkylineStitchStudio (Etsy Shop)",
            subtitleVi = "Shop nhỏ tăng trưởng nhanh tập trung quà tặng ngành hàng không",
            subtitleEn = "Fast-growing small Etsy shop focused on aviation gifts",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            imageAlt = "Aviation embroidered sweatshirt from SkylineStitchStudio",
            labels = listOf(
                SignalBadge("small_shop", "Shop nhỏ thắng lớn", "Small Shop Signal", BadgeTone.OPPORTUNITY),
                SignalBadge("caution", "Cần soát nhãn hiệu", "Trademark Caution", BadgeTone.RISK)
            ),
            metrics = listOf(
                MetricValue(
                    key = "observed_listings",
                    labelVi = "Listing quan sát",
                    labelEn = "Observed Listings",
                    numericValue = 18.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.OBSERVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 07:45",
                    definitionId = "shop_obs_count",
                    definitionVi = "Số listing Threadica thu thập được — không nhất thiết là toàn bộ danh mục cửa hàng.",
                    definitionEn = "Listings observed by Threadica — not necessarily the shop's full catalog."
                ),
                MetricValue(
                    key = "shop_reviews_30d",
                    labelVi = "Đánh giá 30N",
                    labelEn = "30d Reviews",
                    numericValue = 54.0,
                    unit = MetricUnit.COUNT,
                    sourceClass = SourceClass.OBSERVED,
                    state = DataState.AVAILABLE,
                    asOf = "02/12 07:45",
                    definitionId = "shop_rev_30d",
                    definitionVi = "Số đánh giá mới quan sát được trong 30 ngày.",
                    definitionEn = "New shop reviews observed in the last 30 days.",
                    directionPositive = true
                ),
                MetricValue(
                    key = "conversion_proxy",
                    labelVi = "Tỷ lệ lặp đơn",
                    labelEn = "Repeat Signal",
                    numericValue = null,
                    unit = MetricUnit.PERCENT,
                    sourceClass = SourceClass.ESTIMATED,
                    state = DataState.MISSING,
                    asOf = "02/12 07:45",
                    definitionId = "repeat_proxy_v1",
                    definitionVi = "Chưa có dữ liệu từ nguồn cho chỉ số này.",
                    definitionEn = "Not available from source for this shop."
                )
            ),
            reasonCodes = listOf("CONCENTRATED_NICHE_SHOP", "HIGH_REVIEW_VELOCITY"),
            reasonSummaryVi = "18 listing quan sát đạt 54 đánh giá/30N trong ngách tiếp viên hàng không. Lưu ý một số tiêu đề có tín hiệu nhãn hiệu.",
            reasonSummaryEn = "18 observed listings generated 54 reviews in 30d in flight crew gifts. Note trademark caution on select titles.",
            freshness = FreshnessMeta("02/12 07:45 UTC", FreshnessState.STALE, "Một phần lịch sử shop lấy từ bản chụp 29/11.", "Part of shop history is from Nov 29 snapshot."),
            risk = riskCautionAirline,
            productType = "Sweatshirt",
            buyerActivity2d = 29,
            buyerActivity7d = 92,
            cartsCount = 38,
            growth7dPercent = 41.0,
            listingAgeDays = 44,
            shopTotalSales = 1840,
            priceMinorUnits = 3915,
            opportunityScore = 80,
            tags = listOf("flight attendant", "airline", "aviation shop")
        ),
        DiscoveryCard(
            id = "disc-06",
            canonicalId = "canon-prod-cc-dogmom",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-cc-01",
            title = "Comfort Colors Dog Mom Vintage Washed Golden Retriever Tee",
            subtitleVi = "Phôi Comfort Colors 1717 bán chạy top ngách Dog Mom",
            subtitleEn = "Top-selling Comfort Colors 1717 tee in Dog Mom niche",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_dog_mom_tee_1796303507971,
            imageAlt = "Vintage washed dog mom graphic tee",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Sold", 52.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:15", "etsy_buyer_2d", "Quan sát tín hiệu mua 2 ngày trên Etsy.", "Observed Etsy 2d buyer signals.", true),
                MetricValue("carts", "Giỏ hàng", "Carts", 68.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:15", "etsy_carts", "Số lượt thêm giỏ đang giữ.", "Active buyer carts.", true),
                MetricValue("price", "Giá bán", "Price", null, 2890, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:15", "listing_price", "Giá niêm yết.", "Published price.")
            ),
            reasonCodes = listOf("COMFORT_COLORS_TREND", "HIGH_CART_VELOCITY", "SMALL_SHOP_WINS"),
            reasonSummaryVi = "52 tín hiệu mua/2 ngày & 68 giỏ hàng; listing mới 9 ngày từ shop 1,190 sales.",
            reasonSummaryEn = "52 2d buyer signals & 68 active carts on a 9-day-old listing (1,190 shop sales).",
            freshness = FreshnessMeta("02/12 08:15 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Comfort Colors",
            buyerActivity2d = 52,
            buyerActivity7d = 162,
            cartsCount = 68,
            growth7dPercent = 64.0,
            listingAgeDays = 9,
            shopTotalSales = 1190,
            priceMinorUnits = 2890,
            opportunityScore = 93,
            tags = listOf("dog mom", "comfort colors", "golden retriever", "vintage washed tee")
        ),
        DiscoveryCard(
            id = "disc-07",
            canonicalId = "canon-prod-orn-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-orn-01",
            title = "First Christmas Cabin Ceramic Ornament Personalized Family",
            subtitleVi = "Ornament gốm cá nhân hóa dẫn đầu doanh số mùa Q4",
            subtitleEn = "Q4 bestselling personalized family ceramic ornament",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_christmas_ornament_1796303511698,
            imageAlt = "Personalized cabin ceramic Christmas ornament",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("season", "Bán chạy Q4", "Q4 Hit", BadgeTone.MOMENTUM)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Sold", 74.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:20", "etsy_buyer_2d", "Quan sát tín hiệu mua 2 ngày.", "Observed 2d buyer signals.", true),
                MetricValue("carts", "Giỏ hàng", "Carts", 91.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:20", "etsy_carts", "Số giỏ đang giữ.", "Active carts.", true),
                MetricValue("price", "Giá bán", "Price", null, 1690, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:20", "listing_price", "Giá niêm yết.", "Published price.")
            ),
            reasonCodes = listOf("Q4_BESTSELLER", "HIGH_CART_VOLUME", "PERSONALIZED_KEEPSAKE"),
            reasonSummaryVi = "Dẫn đầu bán chạy 2 ngày (74 lượt) & 91 giỏ hàng; shop nhỏ 1,480 đơn.",
            reasonSummaryEn = "Top 2d velocity (74 signals) and 91 active carts from a 1,480-sale shop.",
            freshness = FreshnessMeta("02/12 08:20 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Ornament",
            buyerActivity2d = 74,
            buyerActivity7d = 214,
            cartsCount = 91,
            growth7dPercent = 78.0,
            listingAgeDays = 12,
            shopTotalSales = 1480,
            priceMinorUnits = 1690,
            opportunityScore = 95,
            tags = listOf("christmas ornament", "winter cabin", "family keepsake")
        ),
        DiscoveryCard(
            id = "disc-08",
            canonicalId = "canon-prod-emb-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-emb-01",
            title = "Custom Pet Portrait Embroidered Crewneck Minimal Line Art",
            subtitleVi = "Hàng thêu chân dung thú cưng biên lợi nhuận cao ($54)",
            subtitleEn = "High-margin embroidered pet portrait crewneck ($54)",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            imageAlt = "Minimal line art pet portrait embroidered sweatshirt",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("embroidery", "Hàng thêu", "Embroidery", BadgeTone.MOMENTUM)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Sold", 38.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:05", "etsy_buyer_2d", "Quan sát 2 ngày.", "Observed 2d.", true),
                MetricValue("carts", "Giỏ hàng", "Carts", 49.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:05", "etsy_carts", "Giỏ hàng.", "Carts.", true),
                MetricValue("price", "Giá bán", "Price", null, 5400, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:05", "listing_price", "Giá niêm yết.", "Published price.")
            ),
            reasonCodes = listOf("EMBROIDERY_MARGIN", "SMALL_SHOP_WINS"),
            reasonSummaryVi = "Shop nhỏ 740 sales đạt 38 bán/2N & 49 giỏ hàng; giá bán $54 tối ưu lợi nhuận.",
            reasonSummaryEn = "740-sale shop achieving 38 2d signals & 49 carts at a $54 premium price.",
            freshness = FreshnessMeta("02/12 08:05 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Embroidery",
            buyerActivity2d = 38,
            buyerActivity7d = 118,
            cartsCount = 49,
            growth7dPercent = 47.0,
            listingAgeDays = 14,
            shopTotalSales = 740,
            priceMinorUnits = 5400,
            opportunityScore = 89,
            tags = listOf("embroidered sweatshirt", "pet portrait", "dog mom", "embroidery")
        ),
        DiscoveryCard(
            id = "disc-09",
            canonicalId = "canon-prod-plaque-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-plaque-01",
            title = "Custom Pet Memorial Night Light Acrylic Plaque",
            subtitleVi = "Plaque mica đèn ngủ tưởng niệm thú cưng tăng trưởng +61%",
            subtitleEn = "Personalized acrylic pet memorial plaque growing +61%",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            imageAlt = "Acrylic plaque LED night light for pet memorial",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Sold", 39.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:12", "etsy_buyer_2d", "Quan sát 2 ngày.", "Observed 2d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 61.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:12", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true),
                MetricValue("price", "Giá bán", "Price", null, 3450, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:12", "listing_price", "Giá niêm yết.", "Published price.")
            ),
            reasonCodes = listOf("PLAQUE_NICHE_GROWTH", "SMALL_SHOP_420"),
            reasonSummaryVi = "Listing 13 ngày từ shop 420 sales đạt 47 giỏ hàng và +61% tăng trưởng.",
            reasonSummaryEn = "13-day-old listing from a 420-sale shop with 47 carts and +61% growth.",
            freshness = FreshnessMeta("02/12 08:12 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Plaque",
            buyerActivity2d = 39,
            buyerActivity7d = 109,
            cartsCount = 47,
            growth7dPercent = 61.0,
            listingAgeDays = 13,
            shopTotalSales = 420,
            priceMinorUnits = 3450,
            opportunityScore = 90,
            tags = listOf("acrylic plaque", "pet memorial", "night light", "personalized")
        ),
        DiscoveryCard(
            id = "disc-10",
            canonicalId = "canon-prod-hat-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-tiktok-hat-01",
            title = "Embroidered Dog Mom Washed Dad Hat Cap",
            subtitleVi = "Mũ thêu Dog Mom mới đăng 8 ngày bùng nổ trên TikTok Shop",
            subtitleEn = "8-day-old embroidered Dog Mom dad cap trending on TikTok Shop",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            imageAlt = "Embroidered Dog Mom washed dad cap",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Est.", 34.0, null, null, MetricUnit.COUNT, null, SourceClass.ESTIMATED, DataState.AVAILABLE, "02/12 06:45", "tiktok_2d", "Ước tính bán 2 ngày.", "Estimated 2d sales.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 58.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 06:45", "delta_7d_v3", "Tăng trưởng 7N.", "7d growth.", true),
                MetricValue("price", "Giá bán", "Price", null, 2190, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 06:45", "listing_price", "Giá niêm yết.", "Published price.")
            ),
            reasonCodes = listOf("NEW_LISTING_TRACTION", "TIKTOK_AFFILIATE_CLIPS"),
            reasonSummaryVi = "Mới đăng 8 ngày nhưng đạt 34 đơn/2 ngày & 41 giỏ nhờ clip affiliate.",
            reasonSummaryEn = "8-day-old listing hitting 34 2d units & 41 carts via creator clips.",
            freshness = FreshnessMeta("02/12 06:45 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Hat",
            buyerActivity2d = 34,
            buyerActivity7d = 94,
            cartsCount = 41,
            growth7dPercent = 58.0,
            listingAgeDays = 8,
            shopTotalSales = 1190,
            priceMinorUnits = 2190,
            opportunityScore = 85,
            tags = listOf("dog mom", "hat", "embroidered", "dad cap")
        ),
        DiscoveryCard(
            id = "disc-11",
            canonicalId = "canon-prod-dig-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-dig-01",
            title = "Printable Cozy Winter Cabin Journal Kit Digital Download",
            subtitleVi = "File số tải về ngay bán đều 49 lượt/2 ngày (0 phí ship)",
            subtitleEn = "Zero-shipping digital printable selling 49 units/2d",
            marketplace = Marketplace.ETSY,
            market = "US",
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            imageAlt = "Printable winter cabin digital journal kit",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)
            ),
            metrics = listOf(
                MetricValue("buyer_2d", "Bán 2 ngày", "2d Sold", 49.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:00", "etsy_buyer_2d", "Quan sát 2 ngày.", "Observed 2d.", true),
                MetricValue("carts", "Giỏ hàng", "Carts", 37.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:00", "etsy_carts", "Giỏ hàng.", "Carts.", true),
                MetricValue("price", "Giá bán", "Price", null, 790, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:00", "listing_price", "Giá file số.", "Published digital price.")
            ),
            reasonCodes = listOf("DIGITAL_HIGH_VELOCITY", "SMALL_SHOP_520"),
            reasonSummaryVi = "Shop nhỏ 520 sales bán 148 lượt/7N với giá $7.90, biên lợi nhuận ~90%.",
            reasonSummaryEn = "520-sale shop moving 148 units/7d at $7.90 with ~90% digital margin.",
            freshness = FreshnessMeta("02/12 08:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            productType = "Digital",
            buyerActivity2d = 49,
            buyerActivity7d = 148,
            cartsCount = 37,
            growth7dPercent = 45.0,
            listingAgeDays = 10,
            shopTotalSales = 520,
            priceMinorUnits = 790,
            opportunityScore = 86,
            tags = listOf("digital download", "printable", "winter journal")
        )
    )
        // Interleave Etsy, Google+X News, TikTok Video, Amazon, eBay right from the first swipe cards
        val ordered = mutableListOf<DiscoveryCard>()
        val seenIds = mutableSetOf<String>()
        fun addCard(c: DiscoveryCard?) {
            if (c != null && seenIds.add(c.id)) ordered.add(c)
        }
        addCard(coreCards.getOrNull(0))          // Etsy Niche
        addCard(newsCards.getOrNull(0))          // Google + X News: warren buffett
        addCard(extraMarketCards.getOrNull(2))   // TikTok Video: BookTok Hoodie
        addCard(extraMarketCards.getOrNull(1))   // Amazon: Pickleball Tote
        addCard(extraMarketCards.getOrNull(3))   // eBay Video: Retro Retriever Tee
        addCard(newsCards.getOrNull(1))          // Google + X Video: cozy winter cabin hygge
        addCard(coreCards.getOrNull(1))          // Etsy Video: Cabin Crew Sweatshirt
        addCard(extraMarketCards.getOrNull(0))   // eBay: Campfire Mug
        addCard(newsCards.getOrNull(2))          // Google: pickleball club aesthetic
        addCard(coreCards.getOrNull(5))          // Etsy: Comfort Colors Dog Mom
        addCard(extraMarketCards.getOrNull(4))   // Amazon: Ceramic Ornament
        addCard(newsCards.getOrNull(3))          // Google + X Video: dark academia book club
        (coreCards + newsCards + extraMarketCards).forEach { addCard(it) }
        return ordered
    }

    fun initialSearchResults(): List<SearchResultItem> = listOf(
        SearchResultItem(
            id = "res-fa-01",
            canonicalId = "canon-prod-fa-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-fa-01",
            title = "Embroidered Cabin Crew Compass Crewneck Sweatshirt",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Sweatshirt",
            priceMinorUnits = 4200,
            sourceCurrency = "USD",
            buyerActivity7d = 96,
            growth7dPercent = 68.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 88,
            scoringVersion = "score_v2.4",
            listingAgeDays = 19,
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            tags = listOf("flight attendant", "cabin crew gift", "embroidered sweatshirt", "aviation", "embroidery"),
            buyerActivity2d = 31,
            cartsCount = 42,
            shopTotalSales = 1840,
            sourceListingId = "etsy:1849203144",
            hasVideo = true,
            videoDurationSec = 14
        ),
        SearchResultItem(
            id = "res-fa-02",
            canonicalId = "canon-prod-fa-02",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-fa-02",
            title = "Minimalist Flight Attendant Layover Coffee Hoodie",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Hoodie",
            priceMinorUnits = 4850,
            sourceCurrency = "USD",
            buyerActivity7d = 74,
            growth7dPercent = 51.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 83,
            scoringVersion = "score_v2.4",
            listingAgeDays = 27,
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            tags = listOf("flight attendant", "layover hoodie", "aviation crew", "travel gift"),
            buyerActivity2d = 24,
            cartsCount = 29,
            shopTotalSales = 1840,
            sourceListingId = "etsy:1849209911"
        ),
        SearchResultItem(
            id = "res-fa-03",
            canonicalId = "canon-prod-fa-03",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-fa-03",
            title = "Custom Wings Flight Attendant Graduation Tote Bag",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Tote Bag",
            priceMinorUnits = 2400,
            sourceCurrency = "USD",
            buyerActivity7d = 41,
            growth7dPercent = null,
            growthDataState = DataState.INSUFFICIENT_HISTORY,
            opportunityScore = 76,
            scoringVersion = "score_v2.4",
            listingAgeDays = 6,
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM),
                SignalBadge("new_snap", "1 bản chụp", "1 Snapshot", BadgeTone.NEUTRAL)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            tags = listOf("flight attendant", "graduation gift", "tote bag", "personalized"),
            buyerActivity2d = 16,
            cartsCount = 19,
            shopTotalSales = 420,
            sourceListingId = "etsy:1852104402"
        ),
        SearchResultItem(
            id = "res-fa-04",
            canonicalId = "canon-prod-fa-04",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-fa-04",
            title = "Delta Sky Crew Vintage Airline Flight Attendant Tee",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "T-Shirt",
            priceMinorUnits = 2695,
            sourceCurrency = "USD",
            buyerActivity7d = 112,
            growth7dPercent = 39.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 62,
            scoringVersion = "score_v2.4",
            listingAgeDays = 44,
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            labels = listOf(
                SignalBadge("tm_caution", "Cảnh báo nhãn hiệu", "TM Caution", BadgeTone.RISK)
            ),
            risk = riskCautionAirline,
            freshness = FreshnessMeta("02/12 07:40 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            tags = listOf("flight attendant", "airline", "vintage tee"),
            buyerActivity2d = 35,
            cartsCount = 31,
            shopTotalSales = 1840,
            sourceListingId = "etsy:1839001122"
        ),
        SearchResultItem(
            id = "res-mug-01",
            canonicalId = "canon-prod-winter-mug-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-mug-01",
            title = "Nordic Winter Cabin Ceramic Campfire Mug 12oz",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Mug",
            priceMinorUnits = 2295,
            sourceCurrency = "USD",
            buyerActivity7d = 184,
            growth7dPercent = 42.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 91,
            scoringVersion = "score_v2.4",
            listingAgeDays = 31,
            shopId = "shop-nordic-hearth",
            shopName = "NordicHearthGoods",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("season", "Mùa đông", "Winter", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:10 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            tags = listOf("winter cabin", "ceramic mug", "christmas gift", "cozy"),
            buyerActivity2d = 58,
            cartsCount = 76,
            shopTotalSales = 285,
            sourceListingId = "etsy:1844028199"
        ),
        SearchResultItem(
            id = "res-tiktok-01",
            canonicalId = "canon-prod-botanical-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-tiktok-bot-01",
            title = "Sage Organic Botanical Fern Minimalist Tee",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "T-Shirt",
            priceMinorUnits = 2499,
            sourceCurrency = "USD",
            buyerActivity7d = 135,
            growth7dPercent = null,
            growthDataState = DataState.INSUFFICIENT_HISTORY,
            opportunityScore = 84,
            scoringVersion = "score_v2.4",
            listingAgeDays = 11,
            shopId = "shop-greenleaf",
            shopName = "GreenLeafApparelUS",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 06:30 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            tags = listOf("botanical", "fern tee", "minimalist", "nature gift"),
            buyerActivity2d = 46,
            cartsCount = 54,
            shopTotalSales = 910,
            sourceListingId = "tiktok:7492019384",
            hasVideo = true,
            videoDurationSec = 15
        ),
        SearchResultItem(
            id = "res-amz-01",
            canonicalId = "canon-prod-amz-pet-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-amazon-pet-01",
            title = "Retro 70s Golden Retriever Sunset Canvas Tote",
            marketplace = Marketplace.AMAZON,
            market = "US",
            productType = "Tote Bag",
            priceMinorUnits = 1995,
            sourceCurrency = "USD",
            buyerActivity7d = null, // Missing value example!
            growth7dPercent = 29.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 79,
            scoringVersion = "score_v2.4",
            listingAgeDays = 52,
            shopId = "shop-retro-paws",
            shopName = "RetroPawsMerch",
            labels = listOf(
                SignalBadge("bsr_up", "BSR cải thiện", "BSR Improved", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("01/12 23:10 UTC", FreshnessState.STALE),
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            tags = listOf("golden retriever", "retro 70s", "dog mom", "tote bag"),
            buyerActivity2d = null,
            cartsCount = null,
            shopTotalSales = 4200,
            sourceListingId = "amz:B0DF92K81P"
        ),
        SearchResultItem(
            id = "res-ebay-01",
            canonicalId = "canon-prod-ebay-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-ebay-mug-01",
            title = "Cozy Pine Forest Campfire Enamel Mug Gift",
            marketplace = Marketplace.EBAY,
            market = "US",
            productType = "Mug",
            priceMinorUnits = 1850,
            sourceCurrency = "USD",
            buyerActivity7d = 28,
            growth7dPercent = 18.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 71,
            scoringVersion = "score_v2.4",
            listingAgeDays = 36,
            shopId = "shop-trail-gear",
            shopName = "TrailCraftGifts",
            labels = listOf(
                SignalBadge("steady", "Ổn định", "Steady", BadgeTone.NEUTRAL)
            ),
            risk = riskCautionWinter,
            freshness = FreshnessMeta("02/12 04:00 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            tags = listOf("campfire mug", "winter", "outdoor gift"),
            buyerActivity2d = 9,
            cartsCount = 11,
            shopTotalSales = 6700,
            sourceListingId = "ebay:3874019284"
        ),
        SearchResultItem(
            id = "res-cc-01",
            canonicalId = "canon-prod-cc-dogmom",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-cc-01",
            title = "Comfort Colors Dog Mom Vintage Washed Golden Retriever Tee",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Comfort Colors",
            priceMinorUnits = 2890,
            sourceCurrency = "USD",
            buyerActivity7d = 162,
            growth7dPercent = 64.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 93,
            scoringVersion = "score_v2.4",
            listingAgeDays = 9,
            shopId = "shop-trendy-gifts",
            shopName = "TrendyGiftsStudio",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:15 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_dog_mom_tee_1796303507971,
            tags = listOf("dog mom", "comfort colors", "golden retriever", "vintage washed tee", "180"),
            buyerActivity2d = 52,
            cartsCount = 68,
            shopTotalSales = 1190,
            sourceListingId = "etsy:1804921773"
        ),
        SearchResultItem(
            id = "res-emb-01",
            canonicalId = "canon-prod-emb-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-emb-01",
            title = "Custom Pet Portrait Embroidered Crewneck Minimal Line Art",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Embroidery",
            priceMinorUnits = 5400,
            sourceCurrency = "USD",
            buyerActivity7d = 118,
            growth7dPercent = 47.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 89,
            scoringVersion = "score_v2.4",
            listingAgeDays = 14,
            shopId = "shop-thread-loom",
            shopName = "ThreadLoomAtelier",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("embroidery", "Hàng thêu", "Embroidery", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:05 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            tags = listOf("embroidered sweatshirt", "pet portrait", "dog mom", "custom embroidery"),
            buyerActivity2d = 38,
            cartsCount = 49,
            shopTotalSales = 740,
            sourceListingId = "etsy:1808239411"
        ),
        SearchResultItem(
            id = "res-orn-01",
            canonicalId = "canon-prod-orn-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-orn-01",
            title = "First Christmas Cabin Ceramic Ornament Personalized Family",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Ornament",
            priceMinorUnits = 1690,
            sourceCurrency = "USD",
            buyerActivity7d = 214,
            growth7dPercent = 78.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 95,
            scoringVersion = "score_v2.4",
            listingAgeDays = 12,
            shopId = "shop-pine-oak",
            shopName = "PineAndOakCraft",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("season", "Bán chạy Q4", "Q4 Bestseller", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:20 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_christmas_ornament_1796303511698,
            tags = listOf("christmas ornament", "winter cabin", "family keepsake", "ceramic ornament"),
            buyerActivity2d = 74,
            cartsCount = 91,
            shopTotalSales = 1480,
            sourceListingId = "etsy:1809940210"
        ),
        SearchResultItem(
            id = "res-poster-01",
            canonicalId = "canon-prod-poster-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-poster-01",
            title = "Mid-Century Botanical Herb Wall Art Poster Set of 3",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Poster",
            priceMinorUnits = 2950,
            sourceCurrency = "USD",
            buyerActivity7d = 67,
            growth7dPercent = 33.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 80,
            scoringVersion = "score_v2.4",
            listingAgeDays = 22,
            shopId = "shop-sage-press",
            shopName = "SagePressPrints",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:30 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            tags = listOf("botanical poster", "wall art", "kitchen print", "mid century"),
            buyerActivity2d = 21,
            cartsCount = 26,
            shopTotalSales = 890,
            sourceListingId = "etsy:1841102833"
        ),
        SearchResultItem(
            id = "res-dig-01",
            canonicalId = "canon-prod-dig-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-dig-01",
            title = "Printable Cozy Winter Cabin Journal Kit Digital Download",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Digital",
            priceMinorUnits = 790,
            sourceCurrency = "USD",
            buyerActivity7d = 148,
            growth7dPercent = 45.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 86,
            scoringVersion = "score_v2.4",
            listingAgeDays = 10,
            shopId = "shop-paper-pine",
            shopName = "PaperPineDigital",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:00 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            tags = listOf("digital download", "printable", "winter journal", "instant download"),
            buyerActivity2d = 49,
            cartsCount = 37,
            shopTotalSales = 520,
            sourceListingId = "etsy:1853029481"
        ),
        SearchResultItem(
            id = "res-hat-01",
            canonicalId = "canon-prod-hat-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-tiktok-hat-01",
            title = "Embroidered Dog Mom Washed Dad Hat Cap",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "Hat",
            priceMinorUnits = 2190,
            sourceCurrency = "USD",
            buyerActivity7d = 94,
            growth7dPercent = 58.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 85,
            scoringVersion = "score_v2.4",
            listingAgeDays = 8,
            shopId = "shop-trendy-gifts",
            shopName = "TrendyGiftsStudio",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 06:45 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            tags = listOf("dog mom", "embroidered hat", "dad cap", "washed cotton"),
            buyerActivity2d = 34,
            cartsCount = 41,
            shopTotalSales = 1190,
            sourceListingId = "tiktok:7498831029"
        ),
        SearchResultItem(
            id = "res-blanket-01",
            canonicalId = "canon-prod-blanket-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-blanket-01",
            title = "Nordic Pine Cabin Woven Sherpa Fleece Blanket",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Blanket",
            priceMinorUnits = 5800,
            sourceCurrency = "USD",
            buyerActivity7d = 63,
            growth7dPercent = 36.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 82,
            scoringVersion = "score_v2.4",
            listingAgeDays = 17,
            shopId = "shop-nordic-hearth",
            shopName = "NordicHearthGoods",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:55 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            tags = listOf("winter blanket", "sherpa throw", "cabin decor", "cozy gift"),
            buyerActivity2d = 22,
            cartsCount = 33,
            shopTotalSales = 285,
            sourceListingId = "etsy:1847710023"
        ),
        SearchResultItem(
            id = "res-plaque-01",
            canonicalId = "canon-prod-plaque-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-plaque-01",
            title = "Custom Pet Memorial Night Light Acrylic Plaque",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Plaque",
            priceMinorUnits = 3450,
            sourceCurrency = "USD",
            buyerActivity7d = 109,
            growth7dPercent = 61.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 90,
            scoringVersion = "score_v2.4",
            listingAgeDays = 13,
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            labels = listOf(
                SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 08:12 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            tags = listOf("acrylic plaque", "pet memorial", "night light", "personalized mica"),
            buyerActivity2d = 39,
            cartsCount = 47,
            shopTotalSales = 420,
            sourceListingId = "etsy:1851294401"
        ),
        SearchResultItem(
            id = "res-doormat-01",
            canonicalId = "canon-prod-doormat-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-doormat-01",
            title = "Hope You Brought Coffee & Treats Dog Welcome Doormat",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Doormat",
            priceMinorUnits = 3600,
            sourceCurrency = "USD",
            buyerActivity7d = 82,
            growth7dPercent = 34.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 81,
            scoringVersion = "score_v2.4",
            listingAgeDays = 25,
            shopId = "shop-porch-paws",
            shopName = "PorchAndPawsHome",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:45 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_retro_pet_1796203228238,
            tags = listOf("doormat", "dog welcome mat", "housewarming gift", "funny mat"),
            buyerActivity2d = 27,
            cartsCount = 24,
            shopTotalSales = 2150,
            sourceListingId = "etsy:1843301988"
        ),
        SearchResultItem(
            id = "res-pillow-01",
            canonicalId = "canon-prod-pillow-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-pillow-01",
            title = "Botanical Wildflower Linen Throw Pillow Cover 18x18",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Pillow",
            priceMinorUnits = 2750,
            sourceCurrency = "USD",
            buyerActivity7d = 55,
            growth7dPercent = 28.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 77,
            scoringVersion = "score_v2.4",
            listingAgeDays = 29,
            shopId = "shop-sage-press",
            shopName = "SagePressPrints",
            labels = listOf(
                SignalBadge("steady", "Ổn định", "Steady", BadgeTone.NEUTRAL)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:20 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            tags = listOf("throw pillow", "botanical home", "linen cushion"),
            buyerActivity2d = 18,
            cartsCount = 21,
            shopTotalSales = 890,
            sourceListingId = "etsy:1840091287"
        ),
        SearchResultItem(
            id = "res-phone-01",
            canonicalId = "canon-prod-phone-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-tiktok-phone-01",
            title = "Pressed Sage Botanical MagSafe Tough Phone Case",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "Phone Case",
            priceMinorUnits = 2390,
            sourceCurrency = "USD",
            buyerActivity7d = 78,
            growth7dPercent = 44.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 82,
            scoringVersion = "score_v2.4",
            listingAgeDays = 10,
            shopId = "shop-greenleaf",
            shopName = "GreenLeafApparelUS",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 06:40 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            tags = listOf("phone case", "magsafe", "botanical case", "iphone 16"),
            buyerActivity2d = 26,
            cartsCount = 30,
            shopTotalSales = 910,
            sourceListingId = "tiktok:7496102938"
        ),
        SearchResultItem(
            id = "res-key-01",
            canonicalId = "canon-prod-key-01",
            entityType = EntityType.PRODUCT,
            entityId = "prod-etsy-key-01",
            title = "Cabin Crew Aviation Tag Personalized Leather Keychain",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Keychain",
            priceMinorUnits = 1495,
            sourceCurrency = "USD",
            buyerActivity7d = 64,
            growth7dPercent = 37.0,
            growthDataState = DataState.AVAILABLE,
            opportunityScore = 78,
            scoringVersion = "score_v2.4",
            listingAgeDays = 12,
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            labels = listOf(
                SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)
            ),
            risk = riskNone,
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            tags = listOf("keychain", "flight attendant", "luggage tag", "crew gift"),
            buyerActivity2d = 23,
            cartsCount = 28,
            shopTotalSales = 420,
            sourceListingId = "etsy:1852400918"
        )
    ) + MockExtraFixtures.extraSearchResults()

    fun initialSavedViews(): List<SavedView> = listOf(
        SavedView(
            id = "view-minh-fa",
            nameVi = "Flight attendant • Etsy 7 ngày (An toàn)",
            nameEn = "Flight attendant • Etsy 7d (Low Risk)",
            filter = ResearchFilter(
                query = "flight attendant",
                marketplace = Marketplace.ETSY,
                timeframeDays = 7,
                minBuyerActivity = 30,
                labelFilter = "rising",
                excludeRisk = true,
                sort = SortOption.GROWTH_DESC
            ),
            isGridView = false,
            updatedAt = "02/12 07:55"
        ),
        SavedView(
            id = "view-q4-mugs",
            nameVi = "Quà tặng cốc mùa đông Q4",
            nameEn = "Q4 Winter Mug Opportunities",
            filter = ResearchFilter(
                query = "winter",
                marketplace = null,
                productType = "Mug",
                excludeRisk = false,
                sort = SortOption.SCORE_DESC
            ),
            isGridView = true,
            updatedAt = "01/12 19:20"
        )
    )

    fun initialDetails(): Map<String, EntityDetail> = mapOf(
        "prod-etsy-fa-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-fa-01",
            title = "Embroidered Cabin Crew Compass Crewneck Sweatshirt",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Sweatshirt",
            sourceListingId = "etsy:1849203144",
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 96.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:50", "etsy_buyer_7d_v2", "Tín hiệu giỏ hàng & đánh giá quan sát trên Etsy trong 7 ngày.", "Observed Etsy cart & review signals over 7 days.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 68.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:50", "delta_7d_v3", "Tính từ 4 bản chụp hợp lệ (score_v2.4).", "Derived from 4 valid snapshots (score_v2.4).", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 4200, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 07:50", "listing_price", "Giá niêm yết công bố cho biến thể mặc định.", "Published price for default variant."),
                MetricValue("age", "Tuổi listing", "Listing Age", 19.0, null, null, MetricUnit.DAYS, null, SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 07:50", "listing_age", "Số ngày kể từ thời điểm tạo listing.", "Days since listing creation.")
            ),
            history = listOf(
                HistoryPoint("18/11", 28),
                HistoryPoint("22/11", 44),
                HistoryPoint("26/11", 67),
                HistoryPoint("02/12", 96)
            ),
            scoreReasonsVi = listOf(
                "Tăng tốc tín hiệu mua +68% trong 7 ngày trên 4 bản chụp liên tiếp.",
                "Listing còn mới (19 ngày) nhưng vượt trung vị ngách áo nỉ nghề nghiệp.",
                "Chưa ghi nhận tín hiệu trùng thương hiệu hãng bay trong tiêu đề/tag."
            ),
            scoreReasonsEn = listOf(
                "Buyer signal velocity rose +68% over 7 days across 4 sequential snapshots.",
                "Recent listing (19d) outperforming occupation sweatshirt median.",
                "No airline brand trademark caution detected in title or tags."
            ),
            scoringVersion = "score_v2.4 (hiệu lực 15/11/2026)",
            labels = listOf(
                SignalBadge("winning", "Tín hiệu tốt", "Winning", BadgeTone.OPPORTUNITY),
                SignalBadge("embroidery", "Phù hợp thêu / DTG", "Embroidery / DTG Fit", BadgeTone.MOMENTUM)
            ),
            tags = listOf("flight attendant gift", "cabin crew sweatshirt", "aviation compass", "travel crew"),
            similarItemIds = listOf("prod-etsy-fa-02", "prod-etsy-fa-03"),
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "prod-etsy-fa-02" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-fa-02",
            title = "Minimalist Flight Attendant Layover Coffee Hoodie",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Hoodie",
            sourceListingId = "etsy:1849209911",
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 74.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:50", "etsy_buyer_7d_v2", "Quan sát tín hiệu mua 7 ngày trên Etsy.", "Observed Etsy 7d buyer signals.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 51.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:50", "delta_7d_v3", "Tính trên 3 bản chụp hợp lệ.", "Computed over 3 valid snapshots.", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 4850, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 07:50", "listing_price", "Giá niêm yết công bố.", "Published price.")
            ),
            history = listOf(
                HistoryPoint("18/11", 31),
                HistoryPoint("25/11", 49),
                HistoryPoint("02/12", 74)
            ),
            scoreReasonsVi = listOf("Nhu cầu quà tặng cuối năm cho nhóm nghề di chuyển tăng ổn định.", "Tỷ lệ giá bán/chi phí gốc áo hoodie cho biên lợi nhuận tốt."),
            scoreReasonsEn = listOf("Year-end gift demand rising steadily for travel-crew occupation.", "Strong hoodie price-to-base-cost margin."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)),
            tags = listOf("flight attendant", "layover coffee", "cabin crew hoodie"),
            similarItemIds = listOf("prod-etsy-fa-01", "prod-etsy-fa-03"),
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "prod-etsy-fa-03" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-fa-03",
            title = "Custom Wings Flight Attendant Graduation Tote Bag",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Tote Bag",
            sourceListingId = "etsy:1852104402",
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 41.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:50", "etsy_buyer_7d_v2", "Quan sát trên Etsy trong 7 ngày.", "Observed on Etsy over 7 days."),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", null, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.INSUFFICIENT_HISTORY, "02/12 07:50", "delta_7d_v3", "Chưa đủ 2 bản chụp lịch sử — không hiển thị 0%.", "Needs at least 2 snapshots — never displayed as 0%."),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 2400, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 07:50", "listing_price", "Giá công bố trên Etsy.", "Published Etsy price.")
            ),
            history = listOf(HistoryPoint("02/12", 41)),
            historyInsufficientReasonVi = "Chưa đủ 2 lần chụp lịch sử để vẽ biểu đồ xu hướng và tính % tăng trưởng (hiện mới có bản chụp ngày 02/12).",
            historyInsufficientReasonEn = "Insufficient history: at least 2 snapshots are required to compute trend and growth % (currently only Dec 2 snapshot).",
            scoreReasonsVi = listOf("Listing mới 6 ngày nhưng có 41 tín hiệu quan tâm sớm.", "Góc cá nhân hóa tên lễ tốt nghiệp tiếp viên ít cạnh tranh trực tiếp."),
            scoreReasonsEn = listOf("6-day-old listing showing 41 early buyer signals.", "Personalized graduation gift angle has lower direct competition."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("new_snap", "Chưa đủ lịch sử", "Insufficient History", BadgeTone.NEUTRAL)),
            tags = listOf("flight attendant graduation", "wings tote", "personalized crew"),
            similarItemIds = listOf("prod-etsy-fa-01", "prod-etsy-fa-02"),
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_retro_pet_1796203228238
        ),
        "prod-etsy-fa-04" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-fa-04",
            title = "Delta Sky Crew Vintage Airline Flight Attendant Tee",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "T-Shirt",
            sourceListingId = "etsy:1839001122",
            shopId = "shop-skyline-stitch",
            shopName = "SkylineStitchStudio",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 112.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:40", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d."),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 39.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:40", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.")
            ),
            history = listOf(HistoryPoint("18/11", 65), HistoryPoint("25/11", 81), HistoryPoint("02/12", 112)),
            scoreReasonsVi = listOf("Sức mua cao nhưng bị giảm điểm cơ hội do có tín hiệu nhãn hiệu hãng hàng không trong tiêu đề."),
            scoreReasonsEn = listOf("High activity but opportunity score penalized due to airline brand trademark caution in title."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("tm", "Cảnh báo nhãn hiệu", "Trademark Caution", BadgeTone.RISK)),
            tags = listOf("flight attendant", "vintage airline"),
            similarItemIds = listOf("prod-etsy-fa-01"),
            freshness = FreshnessMeta("02/12 07:40 UTC", FreshnessState.FRESH),
            risk = riskCautionAirline,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "prod-tiktok-bot-01" to EntityDetail.ProductDetail(
            entityId = "prod-tiktok-bot-01",
            title = "Sage Organic Botanical Fern Minimalist Tee",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "T-Shirt",
            sourceListingId = "tiktok:7492019384",
            shopId = "shop-greenleaf",
            shopName = "GreenLeafApparelUS",
            metrics = listOf(
                MetricValue("tiktok_est", "Ước tính bán 7N", "Est. 7d Units", 135.0, null, null, MetricUnit.COUNT, null, SourceClass.ESTIMATED, DataState.AVAILABLE, "02/12 06:30", "tiktok_est_7d_v1", "Ước tính từ biến động tổng đơn hiển thị trên TikTok Shop.", "Estimated from TikTok Shop displayed sold delta."),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", null, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.INSUFFICIENT_HISTORY, "02/12 06:30", "delta_7d_v3", "Chưa đủ 2 lần chụp lịch sử.", "Needs at least 2 snapshots."),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 2499, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 06:30", "listing_price", "Giá công bố TikTok Shop US.", "Published TikTok Shop US price.")
            ),
            history = listOf(HistoryPoint("02/12", 135)),
            historyInsufficientReasonVi = "Sản phẩm mới vào hệ thống thu thập TikTok Shop — cần thêm 1 bản chụp nữa để tính tăng trưởng 7 ngày.",
            historyInsufficientReasonEn = "Newly captured TikTok Shop item — requires 1 more snapshot to compute 7-day growth.",
            scoreReasonsVi = listOf("Nội dung video affiliate tự nhiên tăng nhanh.", "Thiết kế nét mảnh 1 màu tối ưu chi phí in DTG."),
            scoreReasonsEn = listOf("Organic creator affiliate clips accelerating.", "Single-color botanical line art keeps DTG cost low."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("dtg", "Phù hợp DTG", "DTG Fit", BadgeTone.OPPORTUNITY)),
            tags = listOf("botanical tee", "wildflower line art", "sage green shirt"),
            similarItemIds = listOf("prod-etsy-mug-01"),
            freshness = FreshnessMeta("02/12 06:30 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746
        ),
        "prod-etsy-mug-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-mug-01",
            title = "Nordic Winter Cabin Ceramic Campfire Mug 12oz",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Mug",
            sourceListingId = "etsy:1844028199",
            shopId = "shop-nordic-hearth",
            shopName = "NordicHearthGoods",
            metrics = listOf(
                MetricValue("buyer_7d", "Người mua 7N", "7d Buyers", 184.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:10", "etsy_buyer_7d_v2", "Quan sát tín hiệu mua 7 ngày.", "Observed 7d buyer signals.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 42.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:10", "delta_7d_v3", "Tăng trưởng 7 ngày từ 4 bản chụp.", "7d growth from 4 snapshots.", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 2295, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:10", "listing_price", "Giá công bố trên Etsy.", "Published Etsy price.")
            ),
            history = listOf(HistoryPoint("11/11", 72), HistoryPoint("18/11", 104), HistoryPoint("25/11", 130), HistoryPoint("02/12", 184)),
            scoreReasonsVi = listOf("Quà tặng mùa đông giá dễ mua (<$25), phù hợp chiến dịch Q4.", "Đồ họa 2 màu xanh navy trên nền men chấm bi nổi bật trên mobile."),
            scoreReasonsEn = listOf("Accessible gift price point (<$25) ideal for Q4 gifting.", "High-contrast navy illustration stands out cleanly in mobile search."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("winter cabin mug", "nordic campfire mug", "cozy winter gift"),
            similarItemIds = listOf("prod-ebay-mug-01"),
            freshness = FreshnessMeta("02/12 08:10 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_winter_mug_1796203225001
        ),
        "prod-etsy-cc-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-cc-01",
            title = "Comfort Colors Dog Mom Vintage Washed Golden Retriever Tee",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Comfort Colors",
            sourceListingId = "etsy:1804921773",
            shopId = "shop-trendy-gifts",
            shopName = "TrendyGiftsStudio",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 162.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:15", "etsy_buyer_7d_v2", "Quan sát giỏ & đánh giá trên Etsy 7 ngày.", "Observed Etsy cart & review signals in 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 64.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:15", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 2890, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:15", "listing_price", "Giá bán Comfort Colors 1717.", "Published Comfort Colors 1717 price."),
                MetricValue("age", "Tuổi listing", "Listing Age", 9.0, null, null, MetricUnit.DAYS, null, SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:15", "listing_age", "Số ngày kể từ khi đăng.", "Days since listing.")
            ),
            history = listOf(HistoryPoint("24/11", 48), HistoryPoint("27/11", 89), HistoryPoint("30/11", 121), HistoryPoint("02/12", 162)),
            scoreReasonsVi = listOf("Phôi Comfort Colors 1717 wash vintage bán cực chạy ở nhóm Dog Mom.", "68 lượt thêm giỏ trong 2–7 ngày gần nhất, shop quy mô vừa (1,190 đơn)."),
            scoreReasonsEn = listOf("Comfort Colors 1717 vintage-wash blank converts strongly in Dog Mom niche.", "68 active carts observed from a mid-size shop (1,190 total sales)."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("dog mom", "comfort colors", "golden retriever"),
            similarItemIds = listOf("prod-etsy-emb-01", "prod-tiktok-hat-01"),
            freshness = FreshnessMeta("02/12 08:15 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_dog_mom_tee_1796303507971
        ),
        "prod-etsy-emb-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-emb-01",
            title = "Custom Pet Portrait Embroidered Crewneck Minimal Line Art",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Embroidery",
            sourceListingId = "etsy:1808239411",
            shopId = "shop-thread-loom",
            shopName = "ThreadLoomAtelier",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 118.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:05", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 47.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:05", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 5400, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:05", "listing_price", "Giá áo thêu cá nhân hóa.", "Published embroidered sweatshirt price.")
            ),
            history = listOf(HistoryPoint("20/11", 52), HistoryPoint("26/11", 81), HistoryPoint("02/12", 118)),
            scoreReasonsVi = listOf("Biên lợi nhuận hàng thêu cao ($54), shop nhỏ 740 sales vẫn đạt 49 giỏ."),
            scoreReasonsEn = listOf("High embroidery margin ($54) with 49 carts at a 740-sale shop."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("embroidery", "pet portrait", "custom crewneck"),
            similarItemIds = listOf("prod-etsy-cc-01", "prod-etsy-fa-01"),
            freshness = FreshnessMeta("02/12 08:05 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "prod-etsy-orn-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-orn-01",
            title = "First Christmas Cabin Ceramic Ornament Personalized Family",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Ornament",
            sourceListingId = "etsy:1809940210",
            shopId = "shop-pine-oak",
            shopName = "PineAndOakCraft",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 214.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:20", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 78.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:20", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true),
                MetricValue("price", "Giá niêm yết", "Published Price", null, 1690, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:20", "listing_price", "Giá ornament gốm.", "Published ceramic ornament price.")
            ),
            history = listOf(HistoryPoint("21/11", 61), HistoryPoint("26/11", 120), HistoryPoint("02/12", 214)),
            scoreReasonsVi = listOf("Bán chạy top Q4 với 74 tín hiệu bán trong 2 ngày & 91 giỏ hàng."),
            scoreReasonsEn = listOf("Top Q4 seasonal velocity with 74 2-day signals and 91 carts."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("ornament", "winter cabin", "personalized"),
            similarItemIds = listOf("prod-etsy-mug-01", "prod-etsy-blanket-01"),
            freshness = FreshnessMeta("02/12 08:20 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_christmas_ornament_1796303511698
        ),
        "prod-etsy-poster-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-poster-01",
            title = "Mid-Century Botanical Herb Wall Art Poster Set of 3",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Poster",
            sourceListingId = "etsy:1841102833",
            shopId = "shop-sage-press",
            shopName = "SagePressPrints",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 67.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:30", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 33.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:30", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("18/11", 34), HistoryPoint("25/11", 50), HistoryPoint("02/12", 67)),
            scoreReasonsVi = listOf("Combo set 3 tranh thực vật giúp tăng giá trị đơn trung bình."),
            scoreReasonsEn = listOf("3-print botanical bundle raises average order value cleanly."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)),
            tags = listOf("poster", "botanical", "wall art"),
            similarItemIds = listOf("prod-etsy-pillow-01"),
            freshness = FreshnessMeta("02/12 07:30 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746
        ),
        "prod-etsy-dig-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-dig-01",
            title = "Printable Cozy Winter Cabin Journal Kit Digital Download",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Digital",
            sourceListingId = "etsy:1853029481",
            shopId = "shop-paper-pine",
            shopName = "PaperPineDigital",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 148.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:00", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 45.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:00", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("23/11", 65), HistoryPoint("28/11", 102), HistoryPoint("02/12", 148)),
            scoreReasonsVi = listOf("File số 0 chi phí vận chuyển, tỷ lệ mua nhanh cao trong mùa đông."),
            scoreReasonsEn = listOf("Zero-fulfillment digital printable converting strongly in winter."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("digital", "printable", "winter"),
            similarItemIds = listOf("prod-etsy-mug-01"),
            freshness = FreshnessMeta("02/12 08:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_winter_mug_1796203225001
        ),
        "prod-tiktok-hat-01" to EntityDetail.ProductDetail(
            entityId = "prod-tiktok-hat-01",
            title = "Embroidered Dog Mom Washed Dad Hat Cap",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "Hat",
            sourceListingId = "tiktok:7498831029",
            shopId = "shop-trendy-gifts",
            shopName = "TrendyGiftsStudio",
            metrics = listOf(
                MetricValue("buyer_7d", "Ước tính bán 7N", "Est. 7d Units", 94.0, null, null, MetricUnit.COUNT, null, SourceClass.ESTIMATED, DataState.AVAILABLE, "02/12 06:45", "tiktok_est_7d_v1", "Ước tính 7 ngày.", "Estimated 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 58.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 06:45", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("25/11", 59), HistoryPoint("02/12", 94)),
            scoreReasonsVi = listOf("Mũ thêu Dog Mom phù hợp video review ngắn TikTok Shop."),
            scoreReasonsEn = listOf("Embroidered Dog Mom dad cap performing well in TikTok clips."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)),
            tags = listOf("hat", "dog mom", "embroidered"),
            similarItemIds = listOf("prod-etsy-cc-01"),
            freshness = FreshnessMeta("02/12 06:45 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_retro_pet_1796203228238
        ),
        "prod-etsy-blanket-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-blanket-01",
            title = "Nordic Pine Cabin Woven Sherpa Fleece Blanket",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Blanket",
            sourceListingId = "etsy:1847710023",
            shopId = "shop-nordic-hearth",
            shopName = "NordicHearthGoods",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 63.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:55", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 36.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:55", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("18/11", 31), HistoryPoint("25/11", 46), HistoryPoint("02/12", 63)),
            scoreReasonsVi = listOf("Shop nhỏ 285 đơn nhưng bán đều sản phẩm giá trị cao ($58)."),
            scoreReasonsEn = listOf("Small 285-sale shop converting high-ticket $58 sherpa blankets."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)),
            tags = listOf("blanket", "winter cabin", "sherpa"),
            similarItemIds = listOf("prod-etsy-mug-01"),
            freshness = FreshnessMeta("02/12 07:55 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_winter_mug_1796203225001
        ),
        "prod-etsy-plaque-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-plaque-01",
            title = "Custom Pet Memorial Night Light Acrylic Plaque",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Plaque",
            sourceListingId = "etsy:1851294401",
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 109.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 08:12", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 61.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:12", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("20/11", 40), HistoryPoint("26/11", 68), HistoryPoint("02/12", 109)),
            scoreReasonsVi = listOf("Plaque mica có đèn LED cá nhân hóa tên thú cưng, biên lợi nhuận cao."),
            scoreReasonsEn = listOf("Personalized LED acrylic pet memorial plaque with strong margin."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("winning", "Winning", "Winning", BadgeTone.OPPORTUNITY)),
            tags = listOf("plaque", "acrylic", "pet memorial"),
            similarItemIds = listOf("prod-etsy-cc-01"),
            freshness = FreshnessMeta("02/12 08:12 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_retro_pet_1796203228238
        ),
        "prod-etsy-doormat-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-doormat-01",
            title = "Hope You Brought Coffee & Treats Dog Welcome Doormat",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Doormat",
            sourceListingId = "etsy:1843301988",
            shopId = "shop-porch-paws",
            shopName = "PorchAndPawsHome",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 82.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:45", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 34.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:45", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("18/11", 43), HistoryPoint("25/11", 61), HistoryPoint("02/12", 82)),
            scoreReasonsVi = listOf("Thảm cửa xơ dừa chủ đề chó cưng có nhu cầu quà tân gia ổn định."),
            scoreReasonsEn = listOf("Dog-themed coir doormat with steady housewarming gift demand."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)),
            tags = listOf("doormat", "dog", "welcome mat"),
            similarItemIds = listOf("prod-etsy-cc-01"),
            freshness = FreshnessMeta("02/12 07:45 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_retro_pet_1796203228238
        ),
        "prod-etsy-pillow-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-pillow-01",
            title = "Botanical Wildflower Linen Throw Pillow Cover 18x18",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Pillow",
            sourceListingId = "etsy:1840091287",
            shopId = "shop-sage-press",
            shopName = "SagePressPrints",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 55.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:20", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 28.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:20", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("18/11", 30), HistoryPoint("25/11", 43), HistoryPoint("02/12", 55)),
            scoreReasonsVi = listOf("Vỏ gối vải lanh nhẹ ship rẻ, dễ bán theo bộ cùng tranh botanical."),
            scoreReasonsEn = listOf("Lightweight linen pillow cover pairs well as home-decor upsell."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("steady", "Ổn định", "Steady", BadgeTone.NEUTRAL)),
            tags = listOf("pillow", "botanical", "home decor"),
            similarItemIds = listOf("prod-etsy-poster-01"),
            freshness = FreshnessMeta("02/12 07:20 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746
        ),
        "prod-tiktok-phone-01" to EntityDetail.ProductDetail(
            entityId = "prod-tiktok-phone-01",
            title = "Pressed Sage Botanical MagSafe Tough Phone Case",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "Phone Case",
            sourceListingId = "tiktok:7496102938",
            shopId = "shop-greenleaf",
            shopName = "GreenLeafApparelUS",
            metrics = listOf(
                MetricValue("buyer_7d", "Ước tính bán 7N", "Est. 7d Units", 78.0, null, null, MetricUnit.COUNT, null, SourceClass.ESTIMATED, DataState.AVAILABLE, "02/12 06:40", "tiktok_est_7d_v1", "Ước tính 7 ngày.", "Estimated 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 44.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 06:40", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("25/11", 54), HistoryPoint("02/12", 78)),
            scoreReasonsVi = listOf("Ốp điện thoại họa tiết hoa khô màu sage hợp trend TikTok."),
            scoreReasonsEn = listOf("Pressed botanical MagSafe case trending across TikTok lifestyle clips."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.OPPORTUNITY)),
            tags = listOf("phone case", "botanical", "magsafe"),
            similarItemIds = listOf("prod-tiktok-bot-01"),
            freshness = FreshnessMeta("02/12 06:40 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746
        ),
        "prod-etsy-key-01" to EntityDetail.ProductDetail(
            entityId = "prod-etsy-key-01",
            title = "Cabin Crew Aviation Tag Personalized Leather Keychain",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Keychain",
            sourceListingId = "etsy:1852400918",
            shopId = "shop-cloud-craft",
            shopName = "CloudCraftPOD",
            metrics = listOf(
                MetricValue("buyer_7d", "Hoạt động mua 7N", "7d Buyer Activity", 64.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:50", "etsy_buyer_7d_v2", "Quan sát 7 ngày.", "Observed 7d.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 37.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 07:50", "delta_7d_v3", "Tăng trưởng 7 ngày.", "7d growth.", true)
            ),
            history = listOf(HistoryPoint("22/11", 40), HistoryPoint("27/11", 52), HistoryPoint("02/12", 64)),
            scoreReasonsVi = listOf("Quà nhỏ dưới $15 dễ mua kèm cho tiếp viên hàng không."),
            scoreReasonsEn = listOf("Sub-$15 impulse gift add-on for flight crew shoppers."),
            scoringVersion = "score_v2.4",
            labels = listOf(SignalBadge("rising", "Đang lên", "Rising", BadgeTone.MOMENTUM)),
            tags = listOf("keychain", "flight attendant", "luggage tag"),
            similarItemIds = listOf("prod-etsy-fa-01"),
            freshness = FreshnessMeta("02/12 07:50 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "niche-winter-cabin-mug" to EntityDetail.NicheDetail(
            entityId = "niche-winter-cabin-mug",
            title = "Nordic Winter Cabin Giftware",
            market = "US",
            marketplace = Marketplace.ETSY,
            demandMetrics = listOf(
                MetricValue("demand_idx", "Chỉ số nhu cầu", "Demand Index", 86.0, null, null, MetricUnit.COUNT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:10", "niche_demand_v2", "Tổng hợp mật độ người mua 7 ngày và lượt tìm kiếm ngách.", "Composite of 7d buyer density and niche search volume.", true),
                MetricValue("growth_7d", "Tăng trưởng 7N", "7d Growth", 42.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 08:10", "niche_growth_v2", "Tăng trưởng giữa 2 chu kỳ chụp 7 ngày.", "Growth between 7-day snapshot windows.", true),
                MetricValue("median_price", "Giá trung vị", "Median Price", null, 2295, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 08:10", "niche_price_v1", "Giá trung vị của 42 listing quan sát.", "Median price across 42 observed listings.")
            ),
            competitionSummaryVi = "Mức cạnh tranh trung bình: 42 listing hoạt động mạnh, Top 3 shop chỉ chiếm 24% tổng tín hiệu mua (độ tập trung thấp).",
            competitionSummaryEn = "Moderate competition: 42 active listings, Top 3 shops hold only 24% of observed buyer signals (low concentration).",
            smallShopSignalVi = "6/10 shop có tín hiệu tốt trong 14 ngày qua đều là shop nhỏ (<300 đơn tổng).",
            smallShopSignalEn = "6 of top 10 active shops in the last 14 days are small shops (<300 lifetime sales).",
            seasonalityVi = "Đỉnh cầu tháng 11 – cuối tháng 12; giảm dần sau 20/12 do hạn giao hàng Giáng Sinh.",
            seasonalityEn = "Peak demand Nov through late Dec; tapers after Dec 20 due to holiday shipping cutoffs.",
            verdictVi = "Khả thi cao cho seller mới nếu ra mẫu sớm trong tuần này và tập trung biến thể cốc gốm 12oz / 15oz.",
            verdictEn = "Strong fit for new sellers shipping this week; focus on 12oz / 15oz speckled ceramic mugs.",
            scoringVersion = "niche_v1.8 (01/12/2026)",
            suggestedTags = listOf("nordic winter mug", "cozy cabin gift", "speckled campfire mug", "winter hygge gift", "pine tree ceramic"),
            relatedProductIds = listOf("prod-etsy-mug-01", "prod-ebay-mug-01"),
            freshness = FreshnessMeta("02/12 08:10 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_winter_mug_1796203225001
        ),
        "shop-skyline-stitch" to EntityDetail.ShopDetail(
            entityId = "shop-skyline-stitch",
            title = "SkylineStitchStudio",
            marketplace = Marketplace.ETSY,
            market = "US",
            observedListingCount = 18,
            metrics = listOf(
                MetricValue("obs_listings", "Listing quan sát", "Observed Listings", 18.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:45", "shop_obs_count", "Chỉ tính các listing Threadica đã quét được.", "Counts only listings captured by Threadica."),
                MetricValue("rev_30d", "Đánh giá 30 ngày", "30d Reviews", 54.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 07:45", "shop_rev_30d", "Đánh giá mới quan sát trong 30 ngày.", "New reviews observed in 30 days.", true),
                MetricValue("avg_price", "Giá trung bình", "Average Price", null, 3915, null, MetricUnit.MONEY, "USD", SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 07:45", "shop_avg_price", "Giá trung bình các listing quan sát.", "Average price of observed listings.")
            ),
            caveatVi = "Lưu ý nguồn dữ liệu (FR-030): 18 sản phẩm dưới đây là các listing Threadica quan sát được trong quá trình quét ngách, KHÔNG nhất thiết là toàn bộ danh mục của SkylineStitchStudio.",
            caveatEn = "Catalog caveat (FR-030): The 18 items below are observed listings captured in niche scans and are NOT necessarily SkylineStitchStudio's complete shop catalog.",
            observedProductIds = listOf("prod-etsy-fa-01", "prod-etsy-fa-02", "prod-etsy-fa-04"),
            freshness = FreshnessMeta("02/12 07:45 UTC", FreshnessState.STALE, "Một số trang danh mục shop chưa cập nhật sau đợt giới hạn Etsy.", "Some shop catalog pages await refresh after Etsy rate limit."),
            risk = riskCautionAirline,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "trend-retro-pet-70s" to EntityDetail.TrendDetail(
            entityId = "trend-retro-pet-70s",
            title = "Retro 70s Sunset Pet Portrait Gifts",
            source = TrendSource.GOOGLE,
            sourceAttribution = "Google Trends US • Rising Queries (Mock)",
            region = "US / UK",
            detectedAt = "02/12 05:00 UTC",
            podFitVi = "Rất cao — Dễ triển khai cho áo thun, túi tote canvas, cốc và tranh poster cá nhân hóa theo giống chó/mèo.",
            podFitEn = "Very High — Translates smoothly to tees, canvas totes, mugs, and personalized dog/cat breed posters.",
            relatedTerms = listOf("golden retriever retro tote", "70s pet portrait shirt", "custom dog sunset gift", "boho pet mom bag"),
            marketMatchSummaryVi = "Khớp 28 sản phẩm hoạt động trên Etsy và Amazon; tỷ lệ cạnh tranh trên túi tote vẫn còn thấp hơn áo thun 3 lần.",
            marketMatchSummaryEn = "Matched 28 active listings across Etsy and Amazon; tote bag competition remains 3x lower than tees.",
            linkedEntityIds = listOf("prod-amazon-pet-01"),
            metrics = listOf(
                MetricValue("google_idx", "Chỉ số Google", "Google Index", 84.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "02/12 05:00", "google_idx", "Mức độ quan tâm tương đối (0–100).", "Relative search interest (0–100).", true),
                MetricValue("wow", "Biến động tuần", "WoW Change", 56.0, null, null, MetricUnit.PERCENT, null, SourceClass.DERIVED, DataState.AVAILABLE, "02/12 05:00", "trend_wow", "So sánh 7 ngày gần nhất với tuần liền trước.", "7d vs previous 7d.", true)
            ),
            freshness = FreshnessMeta("02/12 05:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_retro_pet_1796203228238
        ),
        "trend-x-layover-humor" to EntityDetail.TrendDetail(
            entityId = "trend-x-layover-humor",
            title = "Crew Layover Coffee Club Humor",
            source = TrendSource.X,
            sourceAttribution = "X / Social Topic Signals • Aviation Community (Mock)",
            region = "US / CA",
            detectedAt = "01/12 21:30 UTC",
            podFitVi = "Tốt cho áo nỉ thêu tối giản & cốc du lịch. Tránh nhắc tên hãng hàng không cụ thể để hạn chế rủi ro nhãn hiệu.",
            podFitEn = "Strong fit for minimalist embroidered crewnecks & travel tumblers. Avoid naming specific airlines to reduce trademark risk.",
            relatedTerms = listOf("layover coffee club", "cabin crew off duty", "flight crew hoodie"),
            marketMatchSummaryVi = "Liên kết trực tiếp với nhóm sản phẩm flight attendant đang tăng trên Etsy.",
            marketMatchSummaryEn = "Directly linked to rising flight attendant apparel listings on Etsy.",
            linkedEntityIds = listOf("prod-etsy-fa-01", "prod-etsy-fa-02"),
            metrics = listOf(
                MetricValue("mentions", "Lượt nhắc 48h", "48h Mentions", 1420.0, null, null, MetricUnit.COUNT, null, SourceClass.OBSERVED, DataState.AVAILABLE, "01/12 21:30", "x_mentions", "Tổng bài đăng công khai gắn chủ đề trong 48 giờ.", "Public posts mentioning topic in 48h.", true)
            ),
            freshness = FreshnessMeta("01/12 21:30 UTC", FreshnessState.PARTIAL, "Nguồn X chỉ thu thập được mẫu công khai tiếng Anh.", "X source reflects public English sample only."),
            risk = riskCautionAirline,
            imageRes = R.drawable.img_pod_flight_crew_1796203223569
        ),
        "trend-news-eco-cotton" to EntityDetail.TrendDetail(
            entityId = "trend-news-eco-cotton",
            title = "US Buyers Shift to Heavyweight Organic & Sage Tones",
            source = TrendSource.NEWS,
            sourceAttribution = "POD Industry Digest • Apparel Retail Report (Mock)",
            region = "US / EU",
            detectedAt = "01/12 14:00 UTC",
            podFitVi = "Gợi ý ưu tiên phôi áo Comfort/Heavyweight màu sage, cream và hình in thực vật tối giản.",
            podFitEn = "Prioritize heavyweight/organic blanks in sage and cream paired with minimalist botanical prints.",
            relatedTerms = listOf("sage green tee", "organic botanical shirt", "heavyweight crewneck"),
            marketMatchSummaryVi = "Tăng tỷ lệ chuyển đổi trên cả Etsy và TikTok Shop cho phân khúc giá $24–$45.",
            marketMatchSummaryEn = "Supporting higher conversion across Etsy and TikTok Shop in the $24–$45 tier.",
            linkedEntityIds = listOf("prod-tiktok-bot-01"),
            metrics = listOf(
                MetricValue("relevance", "Độ liên quan POD", "POD Relevance", 92.0, null, null, MetricUnit.COUNT, null, SourceClass.DERIVED, DataState.AVAILABLE, "01/12 14:00", "pod_fit_score", "Đánh giá mức độ phù hợp danh mục phôi POD phổ biến.", "Alignment score with core POD blank catalog.")
            ),
            freshness = FreshnessMeta("01/12 14:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746
        ),
        "trend-season-winter-shipping" to EntityDetail.TrendDetail(
            entityId = "trend-season-winter-shipping",
            title = "Q4 Holiday Cut-off & Winter Cozy Wave",
            source = TrendSource.SEASON,
            sourceAttribution = "Threadica Seasonal Calendar • US Retail",
            region = "US",
            detectedAt = "02/12 00:00 UTC",
            podFitVi = "Cửa sổ vàng còn 14 ngày trước hạn giao hàng Giáng Sinh; sau 15/12 nên chuyển sang chủ đề Winter Cabin / New Year kéo dài đến tháng 2.",
            podFitEn = "14-day window before Christmas shipping cutoffs; pivot to non-Christmas Winter Cabin / New Year designs extending into February.",
            relatedTerms = listOf("winter cabin mug", "apres ski sweatshirt", "january cozy gift"),
            marketMatchSummaryVi = "Gắn với ngách Nordic Winter Cabin đang có tốc độ tăng trưởng +42%.",
            marketMatchSummaryEn = "Paired with Nordic Winter Cabin niche growing +42%.",
            linkedEntityIds = listOf("niche-winter-cabin-mug", "prod-etsy-mug-01"),
            metrics = listOf(
                MetricValue("days_left", "Cửa sổ còn lại", "Window Left", 14.0, null, null, MetricUnit.DAYS, null, SourceClass.PUBLISHED, DataState.AVAILABLE, "02/12 00:00", "season_window", "Số ngày dự kiến trước hạn sản xuất POD Mỹ.", "Estimated days before US POD holiday cutoff.")
            ),
            freshness = FreshnessMeta("02/12 00:00 UTC", FreshnessState.FRESH),
            risk = riskNone,
            imageRes = R.drawable.img_pod_winter_mug_1796203225001
        )
    ) + MockExtraFixtures.extraDetails()

    fun initialWorkspaces(): List<Workspace> = listOf(
        Workspace(
            id = "ws-team-vn",
            name = "Studio Lan & Bình",
            market = "US",
            planLabel = "Paid Team",
            currentUserRole = WorkspaceRole.OWNER,
            members = listOf(
                WorkspaceMember("m-an", "An Nguyễn", "an@threadica-demo.local", WorkspaceRole.OWNER, isCurrentUser = true),
                WorkspaceMember("m-binh", "Bình Trần", "binh@threadica-demo.local", WorkspaceRole.RESEARCHER),
                WorkspaceMember("m-lan", "Lan Phạm", "lan@threadica-demo.local", WorkspaceRole.MANAGER),
                WorkspaceMember("m-viewer", "Huy Lê", "huy@threadica-demo.local", WorkspaceRole.VIEWER)
            )
        ),
        Workspace(
            id = "ws-personal",
            name = "Cá nhân — Lan POD",
            market = "US",
            planLabel = "Personal",
            currentUserRole = WorkspaceRole.OWNER,
            members = listOf(
                WorkspaceMember("m-lan-solo", "Lan Phạm", "lan@threadica-demo.local", WorkspaceRole.OWNER, isCurrentUser = true)
            )
        )
    )

    fun initialCollections(): List<ResearchCollection> = listOf(
        ResearchCollection("col-q4-shared", "ws-team-vn", "Nghiên cứu Q4 — Mỹ", "Danh sách chọn lọc cho đợt lên mẫu mùa đông & quà nghề nghiệp", isShared = true, itemCount = 2),
        ResearchCollection("col-flight-shared", "ws-team-vn", "Ngách Flight Attendant", "Bộ sưu tập của Minh & Bình cho áo thêu hàng không", isShared = true, itemCount = 1),
        ResearchCollection("col-personal-ideas", null, "Ý tưởng cá nhân", "Lưu nhanh từ Discovery trên di động", isShared = false, itemCount = 1)
    )

    fun initialSavedItems(): List<SavedResearchItem> = listOf(
        SavedResearchItem(
            id = "saved-01",
            entityId = "niche-winter-cabin-mug",
            entityType = EntityType.NICHE,
            title = "Nordic Winter Cabin Ceramic Mug",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Mug",
            imageRes = R.drawable.img_pod_winter_mug_1796203225001,
            savedAt = "02/12 08:12",
            evidenceSnapshotVi = "Người mua 7N: 184 (Quan sát) • Tăng trưởng: +42% • Giá trung vị: $22.95",
            evidenceSnapshotEn = "7d Buyers: 184 (Observed) • Growth: +42% • Median: $22.95",
            risk = riskNone,
            collectionIds = listOf("col-q4-shared", "col-personal-ideas"),
            note = "Lan: Thử 2 phối màu xanh navy & xanh rêu trên cốc gốm chấm bi 12oz cho khách Mỹ.",
            tags = listOf("Q4", "Mug", "Low Competition"),
            assigneeName = "Bình Trần",
            status = WorkflowStatus.SHORTLISTED,
            workspaceId = "ws-team-vn"
        ),
        SavedResearchItem(
            id = "saved-02",
            entityId = "prod-etsy-fa-01",
            entityType = EntityType.PRODUCT,
            title = "Embroidered Cabin Crew Compass Crewneck Sweatshirt",
            marketplace = Marketplace.ETSY,
            market = "US",
            productType = "Sweatshirt",
            imageRes = R.drawable.img_pod_flight_crew_1796203223569,
            savedAt = "02/12 07:58",
            evidenceSnapshotVi = "Hoạt động 7N: 96 • Tăng trưởng: +68% • Tuổi listing: 19 ngày",
            evidenceSnapshotEn = "7d Activity: 96 • Growth: +68% • Listing age: 19d",
            risk = riskNone,
            collectionIds = listOf("col-q4-shared", "col-flight-shared"),
            note = "Bình: Đã kiểm tra từ khóa, không đụng tên hãng bay. Đề xuất chuyển sang Inkica làm mẫu thêu ngực trái.",
            tags = listOf("Flight Crew", "Embroidery"),
            assigneeName = "Bình Trần",
            status = WorkflowStatus.RESEARCHING,
            workspaceId = "ws-team-vn"
        ),
        SavedResearchItem(
            id = "saved-03",
            entityId = "prod-tiktok-bot-01",
            entityType = EntityType.PRODUCT,
            title = "Sage Organic Botanical Fern Minimalist Tee",
            marketplace = Marketplace.TIKTOK,
            market = "US",
            productType = "T-Shirt",
            imageRes = R.drawable.img_pod_botanical_tee_1796203223746,
            savedAt = "01/12 20:15",
            evidenceSnapshotVi = "Ước tính bán 7N: 135 • Tăng trưởng: — (chưa đủ 2 lần chụp)",
            evidenceSnapshotEn = "Est. 7d Units: 135 • Growth: — (needs 2 snapshots)",
            risk = riskNone,
            collectionIds = listOf("col-personal-ideas"),
            note = "Theo dõi thêm 3 ngày chờ đủ bản chụp thứ 2.",
            tags = listOf("Botanical", "TikTok"),
            assigneeName = "Lan Phạm",
            status = WorkflowStatus.INBOX,
            workspaceId = "ws-personal"
        )
    )

    fun initialActivities(): List<WorkspaceActivity> = listOf(
        WorkspaceActivity("act-1", "ws-team-vn", "Bình Trần", "đã chuyển trạng thái sang Chọn lọc", "moved status to Shortlisted", "Nordic Winter Cabin Ceramic Mug", "02/12 08:25"),
        WorkspaceActivity("act-2", "ws-team-vn", "An Nguyễn", "đã giao bộ sưu tập Nghiên cứu Q4 cho Bình", "assigned Q4 Research collection to Bình", "Nghiên cứu Q4 — Mỹ", "02/12 08:05"),
        WorkspaceActivity("act-3", "ws-team-vn", "Lan Phạm", "đã thêm ghi chú bằng chứng & lưu từ Discovery", "added evidence note & saved from Discovery", "Embroidered Cabin Crew Compass Crewneck", "02/12 07:58")
    )

    fun initialFollows(): List<FollowItem> = listOf(
        FollowItem("fol-1", "niche-winter-cabin-mug", EntityType.NICHE, "Nordic Winter Cabin Ceramic Mug", Marketplace.ETSY, "Tăng trưởng 7N đạt +42% (mới cập nhật)", "7d growth reached +42% (updated)", "02/12 08:10"),
        FollowItem("fol-2", "shop-skyline-stitch", EntityType.SHOP, "SkylineStitchStudio", Marketplace.ETSY, "Phát hiện 2 listing mới quan sát trong tuần", "2 newly observed listings this week", "02/12 07:45"),
        FollowItem("fol-3", "trend-retro-pet-70s", EntityType.TREND, "Retro 70s Sunset Pet Portrait Gifts", null, "Chỉ số Google US tăng lên 84/100", "Google US index rose to 84/100", "02/12 05:00")
    )

    fun initialAlertRules(): List<AlertRule> = listOf(
        AlertRule("ar-1", "Nordic Winter Cabin Ceramic Mug", "Tăng trưởng 7N > +30%", "> +30%", AlertChannel.IN_APP, "Hàng ngày", "22:00–07:00", true, true, AlertDeliveryStatus.DELIVERED),
        AlertRule("ar-2", "SkylineStitchStudio", "Listing mới quan sát", "≥ 1 listing", AlertChannel.TELEGRAM, "Tức thì (Mô phỏng)", "23:00–06:30", true, true, AlertDeliveryStatus.READ),
        AlertRule("ar-3", "flight attendant (Etsy)", "Tín hiệu nhãn hiệu mới", "Bất kỳ cảnh báo", AlertChannel.EMAIL, "Hàng tuần (Mô phỏng)", "Không", false, true, AlertDeliveryStatus.FAILED)
    )

    fun initialAdminRuns(): List<AdminRun> = listOf(
        AdminRun(
            id = "run-etsy-482",
            marketplace = Marketplace.ETSY,
            status = RunStatus.PARTIAL,
            startedAt = "02/12 07:30 UTC",
            lastUsableSnapshot = "02/12 07:50 UTC (giữ nguyên bản chụp sản phẩm hợp lệ)",
            summaryVi = "Thu thập hoàn tất 92% listing; nhánh tag phụ bị giới hạn tốc độ (429). Dữ liệu người bán hiển thị trạng thái Một phần thay vì biến mất hoặc về 0.",
            summaryEn = "92% of listings ingested; secondary tag crawl hit rate limit (429). Seller UI displays Partial freshness while preserving last usable snapshot.",
            stages = listOf(
                RunStage("1. Discovery & Queue", RunStatus.SUCCESS, 1420, 0, "Đã xếp hàng đủ 1,420 từ khóa kích hoạt.", "Queued all 1,420 active keywords."),
                RunStage("2. Listing Fetch", RunStatus.SUCCESS, 1308, 4, "Hoàn tất 1,308 listing; 4 listing đã ẩn trên sàn.", "Fetched 1,308 listings; 4 delisted upstream."),
                RunStage("3. Secondary Tags & Shop Pages", RunStatus.PARTIAL, 210, 62, "62 request gặp HTTP 429; giữ nguyên bản chụp ngày 29/11 cho các trường thiếu.", "62 requests hit HTTP 429; preserved Nov 29 snapshot for missing fields."),
                RunStage("4. Score & Index Publish (score_v2.4)", RunStatus.SUCCESS, 1308, 0, "Đã xuất bản chỉ số có gắn cờ freshness=PARTIAL.", "Published scores tagged with freshness=PARTIAL.")
            )
        ),
        AdminRun(
            id = "run-tiktok-194",
            marketplace = Marketplace.TIKTOK,
            status = RunStatus.SUCCESS,
            startedAt = "02/12 06:00 UTC",
            lastUsableSnapshot = "02/12 06:30 UTC",
            summaryVi = "Hoàn tất thu thập 640 sản phẩm POD Mỹ; phát hiện 48 sản phẩm mới ở bản chụp đầu tiên.",
            summaryEn = "Completed 640 US POD items; 48 new listings captured on first snapshot.",
            stages = listOf(
                RunStage("1. Creator Video Signal", RunStatus.SUCCESS, 640, 0, "Ổn định.", "Healthy."),
                RunStage("2. Snapshot Append & Derive", RunStatus.SUCCESS, 640, 0, "48 item gắn cờ insufficient_history.", "48 items tagged insufficient_history.")
            )
        ),
        AdminRun(
            id = "run-amazon-311",
            marketplace = Marketplace.AMAZON,
            status = RunStatus.RUNNING,
            startedAt = "02/12 08:15 UTC",
            lastUsableSnapshot = "01/12 23:10 UTC",
            summaryVi = "Đang đồng bộ BSR nhóm Merch & Tote Bag US (64%).",
            summaryEn = "Syncing US Merch & Tote Bag BSR snapshots (64%).",
            stages = listOf(
                RunStage("1. BSR Capture", RunStatus.RUNNING, 820, 0, "Đang xử lý lô 3/5.", "Processing batch 3/5.")
            )
        )
    )

    fun initialAdminKeywords(): List<AdminKeyword> = listOf(
        AdminKeyword("kw-1", "flight attendant sweatshirt", Marketplace.ETSY, "US", KeywordLifecycleState.ACTIVE, "Mỗi 6 giờ", "02/12 07:30"),
        AdminKeyword("kw-2", "nordic winter cabin mug", Marketplace.ETSY, "US", KeywordLifecycleState.ACTIVE, "Mỗi 6 giờ", "02/12 07:30"),
        AdminKeyword("kw-3", "sage botanical fern tee", Marketplace.TIKTOK, "US", KeywordLifecycleState.REVIEW, "Mỗi 12 giờ", "02/12 06:00"),
        AdminKeyword("kw-4", "retro 70s golden retriever tote", Marketplace.AMAZON, "US", KeywordLifecycleState.SUGGESTION, "Chờ duyệt", "—"),
        AdminKeyword("kw-5", "vintage airline crew tee", Marketplace.ETSY, "US", KeywordLifecycleState.PAUSED, "Tạm dừng (Rủi ro TM)", "29/11 18:00")
    )

    fun initialDataHealthIssues(): List<DataHealthIssue> = listOf(
        DataHealthIssue("dh-1", Marketplace.ETSY, "rate_limit", 62, "62 trang danh mục shop bị giới hạn tỷ lệ trong Run #482 — đang giữ bản chụp cũ nhất còn hợp lệ.", "62 shop catalog pages rate-limited in Run #482 — serving last usable snapshot.", "02/12 07:50", BadgeTone.MOMENTUM),
        DataHealthIssue("dh-2", Marketplace.AMAZON, "missing_field", 19, "19 listing thiếu trường buyer_activity_7d — hiển thị '—' theo quy tắc BR-001.", "19 listings missing buyer_activity_7d — rendered as '—' per BR-001.", "02/12 07:10", BadgeTone.NEUTRAL),
        DataHealthIssue("dh-3", Marketplace.TIKTOK, "anomalous_delta", 5, "5 sản phẩm có biến động ước tính >500% đã được cách ly chờ xác minh.", "5 items with >500% estimated delta quarantined for review.", "02/12 06:35", BadgeTone.RISK),
        DataHealthIssue("dh-4", Marketplace.ETSY, "duplicate", 11, "11 bản sao gần giống đã được gom về canonical_id (độ tin cậy ≥ 0.92).", "11 near-duplicate listings merged under canonical_id (confidence ≥ 0.92).", "02/12 07:50", BadgeTone.OPPORTUNITY)
    )
}
