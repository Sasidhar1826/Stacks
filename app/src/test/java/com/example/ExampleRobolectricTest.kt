package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.data.model.ItemPriority
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Stacks", appName)
    }

    @Test
    fun `test initial preloaded data in database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getDatabase(context)
        val groupDao = db.groupDao()
        val itemDao = db.itemDao()

        AppDatabase.populateInitialData(groupDao, itemDao)

        val groupCount = groupDao.getGroupCount()
        assertTrue("Group count should be at least 4", groupCount >= 4)

        val tasksGroup = groupDao.insertGroup(
            GroupEntity(
                name = "Test Tasks",
                type = GroupType.TASKS,
                iconName = "checklist",
                colorArgb = 0xFF2563EB
            )
        )
        assertNotNull(tasksGroup)

        val itemId = itemDao.insertItem(
            ItemEntity(
                groupId = tasksGroup,
                title = "Test Item",
                priority = ItemPriority.HIGH
            )
        )
        assertTrue(itemId > 0)

        val retrievedItem = itemDao.getItemById(itemId)
        assertNotNull(retrievedItem)
        assertEquals("Test Item", retrievedItem?.title)
        assertEquals(ItemPriority.HIGH, retrievedItem?.priority)
    }
}
