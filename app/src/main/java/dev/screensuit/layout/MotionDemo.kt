package dev.screensuit.layout

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.animateBounds
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.unit.dp

@Composable
fun LookaheadDemo() {
    var columns by rememberSaveable { mutableIntStateOf(2) }
    var slow by rememberSaveable { mutableStateOf(true) }
    DemoPage {
        Heading("重新排列旅行照片")
        Choices(listOf("单列", "两列", "三列"), columns - 1) { columns = it + 1 }
        Toggle("慢速观察", slow) { slow = it }
        Hint("切换列数，观察每张照片如何同时改变位置和尺寸。")
        val motion = remember(slow) {
            BoundsTransform { _, _ -> tween(durationMillis = if (slow) 850 else 320) }
        }
        // 保持子项的组合身份不变，让 LookaheadScope 先计算出目标位置与尺寸。
        LookaheadScope {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = columns,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(6) { index ->
                    Coast(
                        Modifier.weight(1f)
                            .animateBounds(this@LookaheadScope, boundsTransform = motion)
                            .height(if (columns == 1) 158.dp else 104.dp),
                        variant = index,
                    )
                }
            }
        }
        Hint("animateBounds 在原边界与目标边界之间插值。调整外层宽度时也能复用相同的动画。")
    }
}
