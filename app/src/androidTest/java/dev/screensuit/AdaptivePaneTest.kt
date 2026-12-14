package dev.screensuit

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.screensuit.panes.ListDetailDemo
import org.junit.Rule
import org.junit.Test

@org.junit.runner.RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
class AdaptivePaneTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectionSurvivesSingleAndDualPaneChanges() {
        val width = mutableIntStateOf(360)
        compose.setContent {
            LabTheme { PreviewWindow(width.intValue) { ListDetailDemo() } }
        }
        compose.onNodeWithText("最近会话").assertIsDisplayed()
        compose.onNodeWithText("林小满").performClick()
        compose.onNodeWithText("海报的配色定了吗？").assertIsDisplayed()
        compose.onNodeWithText("最近会话").assertDoesNotExist()

        compose.runOnIdle { width.intValue = 840 }
        compose.onNodeWithText("最近会话").assertIsDisplayed()
        compose.onNodeWithText("海报的配色定了吗？").assertIsDisplayed()
        compose.onNodeWithText("沈川").performClick()
        compose.onNodeWithText("周六去老码头采风吗？").assertIsDisplayed()

        compose.runOnIdle { width.intValue = 360 }
        compose.onNodeWithText("最近会话").assertDoesNotExist()
        compose.onNodeWithText("周六去老码头采风吗？").assertIsDisplayed()
        compose.onNodeWithText("返回会话列表").performClick()
        compose.onNodeWithText("最近会话").assertIsDisplayed()
        compose.onNodeWithText("海报的配色定了吗？").assertDoesNotExist()
    }

    @Test
    fun extraPaneBecomesTopPageWhenWindowNarrows() {
        val width = mutableIntStateOf(840)
        compose.setContent {
            LabTheme { PreviewWindow(width.intValue) { ListDetailDemo() } }
        }
        compose.onNodeWithText("选择会话").assertIsDisplayed()
        compose.onNodeWithText("林小满").performClick()
        compose.onNodeWithText("查看资料").performScrollTo().performClick()

        compose.runOnIdle { width.intValue = 1200 }
        compose.onNodeWithText("最近会话").assertIsDisplayed()
        compose.onNodeWithText("海报的配色定了吗？").assertIsDisplayed()
        compose.onNodeWithText("联系人资料").assertIsDisplayed()

        compose.runOnIdle { width.intValue = 360 }
        compose.onNodeWithText("最近会话").assertDoesNotExist()
        compose.onNodeWithText("海报的配色定了吗？").assertDoesNotExist()
        compose.onNodeWithText("联系人资料").assertIsDisplayed()
        compose.onNodeWithText("关闭资料").performScrollTo().performClick()
        compose.onNodeWithText("海报的配色定了吗？").assertIsDisplayed()
    }
}
