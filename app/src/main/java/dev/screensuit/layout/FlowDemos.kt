package dev.screensuit.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun FlowDemo() {
    var direction by rememberSaveable { mutableIntStateOf(0) }
    var count by rememberSaveable { mutableFloatStateOf(4f) }
    var active by rememberSaveable { mutableIntStateOf(0) }
    val topics = listOf("步行", "沿海公路", "山林", "日出", "温泉", "自驾", "咖啡店", "亲子", "博物馆", "城市夜景", "露营", "轮渡")
    DemoPage {
        Heading("行程偏好")
        Choices(listOf("横向换行", "纵向换列"), direction) { direction = it }
        val n = count.roundToInt()
        RangeControl("每${if (direction == 0) "行" else "列"}最多 $n 项", count, 2f..6f, 3) { count = it }
        val tags: @Composable () -> Unit = {
            topics.forEachIndexed { index, name ->
                FilterChip(
                    selected = index == active,
                    onClick = { active = index },
                    label = { Text(name) },
                )
            }
        }
        if (direction == 0) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = n,
            ) { tags() }
            Hint("先从左到右填充。达到上限，或剩余空间不足时自动换行。")
        } else {
            // 横向可滚动，让换列后的标签在窄窗口内也可访问。
            FlowColumn(
                modifier = Modifier.horizontalScroll(rememberScrollState()).heightIn(max = 300.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), maxItemsInEachColumn = n,
            ) { tags() }
            Hint("先从上到下排布。达到上限或高度超过 300 dp 时换列。左右滑动可以查看后面的列。")
        }
        Text("已选  ·  ${topics[active]}", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun FlexDemo() {
    var wrapItems by rememberSaveable { mutableStateOf(true) }
    var expand by rememberSaveable { mutableStateOf(true) }
    var basisDp by rememberSaveable { mutableFloatStateOf(112f) }
    DemoPage {
        Heading("选取出行方式")
        Toggle("容器放不下时换行", wrapItems) { wrapItems = it }
        Toggle("有空余时伸展", expand) { expand = it }
        RangeControl("每项初始宽度  ${basisDp.roundToInt()} dp", basisDp, 64f..200f) { basisDp = it }
        // 每项先得到相同的 basis，换行后各行分别决定如何伸缩。
        FlexBox(
            modifier = Modifier.fillMaxWidth(),
            config = {
                wrap(if (wrapItems) FlexWrap.Wrap else FlexWrap.NoWrap)
                gap(6.dp)
                alignItems(FlexAlignItems.Stretch)
            },
        ) {
            listOf("步行", "骑行", "轮渡", "公交").forEachIndexed { index, item ->
                val featured = index == 0
                val colors = MaterialTheme.colorScheme
                Text(
                    item,
                    Modifier.flex {
                        basis(basisDp.dp)
                        shrink(1f)
                        grow(if (!expand) 0f else if (featured) 2f else 1f)
                    }.background(if (featured) colors.primary else colors.primaryContainer, tileShape)
                        .padding(vertical = 16.dp),
                    color = if (featured) colors.onPrimary else colors.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Hint(
            if (expand) "每行独立分配多出来的宽度。步行的 grow 是 2，其余是 1，所以步行获得两倍的额外空间。"
            else "所有项目的 grow 均为 0，有空位时仍保持初始宽度。",
        )
        Hint("关闭换行并增大初始宽度，可以看到 shrink 让同一行的项目一起收窄。")
    }
}
