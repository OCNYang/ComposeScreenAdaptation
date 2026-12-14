# 屏幕适配实验室 · 功能与源码对照手册

这里收录 **43 个实验**。点击表中的实验名打开 Kotlin 源文件，在文件中搜索同一格里的函数名即可定位。应用里也可以按标题打开实验，点右上角「源码」。[完整目录](app/src/main/java/dev/screensuit/Catalog.kt)与这些实验共用同一批入口。

初次体验可以先打开「自定义双栏场景」，选一条路线，将宽度从 599 调到 600 dp。观察栈里的页面保持不变，列表和详情从前后切换变为同时可见。再打开「局部空间重排」，只改变卡片宽度，比较窗口与父容器各自影响的范围。

[宽度栏](app/src/main/java/dev/screensuit/PreviewWindow.kt)可以左右滑动。预设宽度只模拟实验区，选「实际」恢复当前应用窗口。以下断点均以 dp 表示。系统边距相关实验直接读取设备数据，不显示宽度栏。

## 布局与排列

### 尺寸、约束与图像

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [比例填充与包裹](app/src/main/java/dev/screensuit/layout/SizeDemos.kt) `FillDemo` | `wrapContentWidth`、`wrapContentHeight`、`wrapContentSize`、`fillMaxWidth`、`fillMaxHeight`、`fillMaxSize` | 拖动占比，勾选居中，比较色块的「只填宽」和「只填高」。 | 同一条消息可按内容、按比例或按父容器上限确定宽度。固定白点便于辨认高度变化。 |
| [剩余空间分配](app/src/main/java/dev/screensuit/layout/SizeDemos.kt) `WeightDemo` | `Row`、`Column`、`weight` | 将照片权重设为 2，切换预留 48 dp 和纵向分配。 | 灰色部分和间隔先占空间，照片获得其余空间的三分之二。 |
| [尺寸边界与顺序](app/src/main/java/dev/screensuit/layout/SizeDemos.kt) `BoundsDemo` | `widthIn`、`heightIn`、`sizeIn`、`defaultMinSize` | 选 600，降低宽高上限，开关标签最小尺寸。 | 先限宽再填满才会收窄。到达高度上限后段落可滚动，书签的最小宽度在 96 和 148 之间切换。 |
| [画面比例与裁剪](app/src/main/java/dev/screensuit/layout/SizeDemos.kt) `RatioDemo` | `aspectRatio`、`ContentScale` 的 `Crop / Fit / FillBounds / FillWidth / FillHeight / Inside / None` | 选方形画框，依次切换裁剪、完整显示、拉伸。 | 看太阳和帆船，比较裁边、留白与变形。画框比例与画框内图像的缩放方式可以独立选择。 |
| [局部空间重排](app/src/main/java/dev/screensuit/layout/SizeDemos.kt) `ConstraintsDemo` | `BoxWithConstraints`、`minWidth / maxWidth`、`minHeight / maxHeight`、`constraints` | 固定窗口为 600，将卡片宽度从 240 拖至 300，降低高度上限，对照 dp 与像素读数。 | 卡片实际可用宽度达到 260 时图文左右排，否则上下排。父级会限制滑块设置的期望值。 |

### 流式布局与网格

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [标签自动换行](app/src/main/java/dev/screensuit/layout/FlowDemos.kt) `FlowDemo` | `FlowRow`、`FlowColumn` | 切换横向换行和纵向换列，调整每行或每列的上限。 | 数量到达上限或放不下下一项时换行、换列。纵向模式可以横滑。 |
| [弹性排布](app/src/main/java/dev/screensuit/layout/FlowDemos.kt) `FlexDemo` | `FlexBox`、`Modifier.flex`、`basis`、`grow`、`shrink` | 先开启伸展，调小初始宽度，再关闭换行并调大宽度。 | 每行独立分配空余宽度。「步行」获得双份增量，单行放不下时各项共同收窄。 |
| [二维网格与跨格](app/src/main/java/dev/screensuit/layout/GalleryDemos.kt) `GridDemo` | `Grid`、`gridItem`、`rowSpan`、`columnSpan` | 切换主图跨列，调节间距。 | 在固定三行两列的网格里，主图在跨两行与跨两列间切换。 |
| [自动计算列数](app/src/main/java/dev/screensuit/layout/GalleryDemos.kt) `LazyGridDemo` | `LazyVerticalGrid`、`GridCells.Adaptive / Fixed / FixedSize` | 固定最小列宽，依次试 360、600、840，再改用固定列数或固定列宽。 | 自适应模式先决定列数再均分余量。固定列数时列宽变化，固定列宽时可能留下空白。 |
| [瀑布流相册](app/src/main/java/dev/screensuit/layout/GalleryDemos.kt) `StaggeredDemo` | `LazyVerticalStaggeredGrid`、`StaggeredGridCells.Adaptive` | 调小最小列宽，开关独立比例并滚动。 | 高低不一的照片优先进入较短的列，统一比例后可以对照行间对齐情况。 |

