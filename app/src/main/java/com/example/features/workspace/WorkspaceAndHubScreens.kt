package com.example.features.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.contracts.AppLanguage
import com.example.contracts.BadgeTone
import com.example.contracts.Marketplace
import com.example.contracts.OnboardingPreferences
import com.example.contracts.WorkspaceRole
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.SignalPill
import com.example.ui.state.SubScreen
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderGold
import com.example.ui.theme.TinderSuperBlue

@Composable
fun AccountHubScreen(
    state: ThreadicaUiState,
    onOpenSubScreen: (SubScreen) -> Unit,
    onOpenDemoSheet: () -> Unit,
    onOpenAdminTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors
    val ent = state.entitlement
    val quotaRatio = (ent.dailyResearchQuotaUsed.toFloat() / ent.dailyResearchQuotaLimit.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tinder Profile Header with Ring Avatar + Overlapping Quota Pill + Verified Studio Name (00:13)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, ext.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MaterialTheme.colorScheme.primary, TinderGold)
                                )
                            )
                            .padding(3.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_threadica_icon_clean),
                            contentDescription = "Workspace Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.offset(y = 8.dp)
                    ) {
                        Text(
                            text = "${ent.dailyResearchQuotaUsed}/${ent.dailyResearchQuotaLimit} QUOTA",
                            style = CodeMetaStyle,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.activeWorkspace?.name ?: "Threadica Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = TinderSuperBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SignalPill(
                        text = ThreadicaStrings.t(lang, ent.planNameVi, ent.planNameEn),
                        tone = BadgeTone.OPPORTUNITY
                    )
                    SignalPill(
                        text = state.activeWorkspace?.currentUserRole?.name ?: "OWNER",
                        tone = BadgeTone.NEUTRAL
                    )
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = ThreadicaStrings.t(lang, "Hạn mức nghiên cứu ngày", "Daily Research Quota"),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.inkMuted
                        )
                        Text(
                            text = "${ent.dailyResearchQuotaUsed} / ${ent.dailyResearchQuotaLimit} • ${ent.quotaResetLabel}",
                            style = CodeMetaStyle,
                            color = ext.inkMuted
                        )
                    }
                    LinearProgressIndicator(
                        progress = { quotaRatio },
                        color = ext.opportunity,
                        trackColor = ext.surfaceSubtle,
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }

        // Tinder 2-Column Dark Action Bento Grid (matches Profile feature grid 00:13)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileBentoTile(
                icon = Icons.Outlined.Groups,
                accent = TinderSuperBlue,
                title = ThreadicaStrings.t(lang, "Workspace", "Workspace"),
                subtitle = ThreadicaStrings.t(lang, "Thành viên & Quyền", "Members & Roles"),
                tag = "hub_workspace_btn",
                onClick = { onOpenSubScreen(SubScreen.Workspace) },
                modifier = Modifier.weight(1f)
            )
            ProfileBentoTile(
                icon = Icons.Outlined.NotificationsActive,
                accent = MaterialTheme.colorScheme.primary,
                title = ThreadicaStrings.t(lang, "Cảnh báo", "Alerts"),
                subtitle = ThreadicaStrings.t(lang, "${state.follows.size} theo dõi • ${state.alertRules.size} luật", "${state.follows.size} follows • ${state.alertRules.size} rules"),
                tag = "hub_alerts_btn",
                onClick = { onOpenSubScreen(SubScreen.Alerts) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileBentoTile(
                icon = Icons.AutoMirrored.Outlined.Send,
                accent = TinderBoostPurple,
                title = ThreadicaStrings.t(lang, "Gửi Inkica", "Inkica Handoff"),
                subtitle = ThreadicaStrings.t(lang, "Gói bằng chứng POD", "POD Evidence Pack"),
                tag = "hub_inkica_btn",
                onClick = {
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
                },
                modifier = Modifier.weight(1f)
            )
            ProfileBentoTile(
                icon = Icons.Outlined.Tune,
                accent = ext.opportunity,
                title = ThreadicaStrings.t(lang, "Tiêu chí quẹt", "Discovery Setup"),
                subtitle = state.onboarding.targetMarkets.joinToString(", ") + " • " + state.onboarding.productTypes.take(2).joinToString(", "),
                tag = "hub_onboarding_btn",
                onClick = { onOpenSubScreen(SubScreen.Onboarding) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileBentoTile(
                icon = Icons.Outlined.Science,
                accent = TinderGold,
                title = ThreadicaStrings.t(lang, "Mô phỏng Demo", "Demo Simulator"),
                subtitle = ThreadicaStrings.t(lang, "Role / Trạng thái mạng", "Roles / Network States"),
                tag = "hub_demo_btn",
                onClick = onOpenDemoSheet,
                modifier = Modifier.weight(1f)
            )
            ProfileBentoTile(
                icon = Icons.Outlined.MenuBook,
                accent = TinderSuperBlue,
                title = ThreadicaStrings.t(lang, "Kịch bản Seller & BA", "Seller & BA Playbook"),
                subtitle = ThreadicaStrings.t(lang, "Tìm kiếm & Test 1 chạm", "1-tap Workflows & QA"),
                tag = "hub_playbook_btn",
                onClick = { onOpenSubScreen(SubScreen.Playbook) },
                modifier = Modifier.weight(1f)
            )
        }

        if (state.entitlement.canAccessAdmin) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileBentoTile(
                    icon = Icons.Outlined.AdminPanelSettings,
                    accent = MaterialTheme.colorScheme.primary,
                    title = ThreadicaStrings.t(lang, "Vận hành Admin", "Admin Ops"),
                    subtitle = ThreadicaStrings.t(lang, "Runs / Keywords / Health", "Runs / Keywords / Health"),
                    tag = "hub_admin_btn",
                    onClick = onOpenAdminTab,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.weight(1f))
            }
        }

        // Tinder Gold-Style Pro Upgrade / Plan Comparison Card (matches 00:13, 01:22)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenSubScreen(SubScreen.Plans) }
                .testTag("hub_plans_btn"),
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Text(
                                text = "THREADICA PRO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                        Surface(color = Color.Black.copy(alpha = 0.14f), shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = ThreadicaStrings.t(lang, "So sánh gói", "Compare Plans"),
                                style = CodeMetaStyle,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = ThreadicaStrings.t(
                            lang,
                            "Mở khóa so sánh cùng sàn không giới hạn, xuất CSV và bộ sưu tập team Workspace.",
                            "Unlock unlimited same-marketplace compare, CSV export, and shared Workspace collections."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1F1600)
                    )
                    Surface(
                        color = Color.White,
                        contentColor = Color.Black,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = ThreadicaStrings.t(lang, "Xem gói & Hạn mức", "View Plans & Quota"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileBentoTile(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkspaceScreen(
    state: ThreadicaUiState,
    onSwitchWorkspace: (String) -> Unit,
    onSetWorkspaceRole: (WorkspaceRole) -> Unit,
    onInviteMember: (String, WorkspaceRole) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val ext = ThreadicaTheme.colors
    var inviteEmail by remember { mutableStateOf("") }
    var inviteRole by remember { mutableStateOf(WorkspaceRole.RESEARCHER) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { Text(ThreadicaStrings.t(lang, "Workspace & Phân quyền", "Workspace & Roles")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(ThreadicaStrings.t(lang, "Chuyển Workspace hoạt động", "Switch Active Workspace"), style = MaterialTheme.typography.titleSmall)
            Text(
                ThreadicaStrings.t(
                    lang,
                    "Đổi workspace sẽ cập nhật bộ sưu tập dùng chung nhưng giữ nguyên tùy chọn cá nhân của bạn.",
                    "Switching workspace updates shared collections while keeping personal preferences intact."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ext.inkMuted
            )
            state.workspaces.forEach { ws ->
                val isActive = ws.id == state.activeWorkspace?.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSwitchWorkspace(ws.id) }
                        .testTag("ws_switch_${ws.id}"),
                    color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isActive) MaterialTheme.colorScheme.primary else ext.border)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(ws.name, style = MaterialTheme.typography.titleMedium)
                            Text("${ws.planLabel} • Market ${ws.market} • ${ws.members.size} members", style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                        }
                        if (isActive) SignalPill(text = ThreadicaStrings.t(lang, "Đang chọn", "Active"), tone = BadgeTone.OPPORTUNITY)
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ThreadicaStrings.t(lang, "Thử quyền thành viên trong Workspace (Demo)", "Test Workspace Member Role (Demo)"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        ThreadicaStrings.t(
                            lang,
                            "Chọn Viewer để kiểm chứng chặn chỉnh sửa ở tầng Repository (AD-7).",
                            "Select Viewer to verify repository-enforced read-only restrictions (AD-7)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WorkspaceRole.entries.forEach { role ->
                            FilterChip(
                                selected = state.activeWorkspace?.currentUserRole == role,
                                onClick = { onSetWorkspaceRole(role) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text(role.name) },
                                modifier = Modifier.testTag("ws_role_${role.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            Text(ThreadicaStrings.t(lang, "Thành viên Workspace", "Members"), style = MaterialTheme.typography.titleSmall)
            state.activeWorkspace?.members?.forEach { member ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = member.name + if (member.isCurrentUser) " (${ThreadicaStrings.t(lang, "Bạn", "You")})" else "",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(member.email, style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                        }
                        SignalPill(text = member.role.name, tone = if (member.role == WorkspaceRole.VIEWER) BadgeTone.NEUTRAL else BadgeTone.OPPORTUNITY)
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Mời thành viên mới (Mô phỏng)", "Invite Member (Simulated)"), style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = inviteEmail,
                        onValueChange = { inviteEmail = it },
                        label = { Text("Email") },
                        placeholder = { Text("minh@studio-demo.local") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(WorkspaceRole.MANAGER, WorkspaceRole.RESEARCHER, WorkspaceRole.VIEWER).forEach { r ->
                            FilterChip(selected = inviteRole == r, onClick = { inviteRole = r }, label = { Text(r.name) })
                        }
                    }
                    Button(
                        onClick = {
                            onInviteMember(inviteEmail, inviteRole)
                            inviteEmail = ""
                        },
                        enabled = inviteEmail.contains("@"),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(ThreadicaStrings.t(lang, "Gửi lời mời", "Send Invite"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initial: OnboardingPreferences,
    onSave: (OnboardingPreferences) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var draft by remember(initial) { mutableStateOf(initial) }
    val lang = draft.language
    val ext = ThreadicaTheme.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { Text(ThreadicaStrings.t(lang, "Tiêu chí Discovery", "Discovery Criteria")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Matches Tinder iOS Settings top-right "Done/Xong" pill (00:18, 01:28)
                    TextButton(onClick = { onSave(draft) }) {
                        Text(
                            text = ThreadicaStrings.t(lang, "Xong", "Done"),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                ThreadicaStrings.t(
                    lang,
                    "Có thể bỏ qua hoặc quay lại bất cứ lúc nào — Threadica luôn giữ mặc định an toàn cho bạn.",
                    "Resumable anytime — safe defaults are preselected so you can start exploring immediately."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ext.inkMuted
            )

            // iOS Dark Grouped Sections (00:18, 01:28)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Ngôn ngữ giao diện", "Interface Language"), style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = draft.language == AppLanguage.VI, onClick = { draft = draft.copy(language = AppLanguage.VI) }, label = { Text("Tiếng Việt") })
                        FilterChip(selected = draft.language == AppLanguage.EN, onClick = { draft = draft.copy(language = AppLanguage.EN) }, label = { Text("English") })
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Thị trường mục tiêu", "Target Markets"), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("US", "UK", "EU", "CA", "AU").forEach { m ->
                            val sel = m in draft.targetMarkets
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    val next = if (sel && draft.targetMarkets.size > 1) draft.targetMarkets - m else draft.targetMarkets + m
                                    draft = draft.copy(targetMarkets = next)
                                },
                                label = { Text(m) }
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Sàn ưu tiên", "Preferred Marketplaces"), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Marketplace.entries.forEach { mp ->
                            val sel = mp in draft.marketplaces
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    val next = if (sel && draft.marketplaces.size > 1) draft.marketplaces - mp else draft.marketplaces + mp
                                    draft = draft.copy(marketplaces = next)
                                },
                                label = { Text(mp.displayName) }
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Loại sản phẩm POD", "POD Product Types"), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sweatshirt", "Hoodie", "T-Shirt", "Mug", "Tote Bag", "Poster").forEach { pt ->
                            val sel = pt in draft.productTypes
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    val next = if (sel && draft.productTypes.size > 1) draft.productTypes - pt else draft.productTypes + pt
                                    draft = draft.copy(productTypes = next)
                                },
                                label = { Text(pt) }
                            )
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Khẩu vị rủi ro nhãn hiệu", "Trademark Risk Posture"), style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("cautious" to ThreadicaStrings.t(lang, "Thận trọng (Khuyên dùng)", "Cautious (Recommended)"), "balanced" to ThreadicaStrings.t(lang, "Cân bằng", "Balanced")).forEach { (k, lbl) ->
                            FilterChip(selected = draft.riskPosture == k, onClick = { draft = draft.copy(riskPosture = k) }, label = { Text(lbl) })
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onSave(draft) },
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_save_btn")
            ) {
                Text(ThreadicaStrings.t(lang, "Lưu & Quay lại Quẹt thẻ", "Save & Return to Discovery"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
