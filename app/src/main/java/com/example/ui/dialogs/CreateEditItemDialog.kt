package com.example.ui.dialogs

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.data.model.ItemPriority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateEditItemDialog(
    group: GroupEntity,
    itemToEdit: ItemEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        isPinned: Boolean,
        priority: ItemPriority,
        dueDate: Long?,
        quantity: String?,
        categoryTag: String?,
        url: String?,
        estimatedMinutes: Int?
    ) -> Unit
) {
    val context = LocalContext.current
    val isEditing = itemToEdit != null

    var title by remember { mutableStateOf(itemToEdit?.title ?: "") }
    var description by remember { mutableStateOf(itemToEdit?.description ?: "") }
    var isPinned by remember { mutableStateOf(itemToEdit?.isPinned ?: false) }
    var priority by remember { mutableStateOf(itemToEdit?.priority ?: ItemPriority.MEDIUM) }
    var dueDate by remember { mutableStateOf(itemToEdit?.dueDate) }
    var quantity by remember { mutableStateOf(itemToEdit?.quantity ?: "") }
    var categoryTag by remember { mutableStateOf(itemToEdit?.categoryTag ?: "") }
    var url by remember { mutableStateOf(itemToEdit?.url ?: "") }
    var estimatedMinutes by remember { mutableStateOf(itemToEdit?.estimatedMinutes) }

    var titleError by remember { mutableStateOf(false) }

    val dayMillis = 24 * 60 * 60 * 1000L
    val now = System.currentTimeMillis()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(16.dp))
                .testTag("create_edit_item_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isEditing) "Edit ${group.type.displayName.dropLastWhile { it == 's' }}" else "Add to ${group.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${group.type.displayName} workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_item_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close dialog"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                val titleLabel = when (group.type) {
                    GroupType.TASKS -> "Task Title"
                    GroupType.SHOPPING -> "Item Name"
                    GroupType.READ_LATER -> "Article / Page Title"
                    GroupType.NOTES -> "Note Title"
                }
                val titlePlaceholder = when (group.type) {
                    GroupType.TASKS -> "e.g. Finalize Q3 sprint budget"
                    GroupType.SHOPPING -> "e.g. Greek Yogurt"
                    GroupType.READ_LATER -> "e.g. Kotlin Coroutines in Depth"
                    GroupType.NOTES -> "e.g. Meeting Recap & Next Actions"
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError && it.isNotBlank()) titleError = false
                    },
                    label = { Text(titleLabel) },
                    placeholder = { Text(titlePlaceholder) },
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("Title cannot be empty")
                        }
                    },
                    singleLine = group.type != GroupType.NOTES,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("item_title_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Specific fields per group type
                when (group.type) {
                    GroupType.TASKS -> {
                        // Priority Selector
                        Text(
                            text = "Priority",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ItemPriority.entries.forEach { p ->
                                val isSelected = priority == p
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { priority = p },
                                    label = { Text(p.displayName) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Flag,
                                            contentDescription = null,
                                            tint = Color(p.colorArgb),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("priority_chip_${p.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(p.colorArgb).copy(alpha = 0.15f),
                                        selectedLabelColor = Color(p.colorArgb)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Due Date Picker Chips
                        Text(
                            text = "Due Date",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isNone = dueDate == null
                            FilterChip(
                                selected = isNone,
                                onClick = { dueDate = null },
                                label = { Text("No Due Date") },
                                modifier = Modifier.testTag("due_date_none")
                            )

                            val isToday = dueDate != null && isSameDay(dueDate!!, now)
                            FilterChip(
                                selected = isToday,
                                onClick = { dueDate = now },
                                label = { Text("Today") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                modifier = Modifier.testTag("due_date_today")
                            )

                            val tomorrowTime = now + dayMillis
                            val isTomorrow = dueDate != null && isSameDay(dueDate!!, tomorrowTime)
                            FilterChip(
                                selected = isTomorrow,
                                onClick = { dueDate = tomorrowTime },
                                label = { Text("Tomorrow") },
                                modifier = Modifier.testTag("due_date_tomorrow")
                            )

                            val nextWeekTime = now + (7 * dayMillis)
                            val isNextWeek = dueDate != null && isSameDay(dueDate!!, nextWeekTime)
                            FilterChip(
                                selected = isNextWeek,
                                onClick = { dueDate = nextWeekTime },
                                label = { Text("In 1 Week") },
                                modifier = Modifier.testTag("due_date_next_week")
                            )
                        }

                        if (dueDate != null) {
                            val formatter = remember { SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()) }
                            Text(
                                text = "Selected: ${formatter.format(Date(dueDate!!))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Task Description / Sub-note
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Notes & Details (optional)") },
                            placeholder = { Text("Add any extra context, checklist notes, or links") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_description_input")
                        )
                    }

                    GroupType.SHOPPING -> {
                        // Quantity input & preset chips
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Quantity / Amount") },
                            placeholder = { Text("e.g. 2 packs, 500g, 1 carton") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shopping_quantity_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("1x", "2x", "3x", "500g", "1 kg", "1 pack", "1 dozen").forEach { preset ->
                                FilterChip(
                                    selected = quantity == preset,
                                    onClick = { quantity = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Category Tag
                        OutlinedTextField(
                            value = categoryTag,
                            onValueChange = { categoryTag = it },
                            label = { Text("Aisle / Category") },
                            placeholder = { Text("e.g. Produce, Dairy, Bakery") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shopping_category_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Produce", "Dairy", "Bakery", "Meat", "Frozen", "Pantry", "Household", "Beverages").forEach { cat ->
                                FilterChip(
                                    selected = categoryTag.equals(cat, ignoreCase = true),
                                    onClick = { categoryTag = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Shopping Extra Note
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Brand / Store Note (optional)") },
                            placeholder = { Text("e.g. Buy low-fat or organic if available") },
                            minLines = 1,
                            maxLines = 3,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shopping_description_input")
                        )
                    }

                    GroupType.READ_LATER -> {
                        // Article URL input with paste button
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it },
                            label = { Text("Article / Web URL") },
                            placeholder = { Text("https://example.com/article") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clip = clipboard?.primaryClip?.getItemAt(0)?.text?.toString()
                                        if (!clip.isNullOrBlank()) {
                                            url = clip
                                        }
                                    },
                                    modifier = Modifier.testTag("paste_url_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = "Paste URL"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("read_later_url_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Estimated Reading Time
                        Text(
                            text = "Estimated Read Time",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(3, 5, 8, 10, 15, 20, 30).forEach { mins ->
                                val isSelected = estimatedMinutes == mins
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        estimatedMinutes = if (isSelected) null else mins
                                    },
                                    label = { Text("$mins min") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Topic Tag
                        OutlinedTextField(
                            value = categoryTag,
                            onValueChange = { categoryTag = it },
                            label = { Text("Topic / Tag") },
                            placeholder = { Text("e.g. Android, Architecture, Design") },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("read_later_topic_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Excerpt / Summary notes
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Summary & Key Takeaways (optional)") },
                            placeholder = { Text("Write key insights or quote snippets...") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("read_later_description_input")
                        )
                    }

                    GroupType.NOTES -> {
                        // Rich Note Content
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Note Content") },
                            placeholder = { Text("Write your thoughts, meeting notes, checklist, or drafts...") },
                            minLines = 6,
                            maxLines = 14,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("note_content_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        val wordCount = if (description.isBlank()) 0 else description.trim().split("\\s+".toRegex()).size
                        val charCount = description.length
                        Text(
                            text = "$wordCount words • $charCount characters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pin item toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isPinned = !isPinned }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pin item to top of group",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    FilterChip(
                        selected = isPinned,
                        onClick = { isPinned = !isPinned },
                        label = { Text(if (isPinned) "Pinned" else "Off") },
                        modifier = Modifier.testTag("pin_item_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_item_button")
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                            } else {
                                onSave(
                                    title.trim(),
                                    description.trim(),
                                    isPinned,
                                    priority,
                                    dueDate,
                                    quantity.ifBlank { null },
                                    categoryTag.ifBlank { null },
                                    url.ifBlank { null },
                                    estimatedMinutes
                                )
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("save_item_button")
                    ) {
                        Text(if (isEditing) "Save Changes" else "Add Item")
                    }
                }
            }
        }
    }
}

private fun isSameDay(time1: Long, time2: Long): Boolean {
    val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return fmt.format(Date(time1)) == fmt.format(Date(time2))
}
