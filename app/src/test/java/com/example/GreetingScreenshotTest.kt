package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.entity.GroupEntity
import com.example.data.entity.ItemEntity
import com.example.data.model.GroupType
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.StacksTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_screenshot() {
        val sampleGroups = listOf(
            GroupEntity(
                id = 1L,
                name = "Work & Tasks",
                type = GroupType.TASKS,
                iconName = "checklist",
                colorArgb = 0xFF2563EB,
                isPinned = true
            ),
            GroupEntity(
                id = 2L,
                name = "Groceries",
                type = GroupType.SHOPPING,
                iconName = "shopping_cart",
                colorArgb = 0xFF059669,
                isPinned = false
            )
        )
        val sampleItems = listOf(
            ItemEntity(
                id = 1L,
                groupId = 1L,
                title = "Review PRs",
                isCompleted = false
            )
        )

        composeTestRule.setContent {
            StacksTheme {
                HomeScreen(
                    groups = sampleGroups,
                    allItems = sampleItems,
                    selectedTypeFilter = null,
                    isOnlyPinned = false,
                    onSelectGroup = {},
                    onCreateGroupClick = {},
                    onEditGroupClick = {},
                    onDeleteGroupClick = {},
                    onTogglePinGroup = {},
                    onAddShortcutClick = {},
                    onTypeFilterChange = {},
                    onTogglePinFilter = {},
                    onOpenSearch = {}
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
