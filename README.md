<div align="center">
  <img src="docs/icon.png" width="112" alt="今天吃什么图标">
  <h1>今天吃什么</h1>
  <p><strong>选择困难症的救星：点一下抽签，三秒决定这一顿。</strong></p>
  <p>纯本地 · 无广告 · 零权限 · 免费</p>
  <p>
    <img alt="Android" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white">
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white">
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
    <img alt="License" src="https://img.shields.io/badge/License-MIT-yellow">
  </p>
</div>

> 「今天吃什么」是一款帮你决定下一顿吃什么的 Android 应用：吃什么、喝什么都交给一点点运气，同时越用越懂你的口味。所有数据只保存在本机，不需要注册，也没有网络权限。

## 📸 界面截图

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.jpg" width="230" alt="首页"><br><sub>首页 · 一键抽签</sub></td>
    <td align="center"><img src="docs/screenshots/result.jpg" width="230" alt="抽签结果"><br><sub>懂我结果 · 换菜 / 永久不吃</sub></td>
    <td align="center"><img src="docs/screenshots/drink.jpg" width="230" alt="喝什么"><br><sub>喝什么 · 54 款饮品</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/recipe.jpg" width="230" alt="家常菜谱"><br><sub>家常菜谱 · 食材清单与步骤</sub></td>
    <td align="center"><img src="docs/screenshots/theme.jpg" width="230" alt="外观自定义"><br><sub>外观自定义 · 7 套强调色</sub></td>
    <td align="center"><img src="docs/screenshots/widget.jpg" width="230" alt="桌面小组件"><br><sub>桌面小组件 · 点一下换菜</sub></td>
  </tr>
</table>

## ✨ 功能亮点

- 🎲 **一键抽签，选择交给运气**：吃什么 / 喝什么双模式；支持摇一摇抽签、盲盒三连抽、二选一 PK。
- 🧠 **懂我引擎**：按「喜爱 × 新鲜感 × 场合 × 本顿否决」四因子加权抽样，越用越懂你的口味；每顿 3 次换菜额度，也可以「自己点一道」或「这顿不吃了」随时退出。
- 🚫 **不喜欢的直接拉黑**：永久不吃、7 天屏蔽、今日排除、常驻忌口，不想吃的不会再来。
- 🍚 **208 道菜品 + 54 款饮品**：含 46 道「自己做」，支持分类筛选、精细筛选、收藏加权（收藏菜权重 ×2）、自定义增删改、菜单 JSON 导入导出。
- 📖 **46 份家常菜谱**：食材清单可勾选 / 复制，分步做法；抽到「自己做」可以照着做。
- 🧊 **纯白极简玻璃风**：奶油白底 + 暖色光斑 + 液态玻璃底栏；深色 / 浅色 / 跟随系统，7 套强调色与自定义取色，光斑强度、玻璃通透度都能调。
- 🏠 **桌面小组件 2.0**：配色跟随 App 主题与强调色，点「换一个」立即刷新推荐，点卡片打开首页。
- 📊 **历史与小结**：记录最近的选择，统计本周次数、最常宠幸与最爱分类。
- 🔒 **纯本地、零权限**：不申请网络权限，菜单、历史和设置只保存在这台设备的 SharedPreferences 中。

## ⬇️ 下载安装

> 需要 Android 7.0（API 24）及以上。当前 Release 为 **debug 签名**的安装包，直接安装即可。

