package dev.screensuit

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch

private val ink = Color(0xFF074C46)
private val mint = Color(0xFFADF1DA)
private val peach = Color(0xFFFFBC78)

@Composable
fun Gallery(open: (Example) -> Unit) {
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    var group by rememberSaveable { mutableStateOf("全部") }
    var query by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf(false) }
    val matches = remember(group, query) {
        examples.filter { e ->
            (group == "全部" || e.group == group) &&
                listOf(e.title, e.api, e.tip, e.id + "Demo", e.group).any { it.contains(query.trim(), true) }
        }.groupBy { it.group }
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 1260.dp).fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(start = 19.dp, end = 8.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (search) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it; scope.launch { grid.scrollToItem(0) } },
                        modifier = Modifier.weight(1f).testTag("search"),
                        placeholder = { Text("搜场景名称或 API") }, shape = RoundedCornerShape(18.dp),
                        singleLine = true
                    )
                } else {
                    Text("屏幕适配实验室", Modifier.weight(1f), fontSize = 23.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 31.sp)
                }
                IconButton(onClick = { search = !search; query = "" }) {
                    if (search) Icon(Icons.Default.Close, "关闭搜索") else Icon(Icons.Default.Search, "搜索")
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf("全部") + examples.map { it.group }.distinct()).forEach { category ->
                    FilterChip(
                        selected = category == group,
                        onClick = { group = category; scope.launch { grid.scrollToItem(0) } },
                        label = { Text(category) }, shape = RoundedCornerShape(24.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ink,
                            selectedLabelColor = Color.White)
                    )
                }
            }
            if (matches.isEmpty()) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("当前分类没有匹配的示例")
                    TextButton(onClick = { group = "全部"; query = "" }) { Text("显示全部") }
                }
            }
            LazyVerticalGrid(
                GridCells.Adaptive(316.dp), modifier = Modifier.testTag("directory"),
                state = grid, contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 36.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (!search && group == "全部") item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                    Cover()
                }
                matches.forEach { (section, items) ->
                    item(key = section, span = { GridItemSpan(maxLineSpan) }) {
                        Row(Modifier.padding(top = 9.dp, bottom = 2.dp, start = 3.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(section, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.width(9.dp))
                            Text("${items.size} 项", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(items, key = { it.id }) { item ->
                        val number = examples.indexOf(item) + 1
                        Surface(
                            onClick = { open(item) }, color = Color.White, shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("open-" + item.id)
                        ) {
                            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Glyph(number)
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                    Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                    Spacer(Modifier.height(3.dp))
                                    Text(item.api.substringBefore(" · ").substringBefore(" / "),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp),
                                    tint = Color(0xFF70908A))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Cover() {
    val windowDp = LocalWindowInfo.current.containerDpSize
    val w = windowDp.width.value.toInt()
    val h = windowDp.height.value.toInt()
    BoxWithConstraints(Modifier.fillMaxWidth().background(ink, RoundedCornerShape(24.dp))) {
        val art = maxWidth >= 300.dp && androidx.compose.ui.platform.LocalDensity.current.fontScale < 1.45f
        if (art) Canvas(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp).widthIn(max = 248.dp)
            .fillMaxWidth(.44f).height(138.dp)) {
            val unit = minOf(size.width / 156f, size.height / 124f)
            scale(unit, unit, Offset.Zero) {
                translate((size.width / unit - 156f) / 2, (size.height / unit - 124f) / 2) {
                    drawCircle(Color(0xFF116258), 54f, Offset(84f, 62f))
                    for (x in 0..8) for (y in 0..6)
                        drawCircle(Color.White.copy(.23f), 0.8f, Offset(x * 17f + 9, y * 17f + 8))
                    fun panel(x: Float, y: Float, w: Float, h: Float, frame: Color) {
                        drawRoundRect(frame, Offset(x, y), Size(w, h), CornerRadius(6f))
                        drawRoundRect(ink, Offset(x+3f, y+3f), Size(w-6f, h-6f), CornerRadius(4f))
                        clipRect(x+6f, y+6f, x+w-6f, y+h-6f) {
                            drawRect(Color(0xFF478F82), Offset(x,y), Size(w,h))
                            drawCircle(peach, 8f, Offset(x+w*.65f, y+18))
                            drawPath(Path().apply {
                                moveTo(x,y+h*.74f); lineTo(x+w*.38f,y+h*.34f)
                                lineTo(x+w*.7f,y+h*.77f); lineTo(x+w,y+h*.56f)
                                lineTo(x+w,y+h); lineTo(x,y+h); close()
                            }, mint)
                            drawPath(Path().apply {
                                moveTo(x,y+h*.93f); lineTo(x+w*.68f,y+h*.57f)
                                lineTo(x+w,y+h*.82f); lineTo(x+w,y+h); lineTo(x,y+h); close()
                            }, Color(0xFF129985))
                        }
                    }
                    panel(30f, 16f, 107f, 70f, mint)
                    drawLine(mint, Offset(83f,86f), Offset(83f,96f), 4f)
                    drawLine(mint, Offset(65f,96f), Offset(101f,96f), 3f, StrokeCap.Round)
                    panel(8f, 47f, 43f, 63f, peach)
                    panel(93f, 59f, 56f, 47f, Color.White)
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)
            .fillMaxWidth(if (art) .62f else 1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("当前窗口", color = mint, fontSize = 13.sp)
            Text("$w × $h dp", color = Color.White, fontWeight = FontWeight.Bold,
                fontSize = if (this@BoxWithConstraints.maxWidth >= 370.dp) 23.sp else 20.sp, lineHeight = 30.sp)
            Text("${examples.size} 个可操作示例", color = Color(0xFFD1ECE5), fontSize = 13.sp)
        }
    }
}

// 用小型线框图表示几种常见排版结构。
@Composable
private fun Glyph(index: Int) {
    val (bg, fg) = listOf(
        Color(0xFFD8F2EA) to Color(0xFF027A68), Color(0xFFFFEBDD) to Color(0xFFA95721),
        Color(0xFFE3EAFB) to Color(0xFF47669B), Color(0xFFEAE5F7) to Color(0xFF725392)
    )[(index - 1) % 4]
    Canvas(Modifier.size(46.dp).background(bg, RoundedCornerShape(14.dp)).padding(10.dp)) {
        scale(size.width / 26f, size.height / 26f, Offset.Zero) {
            fun rect(x: Int, y: Int, w: Int, h: Int, alpha: Float = 1f) {
                drawRoundRect(fg.copy(alpha = alpha), Offset(x.toFloat(),y.toFloat()),
                    Size(w.toFloat(),h.toFloat()), CornerRadius(1.6f))
            }
            when (index % 5) {
                0 -> { rect(1,3,24,5); rect(1,11,8,12,.55f); rect(12,11,13,12) }
                1 -> { rect(2,3,22,3); rect(2,11,16,3,.75f); rect(2,19,10,3,.55f) }
                2 -> { rect(1,4,8,18,.55f); rect(12,4,13,18); rect(15,7,7,2,.45f) }
                3 -> { rect(1,10,5,13,.45f); rect(10,6,5,17,.7f); rect(19,2,5,21) }
                else -> { rect(2,2,9,9); rect(14,2,9,9,.5f); rect(2,14,9,9,.5f); rect(14,14,9,9) }
            }
        }
    }
}
