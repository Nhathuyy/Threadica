package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.contracts.AppLanguage
import com.example.contracts.DemoNetworkState
import com.example.contracts.DemoRole
import com.example.contracts.DisplayCurrency
import com.example.i18n.ThreadicaStrings
import com.example.ui.state.SubScreen
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.ThreadicaTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DemoControlSheet(
    state: ThreadicaUiState,
    onDismiss: () -> Unit,
    onSelectRole: (DemoRole) -> Unit,
    onSelectNetworkState: (DemoNetworkState) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleCurrency: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onResetDemo: () -> Unit,
    onOpenPlaybook: () -> Unit = {}
) {
    val lang = state.language
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = ThreadicaStrings.t(lang, "Bảng điều khiển Demo (BR-010)", "Demo Simulator Controls (BR-010)"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = ThreadicaStrings.t(
                        lang,
                        "Tất cả dữ liệu đều là mẫu cục bộ không kết nối trực tiếp Threadica, sàn TMĐT hay Inkica.",
                        "All records are deterministic local mock data — no live Threadica, marketplace, or Inkica calls."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = ThreadicaTheme.colors.inkMuted
                )
            }

            // Demo Role switcher
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = ThreadicaStrings.t(lang, "Vai trò nền tảng (Demo role)", "Platform Demo Role"),
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DemoRole.entries.forEach { role ->
                        val label = when (role) {
                            DemoRole.TRIAL -> "Trial Seller"
                            DemoRole.PAID -> "Paid Seller"
                            DemoRole.ADMIN -> "Admin / Ops"
                        }
                        FilterChip(
                            selected = state.demoRole == role,
                            onClick = { onSelectRole(role) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("demo_role_${role.name.lowercase()}")
                        )
                    }
                }
            }

            // Network / Data State switcher
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = ThreadicaStrings.t(lang, "Trạng thái dữ liệu & mạng (Adapter)", "Repository Data & Network State"),
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DemoNetworkState.entries.forEach { net ->
                        FilterChip(
                            selected = state.networkState == net,
                            onClick = { onSelectNetworkState(net) },
                            label = { Text(net.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            modifier = Modifier.testTag("demo_state_${net.name.lowercase()}")
                        )
                    }
                }
            }

            HorizontalDivider()

            // Locale, Currency, Theme
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.weight(1f).testTag("demo_toggle_lang")
                ) {
                    Text(if (lang == AppLanguage.VI) "Ngôn ngữ: VI" else "Lang: EN")
                }
                OutlinedButton(
                    onClick = onToggleCurrency,
                    modifier = Modifier.weight(1f).testTag("demo_toggle_currency")
                ) {
                    Text(if (state.currency == DisplayCurrency.USD) "Tiền tệ: USD" else "Tiền tệ: VND")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (state.darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = null
                    )
                    Text(
                        text = if (state.darkTheme) " Light" else " Dark",
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenOnboarding()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = null)
                    Text(
                        text = ThreadicaStrings.t(lang, " Onboarding", " Onboarding"),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenPlaybook()
                },
                modifier = Modifier.fillMaxWidth().testTag("demo_open_playbook_btn")
            ) {
                Icon(Icons.Outlined.MenuBook, contentDescription = null)
                Text(
                    text = ThreadicaStrings.t(lang, " Mở kịch bản Seller & BA (Test 1 chạm)", " Open Seller & BA Playbook"),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            Button(
                onClick = {
                    onResetDemo()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ThreadicaTheme.colors.risk),
                modifier = Modifier.fillMaxWidth().testTag("demo_reset_button")
            ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = null)
                Text(
                    text = ThreadicaStrings.t(lang, " Đặt lại toàn bộ Demo", " Reset Demo State"),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