| 渠道 | 链接 |
| --- | --- |
| 最新 Release | [v3.4 · 今天吃什么 v3.4 — 小组件同步](https://github.com/maybe1002/what-to-eat-today/releases/tag/v3.4) |
| 直接下载 APK | [what-to-eat-today-v3.4-debug.apk](https://github.com/maybe1002/what-to-eat-today/releases/download/v3.4/what-to-eat-today-v3.4-debug.apk)（约 14.6 MB） |

手机安装步骤：
1. 用手机浏览器打开上面的 APK 链接并下载；
2. 在系统弹窗中允许「安装未知来源应用」；
3. 点击安装包完成安装，打开后即可抽签。

> 也可以把 APK 传到电脑后用 `adb install -r what-to-eat-today-v3.4-debug.apk` 安装。

## 🚀 本地运行

### 环境要求

| 项 | 版本 / 说明 |
| --- | --- |
| Android Studio | 支持 AGP 9.5 / compileSdk 37 的版本（建议使用最新稳定版） |
| JDK | 17 及以上（推荐直接使用 Android Studio 自带的 JBR） |
| Android SDK | Platform 37、对应 Build-Tools（首次打开时按提示安装） |
| Gradle | 9.6.0（仓库自带 Gradle Wrapper，首次同步自动下载） |

不需要任何 API Key、账号或后端服务；首次 Gradle 同步需要联网下载依赖。

### 用 Android Studio

1. `git clone https://github.com/maybe1002/what-to-eat-today.git`
2. 打开 Android Studio → **Open**，选择项目根目录，等待 Gradle Sync 完成；
3. 连接真机或启动模拟器（建议 API 33+，以体验完整的 AGSL 玻璃折射；低版本会自动降级）；
4. 点击 Run ▶ 即可运行。

### 用命令行

```powershell
# Windows
.\gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

生成的安装包在 `app/build/outputs/apk/debug/app-debug.apk`，可以用 `adb install -r app/build/outputs/apk/debug/app-debug.apk` 安装。

> `local.properties`（SDK 路径）与 `build/` 已被 `.gitignore` 忽略，不需要也不应该提交。

### 项目结构

```
app/src/main/java/com/example/whattoeattoday/
├── data/        # 菜品 / 饮品 / 菜谱数据、懂我引擎 DishPickEngine、本地存储、ViewModel
├── ui/          # 抽签首页、菜单管理、PK、历史、设置、菜谱面板等 Compose 页面
├── widget/      # Jetpack Glance 桌面小组件
└── MainActivity.kt
docs/            # README 截图与图标
PROJECT_GUIDE.md # 开发约定与迭代记录（贡献前建议先读）
```

## 🧱 技术栈

- **语言 / UI**：Kotlin 2.2 + Jetpack Compose（Material 3），单 Activity
- **架构**：MVVM（`WhatToEatViewModel` + `WhatToEatUiState`）
- **持久化**：SharedPreferences（`MealStorage`），不使用 Room
- **桌面小组件**：Jetpack Glance（`DishWidget`）
- **视觉效果**：Compose 自定义绘制 + API 33+ AGSL 着色器（低版本自动降级）
- **构建**：AGP 9.5、Kotlin 2.2.10、Gradle 9.6.0、minSdk 24 / targetSdk 37

## ⚠️ 已知问题 / 待办

- [ ] **正式签名与版本号**：目前 Releases 提供的是 debug 签名包，`versionName` 仍为 `1.0`；后续需要配置正式 keystore 并整理版本号。
- [ ] **自动化测试与 CI**：目前只有模板测试，尚未接入 GitHub Actions；欢迎补充 Compose UI 测试。
- [ ] **小组件兼容性**：只在原生 Android 模拟器 Launcher 上验证过；部分厂商桌面（如 HyperOS、ColorOS）对小组件刷新有限制，如遇不刷新可重新添加小组件或打开一次 App 触发刷新。
- [ ] **菜单数据**：内置菜品、饮品与菜谱为示例数据，价格 / 口味标签仅供参考，欢迎 PR 补充或修正。
- [ ] **多语言**：当前仅支持简体中文。

## 🤝 参与贡献

欢迎提 Issue 或 PR！提交前请先读一下 [CONTRIBUTING.md](CONTRIBUTING.md) 和 [PROJECT_GUIDE.md](PROJECT_GUIDE.md)。

- [报告 Bug](https://github.com/maybe1002/what-to-eat-today/issues/new?template=bug_report.md)
- [功能建议](https://github.com/maybe1002/what-to-eat-today/issues/new?template=feature_request.md)

## 📄 License

本项目基于 [MIT License](LICENSE) 开源，© 2026 maybe1002。
