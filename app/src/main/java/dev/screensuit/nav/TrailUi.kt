package dev.screensuit.nav

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

// 嵌套 NavDisplay 始终保留根条目，根页面上的系统返回交给演示宿主。
internal fun NavBackStack<NavKey>.popPage() {
    if (size > 1) removeAt(lastIndex)
}

internal data class Trail(val name: String, val distance: String, val description: String)

internal val trails = listOf(
    Trail("白塔海岸", "4.8 km  ·  约 90 分钟", "从旧码头出发，沿木栈道绕过沙湾。穿过松林后，白色灯塔就在岬角尽头。"),
    Trail("青岚竹径", "2.6 km  ·  约 50 分钟", "石阶从茶园边缘进入竹林，经过一座小桥，最后抵达俯瞰溪谷的观景台。"),
    Trail("云岭环线", "7.2 km  ·  约 3 小时", "沿山脊向西到达落日平台，再从林间小径下行，回到山脚下的咖啡屋。"),
)

@Composable
internal fun StackLine(path: String, mode: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(path, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge)
            Text(mode, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun TrailPage(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 620.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
internal fun TrailTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun TrailItem(id: Int, selected: Boolean = false, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        color = if (selected) colors.primaryContainer else colors.surfaceContainer,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrailArt(id, Modifier.size(56.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(trails[id].name, style = MaterialTheme.typography.titleMedium)
                Text(trails[id].distance, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primary)
        }
    }
}

@Composable
internal fun TrailHero(id: Int) {
    TrailArt(id, Modifier.fillMaxWidth().height(126.dp))
    TrailTitle(trails[id].name, trails[id].distance)
    Text(trails[id].description, style = MaterialTheme.typography.bodyMedium)
}

// 随容器重绘风景，三条线路各有不同的天色、山脊与日照位置。
@Composable
private fun TrailArt(id: Int, modifier: Modifier) {
    val sky = listOf(Color(0xFFD3E9EF), Color(0xFFD5E9D4), Color(0xFFFFE1BC))[id]
    val land = listOf(Color(0xFF1B6575), Color(0xFF286658), Color(0xFF845749))[id]
    Surface(modifier, shape = RoundedCornerShape(13.dp), color = sky) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(Color(0xFFFFA45E), h * .14f, Offset(w * (.72f - id * .21f), h * .29f))
            for (i in 0..2) {
                val y = h * (.45f + i * .18f)
                val path = Path().apply {
                    moveTo(0f, y)
                    for (j in 1..9) {
                        lineTo(w * j / 9f, y + h * (((j * 7 + i * 5 + id) % 5) - 2) * .075f)
                    }
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, land.copy(alpha = .28f + i * .34f))
            }
            drawPath(Path().apply {
                moveTo(w * .25f, h)
                cubicTo(w * .31f, h * .77f, w * .67f, h * .87f, w * .57f, h * .66f)
            }, Color(0xFFFFE5BE), style = Stroke(width = h * .035f))
        }
    }
}
