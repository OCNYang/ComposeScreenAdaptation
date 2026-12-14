package dev.screensuit.system

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.screensuit.LabTheme
import dev.screensuit.layout.Choices
import dev.screensuit.layout.Coast
import dev.screensuit.layout.DemoPage
import dev.screensuit.layout.Heading
import dev.screensuit.layout.Hint
import dev.screensuit.layout.RangeControl
import dev.screensuit.layout.Toggle
import dev.screensuit.layout.tileShape
import kotlin.math.roundToInt

@Composable
fun FontDemo() {
    var scale by rememberSaveable { mutableFloatStateOf(1.5f) }
    var size by rememberSaveable { mutableFloatStateOf(16f) }
    var leading by rememberSaveable { mutableFloatStateOf(8f) }
    DemoPage {
        Heading("让正文跟随系统字号")
        RangeControl("模拟字体大小  ${(scale * 100).roundToInt()}%", scale, 0.8f..2f, 11) { scale = it }
        RangeControl("字号  ${size.roundToInt()} sp", size, 12f..28f, 15) { size = it }
        RangeControl("行高  ${(size + leading).roundToInt()} sp", leading, 0f..16f, 15) { leading = it }
        // 局部替换字体比例，保留屏幕密度。sp 到 dp 的转换由 Compose 处理。
        val sampleDensity = Density(LocalDensity.current.density, scale)
        val measured = with(sampleDensity) { size.sp.toPx().roundToInt() }
        Hint("本次字号约为 $measured px。放大字体后，较大的字号与较小的字号可能采用不同的缩放幅度。")
        val paragraph = "船票已放进你的行程。请在出发前十五分钟到达码头，准备好乘船凭证。"
        val style = MaterialTheme.typography.bodyLarge.copy(fontSize = size.sp, lineHeight = (size + leading).sp)
        val colors = MaterialTheme.colorScheme
        Heading("固定为 76 dp")
        CompositionLocalProvider(LocalDensity provides sampleDensity) {
            Text(
                paragraph,
                Modifier.fillMaxWidth().height(76.dp).background(colors.tertiaryContainer, tileShape)
                    .clipToBounds().padding(12.dp),
                color = colors.onTertiaryContainer, style = style,
            )
        }
        Heading("允许容器增高")
        CompositionLocalProvider(LocalDensity provides sampleDensity) {
            Text(
                paragraph,
                Modifier.fillMaxWidth().heightIn(min = 76.dp).background(colors.primaryContainer, tileShape)
                    .padding(12.dp),
                color = colors.onPrimaryContainer, style = style,
            )
        }
    }
}

