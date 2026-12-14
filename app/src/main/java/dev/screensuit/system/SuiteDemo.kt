package dev.screensuit.system

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.screensuit.layout.Coast
import kotlinx.coroutines.launch

@Composable
fun SuiteDemo() {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val width = LocalWindowInfo.current.containerDpSize.width
    val state = rememberNavigationSuiteScaffoldState()
    val scope = rememberCoroutineScope()
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val labels = listOf("发现", "喜欢", "精选")
    val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Star)
    val automatic = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    // 保留用户选择，窗口收窄时临时回到自动布局，给正文留出可用宽度。
    val compactFallback = width < 600.dp && mode >= 2
    val type = when {
        compactFallback -> automatic
        mode == 1 -> NavigationSuiteType.NavigationRail
        mode == 2 -> NavigationSuiteType.WideNavigationRailExpanded
        mode == 3 -> NavigationSuiteType.NavigationDrawer
        else -> automatic
    }
    val name = when (type) {
        NavigationSuiteType.NavigationBar -> "底部导航栏"
        NavigationSuiteType.NavigationRail -> "侧边导航轨"
        NavigationSuiteType.WideNavigationRailExpanded -> "展开的导航轨"
        else -> "常驻导航抽屉"
    }
    val hidden = state.targetValue == NavigationSuiteScaffoldValue.Hidden
    Column(Modifier.fillMaxSize()) {
        // 控制器放在 Scaffold 外，即使收起导航或切换到抽屉，也能随时操作。
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("自动", "侧栏", "展开侧栏", "常驻抽屉").forEachIndexed { index, label ->
                            FilterChip(
                                selected = index == mode,
                                onClick = {
                                    mode = index
                                    if (hidden) scope.launch { state.show() }
                                },
                                label = { Text(label) },
                            )
                        }
                    }
                    TextButton(onClick = {
                        scope.launch { if (hidden) state.show() else state.hide() }
                    }) { Text(if (hidden) "显示导航" else "收起导航") }
                }
                Text(
                    when {
                        hidden -> "导航已收起，当前栏目保留。"
                        compactFallback -> "当前为$name。选择 600 dp 或更宽的窗口查看展开效果。"
                        else -> "当前为$name，切换窗口后仍保留已选栏目。"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        NavigationSuiteScaffold(
            modifier = Modifier.fillMaxWidth().weight(1f),
            layoutType = type,
            state = state,
            navigationSuiteItems = {
                labels.forEachIndexed { index, label ->
                    item(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(icons[index], contentDescription = null) },
                        label = { Text(label) },
                    )
                }
            },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 580.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("海岸手记  /  " + labels[selected], color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge)
                    Coast(Modifier.fillMaxWidth().aspectRatio(1.8f), variant = selected)
                    Text(
                        listOf("清晨的第一班渡船", "藏在山后的蓝湾", "夕阳落在帆上")[selected],
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        listOf(
                            "从南岸出发，沿着安静的水面驶向山间小岛。",
                            "绕过松林，走到视野最开阔的岬角。这里收藏着一整片蓝。",
                            "沿海堤慢慢走，等最后一艘帆船穿过橙色的暮光。",
                        )[selected],
                    )
                }
            }
        }
    }
}
