package dev.screensuit.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import kotlin.math.roundToInt

@Composable
fun ConstraintSetDemo() {
    var fraction by rememberSaveable { mutableFloatStateOf(.42f) }
    var square by rememberSaveable { mutableStateOf(false) }
    DemoPage {
        Heading("调整目的地卡片的参考线")
        RangeControl("参考线距起点  ${(fraction * 100).roundToInt()}%", fraction, 0.28f..0.64f) {
            fraction = it
        }
        Toggle("把封面裁成正方形", square) { square = it }
        val rules = remember(fraction, square) {
            ConstraintSet {
                val guide = createGuidelineFromStart(fraction)
                val picture = createRefFor("picture")
                val caption = createRefFor("caption")
                constrain(picture) {
                    start.linkTo(parent.start)
                    end.linkTo(guide)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.ratio(if (square) "1:1" else "4:5")
                }
                constrain(caption) {
                    start.linkTo(guide, margin = 12.dp)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                }
            }
        }
        ConstraintLayout(
            constraintSet = rules,
            modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, tileShape)
                .padding(12.dp),
        ) {
            Coast(Modifier.layoutId("picture"), 2)
            Column(Modifier.layoutId("caption"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("目的地 03", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Heading("南湾灯塔")
                Hint("顺着木栈道往南，步行约十五分钟就能看见灯塔。")
            }
        }
        Hint("ConstraintSet 把图片右边缘与文字区域的起点绑定到同一条参考线。图片根据可用宽度按 4∶5 或 1∶1 计算高度。")
    }
}
