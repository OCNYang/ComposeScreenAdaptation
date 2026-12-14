package dev.screensuit.nav

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.*
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object Trip : NavKey
@Serializable internal data object EditTrip : NavKey
private object FloatingEditor : NavMetadataKey<Boolean>

// 装饰器收到的是已经分配好条目的整个 Scene，不需要重新构造导航目的地。
private data class EditorDecorator(val wide: Boolean) : SceneDecoratorStrategy<NavKey> {
    override fun SceneDecoratorStrategyScope<NavKey>.decorateScene(scene: Scene<NavKey>): Scene<NavKey> {
        if (!wide || scene.metadata[FloatingEditor] != true || scene.previousEntries.isEmpty()) return scene
        return EditorDialog(scene, onBack)
    }
}

private data class EditorDialog(
    val inner: Scene<NavKey>,
    val dismiss: () -> Unit
) : OverlayScene<NavKey> {
    override val key = inner.key
    override val entries = inner.entries
    override val previousEntries = inner.previousEntries
    override val overlaidEntries = previousEntries
    override val content: @Composable () -> Unit = {
        Dialog(onDismissRequest = dismiss) {
            Surface(shape = MaterialTheme.shapes.extraLarge) { inner.content() }
        }
    }
}

@Composable
fun DecoratorDemo() {
    val stack = rememberNavBackStack(Trip)
    val wide by rememberUpdatedState(LocalWindowInfo.current.containerDpSize.width >= 840.dp)
    var note by rememberSaveable { mutableStateOf("早上 8 点在茶园入口集合。") }
    // Navigation 3 1.2.2 用场景策略列表和条目作为计算缓存键，跨过断点时需重新计算。
    val strategy = remember(wide) { SinglePaneSceneStrategy<NavKey>() }
    NavDisplay(
        backStack = stack,
        modifier = Modifier.fillMaxSize(),
        onBack = { stack.popPage() },
        sceneStrategies = listOf(strategy),
        sceneDecoratorStrategies = listOf(EditorDecorator(wide)),
        entryProvider = entryProvider {
            entry<Trip> {
                TrailPage {
                    TrailHero(1)
                    HorizontalDivider()
                    TrailTitle("集合备注", note.ifBlank { "暂未填写" })
                    Button(onClick = { if (stack.last() == Trip) stack.add(EditTrip) }) {
                        Text("编辑备注")
                    }
                    Text(
                        "窗口宽度达到 840 dp 时，编辑页在对话框中打开。当前为${if (wide) "对话框" else "全屏"}模式。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            entry<EditTrip>(metadata = metadata { put(FloatingEditor, true) }) {
                var draft by rememberSaveable { mutableStateOf(note) }
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TrailTitle("编辑备注", if (wide) "宽屏 · 对话框" else "窄屏 · 全屏编辑")
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        label = { Text("集合备注") }
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { stack.popPage() }) { Text("取消") }
                        Button(onClick = { note = draft.trim(); stack.popPage() }) { Text("保存") }
                    }
                }
            }
        }
    )
}
