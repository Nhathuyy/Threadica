package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.contracts.AppLanguage
import com.example.contracts.DemoRole
import com.example.features.admin.AdminScreen
import com.example.features.alerts.AlertsScreen
import com.example.features.alerts.PlansScreen
import com.example.features.details.EntityDetailScreen
import com.example.features.discovery.DiscoveryScreen
import com.example.features.inkica.InkicaHandoffScreen
import com.example.features.research.ResearchScreen
import com.example.features.saved.SavedScreen
import com.example.features.trends.TrendsScreen
import com.example.features.workspace.AccountHubScreen
import com.example.features.workspace.OnboardingScreen
import com.example.features.workspace.PlaybookScreen
import com.example.features.workspace.WorkspaceScreen
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.DemoControlSheet
import com.example.ui.components.DemoWaterMarkBadge
import com.example.ui.state.MainTab
import com.example.ui.state.SubScreen
import com.example.ui.state.ThreadicaViewModel
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaAppTheme
import com.example.ui.theme.ThreadicaTheme

private data class NavItemSpec(
    val tab: MainTab,
    val labelVi: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadicaApp(vm: ThreadicaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    ThreadicaAppTheme(darkTheme = state.darkTheme) {
        val lang = state.language
        val ext = ThreadicaTheme.colors
        val activeSub = state.activeSubScreen

        if (activeSub != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (activeSub) {
                    is SubScreen.Detail -> EntityDetailScreen(
                        detail = state.currentDetail,
                        loading = state.detailLoading,
                        error = state.detailError,
                        lang = lang,
                        currency = state.currency,
                        onBack = vm::navigateBack,
                        onSave = { id -> vm.saveEntityFromAnywhere(id) },
                        onFollow = vm::toggleFollow,
                        onOpenRelated = vm::openDetail,
                        onSendToInkica = { id, title, pt, mkt ->
                            vm.openSubScreen(SubScreen.InkicaHandoff(id, title, pt, mkt, ""))
                        }
                    )
                    SubScreen.Workspace -> WorkspaceScreen(
                        state = state,
                        onSwitchWorkspace = vm::switchWorkspace,
                        onSetWorkspaceRole = vm::setDemoWorkspaceRole,
                        onInviteMember = vm::inviteWorkspaceMember,
                        onBack = vm::navigateBack
                    )
                    SubScreen.Alerts -> AlertsScreen(
                        state = state,
                        onOpenEntity = vm::openDetail,
                        onToggleFollow = vm::toggleFollow,
                        onAddRule = vm::addAlertRule,
                        onToggleRule = vm::toggleAlertRule,
                        onBack = vm::navigateBack
                    )
                    SubScreen.Plans -> PlansScreen(
                        state = state,
                        onSwitchDemoRole = vm::setDemoRole,
                        onBack = vm::navigateBack
                    )
                    is SubScreen.InkicaHandoff -> InkicaHandoffScreen(
                        state = state,
                        onUpdateDraft = vm::updateHandoffDraft,
                        onSend = vm::sendHandoffToInkica,
                        onBack = vm::navigateBack
                    )
                    SubScreen.Onboarding -> OnboardingScreen(
                        initial = state.onboarding,
                        onSave = vm::saveOnboarding,
                        onBack = vm::navigateBack
                    )
                    SubScreen.Playbook -> PlaybookScreen(
                        state = state,
                        onJumpToTab = { tab -> vm.selectTab(tab) },
                        onRunSearch = { query, mp ->
                            vm.selectTab(MainTab.RESEARCH)
                            vm.updateResearchFilter { it.copy(query = query, marketplace = mp) }
                            if (query.isNotBlank() && mp == null) {
                                vm.submitSearchQuery(query)
                            }
                        },
                        onOpenEntity = vm::openDetail,
                        onOpenSubScreen = vm::openSubScreen,
                        onSetDemoRole = vm::setDemoRole,
                        onSetNetworkState = vm::setNetworkState,
                        onBack = vm::navigateBack
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
            return@ThreadicaAppTheme
        }

        val primaryTabs = remember {
            listOf(
                NavItemSpec(MainTab.DISCOVERY, "Quẹt", "Swipe", Icons.Filled.Whatshot, Icons.Outlined.Whatshot),
                NavItemSpec(MainTab.RESEARCH, "Khám phá", "Explore", Icons.Filled.GridView, Icons.Outlined.GridView),
                NavItemSpec(MainTab.SAVED, "Đã lưu", "Saved", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
                NavItemSpec(MainTab.TRENDS, "Xu hướng", "Trends", Icons.AutoMirrored.Filled.TrendingUp, Icons.AutoMirrored.Outlined.TrendingUp),
                NavItemSpec(MainTab.HUB, "Hồ sơ", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
            )
        }

        val roleShort = when (state.demoRole) {
            DemoRole.TRIAL -> "Trial"
            DemoRole.PAID -> "Paid"
            DemoRole.ADMIN -> "Admin"
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useNavRail = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        Image(
                            painter = painterResource(id = R.drawable.img_threadica_icon_clean),
                            contentDescription = "Threadica logo",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.size(16.dp))
                        primaryTabs.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = ThreadicaStrings.t(lang, item.labelVi, item.labelEn)
                                    )
                                },
                                label = { Text(ThreadicaStrings.t(lang, item.labelVi, item.labelEn)) }
                            )
                        }
                        if (state.entitlement.canAccessAdmin) {
                            HorizontalDivider(modifier = Modifier.width(44.dp).padding(vertical = 8.dp), color = ext.border)
                            NavigationRailItem(
                                selected = state.activeTab == MainTab.ADMIN,
                                onClick = { vm.selectTab(MainTab.ADMIN) },
                                icon = { Icon(Icons.Outlined.AdminPanelSettings, contentDescription = "Admin") },
                                label = { Text("Admin") }
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        Column {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Whatshot,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "threadica",
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = (-0.5).sp
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${state.activeWorkspace?.name ?: "Studio"} • ${state.onboarding.targetMarkets.firstOrNull() ?: "US"}",
                                                style = CodeMetaStyle,
                                                color = ext.inkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    if (state.entitlement.canAccessAdmin && !useNavRail) {
                                        Surface(
                                            color = if (state.activeTab == MainTab.ADMIN) MaterialTheme.colorScheme.primary else ext.momentumSubtle,
                                            contentColor = if (state.activeTab == MainTab.ADMIN) Color.White else ext.momentum,
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .padding(end = 6.dp)
                                                .clickable { vm.selectTab(MainTab.ADMIN) }
                                                .testTag("header_admin_pill")
                                        ) {
                                            Text(
                                                text = "Ops",
                                                style = CodeMetaStyle,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, ext.border),
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .clickable(onClick = vm::toggleLanguage)
                                            .testTag("header_lang_toggle")
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.VI) "VI" else "EN",
                                            style = CodeMetaStyle,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.5.dp)
                                        )
                                    }
                                    DemoWaterMarkBadge(
                                        roleLabel = roleShort,
                                        networkState = state.networkState,
                                        onClick = { vm.setShowDemoSheet(true) },
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                }
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                            AnimatedVisibility(visible = state.undoPrompt != null) {
                                state.undoPrompt?.let { prompt ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, ext.border),
                                        shadowElevation = 6.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = prompt.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row {
                                                TextButton(
                                                    onClick = vm::executeUndo,
                                                    modifier = Modifier.testTag("undo_action_button")
                                                ) {
                                                    Text(
                                                        ThreadicaStrings.t(lang, "HOÀN TÁC", "UNDO"),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                TextButton(onClick = vm::dismissUndo) {
                                                    Text(
                                                        ThreadicaStrings.t(lang, "Đóng", "OK"),
                                                        color = ext.inkMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (!useNavRail) {
                                HorizontalDivider(color = ext.border.copy(alpha = 0.65f))
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier.navigationBarsPadding()
                                ) {
                                    primaryTabs.forEach { item ->
                                        val selected = state.activeTab == item.tab
                                        val lbl = ThreadicaStrings.t(lang, item.labelVi, item.labelEn)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { vm.selectTab(item.tab) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = Color.Transparent,
                                                unselectedIconColor = ext.inkMuted,
                                                unselectedTextColor = ext.inkMuted
                                            ),
                                            icon = {
                                                Icon(
                                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = lbl,
                                                    modifier = Modifier.size(25.dp)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = lbl,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "tabTransition"
                    ) { tab ->
                        when (tab) {
                            MainTab.DISCOVERY -> DiscoveryScreen(
                                state = state,
                                onSelectEntityFilter = vm::setDiscoveryEntityFilter,
                                onUpdateDiscoveryFilter = vm::updateDiscoveryFilter,
                                onResetDiscoveryFilters = vm::resetDiscoveryFilters,
                                onAction = vm::performDiscoveryAction,
                                onOpenDetail = vm::openDetail,
                                onShowEvidence = vm::showEvidence,
                                onRetry = { vm.loadDiscovery(false) },
                                onOpenOnboarding = { vm.openSubScreen(SubScreen.Onboarding) },
                                onNavigateTab = vm::selectTab,
                                onUndo = vm::executeUndo,
                                onSendToInkica = { card ->
                                    vm.openSubScreen(
                                        SubScreen.InkicaHandoff(
                                            itemId = card.entityId,
                                            title = card.title,
                                            productType = card.productType.ifBlank { "Sweatshirt" },
                                            market = card.market,
                                            note = ThreadicaStrings.t(lang, card.reasonSummaryVi, card.reasonSummaryEn)
                                        )
                                    )
                                }
                            )
                            MainTab.RESEARCH -> ResearchScreen(
                                state = state,
                                onSubmitQuery = vm::submitSearchQuery,
                                onUpdateFilter = vm::updateResearchFilter,
                                onResetFilters = vm::resetResearchFilters,
                                onToggleViewMode = vm::toggleResearchViewMode,
                                onApplySavedView = vm::applySavedView,
                                onSaveCurrentView = vm::saveCurrentView,
                                onToggleCompare = vm::toggleCompareItem,
                                onOpenCompare = vm::openComparison,
                                onCloseCompare = vm::closeComparison,
                                onClearCompare = vm::clearCompareSelection,
                                onSaveEntity = { id -> vm.saveEntityFromAnywhere(id) },
                                onOpenDetail = vm::openDetail,
                                onExport = vm::simulateExport,
                                onRetry = vm::loadResearch
                            )
                            MainTab.SAVED -> SavedScreen(
                                state = state,
                                onSelectCollection = vm::selectCollectionFilter,
                                onCreateCollection = vm::createCollection,
                                onUpdateItem = { id, note, st, assignee ->
                                    vm.updateSavedItem(id, note = note, status = st, assignee = assignee)
                                },
                                onRemoveFromCollection = vm::removeFromCollection,
                                onUnsaveItem = vm::unsaveResearchItem,
                                onOpenDetail = vm::openDetail,
                                onSendToInkica = { item ->
                                    vm.openSubScreen(
                                        SubScreen.InkicaHandoff(
                                            itemId = item.id,
                                            title = item.title,
                                            productType = item.productType,
                                            market = item.market,
                                            note = item.note
                                        )
                                    )
                                }
                            )
                            MainTab.TRENDS -> TrendsScreen(
                                state = state,
                                onSelectSource = vm::setTrendSourceFilter,
                                onOpenTrend = vm::openDetail,
                                onOpenAlerts = { vm.openSubScreen(SubScreen.Alerts) }
                            )
                            MainTab.HUB -> AccountHubScreen(
                                state = state,
                                onOpenSubScreen = vm::openSubScreen,
                                onOpenDemoSheet = { vm.setShowDemoSheet(true) },
                                onOpenAdminTab = { vm.selectTab(MainTab.ADMIN) }
                            )
                            MainTab.ADMIN -> AdminScreen(
                                state = state,
                                onSelectMarketplace = vm::setAdminMarketplaceFilter,
                                onUpdateKeywordState = vm::updateKeywordLifecycle
                            )
                        }
                    }
                }
            }
        }

        if (state.showDemoSheet) {
            DemoControlSheet(
                state = state,
                onDismiss = { vm.setShowDemoSheet(false) },
                onSelectRole = vm::setDemoRole,
                onSelectNetworkState = vm::setNetworkState,
                onToggleLanguage = vm::toggleLanguage,
                onToggleCurrency = vm::toggleCurrency,
                onToggleTheme = vm::toggleDarkTheme,
                onOpenOnboarding = { vm.openSubScreen(SubScreen.Onboarding) },
                onResetDemo = vm::resetDemo,
                onOpenPlaybook = { vm.openSubScreen(SubScreen.Playbook) }
            )
        }
    }
}
