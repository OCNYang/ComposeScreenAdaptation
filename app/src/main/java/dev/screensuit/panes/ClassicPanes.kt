@file:OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)

package dev.screensuit.panes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.*
import androidx.compose.material3.adaptive.navigation.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// 两种容器使用同一个 navigator，切换实现时保留用户已选的内容。
@Composable
private fun ClassicFrame(
    navigator: ThreePaneScaffoldNavigator<Int>,
    content: @Composable (automatic: Boolean, back: () -> Unit) -> Unit,
) {
    var automatic by rememberSaveable { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val behavior = BackNavigationBehavior.PopUntilCurrentDestinationChange
    val back: () -> Unit = { scope.launch { navigator.navigateBack(behavior) } }
    // 直接使用布局组件时必须自行处理返回，Navigable 版本内置预测性返回。
    BackHandler(enabled = !automatic && navigator.canNavigateBack(behavior), onBack = back)
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = automatic, onClick = { automatic = true }, label = { Text("内置导航") })
            FilterChip(selected = !automatic, onClick = { automatic = false }, label = { Text("直接布局") })
            TextButton(enabled = navigator.canNavigateBack(behavior), onClick = back) { Text("返回上栏") }
        }
        Text(
            if (automatic) "Navigable 组件自动处理系统返回与预测性返回手势。"
            else "直接传入布局配置和窗格状态，由 BackHandler 处理系统返回。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.weight(1f).fillMaxWidth()) { content(automatic, back) }
    }
}

@Composable
private fun twoPaneDirective(): PaneScaffoldDirective {
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2())
    return directive.copy(maxHorizontalPartitions = directive.maxHorizontalPartitions.coerceAtMost(2))
}

@Composable
fun ClassicListDemo() {
    val directive = twoPaneDirective()
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    val selected = navigator.currentDestination?.contentKey
    ClassicFrame(navigator) { automatic, back ->
        val list: @Composable ThreePaneScaffoldPaneScope.() -> Unit = {
            AnimatedPane {
                ConversationList(selected) { id ->
                    if (id != selected) scope.launch {
                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                    }
                }
            }
        }
        val detail: @Composable ThreePaneScaffoldPaneScope.() -> Unit = {
            AnimatedPane {
                if (selected == null) EmptyDetail()
                else ChatBody(selected, directive.maxHorizontalPartitions > 1, back)
            }
        }
        if (automatic) {
            NavigableListDetailPaneScaffold(
                navigator = navigator, listPane = list, detailPane = detail,
                defaultBackBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            ListDetailPaneScaffold(
                directive = navigator.scaffoldDirective, scaffoldState = navigator.scaffoldState,
                listPane = list, detailPane = detail, modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun ClassicSupportDemo() {
    val directive = twoPaneDirective()
    val navigator = rememberSupportingPaneScaffoldNavigator<Int>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    var captions by rememberSaveable { mutableStateOf(true) }
    var frame by rememberSaveable { mutableStateOf(false) }
    ClassicFrame(navigator) { automatic, back ->
        val main: @Composable ThreePaneScaffoldPaneScope.() -> Unit = {
            AnimatedPane {
                Panel {
                    PanelTitle("湖畔明信片", "主内容  /  预览")
                    Box(Modifier.fillMaxWidth().padding(if (frame) 20.dp else 0.dp)) { LakeIllustration() }
                    if (captions) Text("湖西 · 冬日的最后一抹晚霞", style = MaterialTheme.typography.bodyMedium)
                    if (directive.maxHorizontalPartitions == 1) {
                        FilledTonalButton(onClick = {
                            scope.launch { navigator.navigateTo(SupportingPaneScaffoldRole.Supporting, 1) }
                        }) { Text("调整明信片") }
                    }
                }
            }
        }
        val support: @Composable ThreePaneScaffoldPaneScope.() -> Unit = {
            AnimatedPane {
                Panel {
                    PanelTitle("版式设置", "辅助面板  /  编辑")
                    Setting("显示题注", captions) { captions = it }
                    Setting("四周留白", frame) { frame = it }
                    if (directive.maxHorizontalPartitions == 1) {
                        FilledTonalButton(onClick = back) { Text("返回预览") }
                    }
                }
            }
        }
        if (automatic) {
            NavigableSupportingPaneScaffold(
                navigator = navigator, mainPane = main, supportingPane = support,
                defaultBackBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            SupportingPaneScaffold(
                directive = navigator.scaffoldDirective, scaffoldState = navigator.scaffoldState,
                mainPane = main, supportingPane = support, modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun Setting(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change)
    }
}