### 测量与重排

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [自定义测量与固有尺寸](app/src/main/java/dev/screensuit/layout/MeasureDemos.kt) `CustomLayoutDemo` | `Layout`、`Modifier.layout`、`IntrinsicSize.Min`、`IntrinsicSize.Max` | 选 320，显示完整行程，增大边距。开关「使用最大固有宽度」。 | 时间可能移至下一行，竖分隔线匹配两侧内容高度。登船口标签采用最大固有宽度时尽量不折行。 |
| [按测量结果组合内容](app/src/main/java/dev/screensuit/layout/MeasureDemos.kt) `SubcomposeDemo` | `SubcomposeLayout` | 选 360，切换免费和最高票价，调大路线所需宽度。 | 先测量票价。剩余宽度不足时，路线增加封面，票价移到下一行。 |
| [布局过渡动画](app/src/main/java/dev/screensuit/layout/MotionDemo.kt) `LookaheadDemo` | `LookaheadScope`、`animateBounds`、`BoundsTransform` | 开启慢速观察，在一、二、三列间切换。 | 同一张照片的位置和大小同时向新布局的目标边界过渡。 |
| [约束与参考线](app/src/main/java/dev/screensuit/layout/ConstraintSetDemo.kt) `ConstraintSetDemo` | `ConstraintLayout`、`ConstraintSet`、`createGuidelineFromStart` | 移动参考线并切换方形封面。 | 图片和文字共用参考线。图片宽度跟随参考线，高度由画幅比例决定。 |

[布局演示公共控件及插图](app/src/main/java/dev/screensuit/layout/DemoParts.kt)包括滑块、开关、选项和海岸画笔。

## 多窗格导航

前五个实验将 Material 3 Adaptive 的场景策略接入 Navigation 3 的 `NavDisplay`。最后两个实验直接使用窗格容器与导航器，可以对照两套写法。宽屏能容纳的窗格数量是上限，需要打开相应内容才能看到完整布局。

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [会话列表与详情](app/src/main/java/dev/screensuit/panes/Conversations.kt) `ListDetailDemo` | `rememberListDetailSceneStrategy`、`listPane`、`detailPane`、`extraPane` | 先在 840 查看空白详情占位，再选择会话，点「查看资料」，切到 1200、360。 | 列表、会话和资料共用返回栈。三栏时可同时看到三者，窄屏只显示当前目的地。 |
| [主内容与辅助面板](app/src/main/java/dev/screensuit/panes/Supporting.kt) `SupportingDemo` | `rememberSupportingPaneSceneStrategy`、`mainPane`、`supportingPane`、`extraPane` | 展开沿途站点，点「半岛茶亭」，依次切换 360、840、1200。 | 对照游记、站点、站点详情的显示位置。关闭详情或收起站点会改变栈中条目。 |
| [分栏断点与间距](app/src/main/java/dev/screensuit/panes/PaneExperiments.kt) `PaneRulesDemo` | `PaneScaffoldDirective`、`adaptStrategies`、`AdaptStrategy.Hide / Reflow` | 在 600 切换「默认」「600 双栏」「自定义」，更改间距。在 360 点「单栏上下排」。 | 三组规则的双栏与三栏起点依次为 840 / 1200、600 / 1200、520 / 960。列表首选宽度为 30%，可与下一例的 280 dp 对照。单栏时可比较隐藏窗格和上下重排。 |
| [窗格宽度与拖动](app/src/main/java/dev/screensuit/panes/PaneExperiments.kt) `PaneResizeDemo` | `preferredPaneSize`、`paneExpansionDragHandle`、`rememberPaneExpansionState`、`paneAnimation` | 选 840，拖动青色分隔条，点 30% 到 60% 的比例按钮，再复位。 | 此例从 520 起允许双栏，最多两栏。列表首选宽度为 280，拖动和比例锚点可以改变实际宽度。 |
| [四种返回策略](app/src/main/java/dev/screensuit/panes/PaneExperiments.kt) `PaneBackDemo` | `BackNavigationBehavior`、`rememberSceneState`、`Scene.previousEntries`、`NavigationBackHandler` | 在 840 切换策略，每次都从相同的两条详情历史开始。记录「返回」按钮显示的弹出数量，再试 360。 | 比较返回后内容、活动窗格和布局是否变化。本例开启 `shouldHandleSinglePaneLayout`，窄屏仍由 Material 策略处理。 |
| [经典列表详情布局](app/src/main/java/dev/screensuit/panes/ClassicPanes.kt) `ClassicListDemo` | `ListDetailPaneScaffold`、`NavigableListDetailPaneScaffold`、`rememberListDetailPaneScaffoldNavigator` | 选择联系人，切换「内置导航」与「直接布局」，再点「返回上栏」。 | 两种模式复用同一导航器，最多两栏。直接布局由应用通过 `BackHandler` 处理系统返回。 |
| [经典主辅布局](app/src/main/java/dev/screensuit/panes/ClassicPanes.kt) `ClassicSupportDemo` | `SupportingPaneScaffold`、`NavigableSupportingPaneScaffold`、`rememberSupportingPaneScaffoldNavigator` | 在 360 点「调整明信片」，改变题注、留白，再切换到 840。 | 窄屏可在编辑与预览之间往返，宽屏能边修改边看效果。 |

