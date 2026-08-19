package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.ui.dialogs.CreateEditGroupDialog
import com.example.ui.dialogs.CreateEditItemDialog
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.GroupDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.StacksTheme
import com.example.ui.viewmodel.PersonalViewModel
import com.example.util.ShortcutHelper

class MainActivity : ComponentActivity() {

    private val viewModel: PersonalViewModel by viewModels {
        PersonalViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIntent(intent)

        setContent {
            StacksTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PersonalApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return

        var targetGroupId: Long? = null

        // Try getting group ID from URI data: stacks://group/123
        val data = intent.data
        if (data != null && data.scheme == "stacks" && data.host == "group") {
            targetGroupId = data.lastPathSegment?.toLongOrNull()
        }

        // Fallback to extras
        if (targetGroupId == null || targetGroupId <= 0L) {
            val fromExtra = intent.getLongExtra(ShortcutHelper.EXTRA_GROUP_ID, -1L)
            if (fromExtra > 0L) {
                targetGroupId = fromExtra
            } else {
                val fromStringExtra = intent.getStringExtra(ShortcutHelper.EXTRA_GROUP_ID)?.toLongOrNull()
                if (fromStringExtra != null && fromStringExtra > 0L) {
                    targetGroupId = fromStringExtra
                }
            }
        }

        if (targetGroupId != null && targetGroupId > 0L) {
            viewModel.selectGroup(targetGroupId)
        }
    }
}

@Composable
fun PersonalApp(viewModel: PersonalViewModel) {
    val context = LocalContext.current

    val allGroups by viewModel.allGroups.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val filteredGroups by viewModel.filteredGroups.collectAsStateWithLifecycle()
    val selectedGroupId by viewModel.selectedGroupId.collectAsStateWithLifecycle()
    val currentGroup by viewModel.currentGroup.collectAsStateWithLifecycle()
    val currentGroupItems by viewModel.currentGroupItems.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.typeFilter.collectAsStateWithLifecycle()
    val isOnlyPinned by viewModel.showOnlyPinned.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var groupToEdit by remember { mutableStateOf<GroupEntity?>(null) }
    var showCreateItemDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ItemEntity?>(null) }
    var isGlobalSearchOpen by remember { mutableStateOf(false) }

    // Intercept hardware/gesture Back button
    BackHandler(enabled = isGlobalSearchOpen || selectedGroupId != null) {
        if (isGlobalSearchOpen) {
            isGlobalSearchOpen = false
            viewModel.clearSearch()
        } else if (selectedGroupId != null) {
            viewModel.selectGroup(null)
        }
    }

    if (isGlobalSearchOpen) {
        GlobalSearchScreen(
            searchQuery = searchQuery,
            searchResults = searchResults,
            allGroups = allGroups,
            onSearchQueryChange = { viewModel.setSearchQuery(it) },
            onCloseSearch = {
                isGlobalSearchOpen = false
                viewModel.clearSearch()
            },
            onSelectItem = { groupId, item ->
                viewModel.selectGroup(groupId)
                isGlobalSearchOpen = false
                itemToEdit = item
            },
            onToggleItemCompleted = { viewModel.toggleItemCompleted(it) }
        )
    } else if (selectedGroupId != null && currentGroup != null) {
        val group = currentGroup!!
        GroupDetailScreen(
            group = group,
            items = currentGroupItems,
            onBackClick = { viewModel.selectGroup(null) },
            onEditGroupClick = { groupToEdit = group },
            onDeleteGroupClick = {
                viewModel.deleteGroup(group)
                viewModel.selectGroup(null)
            },
            onToggleGroupPinned = { viewModel.toggleGroupPinned(group) },
            onAddShortcutClick = { viewModel.createGroupShortcut(context, group) },
            onAddItemClick = {
                itemToEdit = null
                showCreateItemDialog = true
            },
            onQuickAddItem = { title ->
                viewModel.createItem(
                    groupId = group.id,
                    title = title
                )
            },
            onEditItemClick = { item -> itemToEdit = item },
            onDeleteItemClick = { item -> viewModel.deleteItem(item) },
            onToggleItemCompleted = { item -> viewModel.toggleItemCompleted(item) },
            onToggleItemPinned = { item -> viewModel.toggleItemPinned(item) },
            onClearCompletedClick = { viewModel.deleteCompletedItems(group.id) }
        )
    } else {
        HomeScreen(
            groups = filteredGroups,
            allItems = allItems,
            selectedTypeFilter = selectedTypeFilter,
            isOnlyPinned = isOnlyPinned,
            onSelectGroup = { groupId -> viewModel.selectGroup(groupId) },
            onCreateGroupClick = {
                groupToEdit = null
                showCreateGroupDialog = true
            },
            onEditGroupClick = { group -> groupToEdit = group },
            onDeleteGroupClick = { group -> viewModel.deleteGroup(group) },
            onTogglePinGroup = { group -> viewModel.toggleGroupPinned(group) },
            onAddShortcutClick = { group -> viewModel.createGroupShortcut(context, group) },
            onTypeFilterChange = { type -> viewModel.setTypeFilter(type) },
            onTogglePinFilter = { viewModel.toggleShowOnlyPinned() },
            onOpenSearch = { isGlobalSearchOpen = true }
        )
    }

    // Dialog for creating or editing group
    if (showCreateGroupDialog || groupToEdit != null) {
        CreateEditGroupDialog(
            groupToEdit = groupToEdit,
            onDismiss = {
                showCreateGroupDialog = false
                groupToEdit = null
            },
            onSave = { name, type, iconName, colorArgb, isPinned ->
                if (groupToEdit != null) {
                    viewModel.updateGroup(
                        groupToEdit!!.copy(
                            name = name,
                            type = type,
                            iconName = iconName,
                            colorArgb = colorArgb,
                            isPinned = isPinned
                        )
                    )
                } else {
                    viewModel.createGroup(
                        name = name,
                        type = type,
                        iconName = iconName,
                        colorArgb = colorArgb,
                        isPinned = isPinned
                    )
                }
                showCreateGroupDialog = false
                groupToEdit = null
            }
        )
    }

    // Dialog for creating or editing item
    if (showCreateItemDialog || itemToEdit != null) {
        val targetGroup = currentGroup ?: (itemToEdit?.let { item -> allGroups.find { it.id == item.groupId } })
        if (targetGroup != null) {
            CreateEditItemDialog(
                group = targetGroup,
                itemToEdit = itemToEdit,
                onDismiss = {
                    showCreateItemDialog = false
                    itemToEdit = null
                },
                onSave = { title, description, isPinned, priority, dueDate, quantity, categoryTag, url, estimatedMinutes ->
                    if (itemToEdit != null) {
                        viewModel.updateItem(
                            itemToEdit!!.copy(
                                title = title,
                                description = description,
                                isPinned = isPinned,
                                priority = priority,
                                dueDate = dueDate,
                                quantity = quantity,
                                categoryTag = categoryTag,
                                url = url,
                                estimatedMinutes = estimatedMinutes
                            )
                        )
                    } else {
                        viewModel.createItem(
                            groupId = targetGroup.id,
                            title = title,
                            description = description,
                            isPinned = isPinned,
                            priority = priority,
                            dueDate = dueDate,
                            quantity = quantity,
                            categoryTag = categoryTag,
                            url = url,
                            estimatedMinutes = estimatedMinutes
                        )
                    }
                    showCreateItemDialog = false
                    itemToEdit = null
                }
            )
        }
    }
}
