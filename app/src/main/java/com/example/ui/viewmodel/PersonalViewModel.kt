package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.data.model.ItemPriority
import com.example.data.repository.PersonalRepository
import com.example.util.ShortcutHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PersonalViewModel(
    application: Application,
    private val repository: PersonalRepository
) : AndroidViewModel(application) {

    // All groups & items from local database
    val allGroups: StateFlow<List<GroupEntity>> = repository.allGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allItems: StateFlow<List<ItemEntity>> = repository.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Group navigation state (null = Home/All groups view)
    private val _selectedGroupId = MutableStateFlow<Long?>(null)
    val selectedGroupId: StateFlow<Long?> = _selectedGroupId.asStateFlow()

    // Filter controls for Home Screen
    private val _typeFilter = MutableStateFlow<GroupType?>(null)
    val typeFilter: StateFlow<GroupType?> = _typeFilter.asStateFlow()

    private val _showOnlyPinned = MutableStateFlow(false)
    val showOnlyPinned: StateFlow<Boolean> = _showOnlyPinned.asStateFlow()

    // Search query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered Groups for Home View
    val filteredGroups: StateFlow<List<GroupEntity>> = combine(
        allGroups,
        _typeFilter,
        _showOnlyPinned
    ) { groups, typeFilter, showOnlyPinned ->
        groups.filter { group ->
            (typeFilter == null || group.type == typeFilter) &&
            (!showOnlyPinned || group.isPinned)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Group entity
    val currentGroup: StateFlow<GroupEntity?> = _selectedGroupId.flatMapLatest { groupId ->
        if (groupId != null) {
            repository.getGroupById(groupId)
        } else {
            flowOf(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Items belonging to current selected group
    val currentGroupItems: StateFlow<List<ItemEntity>> = _selectedGroupId.flatMapLatest { groupId ->
        if (groupId != null) {
            repository.getItemsByGroupId(groupId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Global Search results
    val searchResults: StateFlow<List<ItemEntity>> = _searchQuery.flatMapLatest { query ->
        if (query.trim().isEmpty()) {
            flowOf(emptyList())
        } else {
            repository.searchItems(query.trim())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation & UI Actions
    fun selectGroup(groupId: Long?) {
        _selectedGroupId.value = groupId
    }

    fun setTypeFilter(type: GroupType?) {
        _typeFilter.value = type
    }

    fun toggleShowOnlyPinned() {
        _showOnlyPinned.value = !_showOnlyPinned.value
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    // Group CRUD
    fun createGroup(
        name: String,
        type: GroupType,
        iconName: String,
        colorArgb: Long,
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            val group = GroupEntity(
                name = name.trim(),
                type = type,
                iconName = iconName,
                colorArgb = colorArgb,
                isPinned = isPinned,
                createdAt = System.currentTimeMillis()
            )
            val newId = repository.insertGroup(group)
            // Automatically open newly created group for seamless UX
            selectGroup(newId)
        }
    }

    fun updateGroup(group: GroupEntity) {
        viewModelScope.launch {
            repository.updateGroup(group)
        }
    }

    fun deleteGroup(group: GroupEntity) {
        viewModelScope.launch {
            if (_selectedGroupId.value == group.id) {
                _selectedGroupId.value = null
            }
            repository.deleteGroup(group)
        }
    }

    fun toggleGroupPinned(group: GroupEntity) {
        viewModelScope.launch {
            repository.toggleGroupPinned(group.id, !group.isPinned)
        }
    }

    // Item CRUD
    fun createItem(
        groupId: Long,
        title: String,
        description: String = "",
        isPinned: Boolean = false,
        priority: ItemPriority = ItemPriority.MEDIUM,
        dueDate: Long? = null,
        quantity: String? = null,
        categoryTag: String? = null,
        url: String? = null,
        estimatedMinutes: Int? = null
    ) {
        viewModelScope.launch {
            val item = ItemEntity(
                groupId = groupId,
                title = title.trim(),
                description = description.trim(),
                isCompleted = false,
                isPinned = isPinned,
                priority = priority,
                dueDate = dueDate,
                quantity = quantity?.trim()?.ifEmpty { null },
                categoryTag = categoryTag?.trim()?.ifEmpty { null },
                url = url?.trim()?.ifEmpty { null },
                estimatedMinutes = estimatedMinutes,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.insertItem(item)
        }
    }

    fun updateItem(item: ItemEntity) {
        viewModelScope.launch {
            repository.updateItem(item)
        }
    }

    fun deleteItem(item: ItemEntity) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun deleteCompletedItems(groupId: Long) {
        viewModelScope.launch {
            repository.deleteCompletedItems(groupId)
        }
    }

    fun toggleItemCompleted(item: ItemEntity) {
        viewModelScope.launch {
            repository.toggleItemCompleted(item.id, !item.isCompleted)
        }
    }

    fun toggleItemPinned(item: ItemEntity) {
        viewModelScope.launch {
            repository.toggleItemPinned(item.id, !item.isPinned)
        }
    }

    // Shortcut creation
    fun createGroupShortcut(context: Context, group: GroupEntity) {
        ShortcutHelper.pinGroupShortcut(context, group)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PersonalViewModel::class.java)) {
                val db = AppDatabase.getDatabase(application)
                val repository = PersonalRepository(db.groupDao(), db.itemDao())
                return PersonalViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
