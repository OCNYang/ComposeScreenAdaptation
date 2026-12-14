package dev.screensuit

import androidx.window.core.layout.WindowSizeClass
import dev.screensuit.system.dimensionsFor
import dev.screensuit.system.widthName
import org.junit.Assert.assertEquals
import org.junit.Test

class WindowBreakpointsTest {
    @Test
    fun breakpointIncludesItsLowerBound() {
        val data = listOf(
            Triple(320, "紧凑", 16), Triple(599, "紧凑", 16),
            Triple(600, "中等", 24), Triple(839, "中等", 24),
            Triple(840, "展开", 32), Triple(1199, "展开", 32),
            Triple(1200, "大", 32), Triple(1599, "大", 32),
            Triple(1600, "超大", 32)
        )
        data.forEach { (width, expected, margin) ->
            val size = WindowSizeClass(width.toFloat(), 800f)
            assertEquals("宽度 $width", expected, size.widthName())
            assertEquals(margin, dimensionsFor(size).pagePadding.value.toInt())
        }
    }
}
