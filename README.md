<p align="center">
  <img src="ios/Resources/Assets.xcassets/AppIcon.appiconset/AppIcon.png" width="108" height="108" alt="GameDemo Icon" />
</p>

<h1 align="center">GameDemo</h1>

<p align="center">
  步步高电子词典（BBK 4980 / 4988）跨平台原生像素掌机模拟器 · iOS &amp; Android<br/>
  <sub>共享纯 C11 6502 核心 · 宣纸 / 玄墨双色温质感 · 拍立得相纸堆叠选卡 · 3D 物理机械按键</sub>
</p>

<p align="center">
  <a href="https://github.com/ZionHeZY/GameDemo/actions/workflows/android-apk.yml">
    <img src="https://github.com/ZionHeZY/GameDemo/actions/workflows/android-apk.yml/badge.svg" alt="Android APK Build" />
  </a>
  <img src="https://img.shields.io/badge/iOS-17%2B%20SwiftUI-1C1A17" alt="iOS 17+" />
  <img src="https://img.shields.io/badge/Android-8.0%2B%20Compose%20%2B%20NDK-C63D2D" alt="Android Compose" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="GPL-3.0" />
</p>

<p align="center">
  <img src="docs/media/showcase.png" alt="GameDemo UI Showcase" width="100%" />
</p>

---

## 特性亮点

* **共享纯 C11 模拟器核心（`core/`）**：iOS 与 Android 共用同一份 `gam4980` 6502 核心与 `BBKCoreBridge` 胶水层，直接原生渲染 159×96 锐利点阵画面，无 WebView 损耗。
* **拍立得相纸堆叠选卡**：打开应用即见一排微倾重叠的拍立得游戏卡，120fps 物理手势自由滑选、底部刻度滑尺极速扫卡；**轻点或向上轻推卡片即可「插卡」开机**，下方顺滑切换为操控区。
* **3D 物理机械操控手感**：左侧为支持滑动无缝转向与 3D 倾压翘动的实体十字摇盘，右侧采用 0ms 按下即触发的朱砂「输入」与哑光「跳出」实体键，附带双段震动反馈；支持随时展开完整 61 键小键盘。
* **宣纸浅色 / 玄墨深色双主题**：4 套点阵墨色（宣纸墨 / 玄墨白 / 怀旧绿 / 冷光蓝），深浅模式自动联动。
* **即时存读档 + 自动保档**：每个游戏独立即时存档位（SL），退卡或切换后台自动持久化游戏内 Flash 存档；支持 1× / 2× / 4× 倍速。
* **开箱即导入**：支持在 App 内直接通过系统文件选择器导入自备的 `8.BIN`、`E.BIN` 与 `.gam` 游戏文件。

---

## 界面预览

| 玄墨 · 拍立得选卡 | 玄墨 · 魔塔实机 | 宣纸 · 拍立得选卡 | 宣纸 · 伏魔记实机 |
| :---: | :---: | :---: | :---: |
| ![Deck Dark](docs/media/01-deck-dark.png) | ![Play Mota Dark](docs/media/03-play-mota-dark.png) | ![Deck Light](docs/media/02-deck-light.png) | ![Play FMJ Light](docs/media/04-play-fmj-light.png) |

---

## 仓库架构

```text
GameDemo/
├── core/                         # 共享纯 C11 6502 模拟器核心与桥接（iOS & Android 共用）
│   ├── BBKCoreBridge.h / .c      # 统一 C ABI：启动、步进渲染、键码、配色、倍速、SL/SRAM
│   └── libretro.c / s6502.c      # vendored gam4980 核心 (GPL-3.0)
├── ios/                          # 原生 SwiftUI iOS App（XcodeGen 管理）
│   ├── Config/                   # Base.xcconfig + Local.xcconfig.example（签名脱敏）
│   ├── Sources/
│   │   ├── Domain/               # 键码与游戏卡领域模型
│   │   ├── Engine/               # 60Hz CADisplayLink 引擎 & Bundle/Documents 存储管理
│   │   ├── DesignSystem/         # 宣纸 / 玄墨双色温设计 Token
│   │   └── Features/             # Deck（拍立得堆叠）、Controls（3D 物理键）、Console（主视窗）
│   └── project.yml
├── android/                      # 原生 Kotlin + Jetpack Compose + NDK/CMake JNI Android App
│   └── app/src/main/
│       ├── cpp/                  # CMakeLists.txt + jni_bridge.c（AndroidBitmap 零拷贝写屏）
│       └── java/com/gamedemo/bbk4980/
├── .github/workflows/
│   └── android-apk.yml           # GitHub Actions 自动编译 Debug & Release APK（打 tag 发 Release）
└── docs/media/                   # README 实拍 UI 配图
```

---

## 快速构建

### 1. 准备固件与游戏 ROM（用户自备）

> ⚠️ **版权声明**：本开源仓库**不包含**任何受版权保护的系统 BIOS 固件（`8.BIN` / `E.BIN`）或游戏 `.gam` 文件，请使用自己从真机导出的合法文件。

* **运行时导入（推荐）**：安装 App 后，点击主界面右上角 **`+`**，从系统「文件」中多选导入 `8.BIN`、`E.BIN` 及任意 `.gam` 文件即可直接游玩。
* **本地开发内嵌（可选）**：也可在本地编译前将文件放入以下目录（已在 `.gitignore` 中排除）：
  * iOS：`ios/Resources/BIOS/gam4980/{8.BIN,E.BIN}`、`ios/Resources/ROMs/*.gam`
  * Android：`android/app/src/main/assets/BIOS/gam4980/{8.BIN,E.BIN}`、`android/app/src/main/assets/ROMs/*.gam`

### 2. 编译 iOS 版

```bash
brew install xcodegen
cd ios
cp Config/Local.xcconfig.example Config/Local.xcconfig  # 真机安装时填入自己的 DEVELOPMENT_TEAM
xcodegen generate
open GameDemo.xcodeproj
```

### 3. 编译 Android APK（本地或 GitHub Actions）

**方式一：GitHub Actions 自动产物**
* 每次推送到 `main` 分支都会自动触发 [Build Android APK](../../actions/workflows/android-apk.yml)，可在 Actions 页面的 **Artifacts** 中直接下载 `GameDemo-debug.apk` / `GameDemo-release.apk`。
* 推送形如 `v1.0.0` 的 Git Tag 会自动创建 GitHub Release 并附带 APK 安装包。

**方式二：本地 Gradle 编译**（需 JDK 17 + Android SDK + NDK + CMake 3.22.1）

```bash
cd android
./gradlew assembleDebug assembleRelease
# 产物位于 android/app/build/outputs/apk/
```

---

## 致谢与开源协议

本项目底层 6502 模拟器核心基于以下优秀开源项目，特此致谢：

* [gam4980](https://codeberg.org/iyzsong/gam4980) / [ThisBoringWorld/gam4980](https://github.com/ThisBoringWorld/gam4980)（iyzsong / 无云）
* [BA4988 模拟器](https://gitee.com/BA4988/BBK-simulator)（无云）
* [vrEmu6502](https://github.com/visrealm/vrEmu6502)（Troy Schrapel）

本项目遵循 **GNU General Public License v3.0 (GPL-3.0)** 协议开源，详见 [LICENSE](LICENSE)。
