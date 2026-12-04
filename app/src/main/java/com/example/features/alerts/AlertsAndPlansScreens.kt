package com.example.features.alerts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.contracts.AlertChannel
import com.example.contracts.AlertDeliveryStatus
import com.example.contracts.AlertRule
import com.example.contracts.BadgeTone
import com.example.contracts.DemoRole
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.SignalPill
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.ThreadicaTheme
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlertsScreen(
    state: ThreadicaUiState,
    onOpenEntity: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onAddRule: (AlertRule) -> Unit,
    onToggleRule: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val ext = ThreadicaTheme.colors

    var targetTitle by remember { mutableStateOf("flight attendant (Etsy)") }
    var signalType by remember { mutableStateOf("Tăng trưởng 7N > +25%") }
    var selectedChannel by remember { mutableStateOf(AlertChannel.IN_APP) }
    var quietHours by remember { mutableStateOf("22:00–07:00") }
    var isWorkspaceScope by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ThreadicaStrings.t(lang, "Theo dõi & Quy tắc cảnh báo", "Follows & Alert Rules")) },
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
            Surface(color = ext.surfaceSubtle, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    ThreadicaStrings.t(
                        lang,
                        "Kênh In-app, Email và Telegram đều ở chế độ mô phỏng cục bộ (không gửi tin thật).",
                        "In-app, Email, and Telegram channels are simulated locally in this demo."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.inkMuted,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Followed Entities
            Text(ThreadicaStrings.t(lang, "Đang theo dõi (${state.follows.size})", "Followed Entities (${state.follows.size})"), style = MaterialTheme.typography.titleMedium)
            state.follows.forEach { fol ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEntity(fol.entityId) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(fol.title, style = MaterialTheme.typography.titleSmall)
                            Text(ThreadicaStrings.t(lang, fol.lastSignalVi, fol.lastSignalEn), style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                            Text(fol.updatedAt, style = MaterialTheme.typography.labelSmall, color = ext.inkMuted)
                        }
                        OutlinedButton(onClick = { onToggleFollow(fol.entityId) }) {
                            Text(ThreadicaStrings.t(lang, "Bỏ theo dõi", "Unfollow"))
                        }
                    }
                }
            }

            // Active Alert Rules & Delivery States (FR-047)
            Text(ThreadicaStrings.t(lang, "Quy tắc cảnh báo & Trạng thái gửi", "Alert Rules & Delivery History"), style = MaterialTheme.typography.titleMedium)
            state.alertRules.forEach { rule ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.targetTitle, style = MaterialTheme.typography.titleSmall)
                                Text("${rule.signalType} • ${rule.channel.name} • ${rule.frequency}", style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { onToggleRule(rule.id) })
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val statusTone = when (rule.lastDeliveryStatus) {
                                AlertDeliveryStatus.DELIVERED, AlertDeliveryStatus.READ -> BadgeTone.OPPORTUNITY
                                AlertDeliveryStatus.FAILED -> BadgeTone.RISK
                                else -> BadgeTone.NEUTRAL
                            }
                            SignalPill(text = "Status: ${rule.lastDeliveryStatus.name}", tone = statusTone)
                            SignalPill(
                                text = if (rule.isWorkspaceScope) "Workspace" else ThreadicaStrings.t(lang, "Cá nhân", "Personal"),
                                tone = BadgeTone.NEUTRAL
                            )
                            SignalPill(text = ThreadicaStrings.t(lang, "Giờ yên tĩnh: ${rule.quietHours}", "Quiet: ${rule.quietHours}"), tone = BadgeTone.NEUTRAL)
                        }
                    }
                }
            }

            // Quick Alert Rule Builder (FR-044)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ThreadicaStrings.t(lang, "Tạo quy tắc cảnh báo mới", "Create Alert Rule"), style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = targetTitle,
                        onValueChange = { targetTitle = it },
                        label = { Text(ThreadicaStrings.t(lang, "Thực thể / Từ khóa", "Target Entity / Keyword")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = signalType,
                        onValueChange = { signalType = it },
                        label = { Text(ThreadicaStrings.t(lang, "Tín hiệu & ngưỡng", "Signal & Threshold")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertChannel.entries.forEach { ch ->
                            FilterChip(selected = selectedChannel == ch, onClick = { selectedChannel = ch }, label = { Text(ch.name) })
                        }
                    }
                    OutlinedTextField(
                        value = quietHours,
                        onValueChange = { quietHours = it },
                        label = { Text(ThreadicaStrings.t(lang, "Khung giờ yên tĩnh", "Quiet Hours")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ThreadicaStrings.t(lang, "Phạm vi Workspace dùng chung", "Workspace scope"))
                        Switch(checked = isWorkspaceScope, onCheckedChange = { isWorkspaceScope = it })
                    }
                    Button(
                        onClick = {
                            onAddRule(
                                AlertRule(
                                    id = "ar-${UUID.randomUUID().toString().take(5)}",
                                    targetTitle = targetTitle,
                                    signalType = signalType,
                                    thresholdLabel = signalType,
                                    channel = selectedChannel,
                                    frequency = ThreadicaStrings.t(lang, "Hàng ngày (Mô phỏng)", "Daily (Simulated)"),
                                    quietHours = quietHours,
                                    isWorkspaceScope = isWorkspaceScope,
                                    enabled = true,
                                    lastDeliveryStatus = AlertDeliveryStatus.GENERATED
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("create_alert_rule_btn")
                    ) {
                        Text(ThreadicaStrings.t(lang, "Lưu quy tắc cảnh báo", "Save Alert Rule"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(
    state: ThreadicaUiState,
    onSwitchDemoRole: (DemoRole) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val ext = ThreadicaTheme.colors
    val ent = state.entitlement
    val ratio = (ent.dailyResearchQuotaUsed.toFloat() / ent.dailyResearchQuotaLimit.coerceAtLeast(1)).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ThreadicaStrings.t(lang, "Gói dịch vụ & Hạn mức", "Plans & Quota")) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quota Card (FR-055)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ThreadicaStrings.t(lang, "Hạn mức nghiên cứu hôm nay", "Daily Research Quota"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${ent.dailyResearchQuotaUsed} / ${ent.dailyResearchQuotaLimit} • Reset: ${ent.quotaResetLabel}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Text(
                        ThreadicaStrings.t(
                            lang,
                            "Chạm giới hạn không bao giờ xóa truy vấn, ghi chú hay lựa chọn đang mở của bạn (FR-056).",
                            "Reaching a limit never discards your active query, notes, or selections (FR-056)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                }
            }

            // Trial Card
            PlanComparisonCard(
                title = "Trial Seller",
                priceHint = ThreadicaStrings.t(lang, "Dùng thử • Không thanh toán trong demo", "Trial • No live billing in demo"),
                bullets = listOf(
                    ThreadicaStrings.t(lang, "Discovery thống nhất + Lưu cá nhân", "Unified Discovery + Personal Saved"),
                    ThreadicaStrings.t(lang, "Tối đa 5 lượt hành động tính phí/ngày", "Up to 5 counted actions/day"),
                    ThreadicaStrings.t(lang, "So sánh tối đa 2 mục; chưa mở xuất CSV & bộ sưu tập chia sẻ", "Compare up to 2 items; CSV export & shared collections locked")
                ),
                isCurrent = state.demoRole == DemoRole.TRIAL,
                ctaLabel = ThreadicaStrings.t(lang, "Chuyển mô phỏng Trial", "Simulate Trial"),
                onClick = { onSwitchDemoRole(DemoRole.TRIAL) }
            )

            // Paid Card
            PlanComparisonCard(
                title = "Paid Seller (Pro)",
                priceHint = ThreadicaStrings.t(lang, "Giá thương mại [TBD] • Mô phỏng trực quan", "Commercial price [TBD] • Visual preview"),
                bullets = listOf(
                    ThreadicaStrings.t(lang, "So sánh đa sản phẩm cùng sàn & lưu nhiều Góc nhìn", "Multi-item marketplace compare & unlimited Saved Views"),
                    ThreadicaStrings.t(lang, "Bộ sưu tập dùng chung Workspace + Phân quyền nhóm", "Shared Workspace collections + Team roles"),
                    ThreadicaStrings.t(lang, "Xuất dữ liệu, quy tắc cảnh báo nâng cao & gửi gói Inkica", "Export, advanced alert rules & Inkica handoff")
                ),
                isCurrent = state.demoRole == DemoRole.PAID,
                ctaLabel = ThreadicaStrings.t(lang, "Nâng cấp mô phỏng (Giữ ngữ cảnh)", "Simulate Upgrade (Preserves Work)"),
                onClick = { onSwitchDemoRole(DemoRole.PAID) },
                highlighted = true
            )
        }
    }
}

@Composable
private fun PlanComparisonCard(
    title: String,
    priceHint: String,
    bullets: List<String>,
    isCurrent: Boolean,
    ctaLabel: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    val ext = ThreadicaTheme.colors
    Surface(
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) MaterialTheme.colorScheme.primary else ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (isCurrent) SignalPill(text = "Active", tone = BadgeTone.OPPORTUNITY)
            }
            Text(priceHint, style = MaterialTheme.typography.labelMedium, color = ext.inkMuted)
            bullets.forEach { b -> Text("• $b", style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(4.dp))
            if (isCurrent) {
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text(title) }
            } else {
                Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(ctaLabel) }
            }
        }
    }
}
