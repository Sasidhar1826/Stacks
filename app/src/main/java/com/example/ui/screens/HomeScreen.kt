package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddHome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.util.IconsHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    groups: List<GroupEntity>,
    allItems: List<ItemEntity>,
    selectedTypeFilter: GroupType?,
    isOnlyPinned: Boolean,
    onSelectGroup: (Long) -> Unit,
    onCreateGroupClick: () -> Unit,
    onEditGroupClick: (GroupEntity) -> Unit,
    onDeleteGroupClick: (GroupEntity) -> Unit,
    onTogglePinGroup: (GroupEntity) -> Unit,
    onAddShortcutClick: (GroupEntity) -> Unit,
    onTypeFilterChange: (GroupType?) -> Unit,
    onTogglePinFilter: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val context = LocalContext.current
    var groupToDelete by remember { mutableStateOf<GroupEntity?>(null) }

    // Quick stats summary
    val pendingTasksCount = allItems.count { item ->
        val group = groups.find { it.id == item.groupId }
        group?.type == GroupType.TASKS && !item.isCompleted
    }
    val shoppingPendingCount = allItems.count { item ->
        val group = groups.find { it.id == item.groupId }
        group?.type == GroupType.SHOPPING && !item.isCompleted
    }
    val readLaterCount = allItems.count { item ->
        val group = groups.find { it.id == item.groupId }
        group?.type == GroupType.READ_LATER && !item.isCompleted
    }
    val notesCount = allItems.count { item ->
        val group = groups.find { it.id == item.groupId }
        group?.type == GroupType.NOTES
    }

    val todayDateFormatted = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Stacks",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = todayDateFormatted,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search items"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateGroupClick,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text("New Workspace", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("create_group_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Search Bar Trigger Card
            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenSearch() }
                        .testTag("global_search_trigger_bar"),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Search all tasks, items, articles & notes...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Stats summary metric cards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        title = "Tasks",
                        count = pendingTasksCount,
                        subtitle = "pending",
                        color = Color(0xFF2563EB),
                        icon = Icons.Rounded.Checklist,
                        isSelected = selectedTypeFilter == GroupType.TASKS,
                        onClick = {
                            onTypeFilterChange(if (selectedTypeFilter == GroupType.TASKS) null else GroupType.TASKS)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Shopping",
                        count = shoppingPendingCount,
                        subtitle = "to buy",
                        color = Color(0xFF059669),
                        icon = Icons.Rounded.ShoppingCart,
                        isSelected = selectedTypeFilter == GroupType.SHOPPING,
                        onClick = {
                            onTypeFilterChange(if (selectedTypeFilter == GroupType.SHOPPING) null else GroupType.SHOPPING)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Read Later",
                        count = readLaterCount,
                        subtitle = "unread",
                        color = Color(0xFFD97706),
                        icon = Icons.Rounded.MenuBook,
                        isSelected = selectedTypeFilter == GroupType.READ_LATER,
                        onClick = {
                            onTypeFilterChange(if (selectedTypeFilter == GroupType.READ_LATER) null else GroupType.READ_LATER)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Notes",
                        count = notesCount,
                        subtitle = "saved",
                        color = Color(0xFF7C3AED),
                        icon = Icons.Rounded.Description,
                        isSelected = selectedTypeFilter == GroupType.NOTES,
                        onClick = {
                            onTypeFilterChange(if (selectedTypeFilter == GroupType.NOTES) null else GroupType.NOTES)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTypeFilter == null && !isOnlyPinned,
                        onClick = {
                            onTypeFilterChange(null)
                            if (isOnlyPinned) onTogglePinFilter()
                        },
                        label = { Text("All Workspaces") },
                        modifier = Modifier.testTag("filter_all")
                    )

                    FilterChip(
                        selected = isOnlyPinned,
                        onClick = onTogglePinFilter,
                        label = { Text("Pinned") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.testTag("filter_pinned")
                    )
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedTypeFilter != null) "${selectedTypeFilter.displayName} Workspaces (${groups.size})" else "Your Workspaces (${groups.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Empty state
            if (groups.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No workspaces found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Create your first workspace using the button below",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onCreateGroupClick,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Workspace")
                        }
                    }
                }
            } else {
                items(groups, key = { it.id }) { group ->
                    val groupItems = allItems.filter { it.groupId == group.id }
                    GroupCardItem(
                        group = group,
                        items = groupItems,
                        onClick = { onSelectGroup(group.id) },
                        onEdit = { onEditGroupClick(group) },
                        onDelete = { groupToDelete = group },
                        onTogglePin = { onTogglePinGroup(group) },
                        onAddShortcut = { onAddShortcutClick(group) }
                    )
                }
            }
        }
    }

    // Delete Confirmation Dialog
    groupToDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { groupToDelete = null },
            title = { Text("Delete \"${group.name}\"?") },
            text = {
                Text("This will permanently delete this workspace and all items stored inside it. This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGroupClick(group)
                        groupToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_delete_group_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { groupToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricMiniCard(
    title: String,
    count: Int,
    subtitle: String,
    color: Color,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(1.5.dp, color, RoundedCornerShape(10.dp))
                else Modifier
            ),
        color = if (isSelected) color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupCardItem(
    group: GroupEntity,
    items: List<ItemEntity>,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    onAddShortcut: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val completedCount = items.count { it.isCompleted }
    val totalCount = items.size
    val pendingCount = totalCount - completedCount

    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    val itemSummaryText = when (group.type) {
        GroupType.TASKS -> if (totalCount == 0) "0 tasks" else "$pendingCount pending • $completedCount done"
        GroupType.SHOPPING -> if (totalCount == 0) "0 items" else "$pendingCount to buy • $completedCount checked"
        GroupType.READ_LATER -> if (totalCount == 0) "0 articles" else "$pendingCount unread • $completedCount read"
        GroupType.NOTES -> if (totalCount == 1) "1 note saved" else "$totalCount notes saved"
    }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("group_card_${group.id}"),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Group Icon Badge in Group Color
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(group.colorArgb)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconsHelper.getIcon(group.iconName),
                        contentDescription = group.name,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Details
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (group.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(group.colorArgb).copy(alpha = 0.12f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = group.type.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(group.colorArgb),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = itemSummaryText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Add to Home Screen shortcut button with tooltip
                IconButton(
                    onClick = onAddShortcut,
                    modifier = Modifier.testTag("add_shortcut_button_${group.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddHome,
                        contentDescription = "Add shortcut to Home screen",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Menu button
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("group_menu_button_${group.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Group actions"
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Home Shortcut") },
                            onClick = {
                                showMenu = false
                                onAddShortcut()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AddHome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (group.isPinned) "Unpin Group" else "Pin Group") },
                            onClick = {
                                showMenu = false
                                onTogglePin()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit Group") },
                            onClick = {
                                showMenu = false
                                onEdit()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Group", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }

            // Visual Progress Bar for Tasks & Shopping lists with items
            if ((group.type == GroupType.TASKS || group.type == GroupType.SHOPPING) && totalCount > 0) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = Color(group.colorArgb),
                    trackColor = Color(group.colorArgb).copy(alpha = 0.12f)
                )
            }
        }
    }
}
