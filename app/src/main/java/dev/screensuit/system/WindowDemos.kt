@file:OptIn(androidx.compose.ui.ExperimentalMediaQueryApi::class)
@file:Suppress("DEPRECATION")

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

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass

@Composable
internal fun Readings(vararg rows: Pair<String, Any>) {
    Column(Modifier.fillMaxWidth().background(Color.White, tileShape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        rows.forEach { (key, value) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(key, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
                Text(value.toString(), Modifier.weight(1.15f), fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun DensityDemo() {
    val density = LocalDensity.current
    var width by rememberSaveable { mutableFloatStateOf(64f) }
    var factor by rememberSaveable { mutableFloatStateOf(1f) }
    var font by rememberSaveable { mutableFloatStateOf(1f) }
    val sample = Density(density.density * factor, font)
    DemoPage {
        Heading("同一张船票，两种密度")
        Hint("青色为当前环境，橙色只改变样片的密度和字体。以实际像素作为共同标尺。")
        RangeControl("色条宽度  ${width.roundToInt()} dp", width, 32f..140f, 26) { width = it }
        RangeControl("样片密度  ×${"%.2f".format(factor)}", factor, 0.5f..1.75f, 4) { factor = it }
        RangeControl("样片字体  ${(font * 100).roundToInt()}%", font, .8f..2f, 11) { font = it }
        for ((i, env) in listOf(density, sample).withIndex()) {
            Column(Modifier.fillMaxWidth().background(Color.White, tileShape).padding(14.dp)) {
                val px = with(env) { width.dp.roundToPx() }
                val spPx = with(env) { 16.sp.toPx().roundToInt() }
                val reverse = with(env) { px.toDp().value }
                Hint("${if (i == 0) "当前" else "样片"}  ·  ${"%.2f".format(env.density)} px / dp")
                Spacer(Modifier.height(10.dp))
                val fill = if (i == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                CompositionLocalProvider(LocalDensity provides env) {
                    Box(Modifier.width(width.dp).height(10.dp).background(fill, tileShape))
                    Text("海风号", color = fill, fontSize = 16.sp, lineHeight = 24.sp)
                }
                Hint("色条 $px px ≈ ${"%.1f".format(reverse)} dp    ·    16 sp ≈ $spPx px")
            }
        }
    }
}

@Composable
fun WindowDemo() {
    val c = LocalConfiguration.current
    val window = LocalWindowInfo.current
    val dpSize = window.containerDpSize
    var fraction by rememberSaveable { mutableFloatStateOf(.72f) }
    var actual by remember { mutableStateOf(IntSize.Zero) }
    DemoPage {
        Heading("应用拿到了多大空间？")
        Readings(
            "配置宽高" to "${c.screenWidthDp} × ${c.screenHeightDp} dp",
            "最小宽度" to "${c.smallestScreenWidthDp} dp",
            "方向" to if (c.orientation == Configuration.ORIENTATION_LANDSCAPE) "横屏" else "竖屏",
            "逻辑密度" to "${c.densityDpi} dpi",
            "字体比例" to "${(c.fontScale * 100).roundToInt()}%",
            "窗口宽高" to "${dpSize.width.value.roundToInt()} × ${dpSize.height.value.roundToInt()} dp",
            "窗口像素" to "${window.containerSize.width} × ${window.containerSize.height} px"
        )
        RangeControl("局部面板占宽  ${(fraction * 100).roundToInt()}%", fraction, .35f..1f) { fraction = it }
        BoxWithConstraints(Modifier.fillMaxWidth(fraction).height(120.dp)
            .onSizeChanged { actual = it }.background(MaterialTheme.colorScheme.primaryContainer, tileShape),
            contentAlignment = Alignment.Center) {
            Text("${maxWidth.value.roundToInt()} dp\n${actual.width} px",
                color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
        }
        Hint("上面是整窗读数。局部组件只获得父级分给它的区域，页面工具栏和内边距也会占用空间。")
    }
}

internal fun WindowSizeClass.widthName(): String = when {
    isWidthAtLeastBreakpoint(1600) -> "超大"
    isWidthAtLeastBreakpoint(1200) -> "大"
    isWidthAtLeastBreakpoint(840) -> "展开"
    isWidthAtLeastBreakpoint(600) -> "中等"
    else -> "紧凑"
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SizeClassDemo() {
    val size = currentWindowAdaptiveInfoV2().windowSizeClass
    val legacy = currentWindowAdaptiveInfo().windowSizeClass
    val actual = LocalActivity.current?.let { calculateWindowSizeClass(it) }
    val heightName = when {
        size.isHeightAtLeastBreakpoint(900) -> "展开"
        size.isHeightAtLeastBreakpoint(480) -> "中等"
        else -> "紧凑"
    }
    val count = 1 + listOf(600, 840, 1200, 1600).count { size.isWidthAtLeastBreakpoint(it) }
    DemoPage {
        Heading("宽度${size.widthName()}，高度$heightName")
        Hint("示例画廊每跨一个宽度断点加一列。导航窗格有独立的分栏规则。")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(count) { Coast(Modifier.weight(1f).height(136.dp), variant = it) }
        }
        Readings(
            "宽度断点" to "600 / 840 / 1200 / 1600 dp",
            "高度断点" to "480 / 900 dp",
            "当前画廊" to "$count 列",
            "显示大标题" to if (size.isHeightAtLeastBreakpoint(480)) "允许" else "紧凑高度，收起"
        )
        if (size.isHeightAtLeastBreakpoint(480)) Text("沿海取景地", style = MaterialTheme.typography.headlineMedium)
        Heading("兼容旧项目")
        Readings(
            "新版窗口分级" to size.widthName(),
            "旧版默认分级" to legacy.widthName(),
            "旧版活动窗口" to when (actual?.widthSizeClass) {
                androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Compact -> "紧凑"
                androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Medium -> "中等"
                else -> "展开"
            }
        )
        Hint("旧版默认只有三档。calculateWindowSizeClass 直接读取实际活动窗口，局部模拟不会改变它的窗口边界。")
    }
}

@Composable
fun MeasureDemo() {
    var fraction by rememberSaveable { mutableFloatStateOf(.72f) }
    var move by rememberSaveable { mutableFloatStateOf(.25f) }
    var pixels by remember { mutableStateOf(IntSize.Zero) }
    var position by remember { mutableStateOf(IntOffset.Zero) }
    DemoPage {
        Heading("画布的像素与坐标")
        RangeControl("取景框宽度  ${(100 * fraction).roundToInt()}%", fraction, .25f..1f) { fraction = it }
        RangeControl("水平位置  ${(100 * move).roundToInt()}%", move, 0f..1f) { move = it }
        BoxWithConstraints(Modifier.fillMaxWidth().background(Color.White, tileShape).padding(12.dp)) {
            val x = maxWidth * (1f - fraction) * move
            Canvas(Modifier.offset(x = x).fillMaxWidth(fraction).height(172.dp)
                .onSizeChanged { pixels = it }
                .onGloballyPositioned { position = it.positionInWindow().round() }) {
                drawRect(Color(0xFF0C5953))
                repeat(9) { i ->
                    val shade = Color.White.copy(.18f)
                    drawLine(shade, Offset(size.width * i / 8, 0f), Offset(size.width * i / 8, size.height))
                    drawLine(shade, Offset(0f, size.height * i / 8), Offset(size.width, size.height * i / 8))
                }
                drawCircle(Color(0xFFFFBF79), size.minDimension * .29f)
                drawLine(Color.White, Offset.Zero, Offset(size.width, size.height), 1.dp.toPx())
            }
        }
        Readings("实测宽高" to "${pixels.width} × ${pixels.height} px",
            "窗口左上角坐标" to "(${position.x}, ${position.y}) px",
            "画面宽高比" to "%.2f".format(pixels.width.toFloat() / pixels.height.coerceAtLeast(1)))
        Hint("改变位置时尺寸不变。绘制使用画布自己的像素宽高，圆形在不同长宽比下仍保持正圆。")
    }
}

@Composable
fun MediaDemo() {
    val wide by derivedMediaQuery { windowWidth >= 600.dp }
    val low by derivedMediaQuery { windowHeight < 480.dp }
    val fine = mediaQuery { pointerPrecision == UiMediaScope.PointerPrecision.Fine }
    val keyboard = mediaQuery { keyboardKind == UiMediaScope.KeyboardKind.Physical }
    val table = mediaQuery { windowPosture.isTabletop }
    val camera = mediaQuery { hasCamera }
    val mic = mediaQuery { hasMicrophone }
    DemoPage {
        Heading("按窗口与输入方式调整界面")
        Readings("可用宽度" to if (wide) "至少 600 dp" else "小于 600 dp",
            "可用高度" to if (low) "小于 480 dp" else "至少 480 dp",
            "精细指针" to if (fine) "可用" else "未检测到",
            "物理键盘" to if (keyboard) "已连接" else "未检测到",
            "桌面折叠姿态" to if (table) "是" else "否",
            "摄像头" to if (camera) "设备支持" else "设备未报告",
            "麦克风" to if (mic) "设备支持" else "设备未报告")
        Heading("采风工具栏")
        var selection by rememberSaveable { mutableStateOf("灯塔") }
        if (!low) Coast(Modifier.fillMaxWidth().height(116.dp), if (selection == "灯塔") 0 else 1)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(if (fine) 4.dp else 12.dp)) {
            listOf("灯塔", "海湾").forEach { name ->
                FilterChip(selected = name == selection, onClick = { selection = name },
                    label = { Text(if (wide) "切换至$name" else name) })
            }
        }
        Hint("窗口变宽后展开按钮文字，高度紧凑时收起图片。精细指针会缩小操作间距。此页只读设备能力，无需相机或录音权限。")
    }
}
