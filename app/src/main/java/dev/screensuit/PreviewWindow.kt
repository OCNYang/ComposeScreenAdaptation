@file:OptIn(androidx.compose.ui.ExperimentalMediaQueryApi::class)

package dev.screensuit

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.LocalUiMediaScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

@Composable
fun WidthBar(preset: Int, select: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("宽度  dp", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        for (width in listOf(0, 360, 600, 840, 1200, 1600, 320, 599, 839, 1199)) {
            FilterChip(selected = width == preset, onClick = { select(width) },
                label = { Text(if (width == 0) "实际" else width.toString()) },
                modifier = Modifier.testTag("width-$width"), shape = RoundedCornerShape(20.dp))
        }
    }
}

// 只改变实验区的密度。窄于设备时居中，大于设备时缩小以便整窗对照。
// 让窗口信息、父级约束、资源和媒体查询同步更新，保持同一棵组合树和导航栈。
@Composable
fun PreviewWindow(preset: Int, content: @Composable () -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.TopCenter
    ) {
        val base = LocalDensity.current
        val window = LocalWindowInfo.current
        val media = LocalUiMediaScope.current
        val config = LocalConfiguration.current
        val context = LocalContext.current
        val realResources = LocalResources.current
        val simulated = preset != 0 && constraints.maxWidth > 0
        val widthPx = if (simulated) minOf(constraints.maxWidth, with(base) { preset.dp.roundToPx() })
            else constraints.maxWidth
        // 略微向下取整密度，避免 840 dp 在浮点换算后变成 839.99994 dp。
        val scale = if (simulated) (widthPx - 0.001f) / preset else base.density
        val density = remember(scale, base.fontScale) { Density(scale, base.fontScale) }
        val heightPx = constraints.maxHeight
        val info = remember(window, simulated, widthPx, heightPx, scale) {
            if (!simulated) window else object : WindowInfo by window {
                override val containerSize = IntSize(widthPx, heightPx)
                override val containerDpSize = DpSize(preset.dp, (heightPx / scale).dp)
            }
        }
        val mediaScope = remember(media, info) {
            if (!simulated) media else object : UiMediaScope by media {
                override val windowWidth get() = info.containerDpSize.width
                override val windowHeight get() = info.containerDpSize.height
            }
        }
        val override = remember(config, info, scale) {
            if (!simulated) config else Configuration(config).apply {
                screenWidthDp = preset
                screenHeightDp = (heightPx / scale).roundToInt().coerceAtLeast(1)
                smallestScreenWidthDp = minOf(screenWidthDp, screenHeightDp)
                orientation = if (screenWidthDp > screenHeightDp)
                    Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
                densityDpi = (scale * 160).roundToInt()
            }
        }
        val resources = remember(context, override, realResources) {
            if (!simulated) realResources else context.createConfigurationContext(override).resources
        }

        Box(
            Modifier.width(with(base) { widthPx.toDp() }).fillMaxHeight().clipToBounds()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CompositionLocalProvider(
                LocalDensity provides density,
                LocalWindowInfo provides info,
                LocalConfiguration provides override,
                LocalResources provides resources,
                LocalUiMediaScope provides mediaScope,
                content = content,
            )
        }
    }
}
