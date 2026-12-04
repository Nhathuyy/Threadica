package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contracts.ActionReceipt
import com.example.contracts.AdminKeyword
import com.example.contracts.AdminRun
import com.example.contracts.AlertRule
import com.example.contracts.AppLanguage
import com.example.contracts.ComparisonResult
import com.example.contracts.DataHealthIssue
import com.example.contracts.DemoNetworkState
import com.example.contracts.DemoRole
import com.example.contracts.DiscoveryActionType
import com.example.contracts.DiscoveryCard
import com.example.contracts.DisplayCurrency
import com.example.contracts.EntitlementPolicy
import com.example.contracts.EntityDetail
import com.example.contracts.EntityType
import com.example.contracts.FollowItem
import com.example.contracts.HandoffDraft
import com.example.contracts.HandoffPreview
import com.example.contracts.HandoffReceipt
import com.example.contracts.KeywordLifecycleState
import com.example.contracts.Marketplace
import com.example.contracts.OnboardingPreferences
import com.example.contracts.RepoResult
import com.example.contracts.ResearchCollection
import com.example.contracts.ResearchFilter
import com.example.contracts.SavedResearchItem
import com.example.contracts.SavedView
import com.example.contracts.SearchResultItem
import com.example.contracts.SortOption
import com.example.contracts.TrendSource
import com.example.contracts.WorkflowStatus
import com.example.contracts.Workspace
import com.example.contracts.WorkspaceActivity
import com.example.contracts.WorkspaceRole
import com.example.i18n.ThreadicaStrings
import com.example.services.mock.MockThreadicaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab { DISCOVERY, RESEARCH, SAVED, TRENDS, HUB, ADMIN }

sealed class SubScreen {
    data class Detail(val entityId: String) : SubScreen()
    data object Workspace : SubScreen()
    data object Alerts : SubScreen()
    data object Plans : SubScreen()
    data class InkicaHandoff(val itemId: String, val title: String, val productType: String, val market: String, val note: String) : SubScreen()
    data object Onboarding : SubScreen()
    data object Playbook : SubScreen()
}

data class BannerAlert(
    val message: String,
    val isWarning: Boolean = true,
    val isRestricted: Boolean = false,
    val isOffline: Boolean = false
)

data class UndoPrompt(
    val message: String,
    val cardId: String? = null,
    val cardAction: DiscoveryActionType? = null,
    val unsavedItem: SavedResearchItem? = null
)

