package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE groupId = :groupId ORDER BY isPinned DESC, isCompleted ASC, sortOrder ASC, createdAt DESC")
    fun getItemsByGroupIdFlow(groupId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items ORDER BY isPinned DESC, isCompleted ASC, createdAt DESC")
    fun getAllItemsFlow(): Flow<List<ItemEntity>>

    @Query("""
        SELECT * FROM items 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%' 
           OR categoryTag LIKE '%' || :query || '%'
           OR url LIKE '%' || :query || '%'
        ORDER BY isCompleted ASC, updatedAt DESC
    """)
    fun searchItemsFlow(query: String): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :itemId")
    fun getItemByIdFlow(itemId: Long): Flow<ItemEntity?>

    @Query("SELECT * FROM items WHERE id = :itemId")
    suspend fun getItemById(itemId: Long): ItemEntity?

    @Query("SELECT COUNT(*) FROM items WHERE groupId = :groupId")
    suspend fun getItemCountForGroup(groupId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItemEntity>): List<Long>

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Delete
    suspend fun deleteItem(item: ItemEntity)

    @Query("DELETE FROM items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    @Query("DELETE FROM items WHERE groupId = :groupId AND isCompleted = 1")
    suspend fun deleteCompletedItemsInGroup(groupId: Long)

    @Query("UPDATE items SET isCompleted = :isCompleted, updatedAt = :updatedAt WHERE id = :itemId")
    suspend fun toggleItemCompleted(itemId: Long, isCompleted: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE items SET isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :itemId")
    suspend fun toggleItemPinned(itemId: Long, isPinned: Boolean, updatedAt: Long = System.currentTimeMillis())
}
