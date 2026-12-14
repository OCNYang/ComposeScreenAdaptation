@file:OptIn(androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi::class)

package dev.screensuit.panes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object Inbox : NavKey
@Serializable internal data class ThreadKey(val id: Int) : NavKey
@Serializable internal data class PersonKey(val id: Int) : NavKey

private data class Person(
    val name: String, val role: String, val time: String,
    val message: String, val reply: String, val followUp: String,
)

private val people = listOf(
    Person("林小满", "视觉设计", "10:24", "海报的配色定了吗？", "试试深青色配暖白。", "好，我把两张打样都带来。"),
    Person("沈川", "城市摄影", "09:52", "周六去老码头采风吗？", "去，日落前半小时碰面。", "那就西门见，记得带脚架。"),
    Person("叶禾", "独立编辑", "09:15", "新一期的卷首语写好了。", "我正好有空，发我看看吧。", "好，标题我也重新想了一版。"),
    Person("顾言", "展览策划", "昨天", "展厅的平面图收到了吗？", "收到了，入口有些窄。", "我去问问能不能往后移一点。"),
    Person("周晴", "插画师", "周一", "封面草稿已经发到邮箱。", "喜欢第二张的留白。", "那我沿着这个方向再细化。"),
)

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
internal fun PanelTitle(title: String, label: String) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Portrait(id: Int) {
    val colors = MaterialTheme.colorScheme
    val background = when (id % 3) {
        0 -> colors.primaryContainer
        1 -> colors.tertiaryContainer
        else -> colors.secondaryContainer
    }
    Box(Modifier.size(42.dp).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Text(people[id].name.take(1), fontWeight = FontWeight.Bold, color = colors.onSurface)
    }
}

@Composable
internal fun ConversationList(selected: Int?, onChoose: (Int) -> Unit) {
    Panel {
        PanelTitle("最近会话", "会话列表")
        people.forEachIndexed { id, person ->
            val selectedColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .65f)
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .then(if (selected == id) Modifier.background(selectedColor) else Modifier)
                    .clickable { onChoose(id) }.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Portrait(id)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(person.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Text(person.time, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(person.followUp, style = MaterialTheme.typography.bodySmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun EmptyDetail() {
    Panel {
        PanelTitle("选择会话", "详情  /  占位内容")
        Text("点选联系人，在这里查看消息。", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun Conversation(id: Int, onReturn: () -> Unit, onProfile: (() -> Unit)? = null) {
    // 默认策略下，未由 Material 窗格接管时，此处为 null。
    val insideScaffold = LocalListDetailSceneScope.current != null
    ChatBody(id, insideScaffold, onReturn, onProfile)
}

@Composable
internal fun ChatBody(
    id: Int,
    insideScaffold: Boolean,
    onReturn: () -> Unit,
    onProfile: (() -> Unit)? = null,
) {
    val person = people[id]
    Panel {
        PanelTitle(person.name, if (!insideScaffold) "详情  /  单页" else "详情  /  并排展示")
        if (!insideScaffold) TextButton(onClick = onReturn) { Text("返回会话列表") }
        val colors = MaterialTheme.colorScheme
        listOf(person.message, person.reply, person.followUp).forEachIndexed { index, message ->
            val mine = index == 1
            Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.TopEnd else Alignment.TopStart) {
                Text(message, modifier = Modifier.widthIn(max = 310.dp)
                    .background(if (mine) colors.primaryContainer else colors.surfaceContainer,
                        RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                    color = if (mine) colors.onPrimaryContainer else colors.onSurface)
            }
        }
        if (onProfile != null) {
            FilledTonalButton(onClick = onProfile) { Text("查看资料") }
        }
    }
}

@Composable
internal fun Profile(id: Int, onClose: () -> Unit) {
    Panel {
        PanelTitle("联系人资料", "扩展窗格")
        Portrait(id)
        Text(people[id].name, fontWeight = FontWeight.Bold)
        Text(people[id].role, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text("共同项目", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("《城市漫步》冬季刊")
        OutlinedButton(onClick = onClose) { Text("关闭资料") }
    }
}

@Composable
fun ListDetailDemo() {
    val stack = rememberNavBackStack(Inbox)
    val selected = stack.filterIsInstance<ThreadKey>().lastOrNull()?.id
    val strategy = rememberListDetailSceneStrategy<NavKey>()
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

    NavDisplay(
        backStack = stack, onBack = pop, modifier = Modifier.fillMaxSize(),
        sceneStrategies = listOf(strategy),
        entryProvider = entryProvider {
            entry<Inbox>(metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { EmptyDetail() })) {
                ConversationList(selected) { id ->
                    // 选中另一会话时替换之前的详情，避免多个同角色目的地累积。
                    while (stack.size > 1) pop()
                    stack.add(ThreadKey(id))
                }
            }
            entry<ThreadKey>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
                Conversation(route.id, pop) {
                    if (stack.last() == route) stack.add(PersonKey(route.id))
                }
            }
            entry<PersonKey>(metadata = ListDetailSceneStrategy.extraPane()) { route ->
                Profile(route.id) { if (stack.last() == route) pop() }
            }
        },
    )
}
