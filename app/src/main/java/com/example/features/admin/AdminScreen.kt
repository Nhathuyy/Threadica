package com.example.features.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.contracts.BadgeTone
import com.example.contracts.KeywordLifecycleState
import com.example.contracts.Marketplace
import com.example.contracts.RunStatus
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.SignalPill
import com.example.ui.components.SkeletonCardPlaceholder
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.ThreadicaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    state: ThreadicaUiState,
    onSelectMarketplace: (Marketplace?) -> Unit,
    onUpdateKeywordState: (String, KeywordLifecycleState) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors
    var subTab by remember { mutableIntStateOf(0) }

    if (state.adminRestrictedMessage != null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = ext.riskSubtle,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = state.adminRestrictedMessage,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Runs") }, modifier = Modifier.testTag("admin_tab_runs"))
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Keywords") }, modifier = Modifier.testTag("admin_tab_keywords"))
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("Data Health") }, modifier = Modifier.testTag("admin_tab_health"))
        }

        // Marketplace filter bar for Runs & Keywords
        if (subTab != 2) {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null, Marketplace.ETSY, Marketplace.TIKTOK, Marketplace.AMAZON).forEach { mp ->
                    FilterChip(
                        selected = state.adminMarketplaceFilter == mp,
                        onClick = { onSelectMarketplace(mp) },
                        label = { Text(mp?.displayName ?: ThreadicaStrings.t(lang, "Tất cả", "All")) }
                    )
                }
            }
        }

        if (state.adminLoading) {
            Column(modifier = Modifier.padding(16.dp)) { SkeletonCardPlaceholder() }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (subTab) {
                0 -> {
                    items(state.adminRuns, key = { it.id }) { run ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth().testTag("admin_run_${run.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${run.marketplace.displayName} • ${run.id}", style = MaterialTheme.typography.titleMedium)
                                    val tone = when (run.status) {
                                        RunStatus.SUCCESS -> BadgeTone.OPPORTUNITY
                                        RunStatus.PARTIAL, RunStatus.RUNNING -> BadgeTone.MOMENTUM
                                        RunStatus.FAILED -> BadgeTone.RISK
                                        else -> BadgeTone.NEUTRAL
                                    }
                                    SignalPill(text = run.status.name, tone = tone)
                                }
                                Text(ThreadicaStrings.t(lang, run.summaryVi, run.summaryEn), style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "${ThreadicaStrings.t(lang, "Bản chụp khả dụng gần nhất", "Last usable snapshot")}: ${run.lastUsableSnapshot}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.opportunity
                                )
                                HorizontalDivider(color = ext.border.copy(alpha = 0.6f))
                                run.stages.forEach { st ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(st.name, style = MaterialTheme.typography.labelLarge)
                                            Text("${st.status.name} • ok:${st.processedCount} err:${st.errorCount}", style = MaterialTheme.typography.labelSmall, color = if (st.errorCount > 0) ext.momentum else ext.inkMuted)
                                        }
                                        Text(ThreadicaStrings.t(lang, st.noteVi, st.noteEn), style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    items(state.adminKeywords, key = { it.id }) { kw ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth().testTag("admin_kw_${kw.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(kw.keyword, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${kw.marketplace.displayName} • ${kw.market}", style = MaterialTheme.typography.labelSmall, color = ext.inkMuted)
                                }
                                Text("${ThreadicaStrings.t(lang, "Lịch chạy", "Schedule")}: ${kw.schedule} • Last: ${kw.lastRunAt}", style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    KeywordLifecycleState.entries.forEach { st ->
                                        FilterChip(
                                            selected = kw.state == st,
                                            onClick = { onUpdateKeywordState(kw.id, st) },
                                            label = { Text(st.name, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // Active scoring version audit card (FR-062)
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(ThreadicaStrings.t(lang, "Phiên bản chấm điểm & Nhãn hiện hành (FR-062)", "Active Scoring & Label Versions (FR-062)"), style = MaterialTheme.typography.titleSmall)
                                Text("score_v2.4 (Effective 15/11/2026) • niche_v1.8 (Effective 01/12/2026)", style = MaterialTheme.typography.labelMedium)
                                Text("Audit ref: AUD-2026-12-02-DEMO • No credentials or secrets exposed (FR-063)", style = MaterialTheme.typography.bodySmall, color = ext.inkMuted)
                            }
                        }
                    }
                    items(state.dataHealthIssues, key = { it.id }) { issue ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${issue.marketplace.displayName} • ${issue.category}", style = MaterialTheme.typography.titleSmall)
                                    SignalPill(text = "${issue.affectedCount} items", tone = issue.severity)
                                }
                                Text(ThreadicaStrings.t(lang, issue.summaryVi, issue.summaryEn), style = MaterialTheme.typography.bodySmall)
                                Text("As-of ${issue.asOf}", style = MaterialTheme.typography.labelSmall, color = ext.inkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
