@file:OptIn(androidx.compose.ui.ExperimentalMediaQueryApi::class)

package dev.screensuit.system

import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.window.core.layout.WindowSizeClass
import dev.screensuit.R
import dev.screensuit.layout.*
import kotlin.math.roundToInt

import androidx.window.layout.FoldingFeature

@Composable
fun FoldDemo() {
    val features by collectFoldingFeaturesAsState()
    val posture = currentWindowAdaptiveInfoV2().windowPosture
    val tabletop = mediaQuery { windowPosture.isTabletop }
    val fold = features.firstOrNull { it.isSeparating || it.occlusionType == FoldingFeature.OcclusionType.FULL }
    var choice by rememberSaveable { mutableIntStateOf(0) }
    var split by rememberSaveable { mutableFloatStateOf(.5f) }
    var shot by rememberSaveable { mutableIntStateOf(0) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val vertical = choice == 2 || (choice == 0 && !tabletop &&
        fold?.orientation == FoldingFeature.Orientation.VERTICAL)
    val splitView = choice != 0 || fold != null
    val layer = when {
        !splitView -> "平展"
        vertical -> "书本"
        else -> "桌面"
    }
    val actual = features.firstOrNull()?.let { feature ->
        val state = if (feature.state == FoldingFeature.State.FLAT) "平展" else "半开"
        val axis = if (feature.orientation == FoldingFeature.Orientation.HORIZONTAL) "横向" else "纵向"
        val cover = if (feature.occlusionType == FoldingFeature.OcclusionType.FULL) "遮挡" else "无遮挡"
        val separating = if (feature.isSeparating) "分隔" else "不分隔"
        "$axis · $state · $separating · $cover · ${feature.bounds.toShortString()} px"
    } ?: "未检测到铰链"
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.fillMaxWidth().weight(.35f, fill = false).verticalScroll(rememberScrollState())) {
            Choices(listOf("跟随设备", "模拟桌面", "模拟书本"), choice) { choice = it }
            Hint("硬件读数  ·  $actual")
            Hint("真实桌面姿态  ·  ${if (posture.isTabletop) "是" else "否"}    布局  ·  $layer")
            if (choice != 0) RangeControl("模拟折线  ${(split * 100).roundToInt()}%", split, .3f.. .7f) { split = it }
        }
        // windowToLocal 将硬件坐标换算到实验区。标题和控制条已经占据了一部分高度。
        BoxWithConstraints(Modifier.weight(.65f).fillMaxWidth().padding(bottom = 14.dp)
            .onGloballyPositioned { origin = it.windowToLocal(Offset.Zero) }
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, tileShape)) {
            val length = if (vertical) constraints.maxWidth else constraints.maxHeight
            val hinge = fold?.bounds
            val (start, end) = if (choice == 0 && hinge != null) {
                if (vertical) (hinge.left + origin.x) to (hinge.right + origin.x)
                else (hinge.top + origin.y) to (hinge.bottom + origin.y)
            } else {
                val half = with(LocalDensity.current) { 5.dp.toPx() }
                (length * split - half) to (length * split + half)
            }
            val before = start.coerceIn(0f, length.toFloat())
            val after = end.coerceIn(before, length.toFloat())
            val first = with(LocalDensity.current) { before.toDp() }
            val last = with(LocalDensity.current) { (length - after).toDp() }
            if (!splitView || before == 0f || after == length.toFloat()) {
                Coast(Modifier.fillMaxSize(), shot)
                FilledTonalButton(onClick = { shot = (shot + 1) % 4 },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)) { Text("换一张") }
            } else {
                val image = if (vertical) Modifier.width(first).fillMaxHeight() else Modifier.height(first).fillMaxWidth()
                val controls = if (vertical) Modifier.width(last).fillMaxHeight() else Modifier.height(last).fillMaxWidth()
                Coast(image, shot)
                Column(controls.align(Alignment.BottomEnd).background(Color.White, tileShape)
                    .verticalScroll(rememberScrollState()).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Heading("沿海相册")
                    Hint("第 ${shot + 1} 张，共 4 张")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { shot = (shot + 3) % 4 }) { Text("上一张") }
                        Button(onClick = { shot = (shot + 1) % 4 }) { Text("下一张") }
                    }
                }
            }
        }
    }
}
