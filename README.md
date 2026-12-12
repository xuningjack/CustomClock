# CustomClock

模拟时钟。表盘、刻度、时针、分针和秒针用 Jetpack Compose 的 Canvas 绘制，每秒与系统时间对齐，并跟随系统的 12/24 小时制、时区和深色模式。

## 运行界面

下面这一张表只有两行：第一行是界面说明，第二行是在 Android 17（API 37）模拟器上的实机截图。四张图的数字时间分别是 8:55:06、8:55:09、8:55:14 和 8:55:19，秒针位置与秒数一致。

<table>
  <tr>
    <td><strong>手机竖屏 · 亮色</strong><br>表盘按短边放大并居中。时针随分秒连续走动，分针带上当前秒，秒针每秒跳动一格。数字时间用系统的 12/24 小时制，日期用系统语言。</td>
    <td><strong>手机横屏 · 亮色</strong><br>宽屏时表盘与时间并排，避免上下叠在一起被系统栏挡住。旋转后时钟继续走，不重建一套错误的角度。</td>
    <td><strong>手机竖屏 · 深色</strong><br>背景和数字跟随系统深色主题。表盘保持浅色实体钟面，深色背景下时针、分针和红色秒针仍然清楚。</td>
    <td><strong>大屏宽度 · 亮色</strong><br>同一套布局按可用空间放大，手机、小平板宽度和横屏共用。窗口边衬进安全区，避开状态栏、导航栏和刘海。</td>
  </tr>
  <tr>
    <td><img src="images/portrait-light.png" width="220" alt="手机竖屏亮色，表盘居中，时间为 8:55:06 PM"></td>
    <td><img src="images/landscape-light.png" width="360" alt="手机横屏亮色，表盘在左、数字时间在右"></td>
    <td><img src="images/portrait-dark.png" width="220" alt="手机竖屏深色，浅色表盘配深色背景"></td>
    <td><img src="images/large-light.png" width="220" alt="加宽窗口下表盘随宽度变大"></td>
  </tr>
</table>

## 兼容范围

版本分布取自 2026 年 10 月 19 日 Android Studio 统计的活跃设备（设备在 7 天内连接过 Google Play）。Android 16 约占 25.4%，Android 14 到 17 合计约 56.4%，Android 10 及以上合计约 94%，Android 8.1 及以上合计约 98.6%。Android 11 仍占约 10.5%，所以主流范围不能停在最近两三个大版本。

| 配置 | 取值 | 作用 |
| --- | --- | --- |
| minSdk | 26（Android 8.0） | 从 Android 8.0 到 Android 17 走同一套代码。`java.time` 由系统提供，不需要额外脱糖。 |
| targetSdk | 36（Android 16） | 采用 Android 16 的运行时行为，包括强制无边框。同一安装包在 Android 17 模拟器上已安装并跑通。 |
| compileSdk | 37.2 | Compose BOM `2026.12.00`（Compose UI 1.13.1）要求至少编译到 37.1。本机 SDK 使用已安装的 `android-37.2`。 |

为这条范围补上的行为：

- 动态注册 `TIME_TICK`、`TIME_CHANGED`、`TIMEZONE_CHANGED`、`DATE_CHANGED`。`ContextCompat.RECEIVER_NOT_EXPORTED` 在 API 33 及以上满足 target 34+ 的导出标记要求，在 Android 8–12 上由兼容库忽略该标记。
- 无边框，内容垫在状态栏、导航栏和刘海之外。不锁方向，允许分屏和可调整大小的窗口。
- 表盘数字按表盘半径绘制，系统超大字体不会把数字压到指针上。表盘下方的数字时间仍使用 `sp`，空间不够时整页可以滚动。
- 时区广播里的 `time-zone` 会立刻重绘；下一秒再读 `ZoneId.systemDefault()`。

## 架构

单模块应用。时钟只有一条数据流，按包划分依赖，不再拆成多个 Gradle 模块。

```mermaid
flowchart TD
    activity["MainActivity<br/>无边框、按生命周期收集状态"]
    screen["ClockScreen + AnalogClock<br/>布局与 Canvas 绘制"]
    vm["ClockViewModel<br/>StateFlow，界面不可见 5 秒后停止采样"]
    repo["SystemClockRepository<br/>整秒节拍 + 系统广播"]
    domain["ClockReading.handAngles<br/>纯 Kotlin，0° 指向 12 点，顺时针"]

    activity --> screen
    activity --> vm
    screen --> domain
    vm --> repo
    repo --> domain
```

依赖方向是界面和数据都指向 `domain`，`domain` 不引用 Android。

| 包 | 职责 |
| --- | --- |
| `domain` | `ClockReading`、指针角度、12/24 小时数字时间和本地化日期。角度公式与原来的 `AnalogClock` 相同：分针含秒，时针含分。 |
| `data` | `SystemClockRepository` 读系统时钟。界面对着 `ClockRepository`，不直接调用 `Intent`。 |
| `ui` | `ClockViewModel` 把读数映射成 `ClockUiState`。`ClockScreen` 负责竖屏、横屏和大屏。`AnalogClock` 只接收三个角度。 |
| 根包 | `MainActivity` 打开无边框，并用 `ClockViewModel.factory` 把 Application Context 交给仓库。 |

指针每秒更新一次，对齐到系统时钟的整秒，避免每帧重绘。界面进入后台、订阅结束 5 秒后，节拍和广播接收器一起取消，不再泄漏原来 `Handler` 每秒 `postDelayed` 却不在 `onDetachedFromWindow` 里移除的问题。

## 和原来的 Java 工程

原来是 Eclipse 工程：`minSdk 10`、`targetSdk 17`、`AnalogClock` 继承 `View`，用 `android.text.format.Time` 和四张位图（表盘与三根针）绘制。`onMeasure` 把控件锁在位图的像素尺寸上，高分屏上表盘只有大约一两百像素。位图也只有 xhdpi 一份。

现在表盘是矢量绘制，尺寸取可用空间的短边，所以手机、横屏和更宽的窗口用的是同一套界面。应用 id 仍是 `com.example.android_clock`。

## 构建与运行

需要 JDK 17 或更高、Android SDK Platform 37.2，以及 Build-Tools 37。`local.properties` 里写本机 SDK 路径，例如：

```
sdk.dir=/Users/you/Android/sdk
```

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

`testDebugUnitTest` 覆盖 12 点、0 点、3 点、6:30、10:00:30 的指针角度，以及 12/24 小时数字格式。调试包已在 API 37 模拟器上安装，竖屏、横屏、深色和大屏宽度都打开过，进程没有崩溃。
