package dev.screensuit

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import kotlinx.serialization.Serializable
import kotlinx.coroutines.launch

class LabApplication : Application() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate() {
        ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        super.onCreate()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabTheme { LabApp() }
        }
    }
}

@Composable
fun LabTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = Color(0xFF006C61), onPrimary = Color.White,
        primaryContainer = Color(0xFFD2F2E7), onPrimaryContainer = Color(0xFF00483E),
        secondary = Color(0xFF37635F), secondaryContainer = Color(0xFFCDEDE5),
        onSecondaryContainer = Color(0xFF074D44), onSecondary = Color.White,
        tertiary = Color(0xFFA44918), tertiaryContainer = Color(0xFFFFE2CA),
        onTertiaryContainer = Color(0xFF70320F), onTertiary = Color.White,
        background = Color(0xFFF6F7F3), surface = Color(0xFFF6F7F3),
        surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF0F4EF),
        surfaceContainer = Color(0xFFE9EFEB), surfaceContainerHigh = Color(0xFFE1EBE5),
        surfaceContainerHighest = Color(0xFFDBE6E0), surfaceVariant = Color(0xFFE3EDE8),
        onBackground = Color(0xFF152E2C), onSurface = Color(0xFF152E2C),
        onSurfaceVariant = Color(0xFF516866), outline = Color(0xFF748986),
        outlineVariant = Color(0xFFD6E1DD),
    )
    MaterialTheme(colorScheme = scheme) { Surface(Modifier.fillMaxSize(), content = content) }
}

@Serializable internal data object Index : NavKey
@Serializable internal data class Demo(val id: String) : NavKey

@Composable
fun LabApp() {
    val stack = rememberNavBackStack(Index)
    NavDisplay(
        backStack = stack,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider = entryProvider {
            entry<Index> {
                Gallery { if (stack.last() == Index) stack.add(Demo(it.id)) }
            }
            entry<Demo> { key ->
                val example = examples.first { it.id == key.id }
                LabScreen(example) { if (stack.lastOrNull() == key) stack.removeLastOrNull() }
            }
        }
    )
}

// 系统边距实验自行放置标题，避免外层消耗要测量的边距。
private val LocalHeader = staticCompositionLocalOf<@Composable () -> Unit> { {} }

@Composable
fun EdgeHeader() = LocalHeader.current.invoke()

@Composable
private fun LabScreen(example: Example, close: () -> Unit) {
    var help by rememberSaveable { mutableStateOf(false) }
    var source by rememberSaveable { mutableStateOf(false) }
    var preset by rememberSaveable { mutableIntStateOf(0) }
    val top: @Composable () -> Unit = {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .heightIn(min = 54.dp).padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = close, modifier = Modifier.testTag("close")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "回到目录")
                }
                Text(example.title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                TextButton(onClick = { source = true }) { Text("源码") }
                IconButton(onClick = { help = true }) { Icon(Icons.Default.Info, "操作说明") }
            }
        }
    }

    Box(Modifier.fillMaxSize().testTag("demo-" + example.id)) {
        if (example.id in setOf("Insets", "Scaffold", "Keyboard")) {
            CompositionLocalProvider(LocalHeader provides top) { example.content() }
        } else {
            Column(Modifier.fillMaxSize()) {
                top()
                Column(
                    Modifier.fillMaxSize().windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    )
                ) {
                    WidthBar(preset) { preset = it }
                    HorizontalDivider()
                    PreviewWindow(preset) { example.content() }
                }
            }
        }
    }

    if (help) AlertDialog(
        onDismissRequest = { help = false },
        title = { Text(example.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(example.tip)
                Text(example.api, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace)
                Text("入口函数  " + example.id + "Demo()", style = MaterialTheme.typography.bodySmall)
                if (preset > 0) Text("当前为局部宽度模拟。选择「实际」可恢复设备密度与窗口。")
            }
        },
        confirmButton = { TextButton(onClick = { help = false }) { Text("继续实验") } },
        dismissButton = { TextButton(onClick = { help = false; source = true }) { Text("查看源码") } }
    )
    if (source) SourceReader(example) { source = false }
}

@Composable
private fun SourceReader(example: Example, close: () -> Unit) {
    val assets = LocalContext.current.assets
    val entry = example.id + "Demo"
    val (filename, code) = remember(entry) {
        val path = assets.open("samples/index.txt").bufferedReader().useLines { lines ->
            lines.first { it.startsWith("$entry ") }.substringAfter(' ')
        }
        path to assets.open("samples/$path").bufferedReader().use { it.readText() }
    }
    val line = code.substringBefore("fun $entry(").count { it == '\n' } + 1
    val density = androidx.compose.ui.platform.LocalDensity.current
    val offset = with(density) { 20.sp.toPx() * (line - 4).coerceAtLeast(0) }
    val scroll = rememberScrollState(offset.toInt())
    androidx.compose.ui.window.Dialog(onDismissRequest = close,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF102D2C), contentColor = Color(0xFFEAF8F4)) {
            Column(Modifier.safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(filename, Modifier.weight(1f), fontSize = 14.sp)
                    val scope = rememberCoroutineScope()
                    TextButton(onClick = { scope.launch { scroll.scrollTo(offset.toInt()) } }) {
                        Text("定位入口", color = Color(0xFF94EADB))
                    }
                    IconButton(onClick = close) { Icon(Icons.Default.Close, "关闭源码") }
                }
                SelectionContainer(Modifier.fillMaxSize().verticalScroll(scroll).horizontalScroll(rememberScrollState())) {
                    Text(code, Modifier.padding(12.dp), fontFamily = FontFamily.Monospace,
                        softWrap = false, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}
