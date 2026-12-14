package dev.screensuit

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// 在本机生成实际 Compose 渲染图，便于复查主界面和跨尺寸布局。
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GalleryImagesTest {
    @get:Rule val compose = createComposeRule()

    private fun saveImage(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val dir = File("build/reports/screens").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Config(qualifiers = "zh-rCN-w412dp-h860dp-xhdpi")
    @Test fun phoneDirectory() {
        compose.setContent { LabTheme { LabApp() } }
        compose.onNodeWithText("屏幕适配实验室").assertIsDisplayed()
        saveImage("phone")
    }

    @Config(qualifiers = "zh-rCN-w1280dp-h840dp-land-mdpi")
    @Test fun expandedChat() {
        compose.setContent { LabTheme { LabApp() } }
        compose.onNodeWithTag("directory").performScrollToKey("ListDetail")
        compose.onNodeWithTag("open-ListDetail").performClick()
        compose.onNodeWithText("林小满").performClick()
        compose.onNodeWithText("查看资料").performClick()
        compose.onNodeWithText("最近会话").assertIsDisplayed()
        compose.onNodeWithText("联系人资料").assertIsDisplayed()
        saveImage("tablet")
    }
}