**四种返回规则如何读**　「逐条」对应 `PopLatest`，每次移除最后一项。「内容变更」对应 `PopUntilContentChange`，直到内容键或布局变化。「活动窗格」对应 `PopUntilCurrentDestinationChange`，直到活动窗格的角色变化。「布局变更」对应 `PopUntilScaffoldValueChange`，直到窗格显示状态变化。不同条件在同一段历史上可能给出相同结果。

## 导航与场景

`NavDisplay` 按顺序查找首个能处理条目的 `SceneStrategy`。全部返回 `null` 时，默认使用 `SinglePaneSceneStrategy`。场景装饰器负责包装已选出的普通场景。下面五个例子共用[徒步路线与界面控件](app/src/main/java/dev/screensuit/nav/TrailUi.kt)。

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [自定义双栏场景](app/src/main/java/dev/screensuit/nav/TwoPaneDemo.kt) `TwoPaneDemo` | `Scene`、`SceneStrategy`、`NavEntry.metadata`、`NavMetadataKey` | 选一条路线，比较 599 和 600，随后打开「行前清单」。 | 只有相邻的两项都带并排标记且宽度达到 600 才显示双栏。清单没有标记，始终单页显示。 |
| [弹窗与底部浮层](app/src/main/java/dev/screensuit/nav/OverlayDemo.kt) `OverlayDemo` | `DialogSceneStrategy`、`OverlayScene`、`ModalBottomSheet`、`sceneStrategies` | 点「更换路线」，下拉关闭或选另一条路线，再点「确认计划」。 | 两种策略按元数据分别接管底部面板和对话框。浮层关闭后，计划页仍保留在下方。 |
| [全屏与对话框切换](app/src/main/java/dev/screensuit/nav/DecoratorDemo.kt) `DecoratorDemo` | `SceneDecoratorStrategy`、`sceneDecoratorStrategies`、`Dialog` | 在 839 打开「编辑备注」，切到 840，输入后保存。 | 编辑场景从全屏变为对话框。弹窗打开后先保存或取消，才能再次操作外层宽度栏。 |
| [场景装饰与多返回栈](app/src/main/java/dev/screensuit/nav/NavBarDemo.kt) `NavBarDemo` | `rememberNavBackStack`、`rememberDecoratedNavEntries`、`NavigationBar`、`NavigationRail` | 在「发现」和「收藏」各打开不同路线，切换至 600 后逐个切回。 | 600 以下用底栏，达到 600 后用侧栏。顶部数字表示各栏目的栈深，切换栏目可回到各自的详情。 |
| [页面转场与预测性返回](app/src/main/java/dev/screensuit/nav/TransitionDemo.kt) `TransitionDemo` | `transitionSpec`、`popTransitionSpec`、`predictivePopTransitionSpec`、`NavEntryDecorator` | 修改称呼和人数，进入核对页。缓慢侧滑后取消，再完整返回。 | 取消手势保留当前页，完成后回到报名页。称呼由 `rememberSaveable` 保存，人数由条目作用域的 `ViewModel` 持有。预测性预览需要设备支持并启用手势导航。 |

