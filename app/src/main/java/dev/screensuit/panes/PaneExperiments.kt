@file:OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)

package dev.screensuit.panes

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.*
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Composable
private fun Options(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun PaneRulesDemo() {
    val info = currentWindowAdaptiveInfoV2()
    val width = LocalWindowInfo.current.containerDpSize.width
    var rule by rememberSaveable { mutableIntStateOf(0) }
    var gap by rememberSaveable { mutableIntStateOf(12) }
    val normal = calculatePaneScaffoldDirective(info)
    val base = when (rule) {
        1 -> calculatePaneScaffoldDirectiveWithTwoPanesOnMediumWidth(info)
        2 -> normal.copy(maxHorizontalPartitions = when {
            width >= 960.dp -> 3
            width >= 520.dp -> 2
            else -> 1
        })
        else -> normal
    }
    var stackVertically by rememberSaveable { mutableStateOf(false) }
    val directive = base.copy(
        horizontalPartitionSpacerSize = gap.dp,
        maxVerticalPartitions = if (stackVertically) 2 else base.maxVerticalPartitions,
        verticalPartitionSpacerSize = gap.dp,
    )
    val strategy = rememberListDetailSceneStrategy<NavKey>(
        directive = directive,
        adaptStrategies = ListDetailPaneScaffoldDefaults.adaptStrategies(
            listPaneAdaptStrategy = if (stackVertically) AdaptStrategy.Reflow(ListDetailPaneScaffoldRole.Detail)
                else AdaptStrategy.Hide,
        ),
    )
    Column(Modifier.fillMaxSize()) {
        Options {
            listOf("默认", "600 双栏", "自定义").forEachIndexed { i, label ->
                FilterChip(selected = rule == i, onClick = { rule = i }, label = { Text(label) })
            }
        }
        val thresholds = listOf("840 / 1200", "600 / 1200", "520 / 960")[rule]
        Hint("双栏 / 三栏阈值  $thresholds dp   ·   横向最多 ${directive.maxHorizontalPartitions} 栏 · 列表首选 30%")
        Options {
            Hint("间距")
            listOf(0, 12, 24).forEach { size ->
                FilterChip(selected = gap == size, onClick = { gap = size }, label = { Text("$size dp") })
            }
            FilterChip(selected = stackVertically, onClick = { stackVertically = !stackVertically },
                label = { Text("单栏上下排") })
        }
        Box(Modifier.fillMaxWidth().weight(1f)) { InteractiveChat(strategy, showExtra = true) }
    }
}

@Composable
fun PaneResizeDemo() {
    val info = currentWindowAdaptiveInfoV2()
    val width = LocalWindowInfo.current.containerDpSize.width
    // 本实验仅显示双栏，防止宽屏进入第三个窗格后无法拖动。
    val canDrag = width >= 520.dp
    val directive = calculatePaneScaffoldDirective(info).copy(
        maxHorizontalPartitions = if (canDrag) 2 else 1,
        horizontalPartitionSpacerSize = 24.dp,
    )
    val anchors = remember { listOf(.30f, .40f, .50f, .60f).map { PaneExpansionAnchor.Proportion(it) } }
    val state = rememberPaneExpansionState(anchors = anchors)
    val scope = rememberCoroutineScope()
    val strategy = rememberListDetailSceneStrategy<NavKey>(
        directive = directive,
        paneExpansionState = state,
        paneExpansionDragHandle = { expansion ->
            val interactions = remember { MutableInteractionSource() }
            Box(
                Modifier.paneExpansionDraggable(expansion, 48.dp, interactions)
                    .size(width = 9.dp, height = 68.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        },
    )
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Hint(if (canDrag) "拖动青色分隔条，或点击比例动画切换。列表首选宽度为 280 dp。"
             else "选择 520 dp 以上的窗口体验双栏拖动。窄窗口可正常切换会话。")
        Options {
            anchors.forEachIndexed { index, anchor ->
                OutlinedButton(
                    enabled = canDrag, onClick = { scope.launch { state.animateTo(anchor) } },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) { Text("${30 + index * 10}%") }
            }
            TextButton(enabled = canDrag, onClick = { state.clear() }) { Text("复位") }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) { InteractiveChat(strategy, showExtra = false) }
    }
}

@Composable
private fun InteractiveChat(strategy: ListDetailSceneStrategy<NavKey>, showExtra: Boolean) {
    val stack = rememberNavBackStack(Inbox, ThreadKey(0))
    val selected = stack.filterIsInstance<ThreadKey>().lastOrNull()?.id
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val preferred = if (showExtra) ListDetailSceneStrategy.preferredPaneSize(width = .30f)
        else ListDetailSceneStrategy.preferredPaneSize(width = 280.dp)
    val listMetadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { EmptyDetail() }) +
        preferred +
        ListDetailSceneStrategy.paneAnimation(
            enterTransition = fadeIn(tween(380)),
            exitTransition = fadeOut(tween(260)),
            boundsAnimationSpec = tween(400),
        )
    NavDisplay(
        backStack = stack, onBack = pop, modifier = Modifier.fillMaxSize(),
        sceneStrategies = listOf(strategy),
        entryProvider = entryProvider {
            entry<Inbox>(metadata = listMetadata) {
                ConversationList(selected) { id ->
                    while (stack.size > 1) pop()
                    stack.add(ThreadKey(id))
                }
            }
            entry<ThreadKey>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
                Conversation(route.id, pop, onProfile = if (showExtra) {
                    { if (stack.last() == route) stack.add(PersonKey(route.id)) }
                } else null)
            }
            entry<PersonKey>(metadata = ListDetailSceneStrategy.extraPane()) { route ->
                Profile(route.id) { if (route == stack.last()) pop() }
            }
        },
    )
}