data class ThreadicaUiState(
    val language: AppLanguage = AppLanguage.VI,
    val currency: DisplayCurrency = DisplayCurrency.USD,
    val darkTheme: Boolean = true,
    val demoRole: DemoRole = DemoRole.PAID,
    val networkState: DemoNetworkState = DemoNetworkState.NORMAL,
    val entitlement: EntitlementPolicy = EntitlementPolicy(
        role = DemoRole.PAID,
        planNameVi = "Paid Seller (Pro)",
        planNameEn = "Paid Seller (Pro)",
        canCompareAdvanced = true,
        canExport = true,
        canShareWorkspaceCollections = true,
        canAccessAdmin = false,
        dailyResearchQuotaUsed = 2,
        dailyResearchQuotaLimit = 100,
        quotaResetLabel = "00:00 UTC"
    ),
    val onboarding: OnboardingPreferences = OnboardingPreferences(),
    val activeTab: MainTab = MainTab.DISCOVERY,
    val subScreenStack: List<SubScreen> = emptyList(),
    val showDemoSheet: Boolean = false,

    // Discovery
    val discoveryCards: List<DiscoveryCard> = emptyList(),
    val discoveryIndex: Int = 0,
    val discoveryEntityFilter: EntityType? = null,
    val discoveryFilter: ResearchFilter = ResearchFilter(timeframeDays = 2, sort = SortOption.RELEVANCE),
    val discoveryLoading: Boolean = true,
    val discoveryBanner: BannerAlert? = null,
    val discoveryError: String? = null,
    val evidenceCard: DiscoveryCard? = null,

    // Research
    val researchFilter: ResearchFilter = ResearchFilter(),
    val researchResults: List<SearchResultItem> = emptyList(),
    val researchLoading: Boolean = false,
    val researchBanner: BannerAlert? = null,
    val researchError: String? = null,
    val isGridView: Boolean = false,
    val savedViews: List<SavedView> = emptyList(),
    val compareIds: List<String> = emptyList(),
    val comparisonResult: ComparisonResult? = null,
    val comparisonError: String? = null,

    // Saved & Workspace
    val workspaces: List<Workspace> = emptyList(),
    val activeWorkspace: Workspace? = null,
    val collections: List<ResearchCollection> = emptyList(),
    val selectedCollectionId: String? = null,
    val savedItems: List<SavedResearchItem> = emptyList(),
    val savedLoading: Boolean = false,
    val savedBanner: BannerAlert? = null,
    val activities: List<WorkspaceActivity> = emptyList(),

    // Trends
    val trendSourceFilter: TrendSource? = null,
    val trends: List<EntityDetail.TrendDetail> = emptyList(),
    val trendsLoading: Boolean = false,
    val trendsBanner: BannerAlert? = null,

    // Alerts
    val follows: List<FollowItem> = emptyList(),
    val alertRules: List<AlertRule> = emptyList(),

    // Detail
    val currentDetail: EntityDetail? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null,

    // Inkica Handoff
    val handoffDraft: HandoffDraft? = null,
    val handoffPreview: HandoffPreview? = null,
    val handoffReceipt: HandoffReceipt? = null,
    val handoffSending: Boolean = false,
    val handoffError: String? = null,

    // Admin
    val adminMarketplaceFilter: Marketplace? = null,
    val adminRuns: List<AdminRun> = emptyList(),
    val adminKeywords: List<AdminKeyword> = emptyList(),
    val dataHealthIssues: List<DataHealthIssue> = emptyList(),
    val adminLoading: Boolean = false,
    val adminRestrictedMessage: String? = null,

    // Feedback
    val undoPrompt: UndoPrompt? = null,
    val snackbarMessage: String? = null
) {
    val activeSubScreen: SubScreen? get() = subScreenStack.lastOrNull()
}

