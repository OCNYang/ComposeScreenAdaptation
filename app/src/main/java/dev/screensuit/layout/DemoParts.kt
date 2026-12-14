package dev.screensuit.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal val tileShape = RoundedCornerShape(16.dp)

@Composable
internal fun DemoPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
internal fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
internal fun RangeControl(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    change: (Float) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        val slider = remember(steps, range) { SliderState(value, steps, range) }
        slider.value = value
        Slider(state = slider, onValueChange = change)
    }
}

@Composable
internal fun Choices(labels: List<String>, selected: Int, select: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEachIndexed { index, label ->
            FilterChip(selected == index, { select(index) }, label = { Text(label) })
        }
    }
}

@Composable
internal fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked, onCheckedChange = null)
    }
}

/** 采用有固有宽高的画笔，便于真实观察 ContentScale 对同一幅图的裁剪。 */
@Composable
internal fun Coast(
    modifier: Modifier,
    variant: Int = 0,
    scale: ContentScale = ContentScale.Crop,
) {
    val painter = remember(variant) { CoastPainter(variant) }
    Image(painter, contentDescription = null, modifier.clip(tileShape), contentScale = scale)
}

private class CoastPainter(private val index: Int) : Painter() {
    override val intrinsicSize = Size(320f, 200f)

    override fun DrawScope.onDraw() {
        val sky = listOf(0xFFEADFC8, 0xFFCDE4E3, 0xFFF4D8C3, 0xFFE1DEEF)
        val water = listOf(0xFF579995, 0xFF6397AE, 0xFF8A9F94, 0xFF798CAC)
        val ink = listOf(0xFF184E4B, 0xFF204463, 0xFF4A574E, 0xFF393E62)
        val tone = index % sky.size
        val dark = Color(ink[tone])
        val sea = Color(water[tone])
        val horizon = 117f + (index % 3) * 6
        val sunX = if (index % 2 == 0) 222f else 88f
        val boatX = if (index % 2 == 0) 123f else 194f

        // 以自己的画布为坐标系，外层 Image 负责缩放和裁切。
        scale(size.width / 320f, size.height / 200f, pivot = Offset.Zero) {
            drawRect(Color(sky[tone]), size = intrinsicSize)
            drawCircle(Color(0xFFF78F51), 26f, Offset(sunX, 58f))
            drawPath(Path().apply {
                moveTo(0f, 70f)
                cubicTo(65f, 24f + tone * 6, 138f, 136f, 216f, 95f)
                quadraticTo(269f, 62f, 320f, 82f)
                lineTo(320f, horizon)
                lineTo(0f, horizon)
                close()
            }, sea.copy(alpha = 0.53f))
            drawRect(sea, Offset(0f, horizon), Size(320f, 200f - horizon))
            drawPath(Path().apply {
                moveTo(0f, 79f)
                quadraticTo(48f, 99f, 108f, horizon)
                lineTo(0f, horizon)
                close()
                moveTo(184f, horizon)
                quadraticTo(300f, 88f - tone * 8, 320f, 42f)
                lineTo(320f, horizon)
                close()
            }, dark)
            repeat(14) {
                val x = (it * 79 % 302).toFloat()
                val y = horizon + 4f + (it * 13 % 58)
                drawLine(Color.White.copy(alpha = .46f), Offset(x, y), Offset(x + 18f, y), 1.5f)
            }
            drawPath(Path().apply {
                moveTo(boatX, 143f)
                lineTo(boatX, 95f)
                lineTo(boatX - 22f, 143f)
                close()
                moveTo(boatX + 4f, 143f)
                lineTo(boatX + 4f, 111f)
                lineTo(boatX + 18f, 143f)
                close()
            }, Color(0xFFFFF8E5))
            drawLine(dark, Offset(boatX - 23f, 148f), Offset(boatX + 20f, 148f), 5f)
            drawPath(Path().apply {
                moveTo(65f, 200f)
                cubicTo(196f, 169f, 212f, 212f, 320f, 144f)
                lineTo(320f, 200f)
                close()
            }, dark)
        }
    }
}
