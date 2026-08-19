package com.example.data.repository

import com.example.data.dao.GroupDao
import com.example.data.dao.ItemDao
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

class PersonalRepository(
    private val groupDao: GroupDao,
    private val itemDao: ItemDao
) {
    val allGroups: Flow<List<GroupEntity>> = groupDao.getAllGroupsFlow()
    val allItems: Flow<List<ItemEntity>> = itemDao.getAllItemsFlow()

    fun getGroupById(groupId: Long): Flow<GroupEntity?> {
        return groupDao.getGroupByIdFlow(groupId)
    }

    suspend fun getGroupDirect(groupId: Long): GroupEntity? {
        return groupDao.getGroupById(groupId)
    }

    fun getItemsByGroupId(groupId: Long): Flow<List<ItemEntity>> {
        return itemDao.getItemsByGroupIdFlow(groupId)
    }

    fun searchItems(query: String): Flow<List<ItemEntity>> {
        return itemDao.searchItemsFlow(query)
    }

    suspend fun insertGroup(group: GroupEntity): Long {
        return groupDao.insertGroup(group)
    }

    suspend fun updateGroup(group: GroupEntity) {
        groupDao.updateGroup(group)
    }

    suspend fun deleteGroup(group: GroupEntity) {
        groupDao.deleteGroup(group)
    }

    suspend fun deleteGroupById(groupId: Long) {
        groupDao.deleteGroupById(groupId)
    }

    suspend fun toggleGroupPinned(groupId: Long, isPinned: Boolean) {
        groupDao.updateGroupPinned(groupId, isPinned)
    }

    suspend fun insertItem(item: ItemEntity): Long {
        return itemDao.insertItem(item)
    }

    suspend fun updateItem(item: ItemEntity) {
        itemDao.updateItem(item.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteItem(item: ItemEntity) {
        itemDao.deleteItem(item)
    }

    suspend fun deleteItemById(itemId: Long) {
        itemDao.deleteItemById(itemId)
    }

    suspend fun deleteCompletedItems(groupId: Long) {
        itemDao.deleteCompletedItemsInGroup(groupId)
    }

    suspend fun toggleItemCompleted(itemId: Long, isCompleted: Boolean) {
        itemDao.toggleItemCompleted(itemId, isCompleted, System.currentTimeMillis())
    }

    suspend fun toggleItemPinned(itemId: Long, isPinned: Boolean) {
        itemDao.toggleItemPinned(itemId, isPinned, System.currentTimeMillis())
    }
}
