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

import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

class LabCounterModel(private val state: SavedStateHandle) : ViewModel() {
    var changes by mutableIntStateOf(0)
    val saved = state.getStateFlow("saved", 0)
    fun increment() {
        changes += 1
        state["saved"] = saved.value + 1
    }
}

@Composable
fun RestoreDemo() {
    val activity = LocalActivity.current
    var local by remember { mutableIntStateOf(0) }
    var saved by rememberSaveable { mutableIntStateOf(0) }
    val model = viewModel<LabCounterModel>()
    val handle by model.saved.collectAsState()
    var note by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // 在布局分支外保存三个滚动状态。切换模式时各自回到上次阅读的位置。
    val list = rememberLazyListState()
    val grid = rememberLazyGridState()
    val waterfall = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    val position = when (tab) {
        0 -> list.firstVisibleItemIndex
        1 -> grid.firstVisibleItemIndex
        else -> waterfall.firstVisibleItemIndex
    }
    DemoPage {
        Heading("重建后还剩下什么？")
        Hint("先累加两次，填一条草稿并滚动列表，再重建页面。只有普通记忆值会在活动重建后归零。")
        Readings("普通记忆" to local, "可保存记忆" to saved, "视图模型" to model.changes, "保存状态句柄" to handle)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { local++; saved++; model.increment() }) { Text("同时加一") }
            OutlinedButton(onClick = { activity?.recreate() }) { Text("重建页面") }
        }
        OutlinedTextField(value = note, onValueChange = { note = it.take(140) }, label = { Text("行程草稿") },
            modifier = Modifier.fillMaxWidth(), maxLines = 3)
        Choices(listOf("列表", "网格", "瀑布流"), tab) { tab = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("首项  ${position + 1}", Modifier.weight(1f))
            TextButton(onClick = {
                scope.launch {
                    when (tab) {
                        0 -> list.scrollToItem(42)
                        1 -> grid.scrollToItem(42)
                        else -> waterfall.scrollToItem(42)
                    }
                }
            }) { Text("跳至第 43 项") }
        }
        val bounds = Modifier.fillMaxWidth().height(250.dp)
        when (tab) {
            0 -> LazyColumn(bounds, state = list) { items(120) { Stop(it) } }
            1 -> LazyVerticalGrid(GridCells.Adaptive(120.dp), bounds, state = grid) { items(120) { Stop(it) } }
            else -> LazyVerticalStaggeredGrid(StaggeredGridCells.Adaptive(120.dp), bounds, state = waterfall) {
                items(120) { Stop(it, true) }
            }
        }
        Hint("视图模型跨配置变化保留。系统回收进程后，可保存记忆和保存状态句柄可随任务恢复，普通视图模型字段会重建。")
    }
}

@Composable
private fun Stop(index: Int, staggered: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.padding(3.dp).fillMaxWidth().height((58 + if (staggered) index % 4 * 15 else 0).dp)
        .background(if (index % 3 == 0) colors.tertiaryContainer else colors.primaryContainer, tileShape),
        contentAlignment = Alignment.Center) {
        Text("沿线第 ${index + 1} 站")
    }
}
