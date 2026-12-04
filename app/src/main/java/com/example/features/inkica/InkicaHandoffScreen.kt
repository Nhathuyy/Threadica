package com.example.features.inkica

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.contracts.BadgeTone
import com.example.contracts.HandoffDraft
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.RiskCautionCard
import com.example.ui.components.SignalPill
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.ThreadicaTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InkicaHandoffScreen(
    state: ThreadicaUiState,
    onUpdateDraft: (HandoffDraft) -> Unit,
    onSend: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val ext = ThreadicaTheme.colors
    val draft = state.handoffDraft
    val preview = state.handoffPreview
    val receipt = state.handoffReceipt

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ThreadicaStrings.t(lang, "Chuyển gói nghiên cứu sang Inkica", "Inkica Handoff Preview")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("inkica_back_btn")) {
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
            if (receipt != null) {
                // Demo Handoff Receipt (FR-051)
                Surface(
                    color = ext.opportunitySubtle,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, ext.opportunity),
                    modifier = Modifier.fillMaxWidth().testTag("inkica_receipt_card")
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = ext.opportunity, modifier = Modifier.size(28.dp))
                            Text(
                                ThreadicaStrings.t(lang, "Đã tạo biên nhận chuyển giao (Mô phỏng)", "Handoff Receipt Created (Demo)"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text("${ThreadicaStrings.t(lang, "Mã biên nhận", "Receipt ID")}: ${receipt.receiptId}", style = MaterialTheme.typography.labelLarge)
                        Text("${ThreadicaStrings.t(lang, "Mục nghiên cứu", "Item")}: ${receipt.itemTitle}", style = MaterialTheme.typography.bodyMedium)
                        Text("${ThreadicaStrings.t(lang, "Đích triển khai", "Target")}: ${receipt.targetProductType} • Market ${receipt.targetMarket}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            ThreadicaStrings.t(
                                lang,
                                "Trạng thái mục trong Đã lưu đã cập nhật sang 'Đã gửi Inkica'. Không có đơn hàng thật nào được tạo trong bản demo này.",
                                "Saved item status updated to 'Sent to Inkica'. No live Inkica project or order was created in this demo."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.inkMuted
                        )
                        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                            Text(ThreadicaStrings.t(lang, "Quay lại", "Done"))
                        }
                    }
                }
                return@Column
            }

            if (draft == null) return@Column

            // Context header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SignalPill(text = "InkicaHandoffPort • Demo Adapter", tone = BadgeTone.MOMENTUM)
                    Text(draft.title, style = MaterialTheme.typography.titleMedium)
                    preview?.let {
                        Text(
                            ThreadicaStrings.t(lang, it.evidenceSummaryVi, it.evidenceSummaryEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.inkMuted
                        )
                    }
                }
            }

            // Target Market selector
            Text(ThreadicaStrings.t(lang, "Thị trường mục tiêu", "Target Market"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("US", "UK", "EU", "CA").forEach { m ->
                    FilterChip(
                        selected = draft.targetMarket == m,
                        onClick = { onUpdateDraft(draft.copy(targetMarket = m)) },
                        label = { Text(m) }
                    )
                }
            }

            // Target Product Type selector
            Text(ThreadicaStrings.t(lang, "Loại sản phẩm POD mục tiêu", "Target POD Product Type"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Sweatshirt", "Hoodie", "T-Shirt", "Mug", "Tote Bag").forEach { pt ->
                    FilterChip(
                        selected = draft.targetProductType == pt,
                        onClick = { onUpdateDraft(draft.copy(targetProductType = pt)) },
                        label = { Text(pt) }
                    )
                }
            }

            // Editable Seller Notes
            OutlinedTextField(
                value = draft.note,
                onValueChange = { onUpdateDraft(draft.copy(note = it)) },
                label = { Text(ThreadicaStrings.t(lang, "Ghi chú hướng dẫn thiết kế & bối cảnh (Bắt buộc ≥ 8 ký tự)", "Design direction & research context (Required ≥ 8 chars)")) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("inkica_note_input")
            )

            // Package attachments
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(ThreadicaStrings.t(lang, "Đính kèm tham chiếu hình ảnh (${preview?.mediaRefCount ?: 0})", "Include media references (${preview?.mediaRefCount ?: 0})"))
                        Switch(checked = draft.includeMediaRefs, onCheckedChange = { onUpdateDraft(draft.copy(includeMediaRefs = it)) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(ThreadicaStrings.t(lang, "Đính kèm liên kết nguồn (${preview?.sourceLinkLabel ?: ""})", "Include source link"), modifier = Modifier.weight(1f))
                        Switch(checked = draft.includeSourceLinks, onCheckedChange = { onUpdateDraft(draft.copy(includeSourceLinks = it)) })
                    }
                }
            }

            preview?.let {
                RiskCautionCard(risk = it.risk, lang = lang)

                // Validation Checklist (FR-050)
                val missing = if (lang == com.example.contracts.AppLanguage.VI) it.missingRequirementsVi else it.missingRequirementsEn
                if (missing.isNotEmpty()) {
                    Surface(
                        color = ext.riskSubtle,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ext.risk, modifier = Modifier.size(18.dp))
                                Text(
                                    ThreadicaStrings.t(lang, "Cần bổ sung ngữ cảnh trước khi gửi", "Complete required context before sending"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.risk
                                )
                            }
                            missing.forEach { msg -> Text("• $msg", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }

            // Mandatory Disclaimer (FR-052)
            Surface(color = ext.surfaceSubtle, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = ext.inkMuted, modifier = Modifier.size(18.dp))
                    Text(
                        ThreadicaStrings.t(
                            lang,
                            "Lưu ý minh bạch (FR-052): Dữ liệu này là bằng chứng nghiên cứu tham khảo. Threadica không cam kết doanh số bán hàng hay đảm bảo an toàn pháp lý/nhãn hiệu.",
                            "Transparency notice (FR-052): This package provides research evidence only. Threadica never guarantees sales outcomes or legal/trademark clearance."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.inkMuted
                    )
                }
            }

            state.handoffError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall, color = ext.risk)
            }

            Button(
                onClick = onSend,
                enabled = (preview?.canSend == true) && !state.handoffSending,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("inkica_send_button")
            ) {
                if (state.handoffSending) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(ThreadicaStrings.t(lang, "Gửi gói nghiên cứu sang Inkica (Mô phỏng)", "Send Package to Inkica (Simulated)"))
                }
            }
        }
    }
}
