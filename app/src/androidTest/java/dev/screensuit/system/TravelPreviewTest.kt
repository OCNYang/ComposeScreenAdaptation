package dev.screensuit.system

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.screensuit.LabTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TravelPreviewTest {
    @get:Rule val compose = createComposeRule()

    private fun render(width: Int, scale: Float) {
        compose.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(width.dp, 560.dp)) then
                    DeviceConfigurationOverride.FontScale(scale),
            ) {
                LabTheme { TravelPreviewCard() }
            }
        }
        compose.onNodeWithText("南湾站 → 灯塔站").assertIsDisplayed()
        compose.onNodeWithText("周六 09:45 发车").assertIsDisplayed()
    }

    @Test
    fun narrowLargeFontDetailsBelowCover() {
        render(width = 280, scale = 2f)
        val cover = compose.onNodeWithTag("ticket-cover").fetchSemanticsNode().boundsInRoot
        val details = compose.onNodeWithTag("ticket-details").fetchSemanticsNode().boundsInRoot
        assertTrue("窄屏时文字应在封面下方", details.top >= cover.bottom)
    }

    @Test
    fun wideRegularFontDetailsBesideCover() {
        render(width = 600, scale = 1f)
        val cover = compose.onNodeWithTag("ticket-cover").fetchSemanticsNode().boundsInRoot
        val details = compose.onNodeWithTag("ticket-details").fetchSemanticsNode().boundsInRoot
        assertTrue("宽屏时图文应并排且不重叠", details.left >= cover.right || details.right <= cover.left)
    }
}
