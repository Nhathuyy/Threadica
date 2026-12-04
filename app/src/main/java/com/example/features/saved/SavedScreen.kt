package com.example.features.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.contracts.AppLanguage
import com.example.contracts.SavedResearchItem
import com.example.contracts.WorkflowStatus
import com.example.i18n.ThreadicaStrings
import com.example.ui.components.SkeletonCardPlaceholder
import com.example.ui.components.StateBannerCard
import com.example.ui.state.ThreadicaUiState
import com.example.ui.theme.CodeMetaStyle
import com.example.ui.theme.ThreadicaTheme
import com.example.ui.theme.TinderBoostPurple
import com.example.ui.theme.TinderGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavedScreen(
    state: ThreadicaUiState,
    onSelectCollection: (String?) -> Unit,
    onCreateCollection: (String, Boolean) -> Unit,
    onUpdateItem: (id: String, note: String?, status: WorkflowStatus?, assignee: String?) -> Unit,
    onRemoveFromCollection: (SavedResearchItem, String) -> Unit,
    onUnsaveItem: (SavedResearchItem) -> Unit,
    onOpenDetail: (String) -> Unit,
    onSendToInkica: (SavedResearchItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val ext = ThreadicaTheme.colors
    var activeSegment by remember { mutableIntStateOf(0) } // 0 = Saved Grid, 1 = Collections, 2 = Activity
    var showCreateColDialog by remember { mutableStateOf(false) }
    var editingNoteItem by remember { mutableStateOf<SavedResearchItem?>(null) }

    val filteredItems = remember(state.savedItems, state.selectedCollectionId) {
        if (state.selectedCollectionId == null) state.savedItems
        else state.savedItems.filter { state.selectedCollectionId in it.collectionIds }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tinder "Likes" Segmented Top Underline Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val segments = listOf(
                0 to ThreadicaStrings.t(lang, "Đã lưu (${filteredItems.size})", "Saved (${filteredItems.size})"),
                1 to ThreadicaStrings.t(lang, "Bộ sưu tập (${state.collections.size})", "Collections (${state.collections.size})"),
                2 to ThreadicaStrings.t(lang, "Nhật ký", "Activity")
            )
            segments.forEach { (idx, label) ->
                val selected = activeSegment == idx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeSegment = idx }
                        .padding(top = 8.dp),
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
                            .background(if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = ext.border)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Workspace subtitle + New Collection CTA
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.activeWorkspace?.name ?: "Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ThreadicaStrings.t(
                                lang,
                                "Vai trò: ${state.activeWorkspace?.currentUserRole?.name ?: "OWNER"} • ${filteredItems.size} ý tưởng",
                                "Role: ${state.activeWorkspace?.currentUserRole?.name ?: "OWNER"} • ${filteredItems.size} items"
                            ),
                            style = CodeMetaStyle,
                            color = ext.inkMuted
                        )
                    }
                    OutlinedButton(
                        onClick = { showCreateColDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.testTag("saved_create_collection_btn")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(ThreadicaStrings.t(lang, "Bộ sưu tập", "Collection"))
                    }
                }
            }

            if (activeSegment == 0) {
                // Collection Filter Pills
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val selected = state.selectedCollectionId == null
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) Color.White else ext.inkMuted,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                                modifier = Modifier.clickable { onSelectCollection(null) }
                            ) {
                                Text(
                                    text = ThreadicaStrings.t(lang, "Tất cả (${state.savedItems.size})", "All (${state.savedItems.size})"),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                        items(state.collections) { col ->
                            val selected = state.selectedCollectionId == col.id
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) Color.White else ext.inkMuted,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                                modifier = Modifier
                                    .clickable { onSelectCollection(col.id) }
                                    .testTag("collection_chip_${col.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (col.isShared) Icons.Outlined.Groups else Icons.Outlined.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text("${col.name} (${col.itemCount})", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                state.savedBanner?.let { banner ->
                    item {
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            StateBannerCard(banner = banner)
                        }
                    }
                }

                if (state.savedLoading) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            SkeletonCardPlaceholder()
                        }
                    }
                } else if (filteredItems.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, ext.border)
                        ) {
                            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    ThreadicaStrings.t(lang, "Chưa có mục nào trong bộ sưu tập này", "No saved items in this collection"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    ThreadicaStrings.t(lang, "Quẹt phải hoặc nhấn Tim ở tab Quẹt để lưu ý tưởng POD vào đây.", "Swipe right or tap Heart in Discovery to save POD ideas here."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.inkMuted
                                )
                            }
                        }
                    }
                } else {
                    // Tinder Gold 2-Column Visual Grid of Saved Cards
                    items(filteredItems.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                TinderSavedGridCard(
                                    item = item,
                                    lang = lang,
                                    selectedCollectionId = state.selectedCollectionId,
                                    onOpenDetail = { onOpenDetail(item.entityId) },
                                    onEditNote = { editingNoteItem = item },
                                    onRemoveFromCollection = { colId -> onRemoveFromCollection(item, colId) },
                                    onUnsave = { onUnsaveItem(item) },
                                    onSendToInkica = { onSendToInkica(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    // Tinder Gold-style Inkica Batch Handoff Banner (matches 00:08)
                    filteredItems.firstOrNull()?.let { firstItem ->
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                                    .clickable { onSendToInkica(firstItem) },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                                            ),
                                            shape = RoundedCornerShape(999.dp)
                                        )
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = ThreadicaStrings.t(
                                                lang,
                                                "Gửi gói bằng chứng nổi bật sang Inkica",
                                                "Send top shortlisted idea to Inkica"
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeSegment == 1) {
                // Collections Segment
                items(state.collections, key = { it.id }) { col ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clickable {
                                onSelectCollection(col.id)
                                activeSegment = 0
                            },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ext.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (col.isShared) ext.opportunitySubtle else ext.primarySubtle,
                                    shape = CircleShape,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (col.isShared) Icons.Outlined.Groups else Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = if (col.isShared) ext.opportunity else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(col.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (col.isShared) ThreadicaStrings.t(lang, "Bộ sưu tập Workspace dùng chung", "Shared Workspace collection")
                                        else ThreadicaStrings.t(lang, "Bộ sưu tập cá nhân", "Personal collection"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.inkMuted
                                    )
                                }
                            }
                            Surface(color = ext.surfaceSubtle, shape = RoundedCornerShape(999.dp)) {
                                Text(
                                    text = "${col.itemCount}",
                                    style = CodeMetaStyle,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Activity Timeline Segment (UJ-03 / FR-040)
                if (state.activities.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ext.border)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Outlined.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                                    Text(
                                        ThreadicaStrings.t(lang, "Nhật ký cộng tác Workspace", "Workspace Activity Timeline"),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                state.activities.forEachIndexed { idx, act ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (idx == 0) ext.opportunity else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                            )
                                            if (idx < state.activities.lastIndex) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(1.5.dp)
                                                        .height(28.dp)
                                                        .background(ext.border)
                                                )
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "${act.actorName} ${ThreadicaStrings.t(lang, act.actionVi, act.actionEn)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${act.targetTitle} • ${act.timestamp}",
                                                style = CodeMetaStyle,
                                                color = ext.inkMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateColDialog) {
        var name by remember { mutableStateOf("") }
        var isShared by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showCreateColDialog = false },
            title = { Text(ThreadicaStrings.t(lang, "Tạo bộ sưu tập mới", "New Collection")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(ThreadicaStrings.t(lang, "Tên bộ sưu tập", "Collection name")) },
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ThreadicaStrings.t(lang, "Chia sẻ trong Workspace", "Share with Workspace"))
                        Switch(checked = isShared, onCheckedChange = { isShared = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateCollection(name, isShared)
                    showCreateColDialog = false
                }) { Text(ThreadicaStrings.t(lang, "Tạo", "Create")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateColDialog = false }) { Text(ThreadicaStrings.t(lang, "Hủy", "Cancel")) }
            }
        )
    }

    editingNoteItem?.let { item ->
        var noteDraft by remember(item.id) { mutableStateOf(item.note) }
        var assigneeDraft by remember(item.id) { mutableStateOf(item.assigneeName ?: "Bình Trần") }
        var statusDraft by remember(item.id) { mutableStateOf(item.status) }
        AlertDialog(
            onDismissRequest = { editingNoteItem = null },
            title = { Text(ThreadicaStrings.t(lang, "Cập nhật nghiên cứu & Trạng thái", "Update Note & Workflow")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text(ThreadicaStrings.t(lang, "Ghi chú nghiên cứu", "Research note")) },
                        minLines = 2
                    )
                    OutlinedTextField(
                        value = assigneeDraft,
                        onValueChange = { assigneeDraft = it },
                        label = { Text(ThreadicaStrings.t(lang, "Người phụ trách", "Assignee")) },
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        WorkflowStatus.entries.forEach { st ->
                            FilterChip(
                                selected = statusDraft == st,
                                onClick = { statusDraft = st },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                label = { Text(ThreadicaStrings.workflowStatusLabel(lang, st), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateItem(item.id, noteDraft, statusDraft, assigneeDraft)
                    editingNoteItem = null
                }) { Text(ThreadicaStrings.t(lang, "Lưu", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteItem = null }) { Text(ThreadicaStrings.t(lang, "Đóng", "Close")) }
            }
        )
    }
}

@Composable
private fun TinderSavedGridCard(
    item: SavedResearchItem,
    lang: AppLanguage,
    selectedCollectionId: String?,
    onOpenDetail: () -> Unit,
    onEditNote: () -> Unit,
    onRemoveFromCollection: (String) -> Unit,
    onUnsave: () -> Unit,
    onSendToInkica: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ThreadicaTheme.colors
    val statusColor = when (item.status) {
        WorkflowStatus.SHORTLISTED, WorkflowStatus.SENT_TO_INKICA -> ext.opportunity
        WorkflowStatus.RESEARCHING -> TinderGold
        else -> ext.inkMuted
    }

    Surface(
        modifier = modifier
            .testTag("saved_item_${item.id}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ext.border)
    ) {
        Column {
            // Tinder Gold 2-col Photo Card Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clickable(onClick = onOpenDetail)
            ) {
                Image(
                    painter = painterResource(id = item.imageRes),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x44000000), Color.Transparent, Color(0xEC07080B))
                            )
                        )
                )

                // Status dot pill top-left
                Surface(
                    color = Color(0xCC111318),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                        Text(
                            text = ThreadicaStrings.workflowStatusLabel(lang, item.status),
                            style = CodeMetaStyle,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.marketplace?.displayName ?: item.entityType.name} • ${item.market}",
                        style = CodeMetaStyle,
                        color = Color(0xFFD0D5E0),
                        maxLines = 1
                    )
                }
            }

            // Compact Note + Action Row
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = item.note.ifBlank { ThreadicaStrings.t(lang, item.evidenceSnapshotVi, item.evidenceSnapshotEn) },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        IconButton(
                            onClick = onEditNote,
                            modifier = Modifier.size(34.dp).testTag("edit_note_${item.id}")
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = ThreadicaStrings.t(lang, "Sửa ghi chú", "Edit note"), modifier = Modifier.size(17.dp))
                        }
                        if (selectedCollectionId != null) {
                            IconButton(
                                onClick = { onRemoveFromCollection(selectedCollectionId) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.FolderOff, contentDescription = ThreadicaStrings.t(lang, "Gỡ khỏi bộ sưu tập", "Remove from collection"), modifier = Modifier.size(17.dp))
                            }
                        }
                        IconButton(
                            onClick = onUnsave,
                            modifier = Modifier.size(34.dp).testTag("unsave_${item.id}")
                        ) {
                            Icon(Icons.Outlined.BookmarkRemove, contentDescription = ThreadicaStrings.t(lang, "Bỏ lưu", "Unsave"), modifier = Modifier.size(17.dp), tint = ext.risk)
                        }
                    }

                    Surface(
                        color = TinderBoostPurple.copy(alpha = 0.2f),
                        contentColor = TinderBoostPurple,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clickable(onClick = onSendToInkica)
                            .testTag("send_inkica_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text("Inkica", style = CodeMetaStyle, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
