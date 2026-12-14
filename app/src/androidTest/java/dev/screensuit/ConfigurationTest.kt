package dev.screensuit

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConfigurationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun open(id: String) {
        compose.onNodeWithTag("directory").performScrollToKey(id)
        compose.onNodeWithTag("open-$id").performClick()
    }

    @Test
    fun activityRecreationPreservesRouteAndEditableState() {
        open("Restore")
        compose.onNodeWithText("同时加一").performScrollTo().performClick()
        compose.onNode(hasSetTextAction()).performScrollTo().performTextInput("环湖步道")
        compose.waitForIdle()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("demo-Restore").assertIsDisplayed()
        compose.onNodeWithText("环湖步道").performScrollTo().assertIsDisplayed()
        // 普通记忆值清零，另外三种机制保留计数。
        compose.onAllNodesWithText("1").assertCountEquals(3)
        compose.onAllNodesWithText("0").assertCountEquals(1)
    }

    @Test
    fun widthAndSmallestWidthAreIndependent() {
        open("Resources")
        compose.onNodeWithText("手机横屏").performScrollTo().performClick()
        compose.onNodeWithText("w600dp").assertExists()
        compose.onNodeWithText("默认最小宽度").assertExists()
        compose.onNodeWithText("平板竖屏").performScrollTo().performClick()
        compose.onNodeWithText("sw600dp").assertExists()
        compose.onNodeWithText("h900dp").assertExists()
    }

    @Test
    fun customStrategyCombinesOnlyMarkedDestinations() {
        open("TwoPane")
        compose.onNodeWithTag("width-599").performScrollTo().performClick()
        compose.onNodeWithText("白塔海岸").performClick()
        compose.onNodeWithText("周末徒步").assertDoesNotExist()
        compose.onNodeWithTag("width-600").performScrollTo().performClick()
        compose.onNodeWithText("周末徒步").assertIsDisplayed()
        compose.onNodeWithText("行前清单 · 单页查看").performScrollTo().performClick()
        compose.onNodeWithText("周末徒步").assertDoesNotExist()
        compose.onNodeWithText("返回路线").assertExists()
    }
}