转场示例在 `entryDecorators` 中依次配置 `rememberSaveableStateHolderNavEntryDecorator()` 和 `rememberViewModelStoreNavEntryDecorator()`。前者为条目提供可恢复的界面状态，后者让每个条目拥有独立的 `ViewModel` 作用域。

## 文字与系统中的三个全屏实验

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [系统边距与安全区](app/src/main/java/dev/screensuit/system/EdgeDemos.kt) `InsetsDemo` | `WindowInsets`、`windowInsetsPadding`、`safeDrawingPadding`、`safeGesturesPadding`、`safeContentPadding` | 点击不同区域，比较四边像素值与橙色边框。选「软键盘」后点输入框。 | 选中项的修饰符控制边框。读数为零表示设备当前没有在那一侧报告对应边距。 |
| [沉浸式滚动列表](app/src/main/java/dev/screensuit/system/EdgeDemos.kt) `ScaffoldDemo` | `Scaffold`、`innerPadding`、`LazyColumn`、`contentPadding`、`consumeWindowInsets` | 切换列表与容器内边距，滚动到首项、末项。 | 列表内边距让项目滚入系统栏下方。容器内边距直接缩小滚动视口。两者均避免子项重复使用已处理的边距。 |
| [软键盘与输入框](app/src/main/java/dev/screensuit/system/EdgeDemos.kt) `KeyboardDemo` | `imePadding`、`fitInside(WindowInsetsRulers.Ime.current)` | 唤起软键盘，切换「键盘内边距」「键盘标尺」，发送一条本地消息。 | 对照底部像素和输入框位置，消息区随可用高度变化。接入实体键盘时可在系统设置中开启屏幕键盘。 |

边距实验的 13 类数据包括系统栏 `systemBars`、状态栏 `statusBars`、导航栏 `navigationBars`、窗口标题栏 `captionBar`、刘海与挖孔 `displayCutout`、瀑布屏边缘 `waterfall`、软键盘 `ime`、系统手势 `systemGestures`、强制系统手势 `mandatorySystemGestures`、系统可点区域 `tappableElement`，以及三种安全区 `safeDrawing`、`safeGestures`、`safeContent`。