@Composable
fun OverflowDemo() {
    var copy by rememberSaveable {
        mutableStateOf("沿海栈道正在维护，请从灯塔东侧的入口绕行。步道沿途有三处休息点和饮水站。")
    }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var softWrap by rememberSaveable { mutableStateOf(true) }
    var minLines by rememberSaveable { mutableFloatStateOf(1f) }
    var maxLines by rememberSaveable { mutableFloatStateOf(2f) }
    val overflow = listOf(TextOverflow.Ellipsis, TextOverflow.Clip, TextOverflow.Visible)[mode]
    DemoPage {
        OutlinedTextField(
            value = copy, onValueChange = { copy = it },
            label = { Text("试着改短这则公告") }, maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Choices(listOf("省略号", "裁剪", "允许溢出"), mode) { mode = it }
        Toggle("按宽度自动换行", softWrap) { softWrap = it }
        RangeControl("至少 ${minLines.roundToInt()} 行", minLines, 1f..5f, 3) {
            minLines = it
            maxLines = maxOf(maxLines, it)
        }
        RangeControl("最多 ${maxLines.roundToInt()} 行", maxLines, 1f..5f, 3) {
            maxLines = it
            minLines = minOf(minLines, it)
        }
        // 只在最外层裁剪演示区域，让 Visible 溢出文字边框又不遮挡下方控件。
        Box(Modifier.fillMaxWidth().clipToBounds().padding(vertical = 18.dp)) {
            Text(
                text = copy,
                modifier = Modifier.fillMaxWidth(.78f).border(1.dp, MaterialTheme.colorScheme.primary),
                softWrap = softWrap, overflow = overflow,
                minLines = minLines.roundToInt(), maxLines = maxLines.roundToInt(),
            )
        }
        Hint("细框标记文本的布局范围。关闭换行并选择「允许溢出」，观察文字能否越过右边界。最少行数用于给短内容预留空间。")
    }
}

@Composable
fun AutoSizeDemo() {
    var label by rememberSaveable { mutableStateOf("环岛船票 · 周末专享") }
    var width by rememberSaveable { mutableFloatStateOf(230f) }
    var minimum by rememberSaveable { mutableFloatStateOf(14f) }
    var chosen by remember { mutableIntStateOf(0) }
    var ellipsized by remember { mutableStateOf(false) }
    DemoPage {
        OutlinedTextField(
            value = label, onValueChange = { label = it }, label = { Text("单行标题") },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
        )
        RangeControl("标题框宽度上限  ${width.roundToInt()} dp", width, 108f..460f) { width = it }
        RangeControl("字号下限  ${minimum.roundToInt()} sp", minimum, 12f..24f, 11) { minimum = it }
        val colors = MaterialTheme.colorScheme
        val style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
        val frame = Modifier.widthIn(max = width.dp).fillMaxWidth()
            .background(colors.surfaceVariant, tileShape).padding(12.dp)
        Heading("固定 30 sp")
        BasicText(label, frame, style, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Heading("自动选择字号")
        BasicText(
            text = label, modifier = frame, style = style,
            autoSize = TextAutoSize.StepBased(
                minFontSize = minimum.sp, maxFontSize = 30.sp, stepSize = 1.sp,
            ),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                chosen = result.layoutInput.style.fontSize.value.roundToInt()
                ellipsized = result.lineCount > 0 && result.isLineEllipsized(0)
            },
        )
        if (chosen > 0) {
            val status = if (ellipsized) "达到下限，仍需省略" else "标题可以完整显示"
            Text("本次选用 $chosen sp  ·  $status", color = colors.primary)
        }
        Hint("按 1 sp 的步长寻找能放下的最大字号。正文和重要提示优先允许换行与增高。")
    }
}

@Composable
fun PreviewDemo() {
    var width by rememberSaveable { mutableIntStateOf(0) }
    var font by rememberSaveable { mutableIntStateOf(0) }
    val targetWidth = listOf(280.dp, 400.dp, 600.dp)[width]
    val scale = listOf(1f, 1.5f, 2f)[font]
    DemoPage {
        Heading("为同一张车票组合测试条件")
        Choices(listOf("280 dp", "400 dp", "600 dp"), width) { width = it }
        Choices(listOf("100%", "150%", "200%"), font) { font = it }
        // 仅缩小样片的局部像素密度，保证宽窗口样片也能完整显示在小屏上。
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val density = LocalDensity.current.density * (maxWidth / targetWidth).coerceIn(.01f, 1f)
            CompositionLocalProvider(LocalDensity provides Density(density, scale)) {
                Box(Modifier.width(targetWidth)) { TravelPreviewCard() }
            }
        }
        Hint("样片宽度达到 360 dp 后切换为横排，过宽的样片会等比缩小。观察大字号时的文字换行和票面高度。")
        HorizontalDivider()
        Heading("在 Android Studio 里复现")
        Hint("打开 TextDemos.kt 的 TicketPreviews。尺寸和字体预览分别生成，自定义注解额外覆盖窄屏大字与宽屏常规字号。")
        Hint("自动化测试在 TravelPreviewTest.kt，使用 DeviceConfigurationOverride 组合修改可用尺寸与字体比例。")
    }
}

// 交互样片、Android Studio 预览和仪器测试共用这一份 UI。
@Composable
fun TravelPreviewCard() {
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, tileShape),
    ) {
        val horizontal = maxWidth >= 360.dp
        val details: @Composable () -> Unit = {
            Column(
                Modifier.testTag("ticket-details"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("海岸观光线", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("南湾站 → 灯塔站", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("周六 09:45 发车", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        val image = Modifier.testTag("ticket-cover")
        if (horizontal) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Coast(image.width(112.dp).height(100.dp), 1)
                details()
            }
        } else {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Coast(image.fillMaxWidth().aspectRatio(2.5f), 1)
                details()
            }
        }
    }
}

@Preview(name = "窄屏与大字", widthDp = 280, heightDp = 560, fontScale = 2f)
@Preview(name = "宽屏与常规字号", widthDp = 600, heightDp = 340, fontScale = 1f)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
private annotation class TicketVariants

@PreviewScreenSizes
@PreviewFontScale
@TicketVariants
@Composable
private fun TicketPreviews() {
    LabTheme { TravelPreviewCard() }
}
