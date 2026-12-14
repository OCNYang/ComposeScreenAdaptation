package dev.screensuit.system

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.WindowInsetsRulers
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.screensuit.EdgeHeader
import kotlinx.coroutines.launch

private val bodySides = WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom

private data class Region(
    val name: String,
    val insets: WindowInsets,
    val padding: Modifier
)

@Composable
fun InsetsDemo() {
    // 同时展示原始像素读数和对应修饰符在整个窗口中实际留下的边界。
    val regions = listOf(
        Region("绘制安全区", WindowInsets.safeDrawing, Modifier.safeDrawingPadding()),
        Region("手势安全区", WindowInsets.safeGestures, Modifier.safeGesturesPadding()),
        Region("内容安全区", WindowInsets.safeContent, Modifier.safeContentPadding()),
        Region("状态栏", WindowInsets.statusBars, Modifier.statusBarsPadding()),
        Region("导航栏", WindowInsets.navigationBars, Modifier.navigationBarsPadding()),
        Region("系统栏", WindowInsets.systemBars, Modifier.systemBarsPadding()),
        Region("窗口标题栏", WindowInsets.captionBar, Modifier.captionBarPadding()),
        Region("刘海与挖孔", WindowInsets.displayCutout, Modifier.displayCutoutPadding()),
        Region("瀑布屏边缘", WindowInsets.waterfall, Modifier.waterfallPadding()),
        Region("软键盘", WindowInsets.ime, Modifier.imePadding()),
        Region("系统手势", WindowInsets.systemGestures, Modifier.systemGesturesPadding()),
        Region("强制系统手势", WindowInsets.mandatorySystemGestures, Modifier.mandatorySystemGesturesPadding()),
        Region("系统可点区域", WindowInsets.tappableElement, Modifier.windowInsetsPadding(WindowInsets.tappableElement))
    )
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val colors = MaterialTheme.colorScheme
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val chosen = regions[selected]
    fun pixels(value: WindowInsets) = listOf(
        value.getLeft(density, direction), value.getTop(density),
        value.getRight(density, direction), value.getBottom(density)
    )
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            EdgeHeader()
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(bodySides))
                .padding(horizontal = 14.dp)) {
                Surface(color = colors.primaryContainer, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("橙色边框 · ${chosen.name}", style = MaterialTheme.typography.titleMedium)
                        val values = pixels(chosen.insets)
                        Text("左 ${values[0]}    上 ${values[1]}    右 ${values[2]}    下 ${values[3]}  像素",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                RegionLine("点击切换", listOf("左", "上", "右", "下"), true)
                LazyColumn(Modifier.weight(1f)) {
                    items(regions.size) { index ->
                        val region = regions[index]
                        Surface(
                            onClick = { selected = index },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected == index) colors.tertiaryContainer else colors.surface
                        ) {
                            RegionLine(region.name, pixels(region.insets).map { it.toString() }, index == selected)
                        }
                    }
                    item {
                        Text("读数为零表示当前窗口的这一侧没有对应的遮挡或手势边距。",
                            Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant)
                    }
                }
                // 键盘一栏可直接唤起输入法，便于观察底部像素值变化。
                if (chosen.insets === WindowInsets.ime) {
                    var input by rememberSaveable { mutableStateOf("") }
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        singleLine = true, placeholder = { Text("点此唤起键盘") }
                    )
                }
            }
        }
        // 与控制区并列放置，不继承控制区已消耗的边距。纯绘制层不会拦截触摸。
        Spacer(Modifier.matchParentSize().then(chosen.padding).border(2.dp, colors.tertiary))
    }
}

@Composable
private fun RegionLine(label: String, sides: List<String>, emphasized: Boolean) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(2.8f), style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        sides.forEach {
            Text(it, Modifier.weight(1f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ScaffoldDemo() {
    var insetItems by rememberSaveable { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val count = 30
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                EdgeHeader()
                Surface(color = colors.surface.copy(alpha = .90f)) {
                    Row(
                        Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            .horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(insetItems, { insetItems = true }, label = { Text("列表内边距") })
                        FilterChip(!insetItems, { insetItems = false }, label = { Text("容器内边距") })
                        TextButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) { Text("首项") }
                        TextButton(onClick = { scope.launch { listState.animateScrollToItem(count - 1) } }) { Text("末项") }
                    }
                }
            }
        }
    ) { innerPadding ->
        // 两组都消耗 Scaffold 返回的边距，子项无需再次避让同一系统栏。
        // contentPadding 只影响项目排布，而 Modifier.padding 会缩小滚动视口。
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
                .then(if (insetItems) Modifier else Modifier.padding(innerPadding))
                .consumeWindowInsets(innerPadding),
            contentPadding = if (insetItems) innerPadding else PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(count) { index ->
                val edge = index == 0 || index == count - 1
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        edge -> colors.tertiaryContainer
                        index % 2 == 0 -> colors.primaryContainer
                        else -> colors.surfaceContainer
                    }
                ) {
                    Row(
                        Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text((index + 1).toString().padStart(2, '0'),
                            style = MaterialTheme.typography.headlineSmall, color = colors.primary)
                        Column {
                            Text(when (index) {
                                0 -> "首项 · 避开顶栏"
                                count - 1 -> "末项 · 避开导航栏"
                                else -> "滚动样本"
                            }, style = MaterialTheme.typography.titleMedium)
                            Text(if (insetItems) "滚动时内容可进入系统栏区域" else "滚动视口止于安全边界",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardDemo() {
    var useRulers by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var messages by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val focus = LocalFocusManager.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val bottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val colors = MaterialTheme.colorScheme
    fun submit() {
        if (draft.isBlank()) return
        messages = ArrayList((listOf(draft.trim()) + messages).take(24))
        draft = ""
        scope.launch { listState.scrollToItem(0) }
    }
    Column(Modifier.fillMaxSize()) {
        EdgeHeader()
        // 标题已避开顶部。底部先处理导航栏，再按剩余边距或键盘标尺安排输入区。
        val bars = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(bodySides)
        val keyboard = if (useRulers) Modifier.fitInside(WindowInsetsRulers.Ime.current) else Modifier.imePadding()
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(bars).then(keyboard)) {
            val short = maxHeight < 140.dp
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                if (!short) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(!useRulers, { useRulers = false }, label = { Text("键盘内边距") })
                        FilterChip(useRulers, { useRulers = true }, label = { Text("键盘标尺") })
                        Text("底部 $bottom 像素", style = MaterialTheme.typography.labelLarge, color = colors.primary)
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    reverseLayout = true, state = listState,
                    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(messages.size) { index ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Surface(shape = RoundedCornerShape(18.dp), color = colors.primaryContainer) {
                                Text(messages[index], Modifier.padding(14.dp))
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(18.dp), color = colors.surfaceContainer) {
                            Text("试着输入一段话，再切换上方的避让方式。消息仅用于本次演示。",
                                Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = if (short) 0.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it.take(240) },
                        modifier = Modifier.weight(1f), singleLine = true,
                        placeholder = { Text("输入消息") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submit() })
                    )
                    if (draft.isNotBlank()) {
                        Button(onClick = { submit() }) { Text("发送") }
                    } else {
                        TextButton(onClick = { focus.clearFocus() }, enabled = bottom > 0) { Text("收起") }
                    }
                }
            }
        }
    }
}
