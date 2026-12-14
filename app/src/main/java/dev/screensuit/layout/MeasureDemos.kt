package dev.screensuit.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun CustomLayoutDemo() {
    var gap by rememberSaveable { mutableFloatStateOf(12f) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var natural by rememberSaveable { mutableStateOf(false) }
    DemoPage {
        Heading("一张可变的船票")
        Toggle("显示完整行程", expanded) { expanded = it }
        RangeControl("边距与间隔  ${gap.roundToInt()} dp", gap, 4f..28f) { gap = it }
        val colors = MaterialTheme.colorScheme
        Column(
            Modifier.fillMaxWidth().background(colors.surfaceVariant, tileShape).ticketInset(gap.dp),
            verticalArrangement = Arrangement.spacedBy(gap.dp),
        ) {
            TicketHeader(gap.dp, expanded)
            HorizontalDivider()
            // 先询问子项的固有高度，再让分隔线跟较高的一侧等高。
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(gap.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Hint("出发")
                    Heading(if (expanded) "南港客运中心" else "南港")
                }
                VerticalDivider(Modifier.fillMaxHeight())
                Column(Modifier.weight(1f)) {
                    Hint("到达")
                    Heading(if (expanded) "东屿码头\n换乘接驳车" else "东屿")
                }
            }
        }
        Hint("Layout 先测量班次标签，再决定时间放在右边还是下一行。Modifier.layout 自定义票面边距，IntrinsicSize.Min 让分隔线适应文字高度。")
        HorizontalDivider()
        Heading("比较登船口标签的固有宽度")
        Toggle("使用最大固有宽度", natural) { natural = it }
        val intrinsic = if (natural) IntrinsicSize.Max else IntrinsicSize.Min
        // 固有宽度来自文字，底线跟随父容器获得最终宽度。
        Column(
            Modifier.width(intrinsic).background(colors.primaryContainer, tileShape).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("轮渡  甲03  南港  09:45", color = colors.onPrimaryContainer)
            HorizontalDivider(color = colors.primary)
        }
        Hint(
            if (natural) "Max 尽量让整行文字无需折行，但仍受外层最大宽度限制。"
            else "Min 尝试按最长的不可拆分片段确定宽度，其余文字换到下一行。",
        )
    }
}

// 先扣除四周边距再测量内容，最后将边距加回自身尺寸。
private fun Modifier.ticketInset(inset: Dp) = layout { measurable, limits ->
    val px = inset.roundToPx()
    val inner = measurable.measure(limits.offset(-2 * px, -2 * px))
    layout(
        limits.constrainWidth(inner.width + 2 * px),
        limits.constrainHeight(inner.height + 2 * px),
    ) { inner.placeRelative(px, px) }
}

@Composable
private fun TicketHeader(gap: Dp, expanded: Boolean) {
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            val colors = MaterialTheme.colorScheme
            Text(
                if (expanded) "环岛观光快船 · A03 班" else "A03 班",
                Modifier.background(colors.primary, tileShape).padding(horizontal = 10.dp, vertical = 6.dp),
                color = colors.onPrimary,
            )
            Heading("09:45")
        },
    ) { measurables, limits ->
        val loose = limits.copy(minWidth = 0, minHeight = 0)
        val service = measurables[0].measure(loose)
        val departure = measurables[1].measure(loose)
        val spacing = gap.roundToPx()
        val sideBySide = service.width + spacing + departure.width <= limits.maxWidth
        val height = if (sideBySide) max(service.height, departure.height)
                     else service.height + spacing + departure.height
        layout(limits.maxWidth, limits.constrainHeight(height)) {
            if (sideBySide) {
                service.placeRelative(0, (height - service.height) / 2)
                departure.placeRelative(limits.maxWidth - departure.width, (height - departure.height) / 2)
            } else {
                service.placeRelative(0, 0)
                departure.placeRelative(0, service.height + spacing)
            }
        }
    }
}

private enum class Slot { Fare, Route }

@Composable
fun SubcomposeDemo() {
    var price by rememberSaveable { mutableIntStateOf(1) }
    var preferred by rememberSaveable { mutableFloatStateOf(168f) }
    val fares = listOf("免费", "¥ 128", "¥ 1,299 / 人")
    DemoPage {
        Heading("给票价优先留出空间")
        Choices(fares, price) { price = it }
        RangeControl("路线所需宽度  ${preferred.roundToInt()} dp", preferred, 92f..300f) { preferred = it }
        SubcomposeLayout(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, tileShape)
                .padding(14.dp),
        ) { limits ->
            val gap = 12.dp.roundToPx()
            val width = limits.maxWidth
            // 先组合并测量价格，另一部分 UI 要等实测结果出来才能决定。
            val fare = subcompose(Slot.Fare) {
                Text(
                    fares[price],
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }.single().measure(Constraints(maxWidth = width))

            val room = (width - fare.width - gap).coerceAtLeast(0)
            val inline = room >= preferred.dp.roundToPx()
            val routeWidth = if (inline) room else width
            val route = subcompose(Slot.Route) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!inline) Coast(Modifier.fillMaxWidth().aspectRatio(2.65f), 1)
                    Heading("南港 → 东屿")
                    Hint(if (inline) "同一行 · 直达" else "分行展示 · 每日两班")
                }
            }.single().measure(Constraints.fixedWidth(routeWidth))
            val height = if (inline) max(fare.height, route.height) else route.height + gap + fare.height
            layout(width, limits.constrainHeight(height)) {
                route.placeRelative(0, 0)
                fare.placeRelative(width - fare.width, if (inline) 0 else route.height + gap)
            }
        }
        Hint("SubcomposeLayout 先得到票价的真实宽度，再组合路线区域。剩余宽度不足时，路线独占一行并增加封面，票价排到下方。")
    }
}
