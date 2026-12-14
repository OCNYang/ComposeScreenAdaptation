@file:OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)

package dev.screensuit.panes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigation3.LocalSupportingPaneSceneScope
import androidx.compose.material3.adaptive.navigation3.SupportingPaneSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberSupportingPaneSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object Walk : NavKey
@Serializable internal data object Stops : NavKey
@Serializable internal data class StopInfo(val id: Int) : NavKey

private data class Stop(val name: String, val time: String, val description: String)

private val stops = listOf(
    Stop("松林入口", "15:00", "从木栈道进入松林，沿第一处分岔往湖边走。回头可以看到山脊上的老灯塔。"),
    Stop("半岛茶亭", "15:40", "在向西的长椅上稍作休息。窗格框住的湖心小岛，很适合用长焦拍摄。"),
    Stop("落日栈桥", "16:30", "桥尾的视野最开阔，临近日落，芦苇的影子会铺满湖面。"),
)

@Composable
internal fun LakeIllustration() {
    Canvas(Modifier.fillMaxWidth().heightIn(max = 220.dp).aspectRatio(1.94f).clip(RoundedCornerShape(14.dp))) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFFF8DDB0))
        drawCircle(Color(0xFFF58545), h * .17f, Offset(w * .69f, h * .32f))
        fun ridge(color: Color, base: Float, vararg heights: Float) {
            drawPath(Path().apply {
                moveTo(0f, h * base)
                heights.forEachIndexed { index, y -> lineTo(w * index / heights.lastIndex, h * y) }
                lineTo(w, h * base)
                close()
            }, color)
        }
        ridge(Color(0xFF7CA292), .65f, .44f, .3f, .46f, .38f, .53f, .41f, .35f)
        ridge(Color(0xFF306C62), .65f, .49f, .41f, .48f, .59f, .52f, .58f, .45f)
        drawRect(Color(0xFF59958A), Offset(0f, h * .62f), Size(w, h * .38f))
        repeat(6) { n ->
            val y = h * (.66f + n * .05f)
            val x = w * (.68f + (n % 3) * .01f)
            drawLine(Color(0xFFF2CE98), Offset(x - h * .09f, y), Offset(x + h * .08f, y), 2.dp.toPx())
        }
        ridge(Color(0xFF113D39), 1f, .71f, .82f, .85f, .96f, 1f, 1f, .92f)
    }
}

@Composable
fun SupportingDemo() {
    val stack = rememberNavBackStack(Walk)
    val strategy = rememberSupportingPaneSceneStrategy<NavKey>()
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    NavDisplay(
        backStack = stack, onBack = pop,
        modifier = Modifier.fillMaxSize(),
        sceneStrategies = listOf(strategy),
        entryProvider = entryProvider {
            entry<Walk>(metadata = SupportingPaneSceneStrategy.mainPane()) {
                Panel {
                    PanelTitle("沿湖追一场日落", "主内容  /  城市漫步  07")
                    LakeIllustration()
                    Text("湖西步道   ·   3.6 公里   ·   约 90 分钟", style = MaterialTheme.typography.labelLarge)
                    Text("松林和湖面之间藏着一条小径。冬日的下午，阳光从树枝间落下来，一路铺向尽头的栈桥。")
                    FilledTonalButton(onClick = {
                        if (stack.size == 1) stack.add(Stops) else while (stack.size > 1) pop()
                    }) { Text(if (stack.size == 1) "展开沿途站点" else "收起沿途站点") }
                }
            }
            entry<Stops>(metadata = SupportingPaneSceneStrategy.supportingPane()) {
                val inScaffold = LocalSupportingPaneSceneScope.current != null
                Panel {
                    PanelTitle("沿途站点", if (inScaffold) "辅助面板" else "站点  /  单页")
                    stops.forEachIndexed { id, stop ->
                        Surface(
                            color = if (stack.last() == StopInfo(id)) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                                if (stack.last() is StopInfo) pop()
                                if (stack.last() == Stops) stack.add(StopInfo(id))
                            },
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(stop.time, style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary)
                                Text(stop.name + "  ›", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    TextButton(onClick = { while (stack.size > 1) pop() }) { Text("返回游记") }
                }
            }
            entry<StopInfo>(metadata = SupportingPaneSceneStrategy.extraPane()) { route ->
                val stop = stops[route.id]
                Panel {
                    PanelTitle(stop.name, "补充信息")
                    Text(stop.time + "  抵达", color = MaterialTheme.colorScheme.primary)
                    Text(stop.description)
                    OutlinedButton(onClick = { if (stack.last() == route) pop() }) { Text("关闭站点详情") }
                }
            }
        },
    )
}
