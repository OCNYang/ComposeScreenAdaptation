package dev.screensuit.system

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.window.core.layout.WindowSizeClass
import dev.screensuit.R
import dev.screensuit.layout.*
import kotlin.math.roundToInt

@Immutable
data class AppDimensions(
    val pagePadding: Dp, val itemSpacing: Dp, val contentMaxWidth: Dp, val gridItemMinWidth: Dp
)

internal fun dimensionsFor(size: WindowSizeClass) = when {
    size.isWidthAtLeastBreakpoint(840) -> AppDimensions(32.dp, 20.dp, 1200.dp, 220.dp)
    size.isWidthAtLeastBreakpoint(600) -> AppDimensions(24.dp, 16.dp, 840.dp, 180.dp)
    else -> AppDimensions(16.dp, 12.dp, 600.dp, 150.dp)
}

private val LocalDimensions = staticCompositionLocalOf<AppDimensions> { error("未提供尺寸") }

@Composable
fun DimensionsDemo() {
    val size = currentWindowAdaptiveInfoV2().windowSizeClass
    val dimensions = remember(size) { dimensionsFor(size) }
    CompositionLocalProvider(LocalDimensions provides dimensions) { CoastGallery() }
}

@Composable
private fun CoastGallery() {
    val d = LocalDimensions.current
    fun Dp.int() = value.roundToInt()
    val names = listOf("东堤晨光", "白沙小港", "落日海湾", "鲸屿薄暮")
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(columns = GridCells.Adaptive(d.gridItemMinWidth),
            modifier = Modifier.widthIn(max = d.contentMaxWidth).fillMaxWidth(),
            contentPadding = PaddingValues(d.pagePadding),
            verticalArrangement = Arrangement.spacedBy(d.itemSpacing),
            horizontalArrangement = Arrangement.spacedBy(d.itemSpacing)) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Heading("沿海照片集")
                    Hint("页面边距 ${d.pagePadding.int()} · 间距 ${d.itemSpacing.int()} · 最小列宽 ${d.gridItemMinWidth.int()} · 内容上限 ${d.contentMaxWidth.int()} dp")
                }
            }
            items(24) { index ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Coast(Modifier.fillMaxWidth().aspectRatio(1.48f), index)
                    Text(names[index % 4] + "  ·  " + (index + 1), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun ResourcesDemo() {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    var sample by rememberSaveable { mutableIntStateOf(0) }
    var night by rememberSaveable { mutableStateOf(false) }
    val samples = listOf(0 to 0, 360 to 800, 800 to 360, 600 to 960, 1280 to 800)
    val (w, h) = samples[sample]
    // 仅在本例覆盖资源上下文，使手机也能命中平板限定符。
    val testConfig = remember(config, sample, night) {
        Configuration(config).apply {
            if (sample > 0) {
                screenWidthDp = w
                screenHeightDp = h
                smallestScreenWidthDp = minOf(w, h)
                orientation = if (w > h) Configuration.ORIENTATION_LANDSCAPE
                    else Configuration.ORIENTATION_PORTRAIT
            }
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        }
    }
    val resources = remember(testConfig, context) { context.createConfigurationContext(testConfig).resources }
    DemoPage {
        Heading("同一资源名，不同配置")
        Choices(listOf("跟随窗口", "手机竖屏", "手机横屏", "平板竖屏", "平板横屏"), sample) { sample = it }
        Toggle("匹配夜间资源", night) { night = it }
        CompositionLocalProvider(LocalResources provides resources) {
            val inset = dimensionResource(R.dimen.page_padding)
            val mode = stringResource(R.string.day_mode)
            val bg = colorResource(R.color.tide)
            Readings(
                "配置宽高" to "${testConfig.screenWidthDp} × ${testConfig.screenHeightDp} dp",
                "宽度限定符" to stringResource(R.string.width_source),
                "高度限定符" to stringResource(R.string.height_source),
                "最小可用宽度" to stringResource(R.string.smallest_source),
                "方向" to stringResource(R.string.orientation_source),
                "显示主题" to mode
            )
            Column(Modifier.fillMaxWidth().background(bg, tileShape).padding(inset),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Coast(Modifier.fillMaxWidth().height(114.dp), if (night) 3 else 0)
                Text("边距 ${inset.value.roundToInt()} dp · $mode",
                    color = if (night) Color.White else MaterialTheme.colorScheme.onSurface)
            }
        }
        Hint("手机横屏时会命中 w600dp，而最短边仍小于 600 dp。试试平板竖屏，再看 sw600dp 的结果。")
    }
}