@Serializable internal data object Start : NavKey

private val behaviors = listOf(
    BackNavigationBehavior.PopLatest,
    BackNavigationBehavior.PopUntilContentChange,
    BackNavigationBehavior.PopUntilCurrentDestinationChange,
    BackNavigationBehavior.PopUntilScaffoldValueChange,
)

@Composable
fun PaneBackDemo() {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val stack = rememberNavBackStack(Start, Inbox, ThreadKey(0), ThreadKey(1))
    val reset: () -> Unit = {
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
        stack.addAll(listOf(Inbox, ThreadKey(0), ThreadKey(1)))
    }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val strategy = rememberListDetailSceneStrategy<NavKey>(
        // 即使在手机上也让 Material 处理单栏，否则四种行为会回退到单页策略。
        shouldHandleSinglePaneLayout = true,
        backNavigationBehavior = behaviors[mode],
    )
    val selected = stack.filterIsInstance<ThreadKey>().lastOrNull()?.id
    val entries = rememberDecoratedNavEntries(
        backStack = stack,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        entryProvider = entryProvider {
            entry<Start> {
                Panel {
                    PanelTitle("已返回首页", "起点")
                    Text("当前栈只剩首页。试试其他策略，比较一次返回会移除几个页面。")
                    Button(onClick = reset) { Text("重新演示") }
                }
            }
            entry<Inbox>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { EmptyDetail() })) {
                ConversationList(selected) { id ->
                    if (ThreadKey(id) !in stack) stack.add(ThreadKey(id))
                    else while (stack.size > 1 && stack.last() != ThreadKey(id)) pop()
                }
            }
            entry<ThreadKey>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
                Conversation(route.id, pop)
            }
        },
    )
    // 直接读取库计算的 previousEntries，按钮与系统返回使用同一套策略。
    val scenes = rememberSceneState(entries, sceneStrategies = listOf(strategy), onBack = pop)
    val gestures = rememberNavigationEventState(scenes)
    NavigationBackHandler(scenes, gestures, onBackCompleted = pop)
    val previous = scenes.currentScene.previousEntries.size
    val removed = stack.size - previous
    val history = stack.joinToString(" → ") { key ->
        when (key) {
            Start -> "首页"
            Inbox -> "列表"
            is ThreadKey -> "详情" + ('A' + key.id)
            else -> "扩展"
        }
    }
    Column(Modifier.fillMaxSize()) {
        Options {
            listOf("逐条", "内容变更", "活动窗格", "布局变更").forEachIndexed { i, label ->
                FilterChip(selected = mode == i, onClick = { mode = i; reset() }, label = { Text(label) })
            }
        }
        Hint(listOf("PopLatest", "PopUntilContentChange", "PopUntilCurrentDestinationChange",
            "PopUntilScaffoldValueChange")[mode])
        Text(history, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Options {
            FilledTonalButton(
                enabled = previous > 0,
                onClick = { if (previous > 0) while (stack.size > previous) pop() },
            ) { Text(if (previous > 0) "返回 · 弹出 $removed 项" else "已到起点") }
            TextButton(onClick = reset) { Text("重置栈") }
        }
        NavDisplay(sceneState = scenes, navigationEventState = gestures,
            modifier = Modifier.fillMaxWidth().weight(1f))
    }
}
