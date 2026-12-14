package dev.screensuit.nav

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.*
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object Plan : NavKey
@Serializable internal data object ChooseTrail : NavKey
@Serializable internal data object ConfirmPlan : NavKey

private object InSheet : NavMetadataKey<Boolean>

private object SheetStrategy : SceneStrategy<NavKey> {
    override fun SceneStrategyScope<NavKey>.calculateScene(
        entries: List<NavEntry<NavKey>>
    ): Scene<NavKey>? {
        if (entries.size < 2 || entries.last().metadata[InSheet] != true) return null
        return TrailSheet(entries.last(), entries.dropLast(1), onBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private data class TrailSheet(
    val entry: NavEntry<NavKey>,
    override val previousEntries: List<NavEntry<NavKey>>,
    val dismiss: () -> Unit
) : OverlayScene<NavKey> {
    override val key = entry.contentKey
    override val entries = listOf(entry)
    // 保留其余条目供 NavDisplay 计算下方场景，弹层从返回栈移除后才执行退出动画。
    override val overlaidEntries = previousEntries
    private var sheet: SheetState? = null
    override val content: @Composable () -> Unit = {
        val state = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        )
        SideEffect { sheet = state }
        ModalBottomSheet(onDismissRequest = dismiss, sheetState = state) {
            entry.Content()
        }
    }
    override suspend fun onRemove() { sheet?.hide() }
}

@Composable
fun OverlayDemo() {
    val stack = rememberNavBackStack(Plan)
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    val overlays = remember { listOf(DialogSceneStrategy<NavKey>(), SheetStrategy) }
    NavDisplay(
        backStack = stack,
        onBack = { stack.popPage() },
        sceneStrategies = overlays,
        entryProvider = entryProvider {
            entry<Plan> {
                TrailPage {
                    TrailTitle("周末计划", if (confirmed) "已加入行程" else "选好路线后，再确认行程。")
                    TrailHero(selected)
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { if (stack.last() == Plan) stack.add(ChooseTrail) }
                    ) { Text("更换路线 · 底部弹层") }
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { if (stack.last() == Plan) stack.add(ConfirmPlan) }
                    ) { Text(if (confirmed) "取消计划 · 对话框" else "确认计划 · 对话框") }
                }
            }
            entry<ChooseTrail>(metadata = metadata { put(InSheet, true) }) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TrailTitle("更换路线", "向下拖动或返回可关闭弹层。")
                    trails.indices.forEach { id ->
                        TrailItem(id, id == selected) {
                            if (stack.last() == ChooseTrail) {
                                if (id != selected) confirmed = false
                                selected = id
                                stack.popPage()
                            }
                        }
                    }
                }
            }
            entry<ConfirmPlan>(metadata = DialogSceneStrategy.dialog()) {
                Surface(shape = MaterialTheme.shapes.extraLarge) {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val action = if (confirmed) "取消计划" else "加入行程"
                        TrailTitle(action, "「${trails[selected].name}」  ${trails[selected].distance}")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { stack.popPage() }) { Text("返回") }
                            Button(onClick = {
                                if (stack.last() == ConfirmPlan) {
                                    confirmed = !confirmed
                                    stack.popPage()
                                }
                            }) { Text(action) }
                        }
                    }
                }
            }
        }
    )
}
