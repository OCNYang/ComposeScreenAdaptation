# 屏幕适配实验室 · ScreenSuit

一个可离线使用的 Android 示例应用，包含 **43 个中文交互实验**。在同一个页面内切换窗口宽度，观察布局、导航和状态的变化。每个入口右上角都有「源码」和「操作说明」，打开源码后可以上下、左右滑动、长按选择文本，或点「定位入口」返回示例函数。

**[查看全部 43 个功能与源码对照表](DEMOS.md)**

下面是本地测试渲染的手机目录和横屏三窗格会话。

<p>
  <img src="docs/phone.png" width="21%" alt="手机上的中文实验目录">
  <img src="docs/tablet.png" width="67%" alt="宽屏同时显示会话列表、消息和联系人资料">
</p>

## 快速体验

1. 用 Android Studio 打开包含 `settings.gradle.kts` 的 ScreenSuit 根目录，选择 `app` 和 Android 8.0 或以上设备，点击运行。
2. 在首页横向滑动分类标签，或点放大镜搜索「分栏」「会话」「BoxWithConstraints」等。搜索范围为当前分类。
3. 实验顶部的宽度栏可以左右滑动，选择「实际」恢复设备窗口。右上角的圆形信息图标给出操作步骤。左上角返回目录，系统返回键会优先处理当前示例内部的导航。
4. 进入「会话列表与详情」后点击「林小满」，依次选择 360 和 840，再点「查看资料」并选择 1200。最后切回 360，检查栈顶仍是刚才打开的资料。
5. 进入「分栏断点与间距」，在 600 dp 下切换「默认」「600 双栏」。再试「窗格宽度与拖动」，在 840 dp 下拖动两栏之间的分隔条。

## 示例目录

| 主题 | 数量 | 源码 |
| --- | ---: | --- |
| 窗口与尺寸 | 8 | [密度、窗口、断点、测量和媒体查询](app/src/main/java/dev/screensuit/system/WindowDemos.kt) · [设计尺寸与资源](app/src/main/java/dev/screensuit/system/ResourceDemos.kt) · [导航组件](app/src/main/java/dev/screensuit/system/SuiteDemo.kt) |
| 布局与排列 | 14 | [弹性、约束、换行、网格、自定义测量与动画](app/src/main/java/dev/screensuit/layout) |
| 文字与系统 | 9 | [文字与预览](app/src/main/java/dev/screensuit/system/TextDemos.kt) · [系统边距与键盘](app/src/main/java/dev/screensuit/system/EdgeDemos.kt) · [折叠屏](app/src/main/java/dev/screensuit/system/FoldDemo.kt) · [状态恢复](app/src/main/java/dev/screensuit/system/RestoreDemo.kt) |
| 多窗格导航 | 7 | [会话](app/src/main/java/dev/screensuit/panes/Conversations.kt) · [主辅布局](app/src/main/java/dev/screensuit/panes/Supporting.kt) · [分栏、拖动与返回](app/src/main/java/dev/screensuit/panes/PaneExperiments.kt) · [经典窗格布局](app/src/main/java/dev/screensuit/panes/ClassicPanes.kt) |
| 导航与场景 | 5 | [自定义场景、弹层、装饰器、多返回栈与转场](app/src/main/java/dev/screensuit/nav) |

[Catalog.kt](app/src/main/java/dev/screensuit/Catalog.kt) 集中定义标题、搜索关键词、操作提示和入口。每个示例都是无参的 `@Composable` 函数。布局和文字示例复用了 [DemoParts.kt](app/src/main/java/dev/screensuit/layout/DemoParts.kt) 的控件和手绘图形。应用不需要登录、网络或相机权限。

## 读懂模拟与真实窗口

- [宽度切换器](app/src/main/java/dev/screensuit/PreviewWindow.kt) 只在实验区域同步调整父布局、密度、窗口信息、媒体查询和配置资源。宽于设备时会缩小显示，窄于设备时会居中。模拟高度由实验区的可用高度和局部密度决定，不固定设备型号。切换时不主动清空返回栈。
- 「实际」读取真实应用窗口，组件得到的空间还会扣除工具栏和边距。旧版 `calculateWindowSizeClass(activity)` 从真实活动窗口读取数据，和局部模拟可能不同。
- 标准 Material 自适应布局在 840、1200 dp 分别允许最多两栏、三栏。实际显示的窗格还取决于导航栈、角色、占位内容和策略。选择「600 双栏」或自定义策略可覆盖默认规则。
- 系统栏、输入法和安全区域三个实验直接使用真实窗口。折叠屏实验单独提供「模拟桌面」「模拟书本」，模拟折线不会改变硬件读数。要实测铰链、真正多窗口、系统级预测性返回及外接设备，请使用对应设备环境。
- 应用采用浅色配色。「资源限定符」里可独立切换夜间样本。字体预览使用当前依赖提供的 `@PreviewFontScale`（单数）。`mediaQuery`、Material 多窗格场景等实验性 API 的启用和标记可在对应源码查看。

## 构建与测试

使用随项目提供的 Gradle 9.3.1、AGP 9.1.1、Kotlin 2.4.10、Compose BOM 2026.12.00、Navigation 3 1.2.2、Material 3 Adaptive 1.3.0。编译和目标 SDK 为 37，最低 SDK 为 26。可选择 Android Studio 自带 JDK。首次构建需要从 Google Maven 和 Maven Central 获取依赖。

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

- 调试包输出在 `app/build/outputs/apk/debug/app-debug.apk`。本地 SDK 路径由 Android Studio 或环境变量设置，`local.properties` 不纳入版本管理。
- 第二条命令在电脑上借助 Robolectric 运行。第三条命令需要连接设备或启动模拟器。两种方式共用 [界面测试源码](app/src/androidTest/java/dev/screensuit)。
- [目录测试](app/src/androidTest/java/dev/screensuit/CatalogTest.kt) 检查运行入口和打包源码，遍历所有页面，切换宽度并返回目录。[多窗格测试](app/src/androidTest/java/dev/screensuit/AdaptivePaneTest.kt) 验证跨宽度切换时的会话选择和第三窗格。[票面测试](app/src/androidTest/java/dev/screensuit/system/TravelPreviewTest.kt) 断言窄屏大字、宽屏常规字号下图文的相对位置。
- [配置测试](app/src/androidTest/java/dev/screensuit/ConfigurationTest.kt) 检查页面重建、宽度与最小宽度资源匹配，以及 599 和 600 dp 之间的场景切换。共用的 10 项测试之外，本地还会执行[断点测试](app/src/test/java/dev/screensuit/WindowBreakpointsTest.kt)和[两项界面渲染测试](app/src/test/java/dev/screensuit/GalleryImagesTest.kt)。生成的图位于 `app/build/reports/screens`。
- 如需新增示例，在四个示例子目录之一添加 `fun XxxDemo()`，然后在目录中登记相同的 `Xxx` 标识。构建任务会把这些目录中的 Kotlin 文件和索引打包为只读资源。请只在示例目录放置可公开查看的代码。

## 延伸阅读

[窗口尺寸分级](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes) · [Navigation 3 的场景](https://developer.android.com/guide/navigation/navigation-3/scenes) · [列表详情策略](https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail) · [辅助窗格策略](https://developer.android.com/guide/navigation/navigation-3/recipes/material-supportingpane) · [系统边距](https://developer.android.com/develop/ui/compose/system/insets-ui)

