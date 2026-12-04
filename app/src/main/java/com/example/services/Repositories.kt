package com.example.services

import com.example.contracts.ActionReceipt
import com.example.contracts.AdminKeyword
import com.example.contracts.AdminRun
import com.example.contracts.AlertRule
import com.example.contracts.ComparisonResult
import com.example.contracts.DataHealthIssue
import com.example.contracts.DemoNetworkState
import com.example.contracts.DemoRole
import com.example.contracts.DiscoveryActionType
import com.example.contracts.DiscoveryCard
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
import com.example.contracts.TrendSource
import com.example.contracts.WorkflowStatus
import com.example.contracts.Workspace
import com.example.contracts.WorkspaceActivity
import com.example.contracts.WorkspaceRole

import com.example.contracts.SortOption

interface DiscoveryRepository {
    suspend fun getFeed(
        entityFilter: EntityType? = null,
        filter: ResearchFilter = ResearchFilter(sort = SortOption.RELEVANCE)
    ): RepoResult<List<DiscoveryCard>>
    suspend fun performAction(cardId: String, action: DiscoveryActionType): RepoResult<ActionReceipt>
    suspend fun undoLastAction(cardId: String, action: DiscoveryActionType): RepoResult<Unit>
}

interface ResearchRepository {
    suspend fun search(filter: ResearchFilter): RepoResult<List<SearchResultItem>>
    suspend fun findExactEntityId(rawQuery: String): Pair<EntityType, String>?
    suspend fun getDetail(entityId: String): RepoResult<EntityDetail>
    suspend fun compare(entityIds: List<String>): RepoResult<ComparisonResult>
    suspend fun listSavedViews(): List<SavedView>
    suspend fun saveView(nameVi: String, nameEn: String, filter: ResearchFilter, isGrid: Boolean): RepoResult<SavedView>
    suspend fun listTrends(source: TrendSource? = null): RepoResult<List<EntityDetail.TrendDetail>>
}

interface WorkspaceRepository {
    suspend fun listWorkspaces(): List<Workspace>
    suspend fun getActiveWorkspace(): Workspace
    suspend fun switchWorkspace(workspaceId: String): Workspace
    suspend fun setDemoWorkspaceRole(role: WorkspaceRole): Workspace
    suspend fun inviteMember(email: String, role: WorkspaceRole): RepoResult<Workspace>
    suspend fun listCollections(workspaceId: String): List<ResearchCollection>
    suspend fun createCollection(name: String, isShared: Boolean): RepoResult<ResearchCollection>
    suspend fun listSavedItems(workspaceId: String): RepoResult<List<SavedResearchItem>>
    suspend fun saveEntity(entityId: String, note: String = "", collectionId: String? = null): RepoResult<SavedResearchItem>
    suspend fun unsaveItem(savedItemId: String): RepoResult<SavedResearchItem>
    suspend fun restoreUnsavedItem(item: SavedResearchItem): RepoResult<SavedResearchItem>
    suspend fun updateSavedItem(
        savedItemId: String,
        note: String? = null,
        status: WorkflowStatus? = null,
        assignee: String? = null,
        collectionIds: List<String>? = null
    ): RepoResult<SavedResearchItem>
    suspend fun listActivity(workspaceId: String): List<WorkspaceActivity>
}

interface AlertRepository {
    suspend fun listFollows(): List<FollowItem>
    suspend fun toggleFollow(entityId: String): RepoResult<Boolean>
    suspend fun listAlertRules(): List<AlertRule>
    suspend fun addAlertRule(rule: AlertRule): RepoResult<AlertRule>
    suspend fun toggleAlertRule(ruleId: String): RepoResult<AlertRule>
}

interface InkicaHandoffRepository {
    suspend fun buildPreview(draft: HandoffDraft): RepoResult<HandoffPreview>
    suspend fun sendHandoff(draft: HandoffDraft): RepoResult<HandoffReceipt>
}

interface AdminRepository {
    suspend fun listRuns(marketplace: Marketplace? = null): RepoResult<List<AdminRun>>
    suspend fun listKeywords(marketplace: Marketplace? = null): RepoResult<List<AdminKeyword>>
    suspend fun updateKeywordState(keywordId: String, state: KeywordLifecycleState): RepoResult<AdminKeyword>
    suspend fun listDataHealth(): RepoResult<List<DataHealthIssue>>
}

interface DemoControlRepository {
    fun getDemoRole(): DemoRole
    fun setDemoRole(role: DemoRole)
    fun getNetworkState(): DemoNetworkState
    fun setNetworkState(state: DemoNetworkState)
    fun getEntitlement(): EntitlementPolicy
    fun getOnboardingPreferences(): OnboardingPreferences
    fun updateOnboardingPreferences(prefs: OnboardingPreferences)
    fun consumeResearchQuota(): Boolean
    fun resetDemo()
}
