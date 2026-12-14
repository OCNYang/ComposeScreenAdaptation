package dev.screensuit.layout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun GridDemo() {
    var landscape by rememberSaveable { mutableStateOf(true) }
    var space by rememberSaveable { mutableFloatStateOf(8f) }
    DemoPage {
        Heading("四格旅行拼贴")
        Toggle("让主图横跨两列", landscape) { landscape = it }
        RangeControl("照片间距  ${space.roundToInt()} dp", space, 0f..20f) { space = it }
        // Grid 索引从 1 开始。fr 表示扣除间距后各轨道占用的份额。
        Grid(
            modifier = Modifier.fillMaxWidth().height(316.dp),
            config = {
                column(1.fr)
                column(1.fr)
                row(1.fr)
                row(1.fr)
                row(1.fr)
                gap(space.dp)
            },
        ) {
            Coast(
                Modifier.gridItem(
                    row = 1, column = 1,
                    rowSpan = if (landscape) 1 else 2,
                    columnSpan = if (landscape) 2 else 1,
                ).fillMaxSize(),
            )
            Coast(Modifier.gridItem(row = if (landscape) 2 else 1, column = 2).fillMaxSize(), 1)
            Coast(Modifier.gridItem(row = 2, column = if (landscape) 1 else 2).fillMaxSize(), 3)
            Coast(Modifier.gridItem(row = 3, column = 1, columnSpan = 2).fillMaxSize(), 2)
        }
        Hint("网格有 3 行 2 列。主图通过 rowSpan 或 columnSpan 占据两个单元格，底部全景图始终跨两列。")
    }
}

@Composable
fun LazyGridDemo() {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var size by rememberSaveable { mutableFloatStateOf(128f) }
    var count by rememberSaveable { mutableFloatStateOf(3f) }
    val columns = when (mode) {
        0 -> GridCells.Adaptive(minSize = size.dp)
        1 -> GridCells.Fixed(count.roundToInt())
        else -> GridCells.FixedSize(size.dp)
    }
    // 将控制面板也作为一个整行项目，横屏或大字体下仍可滚动到所有图片。
    LazyVerticalGrid(
        columns = columns, modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Heading("沿海相册")
                Choices(listOf("自适应", "固定列数", "固定列宽"), mode) { mode = it }
                if (mode == 1) {
                    RangeControl("列数  ${count.roundToInt()}", count, 1f..5f, steps = 3) { count = it }
                } else {
                    val label = if (mode == 0) "最小列宽" else "固定列宽"
                    RangeControl("$label  ${size.roundToInt()} dp", size, 76f..224f) { size = it }
                }
                Hint(
                    when (mode) {
                        0 -> "能排下几列就排几列，余下宽度由所有列均分。"
                        1 -> "列数始终固定，列宽会随窗口变化。"
                        else -> "保持指定列宽。多出的空白保留在末尾，连一列都放不下时缩到可用宽度。"
                    },
                )
            }
        }
        items(48) { index -> Photo(index, ratio = 1.18f) }
    }
}

@Composable
fun StaggeredDemo() {
    var waterfall by rememberSaveable { mutableStateOf(true) }
    var size by rememberSaveable { mutableFloatStateOf(130f) }
    val frames = listOf(.72f, 1.3f, 1f, .8f, 1.6f, 1.1f, .68f)
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(size.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalItemSpacing = 12.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Heading("海岸影集")
                Toggle("保留每张封面的独立比例", waterfall) { waterfall = it }
                RangeControl("最小列宽  ${size.roundToInt()} dp", size, 72f..230f) { size = it }
                Hint("每张照片优先排进较短的列。把列宽调小，让两列以上的封面排在一起，再试试关闭独立比例。")
            }
        }
        items(60) { index ->
            Photo(index, if (waterfall) frames[index % frames.size] else 1f)
        }
    }
}

@Composable
private fun Photo(index: Int, ratio: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Coast(Modifier.fillMaxWidth().aspectRatio(ratio), index)
        Text(
            "No. ${(index + 1).toString().padStart(2, '0')}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