## 窗口与尺寸

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [密度与单位换算](app/src/main/java/dev/screensuit/system/WindowDemos.kt) `DensityDemo` | `LocalDensity`、`Density`、`dp`、`sp`、`toPx`、`toDp` | 依次调节样片密度、字体大小和色条宽度。 | 相同的 dp 换算后像素数会改变。单独调节字号比例只影响文字。 |
| [窗口与容器读数](app/src/main/java/dev/screensuit/system/WindowDemos.kt) `WindowDemo` | `LocalConfiguration`、`LocalWindowInfo.containerDpSize`、`containerSize` | 调整局部面板宽度，再分屏或旋转设备。 | 对照配置、方向、最短边、密度、字体比例、窗口和组件实际大小。 |
| [窗口分级与断点](app/src/main/java/dev/screensuit/system/WindowDemos.kt) `SizeClassDemo` | `currentWindowAdaptiveInfoV2`、`isWidthAtLeastBreakpoint`、`isHeightAtLeastBreakpoint` | 比较 599 / 600、839 / 840、1199 / 1200 以及 1600。 | 宽度有五档，高度有三档。演示也保留了旧版 `currentWindowAdaptiveInfo` 和 `calculateWindowSizeClass` 作为迁移参考。 |
| [统一设计尺寸](app/src/main/java/dev/screensuit/system/ResourceDemos.kt) `DimensionsDemo` | `AppDimensions`、`CompositionLocalProvider`、`GridCells.Adaptive` | 在 360、600、840、1600 间切换。 | 观察页面边距、最大宽度、间距和最小列宽随同一份设计参数一起变化。 |
| [资源限定符](app/src/main/java/dev/screensuit/system/ResourceDemos.kt) `ResourcesDemo` | `dimensionResource`、`stringResource`、`colorResource`、[资源目录](app/src/main/res) | 从手机横屏换到平板竖屏，再切换夜间资源。 | 对照 w、h、sw、land、默认竖屏及 night 的匹配。样本覆盖只作用于当前区域。 |
| [容器坐标与画布](app/src/main/java/dev/screensuit/system/WindowDemos.kt) `MeasureDemo` | `onSizeChanged`、`onGloballyPositioned`、`positionInWindow`、`Canvas` | 分别调整取景框位置与尺寸。 | 两个回调的读数不同，画布中的圆按短边计算半径。 |
| [设备能力查询](app/src/main/java/dev/screensuit/system/WindowDemos.kt) `MediaDemo` | `mediaQuery`、`derivedMediaQuery`、`UiMediaScope` | 切换窗口，连接外置键盘或鼠标。 | 按窗口和输入能力调整按钮与图片。相机和麦克风仅查询设备支持情况。 |
| [底栏、侧栏与抽屉](app/src/main/java/dev/screensuit/system/SuiteDemo.kt) `SuiteDemo` | `NavigationSuiteScaffold`、`rememberNavigationSuiteScaffoldState`、`show`、`hide` | 选中一个栏目，调到 600 或 840，切换到常驻抽屉，收起再显示。 | 自动模式依据窗口大小和姿态选择底栏或侧栏。缩窄时抽屉退回自动模式，避免正文被遮挡。 |

## 文字、折叠、状态与预览

| 实验与源码 | 控件或 API | 怎么操作 | 观察什么 |
| --- | --- | --- | --- |
| [字号与行高](app/src/main/java/dev/screensuit/system/TextDemos.kt) `FontDemo` | `sp`、`Typography`、`fontScale`、`lineHeight` | 对比 100% 和 200% 的同一段文字。 | 固定高度可能截断文字，自适应容器允许增高。 |
| [段落换行与溢出](app/src/main/java/dev/screensuit/system/TextDemos.kt) `OverflowDemo` | `maxLines`、`minLines`、`softWrap`、`TextOverflow.Ellipsis / Clip / Visible` | 增加文字，关掉自动换行，再修改行数。 | 对比省略、裁剪和越界绘制对实际占位的影响。 |
| [自动字号](app/src/main/java/dev/screensuit/system/TextDemos.kt) `AutoSizeDemo` | `BasicText`、`TextAutoSize.StepBased` | 缩窄票面并提高最小字号。 | 查看选定字号和是否仍需省略。 |
| [折叠姿态与铰链](app/src/main/java/dev/screensuit/system/FoldDemo.kt) `FoldDemo` | `windowPosture`、`collectFoldingFeaturesAsState`、`FoldingFeature`、`windowToLocal` | 切到模拟桌面、书本并移动折线。真机上选择跟随设备，在半开状态观察。 | 真实读数包括方向、状态、分隔、遮挡与位置。图片和操控区避开折线。 |
| [旋转与状态恢复](app/src/main/java/dev/screensuit/system/RestoreDemo.kt) `RestoreDemo` | `remember`、`rememberSaveable`、`ViewModel`、`SavedStateHandle` | 加一、填入草稿、滚到第 43 项、切换三种列表，再点重建。 | 比较普通值和保存值。三种列表各自采用 `rememberLazyListState`、`rememberLazyGridState`、`rememberLazyStaggeredGridState`，外层采用 `rememberScrollState`。 |
| [多尺寸预览与测试](app/src/main/java/dev/screensuit/system/TextDemos.kt) `PreviewDemo` | `@PreviewScreenSizes`、`@PreviewFontScale`、自定义 `@TicketVariants`、[尺寸与字号测试](app/src/androidTest/java/dev/screensuit/system/TravelPreviewTest.kt) | 组合三个宽度与三个字号。在 Android Studio 中打开同文件的 TicketPreviews。 | 窄窗时票面信息在图下方，宽窗时移至侧边。测试用 `ForcedSize` 与 `FontScale` 断言相对位置。 |
