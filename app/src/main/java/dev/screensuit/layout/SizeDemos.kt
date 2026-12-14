package dev.screensuit.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun FillDemo() {
    var fraction by rememberSaveable { mutableFloatStateOf(.72f) }
    var centered by rememberSaveable { mutableStateOf(false) }
    var sizing by rememberSaveable { mutableIntStateOf(3) }
    DemoPage {
        Heading("同一条消息，三种宽度")
        RangeControl("占父容器 ${(fraction * 100).roundToInt()}%", fraction, .25f..1f) { fraction = it }
        Toggle("在可用空间中居中", centered) { centered = it }
        val widths = listOf(
            "按内容包裹  ·  wrapContentWidth" to Modifier.wrapContentWidth(),
            "按比例填充  ·  fillMaxWidth(fraction)" to Modifier.fillMaxWidth(fraction),
            "填满容器  ·  fillMaxWidth()" to Modifier.fillMaxWidth(),
        )
        widths.forEach { (name, width) ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Hint(name)
                Box(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, tileShape),
                    contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
                ) {
                    Text(
                        "海边见！",
                        width.background(MaterialTheme.colorScheme.primary, tileShape).padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimary, textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Hint("浅色是父容器的可用宽度。文字越长，包裹内容的气泡越宽，最多达到父容器的上限。")
        Heading("同时控制两个方向")
        Choices(listOf("包裹内容", "只填高", "按比例填充", "全部铺满", "只填宽"), sizing) { sizing = it }
        val fill = when (sizing) {
            0 -> Modifier.wrapContentSize()
            1 -> Modifier.fillMaxHeight(fraction).wrapContentWidth()
            2 -> Modifier.fillMaxSize(fraction)
            3 -> Modifier.fillMaxSize()
            else -> Modifier.fillMaxWidth(fraction).wrapContentHeight()
        }
        Box(
            Modifier.fillMaxWidth().height(144.dp).background(MaterialTheme.colorScheme.surfaceVariant, tileShape),
            contentAlignment = if (centered) Alignment.Center else Alignment.TopStart,
        ) {
            Box(fill.background(MaterialTheme.colorScheme.tertiary, tileShape), contentAlignment = Alignment.Center) {
                Spacer(Modifier.size(28.dp).background(MaterialTheme.colorScheme.onTertiary, tileShape))
            }
        }
        Hint("白点是固定大小的内容。切换填充方向，再拖动上方的比例滑块。")
    }
}

@Composable
fun WeightDemo() {
    var part by rememberSaveable { mutableFloatStateOf(2f) }
    var reserved by rememberSaveable { mutableStateOf(true) }
    var vertical by rememberSaveable { mutableStateOf(false) }
    DemoPage {
        Heading("为照片和视频分配空间")
        RangeControl("照片权重 ${part.roundToInt()}    /    视频权重 1", part, 1f..5f, steps = 3) { part = it }
        Toggle("先留出 48 dp 给系统", reserved) { reserved = it }
        Toggle("沿纵向分配高度", vertical) { vertical = it }
        val photo = (part * 100 / (part + 1)).roundToInt()
        // 先测量没有权重的项，再从剩余宽度或高度中按比例分配。
        val colors = MaterialTheme.colorScheme
        if (vertical) {
            Column(Modifier.fillMaxWidth().height(224.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Spacer(Modifier.weight(part).fillMaxWidth().background(colors.primary, tileShape))
                Spacer(Modifier.weight(1f).fillMaxWidth().background(colors.tertiary, tileShape))
                if (reserved) Spacer(Modifier.height(48.dp).fillMaxWidth().background(colors.outline, tileShape))
            }
        } else {
            Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Spacer(Modifier.weight(part).fillMaxHeight().background(colors.primary, tileShape))
                Spacer(Modifier.weight(1f).fillMaxHeight().background(colors.tertiary, tileShape))
                if (reserved) Spacer(Modifier.width(48.dp).fillMaxHeight().background(colors.outline, tileShape))
            }
        }
        Text("照片   $photo%", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        Text("视频   ${100 - photo}%", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.titleLarge)
        Hint("百分比只计算两项可分配的空间。拖动滑块，观察灰色固定区域是否变化。在 Column 中，weight 分配的是剩余高度。")
    }
}

@Composable
fun BoundsDemo() {
    var limit by rememberSaveable { mutableFloatStateOf(224f) }
    var cap by rememberSaveable { mutableFloatStateOf(116f) }
    var useMinimum by rememberSaveable { mutableStateOf(false) }
    DemoPage {
        Heading("阅读区能有多宽？")
        RangeControl("宽度上限  ${limit.roundToInt()} dp", limit, 144f..480f) { limit = it }
        RangeControl("高度上限  ${cap.roundToInt()} dp", cap, 88f..220f) { cap = it }
        // 修饰符从外到内传递约束。先 fill 会将最小宽度也设为父级最大宽度。
        val cases = listOf(
            "先限宽再填满" to Modifier.widthIn(max = limit.dp).fillMaxWidth(),
            "先填满再限宽" to Modifier.fillMaxWidth().widthIn(max = limit.dp),
        )
        cases.forEachIndexed { index, (label, sizing) ->
            Heading(label)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                val bg = if (index == 0) MaterialTheme.colorScheme.primaryContainer
                         else MaterialTheme.colorScheme.tertiaryContainer
                val fg = if (index == 0) MaterialTheme.colorScheme.onPrimaryContainer
                         else MaterialTheme.colorScheme.onTertiaryContainer
                Text(
                    "周末手记\n早班船开出港口，白色的灯塔逐渐变小。穿过松林，在沙滩上沿着潮汐留下的痕迹，走到海岸的另一端。返程的船在傍晚六点靠岸。",
                    sizing.heightIn(min = 80.dp, max = cap.dp).background(bg, tileShape)
                        .verticalScroll(rememberScrollState()).padding(14.dp),
                    color = fg,
                )
            }
        }
        Hint("第二段先收到固定宽度，后面的 widthIn 无法缩窄它。高度达到上限时，可以在段落内上下滚动。")
        Toggle("给标签指定最小尺寸", useMinimum) { useMinimum = it }
        // defaultMinSize 只会替换上级没有指定的最小值。
        val lowerBound = if (useMinimum) 148.dp else 0.dp
        Box(
            Modifier.sizeIn(minWidth = lowerBound, maxWidth = 260.dp)
                .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, tileShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("书签", color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Hint("sizeIn 指定最小宽度时使用 148 dp。最小宽度为零时，defaultMinSize 提供 96 dp 的默认值。")
    }
}

@Composable
fun RatioDemo() {
    var ratio by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val frames = listOf(16f / 9, 1f, 4f / 5)
    val scales = listOf(
        ContentScale.Crop, ContentScale.Fit, ContentScale.FillBounds,
        ContentScale.FillWidth, ContentScale.FillHeight, ContentScale.Inside, ContentScale.None,
    )
    DemoPage {
        Heading("相册封面")
        Choices(listOf("横幅 16∶9", "方形 1∶1", "竖版 4∶5"), ratio) { ratio = it }
        Choices(listOf("裁剪", "完整显示", "拉伸", "填宽", "填高", "只缩小", "原始像素"), mode) { mode = it }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Coast(
                Modifier.widthIn(max = 440.dp).fillMaxWidth().aspectRatio(frames[ratio])
                    .background(MaterialTheme.colorScheme.surfaceVariant, tileShape),
                scale = scales[mode],
            )
        }
        Hint(
            when (mode) {
                0 -> "Crop 保持原图比例并铺满画框，超出部分被裁剪。观察太阳和帆船的位置。"
                1 -> "Fit 让整幅图都出现在画框内。画框比例与原图的 8∶5 不同时会留白。"
                2 -> "FillBounds 分别缩放宽和高。试试方形画框，圆形的太阳会变成椭圆。"
                3 -> "FillWidth 让图片宽度与画框一致，高度随之等比缩放。"
                4 -> "FillHeight 让图片高度与画框一致，可能裁掉两侧画面。"
                5 -> "Inside 只在原图大于画框时等比缩小。原图比画框小时保持原始尺寸。"
                else -> "None 保留原图 320 × 200 像素。看起来有多大取决于当前像素密度。"
            },
        )
    }
}

@Composable
fun ConstraintsDemo() {
    var width by rememberSaveable { mutableFloatStateOf(304f) }
    var height by rememberSaveable { mutableFloatStateOf(380f) }
    DemoPage {
        Heading("在卡片内独立切换布局")
        RangeControl("期望宽度  ${width.roundToInt()} dp", width, 172f..540f) { width = it }
        RangeControl("高度上限  ${height.roundToInt()} dp", height, 160f..460f) { height = it }
        // 整页可能很宽，卡片实际获得的宽度仍由上级限制。
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(
                Modifier.widthIn(min = 160.dp, max = width.dp)
                    .heightIn(min = 128.dp, max = height.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, tileShape),
            ) {
                val wide = maxWidth >= 260.dp
                val widths = "${minWidth.value.roundToInt()}–${maxWidth.value.roundToInt()} dp"
                val heights = "${minHeight.value.roundToInt()}–${maxHeight.value.roundToInt()} dp"
                // BoxWithConstraintsScope 上的 dp 读数来自这组原始像素约束。
                val raw = constraints
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Heading(if (wide) "左右排列" else "上下排列")
                    Hint("宽  $widths  ·  ${raw.minWidth}–${raw.maxWidth} px")
                    Hint("高  $heights  ·  ${raw.minHeight}–${raw.maxHeight} px")
                    if (wide) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Coast(Modifier.fillMaxWidth(.4f).aspectRatio(1f))
                            TripDescription()
                        }
                    } else {
                        Coast(Modifier.fillMaxWidth().aspectRatio(1.6f))
                        TripDescription()
                    }
                }
            }
        }
        Hint("这里把 260 dp 设为卡片的切换点。若期望宽度超过外层空间，maxWidth 会停在父容器给出的上限。高度不足时可在卡片内滚动。")
    }
}

@Composable
private fun TripDescription() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Heading("海岛漫游")
        Hint("沿岸步道  ·  4.8 公里")
        Text("周六出发", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}