class ThreadicaViewModel(
    private val repo: MockThreadicaRepository = MockThreadicaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ThreadicaUiState())
    val uiState: StateFlow<ThreadicaUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    private fun t(vi: String, en: String): String =
        ThreadicaStrings.t(_uiState.value.language, vi, en)

    fun refreshAll() {
        syncMeta()
        loadDiscovery(resetIndex = false)
        loadResearch()
        loadWorkspaceAndSaved()
        loadTrends()
        loadAlerts()
        if (repo.getEntitlement().canAccessAdmin) {
            loadAdmin()
        }
    }

    private fun syncMeta() {
        _uiState.update {
            it.copy(
                demoRole = repo.getDemoRole(),
                networkState = repo.getNetworkState(),
                entitlement = repo.getEntitlement(),
                onboarding = repo.getOnboardingPreferences()
            )
        }
    }

    // --- Navigation ---
    fun selectTab(tab: MainTab) {
        if (tab == MainTab.ADMIN && !repo.getEntitlement().canAccessAdmin) {
            showMessage(t("Chỉ vai trò Admin mới có thể mở màn hình Vận hành.", "Only Admin role can open Operations."))
            return
        }
        _uiState.update { it.copy(activeTab = tab, subScreenStack = emptyList()) }
        when (tab) {
            MainTab.DISCOVERY -> if (_uiState.value.discoveryCards.isEmpty()) loadDiscovery(false)
            MainTab.RESEARCH -> if (_uiState.value.researchResults.isEmpty()) loadResearch()
            MainTab.SAVED -> loadWorkspaceAndSaved()
            MainTab.TRENDS -> loadTrends()
            MainTab.ADMIN -> loadAdmin()
            MainTab.HUB -> loadWorkspaceAndSaved()
        }
    }

    fun openDetail(entityId: String) {
        _uiState.update {
            it.copy(
                subScreenStack = it.subScreenStack + SubScreen.Detail(entityId),
                detailLoading = true,
                detailError = null
            )
        }
        viewModelScope.launch {
            when (val res = repo.getDetail(entityId)) {
                is RepoResult.Success -> _uiState.update { it.copy(currentDetail = res.data, detailLoading = false) }
                is RepoResult.Error -> _uiState.update { it.copy(detailError = t(res.messageVi, res.messageEn), detailLoading = false) }
                is RepoResult.Offline -> _uiState.update { it.copy(detailError = t(res.cachedHintVi, res.cachedHintEn), detailLoading = false) }
                is RepoResult.Restricted -> _uiState.update { it.copy(detailError = t(res.reasonVi, res.reasonEn), detailLoading = false) }
            }
        }
    }

    fun openSubScreen(screen: SubScreen) {
        _uiState.update { it.copy(subScreenStack = it.subScreenStack + screen) }
        when (screen) {
            is SubScreen.InkicaHandoff -> {
                val draft = HandoffDraft(
                    itemId = screen.itemId,
                    title = screen.title,
                    targetMarket = screen.market.ifBlank { "US" },
                    targetProductType = screen.productType.ifBlank { "Sweatshirt" },
                    note = screen.note
                )
                updateHandoffDraft(draft)
            }
            SubScreen.Alerts -> loadAlerts()
            SubScreen.Workspace -> loadWorkspaceAndSaved()
            else -> Unit
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            val popped = if (state.subScreenStack.isNotEmpty()) state.subScreenStack.dropLast(1) else emptyList()
            state.copy(
                subScreenStack = popped,
                handoffReceipt = null,
                handoffError = null
            )
        }
        val top = _uiState.value.activeSubScreen
        if (top is SubScreen.Detail) {
            viewModelScope.launch {
                val res = repo.getDetail(top.entityId)
                if (res is RepoResult.Success) {
                    _uiState.update { it.copy(currentDetail = res.data, detailLoading = false) }
                }
            }
        }
    }

    // --- Global Controls & Demo Simulator ---
    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.VI) AppLanguage.EN else AppLanguage.VI
        _uiState.update { it.copy(language = next) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
    }

    fun toggleCurrency() {
        val next = if (_uiState.value.currency == DisplayCurrency.USD) DisplayCurrency.VND else DisplayCurrency.USD
        _uiState.update { it.copy(currency = next) }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(darkTheme = !it.darkTheme) }
    }

    fun setShowDemoSheet(show: Boolean) {
        _uiState.update { it.copy(showDemoSheet = show) }
    }

    fun setDemoRole(role: DemoRole) {
        repo.setDemoRole(role)
        syncMeta()
        if (role != DemoRole.ADMIN && _uiState.value.activeTab == MainTab.ADMIN) {
            _uiState.update { it.copy(activeTab = MainTab.DISCOVERY) }
        }
        if (role == DemoRole.ADMIN) loadAdmin()
        showMessage(t("Đã chuyển vai trò Demo: ${role.name}", "Switched Demo Role: ${role.name}"))
    }

    fun setNetworkState(state: DemoNetworkState) {
        repo.setNetworkState(state)
        syncMeta()
        if (state == DemoNetworkState.LOADING) {
            _uiState.update { it.copy(discoveryLoading = true, researchLoading = true, savedLoading = true, trendsLoading = true) }
            return
        }
        loadDiscovery(resetIndex = false)
        loadResearch()
        loadWorkspaceAndSaved()
        loadTrends()
    }

    fun resetDemo() {
        repo.resetDemo()
        _uiState.update {
            ThreadicaUiState(language = it.language, currency = it.currency, darkTheme = it.darkTheme)
        }
        refreshAll()
        showMessage(t("Đã đặt lại toàn bộ dữ liệu Demo.", "Demo state reset to initial fixtures."))
    }

    fun saveOnboarding(prefs: OnboardingPreferences) {
        repo.updateOnboardingPreferences(prefs.copy(completed = true))
        _uiState.update { it.copy(onboarding = prefs.copy(completed = true), language = prefs.language) }
        navigateBack()
        showMessage(t("Đã lưu tùy chọn cá nhân cho Discovery.", "Saved personal Discovery preferences."))
    }

    // --- Discovery ---
    fun setDiscoveryEntityFilter(type: EntityType?) {
        _uiState.update { it.copy(discoveryEntityFilter = type, discoveryIndex = 0) }
        loadDiscovery(resetIndex = true)
    }

    fun updateDiscoveryFilter(transform: (ResearchFilter) -> ResearchFilter) {
        val updated = transform(_uiState.value.discoveryFilter)
        _uiState.update { it.copy(discoveryFilter = updated, discoveryIndex = 0) }
        loadDiscovery(resetIndex = true)
    }

    fun resetDiscoveryFilters() {
        _uiState.update {
            it.copy(
                discoveryEntityFilter = null,
                discoveryFilter = ResearchFilter(timeframeDays = 2, sort = SortOption.RELEVANCE),
                discoveryIndex = 0
            )
        }
        loadDiscovery(resetIndex = true)
    }

    fun loadDiscovery(resetIndex: Boolean = false) {
        _uiState.update { it.copy(discoveryLoading = true, discoveryError = null, discoveryBanner = null) }
        viewModelScope.launch {
            val currentState = _uiState.value
            when (val res = repo.getFeed(currentState.discoveryEntityFilter, currentState.discoveryFilter)) {
                is RepoResult.Success -> {
                    val banner = res.partialBannerVi?.let {
                        BannerAlert(t(it, res.partialBannerEn ?: it), isWarning = true)
                    }
                    _uiState.update { state ->
                        val nextIdx = if (resetIndex) 0 else state.discoveryIndex.coerceAtMost((res.data.size - 1).coerceAtLeast(0))
                        state.copy(
                            discoveryCards = res.data,
                            discoveryIndex = nextIdx,
                            discoveryLoading = false,
                            discoveryBanner = banner
                        )
                    }
                }
                is RepoResult.Restricted -> _uiState.update {
                    it.copy(
                        discoveryLoading = false,
                        discoveryBanner = BannerAlert(t(res.reasonVi, res.reasonEn), isRestricted = true)
                    )
                }
                is RepoResult.Offline -> _uiState.update {
                    it.copy(
                        discoveryLoading = false,
                        discoveryBanner = BannerAlert(t(res.cachedHintVi, res.cachedHintEn), isOffline = true)
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(discoveryLoading = false, discoveryError = t(res.messageVi, res.messageEn))
                }
            }
        }
    }

    fun performDiscoveryAction(card: DiscoveryCard, action: DiscoveryActionType) {
        viewModelScope.launch {
            when (val res = repo.performAction(card.id, action)) {
                is RepoResult.Success -> {
                    val receipt = res.data
                    val msg = t(receipt.messageVi, receipt.messageEn)
                    if (receipt.undoable) {
                        _uiState.update {
                            it.copy(
                                undoPrompt = UndoPrompt(msg, cardId = card.id, cardAction = action),
                                snackbarMessage = null
                            )
                        }
                    } else {
                        showMessage(msg)
                    }
                    loadDiscovery(resetIndex = false)
                    loadWorkspaceAndSaved()
                    loadAlerts()
                }
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Offline -> showMessage(t(res.cachedHintVi, res.cachedHintEn))
            }
        }
    }

    fun executeUndo() {
        val prompt = _uiState.value.undoPrompt ?: return
        _uiState.update { it.copy(undoPrompt = null) }
        viewModelScope.launch {
            if (prompt.cardId != null && prompt.cardAction != null) {
                repo.undoLastAction(prompt.cardId, prompt.cardAction)
                loadDiscovery(resetIndex = false)
                loadWorkspaceAndSaved()
                showMessage(t("Đã hoàn tác thao tác vừa rồi.", "Reverted last action."))
            } else if (prompt.unsavedItem != null) {
                repo.restoreUnsavedItem(prompt.unsavedItem)
                loadWorkspaceAndSaved()
                showMessage(t("Đã khôi phục mục cùng ghi chú & bộ sưu tập.", "Restored item with notes & collections."))
            }
        }
    }

    fun dismissUndo() {
        _uiState.update { it.copy(undoPrompt = null) }
    }

    fun showEvidence(card: DiscoveryCard?) {
        _uiState.update { it.copy(evidenceCard = card) }
    }

    // --- Research ---
    fun updateResearchFilter(transform: (ResearchFilter) -> ResearchFilter) {
        val updated = transform(_uiState.value.researchFilter)
        _uiState.update { it.copy(researchFilter = updated) }
        loadResearch()
    }

    fun submitSearchQuery(query: String) {
        viewModelScope.launch {
            val exact = repo.findExactEntityId(query)
            if (exact != null) {
                openDetail(exact.second)
                return@launch
            }
            updateResearchFilter { it.copy(query = query) }
        }
    }

    fun resetResearchFilters() {
        _uiState.update { it.copy(researchFilter = ResearchFilter(), compareIds = emptyList()) }
        loadResearch()
    }

    fun toggleResearchViewMode() {
        _uiState.update { it.copy(isGridView = !it.isGridView) }
    }

    fun loadResearch() {
        _uiState.update { it.copy(researchLoading = true, researchError = null, researchBanner = null) }
        viewModelScope.launch {
            val views = repo.listSavedViews()
            when (val res = repo.search(_uiState.value.researchFilter)) {
                is RepoResult.Success -> {
                    val banner = res.partialBannerVi?.let {
                        BannerAlert(t(it, res.partialBannerEn ?: it))
                    }
                    _uiState.update {
                        it.copy(
                            researchResults = res.data,
                            savedViews = views,
                            researchLoading = false,
                            researchBanner = banner
                        )
                    }
                }
                is RepoResult.Restricted -> _uiState.update {
                    it.copy(
                        savedViews = views,
                        researchLoading = false,
                        researchBanner = BannerAlert(t(res.reasonVi, res.reasonEn), isRestricted = true)
                    )
                }
                is RepoResult.Offline -> _uiState.update {
                    it.copy(
                        savedViews = views,
                        researchLoading = false,
                        researchBanner = BannerAlert(t(res.cachedHintVi, res.cachedHintEn), isOffline = true)
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(savedViews = views, researchLoading = false, researchError = t(res.messageVi, res.messageEn))
                }
            }
        }
    }

    fun applySavedView(view: SavedView) {
        _uiState.update {
            it.copy(
                researchFilter = view.filter,
                isGridView = view.isGridView
            )
        }
        loadResearch()
        showMessage(t("Đã áp dụng góc nhìn: ${view.nameVi}", "Applied saved view: ${view.nameEn}"))
    }

    fun saveCurrentView(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.saveView(name, name, _uiState.value.researchFilter, _uiState.value.isGridView)
            val views = repo.listSavedViews()
            _uiState.update { it.copy(savedViews = views) }
            showMessage(t("Đã lưu góc nhìn \"$name\".", "Saved view \"$name\"."))
        }
    }

    fun toggleCompareItem(item: SearchResultItem) {
        val current = _uiState.value.compareIds
        if (item.entityId in current) {
            _uiState.update { it.copy(compareIds = current - item.entityId) }
            return
        }
        // Check marketplace compatibility (BR-003)
        val firstExisting = _uiState.value.researchResults.find { it.entityId == current.firstOrNull() }
        if (firstExisting != null && firstExisting.marketplace != item.marketplace) {
            showMessage(
                t(
                    "Chỉ so sánh sản phẩm cùng sàn (${firstExisting.marketplace.displayName}). Chỉ số giữa các sàn không tương đương (BR-003).",
                    "Compare items from the same marketplace (${firstExisting.marketplace.displayName}) only (BR-003)."
                )
            )
            return
        }
        _uiState.update { it.copy(compareIds = (current + item.entityId).take(4)) }
    }

    fun openComparison() {
        viewModelScope.launch {
            when (val res = repo.compare(_uiState.value.compareIds)) {
                is RepoResult.Success -> _uiState.update { it.copy(comparisonResult = res.data, comparisonError = null) }
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                is RepoResult.Offline -> showMessage(t(res.cachedHintVi, res.cachedHintEn))
            }
        }
    }

    fun closeComparison() {
        _uiState.update { it.copy(comparisonResult = null, comparisonError = null) }
    }

    fun clearCompareSelection() {
        _uiState.update { it.copy(compareIds = emptyList(), comparisonResult = null) }
    }

    fun simulateExport() {
        val entitlement = repo.getEntitlement()
        if (!entitlement.canExport) {
            showMessage(
                t(
                    "Xuất CSV yêu cầu gói Paid Seller. Truy vấn và danh sách chọn lọc của bạn vẫn được giữ nguyên.",
                    "CSV export requires Paid Seller. Your query and selections remain preserved."
                )
            )
            return
        }
        if (!repo.consumeResearchQuota()) {
            showMessage(t("Đã hết hạn mức ngày. Truy vấn vẫn được giữ nguyên.", "Daily quota reached. Query preserved."))
            return
        }
        syncMeta()
        showMessage(t("Đã mô phỏng xuất ${_uiState.value.researchResults.size} dòng kết quả (Demo).", "Simulated export of ${_uiState.value.researchResults.size} rows (Demo)."))
    }

    // --- Saved & Workspace ---
    fun loadWorkspaceAndSaved() {
        _uiState.update { it.copy(savedLoading = true, savedBanner = null) }
        viewModelScope.launch {
            val workspaces = repo.listWorkspaces()
            val active = repo.getActiveWorkspace()
            val cols = repo.listCollections(active.id)
            val acts = repo.listActivity(active.id)
            when (val res = repo.listSavedItems(active.id)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        activeWorkspace = active,
                        collections = cols,
                        savedItems = res.data,
                        activities = acts,
                        savedLoading = false,
                        savedBanner = res.partialBannerVi?.let { b -> BannerAlert(t(b, res.partialBannerEn ?: b)) }
                    )
                }
                is RepoResult.Offline -> _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        activeWorkspace = active,
                        collections = cols,
                        activities = acts,
                        savedLoading = false,
                        savedBanner = BannerAlert(t(res.cachedHintVi, res.cachedHintEn), isOffline = true)
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        activeWorkspace = active,
                        savedLoading = false,
                        savedBanner = BannerAlert(t(res.messageVi, res.messageEn))
                    )
                }
                is RepoResult.Restricted -> _uiState.update {
                    it.copy(
                        workspaces = workspaces,
                        activeWorkspace = active,
                        savedLoading = false,
                        savedBanner = BannerAlert(t(res.reasonVi, res.reasonEn), isRestricted = true)
                    )
                }
            }
        }
    }

    fun selectCollectionFilter(collectionId: String?) {
        _uiState.update { it.copy(selectedCollectionId = collectionId) }
    }

    fun saveEntityFromAnywhere(entityId: String, note: String = "", collectionId: String? = null) {
        viewModelScope.launch {
            when (val res = repo.saveEntity(entityId, note, collectionId)) {
                is RepoResult.Success -> {
                    showMessage(t("Đã lưu \"${res.data.title}\" cùng bản chụp bằng chứng.", "Saved \"${res.data.title}\" with evidence snapshot."))
                    loadWorkspaceAndSaved()
                    loadResearch()
                }
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Offline -> showMessage(t(res.cachedHintVi, res.cachedHintEn))
            }
        }
    }

    fun unsaveResearchItem(item: SavedResearchItem) {
        viewModelScope.launch {
            when (val res = repo.unsaveItem(item.id)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            undoPrompt = UndoPrompt(
                                message = t("Đã bỏ lưu \"${item.title}\".", "Unsaved \"${item.title}\"."),
                                unsavedItem = res.data
                            )
                        )
                    }
                    loadWorkspaceAndSaved()
                }
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                else -> Unit
            }
        }
    }

    fun removeFromCollection(item: SavedResearchItem, collectionId: String) {
        // FR-038: Removing from a collection does NOT unsave the item
        val nextCols = item.collectionIds.filterNot { it == collectionId }
        updateSavedItem(item.id, collectionIds = nextCols)
    }

    fun updateSavedItem(
        savedItemId: String,
        note: String? = null,
        status: WorkflowStatus? = null,
        assignee: String? = null,
        collectionIds: List<String>? = null
    ) {
        viewModelScope.launch {
            when (val res = repo.updateSavedItem(savedItemId, note, status, assignee, collectionIds)) {
                is RepoResult.Success -> {
                    loadWorkspaceAndSaved()
                    showMessage(t("Đã cập nhật mục nghiên cứu.", "Updated research item."))
                }
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Offline -> showMessage(t(res.cachedHintVi, res.cachedHintEn))
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
            }
        }
    }

    fun createCollection(name: String, isShared: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            when (val res = repo.createCollection(name.trim(), isShared)) {
                is RepoResult.Success -> {
                    loadWorkspaceAndSaved()
                    showMessage(t("Đã tạo bộ sưu tập \"${res.data.name}\".", "Created collection \"${res.data.name}\"."))
                }
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                is RepoResult.Offline -> showMessage(t(res.cachedHintVi, res.cachedHintEn))
            }
        }
    }

    fun switchWorkspace(workspaceId: String) {
        viewModelScope.launch {
            val ws = repo.switchWorkspace(workspaceId)
            _uiState.update { it.copy(selectedCollectionId = null) }
            loadWorkspaceAndSaved()
            showMessage(t("Đã chuyển workspace: ${ws.name} (tùy chọn cá nhân được giữ nguyên).", "Switched workspace: ${ws.name} (personal preferences preserved)."))
        }
    }

    fun setDemoWorkspaceRole(role: WorkspaceRole) {
        viewModelScope.launch {
            repo.setDemoWorkspaceRole(role)
            loadWorkspaceAndSaved()
            showMessage(t("Quyền workspace hiện tại: ${role.name}", "Active workspace role: ${role.name}"))
        }
    }

    fun inviteWorkspaceMember(email: String, role: WorkspaceRole) {
        if (email.isBlank()) return
        viewModelScope.launch {
            when (val res = repo.inviteMember(email.trim(), role)) {
                is RepoResult.Success -> {
                    loadWorkspaceAndSaved()
                    showMessage(t("Đã mời $email (mô phỏng).", "Invited $email (simulated)."))
                }
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                is RepoResult.Error -> showMessage(t(res.messageVi, res.messageEn))
                else -> Unit
            }
        }
    }

    // --- Trends ---
    fun setTrendSourceFilter(source: TrendSource?) {
        _uiState.update { it.copy(trendSourceFilter = source) }
        loadTrends()
    }

    fun loadTrends() {
        _uiState.update { it.copy(trendsLoading = true, trendsBanner = null) }
        viewModelScope.launch {
            when (val res = repo.listTrends(_uiState.value.trendSourceFilter)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        trends = res.data,
                        trendsLoading = false,
                        trendsBanner = res.partialBannerVi?.let { b -> BannerAlert(t(b, res.partialBannerEn ?: b)) }
                    )
                }
                is RepoResult.Offline -> _uiState.update {
                    it.copy(trendsLoading = false, trendsBanner = BannerAlert(t(res.cachedHintVi, res.cachedHintEn), isOffline = true))
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(trendsLoading = false, trendsBanner = BannerAlert(t(res.messageVi, res.messageEn)))
                }
                is RepoResult.Restricted -> _uiState.update {
                    it.copy(trendsLoading = false, trendsBanner = BannerAlert(t(res.reasonVi, res.reasonEn), isRestricted = true))
                }
            }
        }
    }

    // --- Alerts & Follow ---
    fun loadAlerts() {
        viewModelScope.launch {
            val follows = repo.listFollows()
            val rules = repo.listAlertRules()
            _uiState.update { it.copy(follows = follows, alertRules = rules) }
        }
    }

    fun toggleFollow(entityId: String) {
        viewModelScope.launch {
            when (val res = repo.toggleFollow(entityId)) {
                is RepoResult.Success -> {
                    loadAlerts()
                    loadDiscovery(false)
                    loadResearch()
                    showMessage(if (res.data) t("Đã theo dõi thực thể này.", "Now following entity.") else t("Đã bỏ theo dõi.", "Unfollowed entity."))
                }
                else -> Unit
            }
        }
    }

    fun addAlertRule(rule: AlertRule) {
        viewModelScope.launch {
            repo.addAlertRule(rule)
            loadAlerts()
            showMessage(t("Đã tạo quy tắc cảnh báo (mô phỏng).", "Created simulated alert rule."))
        }
    }

    fun toggleAlertRule(ruleId: String) {
        viewModelScope.launch {
            repo.toggleAlertRule(ruleId)
            loadAlerts()
        }
    }

    // --- Inkica Handoff ---
    fun updateHandoffDraft(draft: HandoffDraft) {
        _uiState.update { it.copy(handoffDraft = draft, handoffError = null) }
        viewModelScope.launch {
            when (val res = repo.buildPreview(draft)) {
                is RepoResult.Success -> _uiState.update { it.copy(handoffPreview = res.data) }
                is RepoResult.Error -> _uiState.update { it.copy(handoffError = t(res.messageVi, res.messageEn)) }
                else -> Unit
            }
        }
    }

    fun sendHandoffToInkica() {
        val draft = _uiState.value.handoffDraft ?: return
        _uiState.update { it.copy(handoffSending = true, handoffError = null) }
        viewModelScope.launch {
            when (val res = repo.sendHandoff(draft)) {
                is RepoResult.Success -> {
                    _uiState.update { it.copy(handoffReceipt = res.data, handoffSending = false) }
                    loadWorkspaceAndSaved()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(handoffSending = false, handoffError = t(res.messageVi, res.messageEn))
                }
                else -> _uiState.update { it.copy(handoffSending = false) }
            }
        }
    }

    // --- Admin ---
    fun setAdminMarketplaceFilter(mp: Marketplace?) {
        _uiState.update { it.copy(adminMarketplaceFilter = mp) }
        loadAdmin()
    }

    fun loadAdmin() {
        _uiState.update { it.copy(adminLoading = true, adminRestrictedMessage = null) }
        viewModelScope.launch {
            val mp = _uiState.value.adminMarketplaceFilter
            val runsRes = repo.listRuns(mp)
            val kwRes = repo.listKeywords(mp)
            val dhRes = repo.listDataHealth()
            if (runsRes is RepoResult.Restricted) {
                _uiState.update {
                    it.copy(adminLoading = false, adminRestrictedMessage = t(runsRes.reasonVi, runsRes.reasonEn))
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    adminRuns = (runsRes as? RepoResult.Success)?.data ?: emptyList(),
                    adminKeywords = (kwRes as? RepoResult.Success)?.data ?: emptyList(),
                    dataHealthIssues = (dhRes as? RepoResult.Success)?.data ?: emptyList(),
                    adminLoading = false
                )
            }
        }
    }

    fun updateKeywordLifecycle(keywordId: String, state: KeywordLifecycleState) {
        viewModelScope.launch {
            when (val res = repo.updateKeywordState(keywordId, state)) {
                is RepoResult.Success -> {
                    loadAdmin()
                    showMessage(t("Đã chuyển trạng thái từ khóa sang ${state.name}.", "Keyword state updated to ${state.name}."))
                }
                is RepoResult.Restricted -> showMessage(t(res.reasonVi, res.reasonEn))
                else -> Unit
            }
        }
    }

    // --- Messages ---
    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
