package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.converter.Converters
import com.example.data.dao.GroupDao
import com.example.data.dao.ItemDao
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.data.model.ItemPriority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [GroupEntity::class, ItemEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun itemDao(): ItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stacks_database.db"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.groupDao(), database.itemDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(groupDao: GroupDao, itemDao: ItemDao) {
            val now = System.currentTimeMillis()
            val dayMillis = 24 * 60 * 60 * 1000L

            // 1. Tasks Group
            val tasksGroupId = groupDao.insertGroup(
                GroupEntity(
                    name = "Work & Focus Tasks",
                    type = GroupType.TASKS,
                    iconName = "checklist",
                    colorArgb = 0xFF2563EB,
                    isPinned = true,
                    sortOrder = 0,
                    createdAt = now - 4000
                )
            )

            // 2. Shopping Group
            val shoppingGroupId = groupDao.insertGroup(
                GroupEntity(
                    name = "Weekly Groceries",
                    type = GroupType.SHOPPING,
                    iconName = "shopping_cart",
                    colorArgb = 0xFF059669,
                    isPinned = true,
                    sortOrder = 1,
                    createdAt = now - 3000
                )
            )

            // 3. Read Later Group
            val readLaterGroupId = groupDao.insertGroup(
                GroupEntity(
                    name = "Tech Articles & Guides",
                    type = GroupType.READ_LATER,
                    iconName = "bookmark",
                    colorArgb = 0xFFD97706,
                    isPinned = false,
                    sortOrder = 2,
                    createdAt = now - 2000
                )
            )

            // 4. Notes Group
            val notesGroupId = groupDao.insertGroup(
                GroupEntity(
                    name = "Ideas & Snippets",
                    type = GroupType.NOTES,
                    iconName = "description",
                    colorArgb = 0xFF7C3AED,
                    isPinned = false,
                    sortOrder = 3,
                    createdAt = now - 1000
                )
            )

            // Populate sample Tasks
            itemDao.insertItem(
                ItemEntity(
                    groupId = tasksGroupId,
                    title = "Review quarterly product roadmap",
                    description = "Check sprint deliverables and milestone blockers with the tech leads",
                    isCompleted = false,
                    isPinned = true,
                    priority = ItemPriority.HIGH,
                    dueDate = now + dayMillis,
                    createdAt = now - 300
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = tasksGroupId,
                    title = "Refactor database migrations and backup scripts",
                    description = "Verify local Room database test coverage",
                    isCompleted = false,
                    isPinned = false,
                    priority = ItemPriority.MEDIUM,
                    dueDate = now + (2 * dayMillis),
                    createdAt = now - 200
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = tasksGroupId,
                    title = "Submit annual developer survey",
                    description = "Done via internal tooling link",
                    isCompleted = true,
                    isPinned = false,
                    priority = ItemPriority.LOW,
                    dueDate = now - dayMillis,
                    createdAt = now - 100
                )
            )

            // Populate sample Shopping items
            itemDao.insertItem(
                ItemEntity(
                    groupId = shoppingGroupId,
                    title = "Organic Whole Milk",
                    description = "Prefer whole milk gallon",
                    isCompleted = false,
                    quantity = "2 Gallons",
                    categoryTag = "Dairy",
                    createdAt = now - 300
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = shoppingGroupId,
                    title = "Fresh Sourdough Loaf",
                    description = "From the local artisan bakery shelf",
                    isCompleted = false,
                    quantity = "1 Loaf",
                    categoryTag = "Bakery",
                    createdAt = now - 200
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = shoppingGroupId,
                    title = "Avocados & Limes",
                    description = "Ripe for guacamole",
                    isCompleted = false,
                    quantity = "4 avocados, 3 limes",
                    categoryTag = "Produce",
                    createdAt = now - 150
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = shoppingGroupId,
                    title = "Dark Roast Coffee Beans",
                    description = "Arabica single origin",
                    isCompleted = true,
                    quantity = "500g",
                    categoryTag = "Pantry",
                    createdAt = now - 100
                )
            )

            // Populate sample Read Later items
            itemDao.insertItem(
                ItemEntity(
                    groupId = readLaterGroupId,
                    title = "Modern Android Architecture: Room with Flow and Coroutines",
                    description = "Official Android developer guide on Kotlin Coroutines and reactive database queries.",
                    url = "https://developer.android.com/training/data-storage/room",
                    estimatedMinutes = 8,
                    categoryTag = "Android",
                    isCompleted = false,
                    isPinned = true,
                    createdAt = now - 300
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = readLaterGroupId,
                    title = "Jetpack Compose Performance Best Practices",
                    description = "Key insights on skipping recompositions and using derivedStateOf.",
                    url = "https://developer.android.com/develop/ui/compose/performance",
                    estimatedMinutes = 12,
                    categoryTag = "Jetpack Compose",
                    isCompleted = false,
                    createdAt = now - 200
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = readLaterGroupId,
                    title = "Material Design 3: State Layer and Color Roles",
                    description = "Comprehensive guide on accessible color tokens and interactive states.",
                    url = "https://m3.material.io",
                    estimatedMinutes = 5,
                    categoryTag = "Design",
                    isCompleted = true,
                    createdAt = now - 100
                )
            )

            // Populate sample Notes
            itemDao.insertItem(
                ItemEntity(
                    groupId = notesGroupId,
                    title = "Architecture Decision: Pure Local Room Store",
                    description = "Keeping all user data 100% on-device ensures instant startup latency, full privacy, and seamless offline functionality with zero external dependencies.",
                    isPinned = true,
                    createdAt = now - 300,
                    updatedAt = now - 100
                )
            )
            itemDao.insertItem(
                ItemEntity(
                    groupId = notesGroupId,
                    title = "Meeting Notes - Mobile Roadmap",
                    description = "Key Takeaways:\n• Prioritize fluid gesture navigation\n• Provide 1-tap pinned Android home screen shortcuts for high-frequency groups\n• High contrast accessible typography",
                    isPinned = false,
                    createdAt = now - 200,
                    updatedAt = now - 50
                )
            )
        }
    }
}
