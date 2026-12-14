package dev.screensuit

import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@org.junit.runner.RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
class CatalogTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun everyExampleHasBundledKotlinSource() {
        val files = InstrumentationRegistry.getInstrumentation().targetContext.assets
        val index = files.open("samples/index.txt").bufferedReader().readLines()
            .associate { it.substringBefore(' ') to it.substringAfter(' ') }
        val entries = examples.map { it.id + "Demo" }
        assertEquals(entries.size, entries.toSet().size)
        for (entry in entries) {
            val source = files.open("samples/" + index.getValue(entry)).bufferedReader().use { it.readText() }
            assertTrue(entry, source.contains("fun $entry("))
        }
    }

    @Test
    fun openHelpAndSourceFromDirectory() {
        compose.setContent { LabTheme { LabApp() } }
        compose.onNodeWithTag("directory").performScrollToKey("Window")
        compose.onNodeWithTag("open-Window").performClick()
        compose.onNodeWithContentDescription("操作说明").performClick()
        compose.onNodeWithText("查看源码").performClick()
        compose.onNodeWithText("定位入口").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("关闭源码").performClick()
        compose.onNodeWithTag("close").performClick()
        compose.onNodeWithTag("directory").assertIsDisplayed()
    }

    @Test
    fun allRoutesRenderAndReturn() {
        compose.setContent { LabTheme { LabApp() } }
        examples.forEach { sample ->
            Log.i("ScreenSuitTest", "打开 " + sample.title)
            compose.onNodeWithTag("directory").performScrollToKey(sample.id)
            compose.onNodeWithTag("open-" + sample.id).performClick()
            compose.onNodeWithTag("demo-" + sample.id).assertIsDisplayed()
            if (sample.id !in setOf("Insets", "Scaffold", "Keyboard")) {
                compose.onNodeWithTag("width-840").performScrollTo().performClick()
                compose.onNodeWithTag("width-840").assertIsSelected()
            }
            compose.onNodeWithTag("close").performClick()
            compose.onNodeWithTag("directory").assertIsDisplayed()
        }
    }
}
