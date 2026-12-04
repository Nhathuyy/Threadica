package com.example.features.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.DemoNetworkState
import com.example.contracts.DemoRole
import com.example.contracts.Marketplace
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.SignalPill
import com.example.ui.state.MainTab
import com.example.ui.state.SubScreen
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderGold
import com.example.ui.theme.TinderSuperBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaybookScreen(
    state: ThreadicaUiState,
    onJumpToTab: (MainTab) -> Unit,
    onRunSearch: (query: String, marketplace: Marketplace?) -> Unit,
    onOpenEntity: (String) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onSetDemoRole: (DemoRole) -> Unit,
    onSetNetworkState: (DemoNetworkState) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val ext = ThreadicaTheme.colors
    var activeSegment by remember { mutableIntStateOf(0) } // 0 = Seller, 1 = BA

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Column {
                        Text(
                            text = ThreadicaStrings.t(lang, "Góc nhìn Seller & BA", "Seller & BA Playbook"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.demoRole.name} • ${state.networkState.name}",
                            style = CodeMetaStyle,
                            color = ext.inkMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("playbook_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = ThreadicaStrings.t(lang, "Quay lại", "Back"))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tinder-style Segmented Underline Tabs: Seller vs BA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    0 to ThreadicaStrings.t(lang, "Góc nhìn Seller", "Seller Workflow"),
                    1 to ThreadicaStrings.t(lang, "Góc nhìn BA (Test)", "BA Test Cases")
                )
                tabs.forEach { (idx, label) ->
                    val selected = activeSegment == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeSegment = idx }
                            .padding(top = 8.dp)
                            .testTag("playbook_tab_$idx"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onBackground else ext.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        )
                    }
                }
            }
            HorizontalDivider(color = ext.border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeSegment == 0) {
                    // SELLER PERSPECTIVE
                    PlaybookIntroBanner(
                        title = ThreadicaStrings.t(
                            lang,
                            "Quy trình Seller tìm ngách POD nhanh & hứng thú",
                            "Fast, Enjoyable POD Niche Discovery for Sellers"
                        ),
                        body = ThreadicaStrings.t(
                            lang,
                            "Kết hợp quẹt thẻ buổi sáng như Tinder, lọc sạch rủi ro nhãn hiệu trước khi xếp hạng, so sánh cùng sàn và chuyển thẳng gói bằng chứng sang Inkica.",
                            "Swipe curated opportunities like Tinder, pre-filter trademark risks, compare same-marketplace listings, and hand off directly to Inkica."
                        ),
                        accent = MaterialTheme.colorScheme.primary
                    )

                    PlaybookScenarioCard(
                        step = "01",
                        icon = Icons.Filled.Whatshot,
                        accent = MaterialTheme.colorScheme.primary,
                        title = ThreadicaStrings.t(lang, "Quẹt nhanh Discovery & Xem slide bằng chứng", "Quick Swipe & Card Evidence Slide"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Chạm nửa phải ảnh thẻ để lật sang trang chỉ số nguồn. Kéo phải / bấm ♥ để Lưu, kéo trái / bấm ✕ để Bỏ qua 30 ngày, bấm ★ để Theo dõi, bấm ↺ để Hoàn tác ngay nếu lỡ tay.",
                            "Tap right edge of a card to flip to evidence metrics. Swipe right / ♥ to Save, left / ✕ to Skip 30d, ★ to Follow, ↺ to Rewind anytime."
                        ),
                        tip = ThreadicaStrings.t(
                            lang,
                            "Mẹo: Bấm nút ↑ góc dưới phải thẻ để mở hồ sơ chi tiết kèm biểu đồ lịch sử chụp.",
                            "Tip: Tap ↑ on the card corner for full snapshot chart & score reasons."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Mở tab Quẹt", "Open Swipe Deck"),
                        onPrimaryAction = {
                            onSetNetworkState(DemoNetworkState.NORMAL)
                            onJumpToTab(MainTab.DISCOVERY)
                        }
                    )

                    PlaybookScenarioCard(
                        step = "02",
                        icon = Icons.Outlined.Search,
                        accent = ext.opportunity,
                        title = ThreadicaStrings.t(lang, "Tìm kiếm tự nhiên & Bento Khám phá nhanh", "Natural Search & Curated Explore Bento"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Ở tab Khám phá, chạm ngay ô Bento \"Ngách Flight Attendant\" hoặc gõ từ khóa, rồi bấm nút Bộ lọc tròn để lọc loại áo, giá tối đa, hoạt động mua ≥ 30 và loại trừ từ khóa nhạy cảm.",
                            "In Explore, tap a curated Bento tile or search keywords, then use the structured Filter sliders to filter product type, max price, and exclude risky terms."
                        ),
                        tip = ThreadicaStrings.t(
                            lang,
                            "Mẹo: Dùng \"Góc nhìn đã lưu\" để bật lại bộ lọc quen thuộc chỉ với 1 chạm.",
                            "Tip: Tap a Saved View chip to restore your winning filter setup in 1 tap."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Tìm \"flight attendant\"", "Search \"flight attendant\""),
                        onPrimaryAction = {
                            onSetNetworkState(DemoNetworkState.NORMAL)
                            onRunSearch("flight attendant", Marketplace.ETSY)
                        }
                    )

                    PlaybookScenarioCard(
                        step = "03",
                        icon = Icons.Outlined.CompareArrows,
                        accent = TinderSuperBlue,
                        title = ThreadicaStrings.t(lang, "So sánh sản phẩm cùng sàn (BR-003)", "Same-Marketplace Compare (BR-003)"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Tích checkbox trên 2–4 sản phẩm cùng sàn (ví dụ Etsy) để mở bảng so sánh trực diện Giá, HĐ 7N, Tăng trưởng 7N và Tuổi listing.",
                            "Check 2–4 items from the same marketplace (e.g. Etsy) to open side-by-side Price, 7d Activity, Growth, and Listing Age comparison."
                        ),
                        tip = ThreadicaStrings.t(
                            lang,
                            "Lưu ý: Không so sánh chéo Etsy với TikTok Shop vì đơn vị tín hiệu mua khác nhau.",
                            "Note: Cross-marketplace compare is blocked so incompatible signals aren't mixed."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Lọc sàn Etsy để so sánh", "Filter Etsy to Compare"),
                        onPrimaryAction = {
                            onSetNetworkState(DemoNetworkState.NORMAL)
                            onRunSearch("", Marketplace.ETSY)
                        }
                    )

                    PlaybookScenarioCard(
                        step = "04",
                        icon = Icons.Filled.Bolt,
                        accent = TinderBoostPurple,
                        title = ThreadicaStrings.t(lang, "Phân loại Đã lưu & Chuyển sang Inkica", "Shortlist Saved Ideas & Inkica Handoff"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Vào tab Đã lưu dạng lưới 2 cột, sửa ghi chú ý tưởng thiết kế, chuyển trạng thái sang Chọn lọc rồi bấm ⚡ Inkica để kiểm tra gói bằng chứng trước khi gửi.",
                            "In Saved 2-column grid, edit design notes, mark Shortlisted, and tap ⚡ Inkica to validate the evidence package before handoff."
                        ),
                        tip = ThreadicaStrings.t(
                            lang,
                            "Mẹo: Chuyển tab \"Bộ sưu tập\" để lọc riêng mẫu cho team thiết kế.",
                            "Tip: Switch to Collections tab to organize ideas for your design team."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Mở tab Đã lưu", "Open Saved Grid"),
                        onPrimaryAction = { onJumpToTab(MainTab.SAVED) }
                    )

                    PlaybookScenarioCard(
                        step = "05",
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                        accent = TinderGold,
                        title = ThreadicaStrings.t(lang, "Đón sóng Xu hướng & Tạo cảnh báo", "Catch Early Trends & Alert Rules"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Lướt dải tín hiệu nổi bật ở đầu tab Xu hướng (Google, X, Tin tức, Mùa vụ) và bấm nút Cảnh báo góc phải để nhận thông báo khi ngách tăng tốc.",
                            "Browse the top highlight strip in Trends (Google, X, News, Seasons) and open Alerts to set automated signal rules."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Mở Xu hướng", "Open Trends"),
                        onPrimaryAction = { onJumpToTab(MainTab.TRENDS) },
                        secondaryActionLabel = ThreadicaStrings.t(lang, "Cài Cảnh báo", "Alert Rules"),
                        onSecondaryAction = { onOpenSubScreen(SubScreen.Alerts) }
                    )
                } else {
                    // BA PERSPECTIVE
                    PlaybookIntroBanner(
                        title = ThreadicaStrings.t(
                            lang,
                            "Kịch bản kiểm thử BA theo Contract Threadica",
                            "BA Acceptance & Edge-Case Verification Suite"
                        ),
                        body = ThreadicaStrings.t(
                            lang,
                            "Kiểm chứng nhanh các quy tắc nghiệp vụ lõi (BR-001..010, AD-4/7, FR-030) chỉ với 1 chạm mà không cần nhập liệu thủ công.",
                            "Verify core Threadica business rules (BR-001..010, AD-4/7, FR-030) in 1 tap without manual setup."
                        ),
                        accent = TinderSuperBlue
                    )

                    PlaybookScenarioCard(
                        step = "BA-01",
                        icon = Icons.Outlined.BugReport,
                        accent = TinderGold,
                        title = ThreadicaStrings.t(lang, "Thiếu dữ liệu & <2 bản chụp (BR-001 / BR-002)", "Missing Data & <2 Snapshots (BR-001 / BR-002)"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Kiểm tra prod-tiktok-bot-01 (mới có 1 bản chụp → Tăng trưởng phải hiện '—' + giải thích) và prod-amazon-pet-01 (HĐ 7N bị thiếu → hiện '—', tuyệt đối KHÔNG ép thành 0 hay 0%).",
                            "Inspect prod-tiktok-bot-01 (1 snapshot → Growth shows '—' + explanation) and prod-amazon-pet-01 (missing 7d activity → shows '—', never coerced to 0%)."
                        ),
                        primaryActionLabel = "TikTok (<2 snaps)",
                        onPrimaryAction = { onOpenEntity("prod-tiktok-bot-01") },
                        secondaryActionLabel = "Amazon (Missing)",
                        onSecondaryAction = { onOpenEntity("prod-amazon-pet-01") }
                    )

                    PlaybookScenarioCard(
                        step = "BA-02",
                        icon = Icons.Outlined.Storefront,
                        accent = ext.opportunity,
                        title = ThreadicaStrings.t(lang, "Định tuyến Exact ID & Caveat Shop (FR-030)", "Exact ID Routing & Shop Caveat (FR-030)"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Tìm chính xác mã 'prod-etsy-fa-01' phải mở thẳng chi tiết thay vì danh sách; mở Shop phải hiện rõ cảnh báo 'listing quan sát được ≠ toàn bộ catalog shop'.",
                            "Exact query 'prod-etsy-fa-01' must route directly to detail; Shop detail must display 'observed listings ≠ full shop catalog' caveat."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Test Exact ID", "Test Exact ID"),
                        onPrimaryAction = { onRunSearch("prod-etsy-fa-01", null) },
                        secondaryActionLabel = ThreadicaStrings.t(lang, "Mở Shop Caveat", "Open Shop Caveat"),
                        onSecondaryAction = { onOpenEntity("shop-skyline-stitch") }
                    )

                    PlaybookScenarioCard(
                        step = "BA-03",
                        icon = Icons.Outlined.Groups,
                        accent = MaterialTheme.colorScheme.primary,
                        title = ThreadicaStrings.t(lang, "Phân quyền Viewer (AD-7) & Giới hạn Trial", "Viewer Read-Only (AD-7) & Trial Gate"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Chuyển vai trò Workspace sang VIEWER để test chặn chỉnh sửa ghi chú/tạo bộ sưu tập tại tầng Repository; hoặc bật vai trò TRIAL để kiểm chứng chặn Export CSV nhưng vẫn giữ nguyên query.",
                            "Switch workspace role to VIEWER to verify repository-level mutation block, or switch Demo role to TRIAL to test CSV export gating while preserving query."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Mở Workspace Role", "Open Workspace Roles"),
                        onPrimaryAction = { onOpenSubScreen(SubScreen.Workspace) },
                        secondaryActionLabel = ThreadicaStrings.t(lang, "Bật Trial Role", "Switch to Trial"),
                        onSecondaryAction = {
                            onSetDemoRole(DemoRole.TRIAL)
                            onJumpToTab(MainTab.RESEARCH)
                        }
                    )

                    PlaybookScenarioCard(
                        step = "BA-04",
                        icon = Icons.Outlined.WifiOff,
                        accent = ext.risk,
                        title = ThreadicaStrings.t(lang, "Trạng thái Partial / Stale / Offline / Error", "Partial / Stale / Offline / Error States"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Ép trạng thái nguồn để kiểm tra banner cảnh báo Partial (vẫn giữ dữ liệu khả dụng), Offline (dữ liệu đệm cục bộ), hoặc khôi phục Normal.",
                            "Force repository network states to verify Partial degradation banners, Offline cached view, or restore Normal."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Thử Partial", "Force Partial"),
                        onPrimaryAction = {
                            onSetNetworkState(DemoNetworkState.PARTIAL)
                            onJumpToTab(MainTab.DISCOVERY)
                        },
                        secondaryActionLabel = ThreadicaStrings.t(lang, "Thử Offline", "Force Offline"),
                        onSecondaryAction = {
                            onSetNetworkState(DemoNetworkState.OFFLINE)
                            onJumpToTab(MainTab.SAVED)
                        }
                    )

                    PlaybookScenarioCard(
                        step = "BA-05",
                        icon = Icons.Outlined.Shield,
                        accent = TinderBoostPurple,
                        title = ThreadicaStrings.t(lang, "Kiểm tra Inkica Validation & Disclaimers", "Inkica Validation & Legal Disclaimers"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Mở gói chuyển giao Inkica, thử xóa trống ghi chú để kiểm tra validation chặn gửi, và xác nhận 2 disclaimer bắt buộc (không đảm bảo doanh số & cảnh báo TM không phải kết luận pháp lý).",
                            "Open Inkica Handoff, clear note to verify send validation, and inspect mandatory no-sales / non-legal disclaimers."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Mở Inkica Handoff", "Open Inkica Handoff"),
                        onPrimaryAction = {
                            val first = state.savedItems.firstOrNull()
                            onOpenSubScreen(
                                SubScreen.InkicaHandoff(
                                    itemId = first?.id ?: "niche-winter-cabin-mug",
                                    title = first?.title ?: "Nordic Winter Cabin Ceramic Mug",
                                    productType = first?.productType ?: "Mug",
                                    market = first?.market ?: "US",
                                    note = first?.note ?: "Góc thiết kế mùa đông tối giản 2 màu navy."
                                )
                            )
                        }
                    )

                    PlaybookScenarioCard(
                        step = "BA-06",
                        icon = Icons.Outlined.AdminPanelSettings,
                        accent = TinderSuperBlue,
                        title = ThreadicaStrings.t(lang, "Vận hành Admin (Runs / Keywords / Data Health)", "Admin Ops (Runs / Keywords / Data Health)"),
                        howTo = ThreadicaStrings.t(
                            lang,
                            "Kích hoạt vai trò Admin để mở màn hình Ops kiểm tra Etsy run #482 bị PARTIAL ở stage phụ, chuyển vòng đời từ khóa và đối chiếu phiên bản score_v2.4.",
                            "Enable Admin demo role to inspect Etsy partial run #482 stage details, toggle keyword lifecycle states, and audit score_v2.4 health."
                        ),
                        primaryActionLabel = ThreadicaStrings.t(lang, "Bật Admin & Mở Ops", "Enable Admin & Open Ops"),
                        onPrimaryAction = {
                            onSetDemoRole(DemoRole.ADMIN)
                            onJumpToTab(MainTab.ADMIN)
                        }
                    )

                    // Quick reset bar for BA
                    OutlinedButton(
                        onClick = {
                            onSetDemoRole(DemoRole.PAID)
                            onSetNetworkState(DemoNetworkState.NORMAL)
                        },
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(ThreadicaStrings.t(lang, "Khôi phục Paid + Normal để dùng tiếp", "Restore Paid + Normal State"))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybookIntroBanner(
    title: String,
    body: String,
    accent: Color
) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(body, style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
        }
    }
}

@Composable
private fun PlaybookScenarioCard(
    step: String,
    icon: ImageVector,
    accent: Color,
    title: String,
    howTo: String,
    tip: String? = null,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SignalPill(text = step, tone = BadgeTone.NEUTRAL)
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            Text(howTo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)

            if (tip != null) {
                Text(tip, style = CodeMetaStyle, color = accent)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(primaryActionLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text(secondaryActionLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
