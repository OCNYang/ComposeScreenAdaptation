package dev.screensuit.nav

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.*
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data class Section(val id: Int) : NavKey
@Serializable internal data class Visit(val tab: Int, val trail: Int) : NavKey

private val sections = listOf("发现", "收藏", "足迹")
private val symbols = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Star)
private val routes = listOf(listOf(0, 1, 2), listOf(2, 0), listOf(1, 0))

private class BarDecorator(
    private val selected: State<Int>,
    private val choose: (Int) -> Unit
) : SceneDecoratorStrategy<NavKey> {
    override fun SceneDecoratorStrategyScope<NavKey>.decorateScene(scene: Scene<NavKey>) =
        WithNavigation(scene, selected, choose)
}

private data class WithNavigation(
    val inner: Scene<NavKey>,
    val selected: State<Int>,
    val choose: (Int) -> Unit
) : Scene<NavKey> by inner {
    override val content: @Composable () -> Unit = {
        // 在组合阶段读取窗口尺寸，调整外框时无需出入栈。
        val rail = LocalWindowInfo.current.containerDpSize.width >= 600.dp
        if (rail) {
            Row(Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    sections.forEachIndexed { index, title ->
                        NavigationRailItem(
                            selected = selected.value == index, onClick = { choose(index) },
                            icon = { Icon(symbols[index], null) }, label = { Text(title) }
                        )
                    }
                }
                VerticalDivider()
                Box(Modifier.weight(1f)) { inner.content() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) { inner.content() }
                NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    sections.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selected.value == index, onClick = { choose(index) },
                            icon = { Icon(symbols[index], null) }, label = { Text(title) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NavBarDemo() {
    val selected = rememberSaveable { mutableIntStateOf(0) }
    val decorator = remember { BarDecorator(selected) { selected.intValue = it } }
    val stacks = listOf(
        rememberNavBackStack(Section(0)),
        rememberNavBackStack(Section(1)),
        rememberNavBackStack(Section(2))
    )
    // 各标签持有各自的返回栈和状态装饰器，切换标签不清空其他标签中的详情。
    val allEntries = stacks.mapIndexed { tab, stack ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<Section> {
                    TrailPage {
                        TrailTitle(sections[tab], "进入详情，再切换标签。回来时会保留原来的页面。")
                        routes[tab].forEach { id ->
                            TrailItem(id) {
                                if (stack.last() is Section) stack.add(Visit(tab, id))
                            }
                        }
                    }
                }
                entry<Visit> { key ->
                    TrailPage {
                        TrailHero(key.trail)
                        OutlinedButton(onClick = { stack.popPage() }) {
                            Text("返回${sections[key.tab]}")
                        }
                    }
                }
            }
        )
    }
    val tab = selected.intValue
    Column {
        StackLine(
            stacks.mapIndexed { i, stack -> "${sections[i]} ${stack.size}" }.joinToString("  ·  "),
            if (LocalWindowInfo.current.containerDpSize.width >= 600.dp) "侧边栏" else "底栏"
        )
        NavDisplay(
            entries = allEntries[tab],
            modifier = Modifier.weight(1f),
            sceneDecoratorStrategies = listOf(decorator),
            onBack = { stacks[tab].popPage() }
        )
    }
}
