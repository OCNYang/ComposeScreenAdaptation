package dev.screensuit.nav

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object TrailList : NavKey
@Serializable internal data class TrailDetail(val index: Int) : NavKey
@Serializable internal data object TrailNote : NavKey

private object CanPair : NavMetadataKey<Boolean>

private data class PairStrategy(val wide: Boolean) : SceneStrategy<NavKey> {
    override fun SceneStrategyScope<NavKey>.calculateScene(
        entries: List<NavEntry<NavKey>>
    ): Scene<NavKey>? {
        // 策略只处理明确允许并排的两个页面。返回 null 时 NavDisplay 继续尝试其他策略。
        val pair = entries.takeLast(2)
        if (!wide || pair.size != 2 || pair.any { it.metadata[CanPair] != true }) return null
        return PairScene(pair, entries.dropLast(1))
    }
}

private data class PairScene(
    override val entries: List<NavEntry<NavKey>>,
    override val previousEntries: List<NavEntry<NavKey>>
) : Scene<NavKey> {
    override val key = entries.map { it.contentKey }
    override val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(.43f)) { entries.first().Content() }
            VerticalDivider()
            Box(Modifier.weight(.57f)) { entries.last().Content() }
        }
    }
}

@Composable
fun TwoPaneDemo() {
    val stack = rememberNavBackStack(TrailList)
    val wide = LocalWindowInfo.current.containerDpSize.width >= 600.dp
    val strategy = remember(wide) { PairStrategy(wide) }
    val pairable = metadata { put(CanPair, true) }
    val current = stack.last()
    Column {
        StackLine(
            stack.joinToString("  ›  ") {
                when (it) {
                    is TrailDetail -> trails[it.index].name
                    TrailNote -> "行前清单"
                    else -> "路线"
                }
            },
            if (wide && current is TrailDetail) "双栏" else "单页"
        )
        NavDisplay(
            backStack = stack,
            modifier = Modifier.weight(1f),
            onBack = { stack.popPage() },
            sceneStrategies = listOf(strategy),
            entryProvider = entryProvider {
                entry<TrailList>(metadata = pairable) {
                    TrailPage {
                        TrailTitle("周末徒步", "打开一条路线，窗口宽度达到 600 dp 时可并排浏览。")
                        trails.indices.forEach { id ->
                            TrailItem(id, stack.last() == TrailDetail(id)) {
                                // 宽屏切换选中项时替换详情，避免把两个详情误配成一组。
                                if (stack.last() is TrailDetail) stack[stack.lastIndex] = TrailDetail(id)
                                else if (stack.last() == TrailList) stack.add(TrailDetail(id))
                            }
                        }
                    }
                }
                entry<TrailDetail>(metadata = pairable) { route ->
                    TrailPage {
                        TrailHero(route.index)
                        Button(onClick = { if (stack.last() == route) stack.add(TrailNote) }) {
                            Text("行前清单 · 单页查看")
                        }
                        TextButton(onClick = { stack.popPage() }) { Text("返回路线列表") }
                    }
                }
                // 不带 CanPair，宽屏也回退到单页。
                entry<TrailNote> {
                    TrailPage {
                        TrailTitle("行前清单", "这个页面没有并排标记，在所有窗口中均独占一页。")
                        Text("01    离线地图与路线轨迹\n\n02    水壶与简餐\n\n03    相机与备用电池")
                        Button(onClick = { stack.popPage() }) { Text("返回路线") }
                    }
                }
            }
        )
    }
}
