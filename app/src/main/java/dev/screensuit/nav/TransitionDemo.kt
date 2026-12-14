package dev.screensuit.nav

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable internal data object Booking : NavKey
@Serializable internal data class Review(val count: Int, val name: String) : NavKey
@Serializable internal data object Schedule : NavKey

// 只存在于报名页的条目作用域，旋转屏幕或暂时进入其他页面时仍可复用。
internal class BookingViewModel : ViewModel() {
    var count by mutableIntStateOf(2)
        private set

    fun change(delta: Int) {
        count = (count + delta).coerceIn(1, 8)
    }
}

@Composable
fun TransitionDemo() {
    val stack = rememberNavBackStack(Booking)
    Column {
        StackLine(
            stack.joinToString("  ›  ") {
                when (it) {
                    Booking -> "报名"
                    is Review -> "核对"
                    else -> "日程"
                }
            },
            "栈深 ${stack.size}"
        )
        NavDisplay(
            backStack = stack,
            modifier = Modifier.weight(1f),
            onBack = { stack.popPage() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            transitionSpec = {
                slideInHorizontally(tween(360)) { it } togetherWith
                    slideOutHorizontally(tween(360)) { -it / 3 }
            },
            popTransitionSpec = {
                slideInHorizontally(tween(320)) { -it / 3 } togetherWith
                    slideOutHorizontally(tween(320)) { it }
            },
            predictivePopTransitionSpec = {
                // NavDisplay 按系统返回手势的进度驱动动画，手势取消时不会执行出栈。
                (scaleIn(initialScale = .92f) + fadeIn()) togetherWith
                    (scaleOut(targetScale = .83f) + fadeOut())
            },
            entryProvider = entryProvider {
                entry<Booking> {
                    val model = viewModel<BookingViewModel>()
                    var name by rememberSaveable { mutableStateOf("") }
                    TrailPage {
                        TrailTitle("云岭环线 · 报名", "修改人数和称呼，进入下一页再返回，检查两种状态的恢复。")
                        TrailItem(2) { if (stack.last() == Booking) stack.add(Schedule) }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(30) },
                            label = { Text("称呼（选填）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("同行人数", Modifier.weight(1f))
                            OutlinedButton(onClick = { model.change(-1) }, enabled = model.count > 1) { Text("−") }
                            Text("  ${model.count}  ")
                            OutlinedButton(onClick = { model.change(1) }, enabled = model.count < 8) { Text("＋") }
                        }
                        Button(onClick = {
                            if (stack.last() == Booking) stack.add(Review(model.count, name.trim()))
                        }) { Text("下一步 · 核对信息") }
                        Text("称呼由 rememberSaveable 保存，人数由当前条目的 ViewModel 持有。",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                entry<Review> { key ->
                    TrailPage {
                        TrailTitle("核对信息", "${key.name.ifBlank { "访客" }}  ·  共 ${key.count} 人")
                        TrailHero(2)
                        Button(onClick = { if (stack.last() == key) stack.add(Schedule) }) { Text("查看日程") }
                        TextButton(onClick = { stack.popPage() }) { Text("返回修改") }
                        Text("试着从屏幕边缘缓慢滑动，预览上一页。松开可返回，向边缘滑回可取消。")
                    }
                }
                entry<Schedule> {
                    TrailPage {
                        TrailTitle("徒步日程", "从屏幕边缘滑动，体验预测性返回。")
                        Text("08:00    山脚咖啡屋集合\n\n09:30    到达落日平台\n\n11:00    回到起点")
                        Button(onClick = { stack.popPage() }) { Text("返回上一页") }
                    }
                }
            }
        )
    }
}
