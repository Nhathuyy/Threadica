package com.example.features.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.DisplayCurrency
import com.example.contracts.EntityDetail
import com.example.contracts.HistoryPoint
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
import com.example.ui.components.TrendSourceBadge
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderSuperBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EntityDetailScreen(
    detail: EntityDetail?,
    loading: Boolean,
    error: String?,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    onFollow: (String) -> Unit,
    onOpenRelated: (String) -> Unit,
    onSendToInkica: (entityId: String, title: String, productType: String, market: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = ThreadicaTheme.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (detail != null && !loading && error == null) {
                val (pt, mkt) = when (detail) {
                    is EntityDetail.ProductDetail -> detail.productType to detail.market
                    is EntityDetail.NicheDetail -> "Mug" to detail.market
                    is EntityDetail.ShopDetail -> "Sweatshirt" to detail.market
                    is EntityDetail.TrendDetail -> "Tote Bag" to detail.region
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    // Floating Tinder-style circular bottom action dock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, ext.border),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .clickable { onFollow(detail.entityId) }
                                .testTag("detail_follow_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = ThreadicaStrings.t(lang, "Theo dõi", "Follow"),
                                    tint = TinderSuperBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, ext.border),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { onSave(detail.entityId) }
                                .testTag("detail_save_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = ThreadicaStrings.t(lang, "Lưu", "Save"),
                                    tint = ext.opportunity,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, ext.border),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .clickable { onSendToInkica(detail.entityId, detail.title, pt, mkt) }
                                .testTag("detail_inkica_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = ThreadicaStrings.t(lang, "Chuyển sang Inkica", "Send to Inkica"),
                                    tint = TinderBoostPurple,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                loading -> Box(modifier = Modifier.statusBarsPadding().padding(16.dp)) {
                    SkeletonCardPlaceholder()
                }
                error != null -> Box(modifier = Modifier.statusBarsPadding().padding(16.dp)) {
                    ErrorStateCard(
                        message = error,
                        retryLabel = ThreadicaStrings.t(lang, "Quay lại", "Go back"),
                        onRetry = onBack
                    )
                }
                detail != null -> {
                    val trendVideoDuration = (detail as? EntityDetail.TrendDetail)?.videoDurationSec
                    val trendVideoUrl = (detail as? EntityDetail.TrendDetail)?.videoUrl
                    val trendVideoSource = (detail as? EntityDetail.TrendDetail)?.videoSourceLabel
                    var detailVideoPlaying by remember(detail.entityId) { mutableStateOf(true) }
                    var detailVideoMuted by remember(detail.entityId) { mutableStateOf(true) }

                    // Full-bleed Tinder Profile Hero Image / Video with top bar & overlapping collapse ↓ button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                    ) {
                        if (trendVideoDuration != null || !trendVideoUrl.isNullOrBlank()) {
                            DiscoveryVideoMediaLayer(
                                fallbackImageRes = detail.imageRes,
                                imageAlt = detail.title,
                                videoUrl = trendVideoUrl,
                                durationSec = trendVideoDuration ?: 15,
                                sourceLabel = trendVideoSource,
                                isPlaying = detailVideoPlaying,
                                isMuted = detailVideoMuted,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = detail.imageRes),
                                contentDescription = detail.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x99000000), Color.Transparent, Color(0xCC000000))
                                    )
                                )
                        )

                        // Top Segmented Photo Indicator + Type Pill
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(Color.White)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(Color.White.copy(alpha = 0.35f))
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when (detail) {
                                        is EntityDetail.ProductDetail -> MarketplaceLogoBadge(detail.marketplace, darkOverlay = true)
                                        is EntityDetail.ShopDetail -> MarketplaceLogoBadge(detail.marketplace, darkOverlay = true)
                                        is EntityDetail.NicheDetail -> detail.marketplace?.let { MarketplaceLogoBadge(it, darkOverlay = true) }
                                        is EntityDetail.TrendDetail -> detail.newsTrendMeta?.let {
                                            TrendSourceBadge(sources = it.sourceBadges, darkOverlay = true)
                                        }
                                    }
                                    Surface(
                                        color = Color(0xB8111318),
                                        contentColor = Color.White,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                                    ) {
                                        Text(
                                            text = ThreadicaStrings.entityTypeLabel(lang, detail.entityType),
                                            style = CodeMetaStyle,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Surface(
                                    color = Color(0xB8111318),
                                    contentColor = Color.White,
                                    shape = CircleShape,
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clickable(onClick = onBack)
                                        .testTag("detail_back_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowDownward,
                                            contentDescription = ThreadicaStrings.t(lang, "Đóng", "Close"),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom-Left Title + Verified Badge + Freshness + Video Controls
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, end = 72.dp, bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (trendVideoDuration != null) {
                                DiscoveryVideoControlsPill(
                                    durationSec = trendVideoDuration,
                                    sourceLabel = trendVideoSource,
                                    isPlaying = detailVideoPlaying,
                                    isMuted = detailVideoMuted,
                                    lang = lang,
                                    onTogglePlay = { detailVideoPlaying = !detailVideoPlaying },
                                    onToggleMute = { detailVideoMuted = !detailVideoMuted }
                                )
                            }
                            FreshnessPill(freshness = detail.freshness, lang = lang)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = detail.title,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = TinderSuperBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Signature overlapping coral/white circular down-arrow button
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            shape = CircleShape,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-16).dp, y = 20.dp)
                                .size(48.dp)
                                .clickable(onClick = onBack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    // Dark Grouped Profile Cards Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (detail) {
                            is EntityDetail.ProductDetail -> ProductDetailBody(detail, lang, currency, onOpenRelated)
                            is EntityDetail.NicheDetail -> NicheDetailBody(detail, lang, currency, onOpenRelated)
                            is EntityDetail.ShopDetail -> ShopDetailBody(detail, lang, currency, onOpenRelated)
                            is EntityDetail.TrendDetail -> TrendDetailBody(detail, lang, currency, onOpenRelated)
                        }

                        RiskCautionCard(risk = detail.risk, lang = lang)

                        // Full-width Tinder-style utility card rows
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onFollow(detail.entityId) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = TinderSuperBlue)
                                        Text(
                                            ThreadicaStrings.t(lang, "Theo dõi biến động tín hiệu", "Follow signal updates"),
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Text(ThreadicaStrings.t(lang, "Bật", "Follow"), style = CodeMetaStyle, color = TinderSuperBlue)
                                }
                                HorizontalDivider(color = ext.border)
                                val (pt, mkt) = when (detail) {
                                    is EntityDetail.ProductDetail -> detail.productType to detail.market
                                    is EntityDetail.NicheDetail -> "Mug" to detail.market
                                    is EntityDetail.ShopDetail -> "Sweatshirt" to detail.market
                                    is EntityDetail.TrendDetail -> "Tote Bag" to detail.region
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSendToInkica(detail.entityId, detail.title, pt, mkt) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, tint = TinderBoostPurple)
                                        Text(
                                            ThreadicaStrings.t(lang, "Chuyển gói bằng chứng sang Inkica", "Send evidence package to Inkica"),
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Text("Inkica →", style = CodeMetaStyle, color = TinderBoostPurple)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductDetailBody(
    detail: EntityDetail.ProductDetail,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onOpenRelated: (String) -> Unit
) {
    val ext = ThreadicaTheme.colors

    // Identity & Shop lineage card
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenRelated(detail.shopId) }
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MarketplaceLogoMark(marketplace = detail.marketplace, size = 18.dp)
                    Text(
                        "${detail.marketplace.displayName} • ${detail.productType} • ${detail.market}",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    "${detail.sourceListingId} • ${detail.scoringVersion}",
                    style = CodeMetaStyle,
                    color = ext.inkMuted
                )
            }
            Surface(color = ext.primarySubtle, shape = RoundedCornerShape(999.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(detail.shopName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        detail.labels.forEach { SignalBadgeChip(badge = it, lang = lang) }
    }

    // Metrics Card
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                ThreadicaStrings.t(lang, "Chỉ số nguồn & phân loại dữ liệu (FR-032)", "Source Metrics & Lineage (FR-032)"),
                style = MaterialTheme.typography.titleSmall
            )
            detail.metrics.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { metric ->
                        EvidenceMetricTile(metric = metric, lang = lang, currency = currency, modifier = Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    // Snapshot Signal History
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(ThreadicaStrings.t(lang, "Lịch sử bản chụp tín hiệu", "Snapshot Signal History"), style = MaterialTheme.typography.titleSmall)
            if (detail.historyInsufficientReasonVi != null || detail.history.size < 2) {
                Surface(
                    color = ext.momentumSubtle,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ext.momentum.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            detail.historyInsufficientReasonVi ?: "Chưa đủ 2 lần chụp để tính tăng trưởng.",
                            detail.historyInsufficientReasonEn ?: "Need at least 2 snapshots to compute growth."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                SnapshotHistoryChart(points = detail.history)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    detail.history.forEach { pt ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(pt.value?.toString() ?: "—", style = CodeMetaStyle, color = MaterialTheme.colorScheme.onSurface)
                            Text(pt.dateLabel, style = CodeMetaStyle, color = ext.inkMuted)
                        }
                    }
                }
            }
        }
    }

    // Score Reasons (BR-004)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(ThreadicaStrings.t(lang, "Lý do chấm điểm", "Score Reasoning"), style = MaterialTheme.typography.titleSmall)
                Text(detail.scoringVersion, style = CodeMetaStyle, color = MaterialTheme.colorScheme.primary)
            }
            val reasons = if (lang == AppLanguage.VI) detail.scoreReasonsVi else detail.scoreReasonsEn
            reasons.forEach { reason ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(ext.opportunity)
                    )
                    Text(reason, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (detail.similarItemIds.isNotEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ext.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(ThreadicaStrings.t(lang, "Sản phẩm tương tự (giữ bộ lọc sàn)", "Similar Items (Marketplace-scoped)"), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    detail.similarItemIds.forEach { simId ->
                        AssistChip(onClick = { onOpenRelated(simId) }, label = { Text(simId, style = CodeMetaStyle) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NicheDetailBody(
    detail: EntityDetail.NicheDetail,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onOpenRelated: (String) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        detail.demandMetrics.forEach { metric ->
            EvidenceMetricTile(metric = metric, lang = lang, currency = currency, modifier = Modifier.weight(1f))
        }
    }

    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Đánh giá cơ hội (${detail.scoringVersion})", "Evidence-Backed Verdict (${detail.scoringVersion})"),
        body = ThreadicaStrings.t(lang, detail.verdictVi, detail.verdictEn),
        highlight = true
    )
    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Cạnh tranh & độ tập trung", "Competition & Concentration"),
        body = ThreadicaStrings.t(lang, detail.competitionSummaryVi, detail.competitionSummaryEn)
    )
    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Tín hiệu shop nhỏ", "Small-Shop Signals"),
        body = ThreadicaStrings.t(lang, detail.smallShopSignalVi, detail.smallShopSignalEn)
    )
    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Tính mùa vụ", "Seasonality"),
        body = ThreadicaStrings.t(lang, detail.seasonalityVi, detail.seasonalityEn)
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(ThreadicaStrings.t(lang, "Thẻ gợi ý (Suggested tags)", "Suggested Tags"), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            detail.suggestedTags.forEach { tag ->
                SignalPill(text = "#$tag", tone = BadgeTone.NEUTRAL)
            }
        }
    }

    if (detail.relatedProductIds.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(ThreadicaStrings.t(lang, "Sản phẩm mẫu trong ngách", "Related Products in Niche"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.relatedProductIds.forEach { pid ->
                    AssistChip(onClick = { onOpenRelated(pid) }, label = { Text(pid, style = CodeMetaStyle) })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopDetailBody(
    detail: EntityDetail.ShopDetail,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onOpenRelated: (String) -> Unit
) {
    val ext = ThreadicaTheme.colors

    Surface(
        color = ext.momentumSubtle,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ext.momentum.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ext.momentum)
            Text(
                text = ThreadicaStrings.t(lang, detail.caveatVi, detail.caveatEn),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        detail.metrics.forEach { m ->
            EvidenceMetricTile(metric = m, lang = lang, currency = currency, modifier = Modifier.weight(1f))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            ThreadicaStrings.t(lang, "Listing quan sát được (${detail.observedListingCount})", "Observed Listings (${detail.observedListingCount})"),
            style = MaterialTheme.typography.titleSmall
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            detail.observedProductIds.forEach { pid ->
                AssistChip(onClick = { onOpenRelated(pid) }, label = { Text(pid, style = CodeMetaStyle) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrendDetailBody(
    detail: EntityDetail.TrendDetail,
    lang: AppLanguage,
    currency: DisplayCurrency,
    onOpenRelated: (String) -> Unit
) {
    val ext = ThreadicaTheme.colors
    val uriHandler = LocalUriHandler.current
    val newsMeta = detail.newsTrendMeta

    if (newsMeta != null) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ext.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (newsMeta.hasPodSamples) {
                        SignalPill(
                            text = ThreadicaStrings.t(lang, newsMeta.podFitLabelVi, newsMeta.podFitLabelEn),
                            tone = BadgeTone.OPPORTUNITY
                        )
                    }
                    TrendSourceBadge(sources = newsMeta.sourceBadges, darkOverlay = false)
                    SignalPill(
                        text = ThreadicaStrings.t(lang, newsMeta.categoryVi, newsMeta.categoryEn),
                        tone = BadgeTone.NEUTRAL
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { runCatching { uriHandler.openUri(newsMeta.googleTrendsUrl) } },
                        label = { Text("Google Trends") },
                        trailingIcon = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp)) }
                    )
                    AssistChip(
                        onClick = { runCatching { uriHandler.openUri(newsMeta.fbAdsUrl) } },
                        label = { Text(ThreadicaStrings.t(lang, "Quảng cáo FB", "FB Ads")) },
                        trailingIcon = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp)) }
                    )
                }

                if (newsMeta.marketplaceSampleCounts.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = ThreadicaStrings.t(lang, "Mẫu đang bán:", "Active POD samples:"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.inkMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        newsMeta.marketplaceSampleCounts.forEach { (mp, count) ->
                            MarketplaceLogoBadge(
                                marketplace = mp,
                                countLabel = count.toString(),
                                darkOverlay = false,
                                compact = false
                            )
                        }
                    }
                }
            }
        }
    } else {
        SignalPill(text = "${detail.sourceAttribution} • ${detail.region}", tone = BadgeTone.MOMENTUM)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        detail.metrics.forEach { m ->
            EvidenceMetricTile(metric = m, lang = lang, currency = currency, modifier = Modifier.weight(1f))
        }
    }
    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Mức độ phù hợp POD", "POD Product Fit"),
        body = ThreadicaStrings.t(lang, detail.podFitVi, detail.podFitEn),
        highlight = true
    )
    InfoSectionCard(
        title = ThreadicaStrings.t(lang, "Đối chiếu thị trường", "Market Match"),
        body = ThreadicaStrings.t(lang, detail.marketMatchSummaryVi, detail.marketMatchSummaryEn)
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(ThreadicaStrings.t(lang, "Cụm từ liên quan", "Related Terms"), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            detail.relatedTerms.forEach { term -> SignalPill(text = term, tone = BadgeTone.NEUTRAL) }
        }
    }
    if (detail.linkedEntityIds.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(ThreadicaStrings.t(lang, "Thực thể liên kết", "Linked Research Entities"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.linkedEntityIds.forEach { id ->
                    AssistChip(onClick = { onOpenRelated(id) }, label = { Text(id, style = CodeMetaStyle) })
                }
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String, highlight: Boolean = false) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = if (highlight) ext.opportunitySubtle else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (highlight) ext.opportunity.copy(alpha = 0.3f) else ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SnapshotHistoryChart(points: List<HistoryPoint>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = ThreadicaTheme.colors.opportunity
    val gridColor = ThreadicaTheme.colors.border
    val values = points.mapNotNull { it.value }
    if (values.size < 2) return
    val minVal = (values.minOrNull() ?: 0).toFloat()
    val maxVal = (values.maxOrNull() ?: 1).toFloat().coerceAtLeast(minVal + 1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .padding(vertical = 8.dp)
    ) {
        val padH = 10.dp.toPx()
        val usableW = size.width - padH * 2
        val stepX = usableW / (points.size - 1).coerceAtLeast(1)

        listOf(0.25f, 0.6f, 0.95f).forEach { frac ->
            val y = size.height * frac
            drawLine(gridColor.copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
        }

        val linePath = Path()
        val fillPath = Path()
        val coords = mutableListOf<Offset>()
        points.forEachIndexed { idx, pt ->
            val v = (pt.value ?: minVal.toInt()).toFloat()
            val normY = 1f - ((v - minVal) / (maxVal - minVal))
            val x = padH + idx * stepX
            val y = 14f + normY * (size.height - 28f)
            val offset = Offset(x, y)
            coords.add(offset)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        coords.lastOrNull()?.let { last ->
            fillPath.lineTo(last.x, size.height)
            fillPath.close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(linePath, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
        coords.forEach { pt ->
            drawCircle(color = Color.White, radius = 11f, center = pt)
            drawCircle(color = dotColor, radius = 7.5f, center = pt)
        }
    }
}
