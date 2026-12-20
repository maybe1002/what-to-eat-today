# 参与贡献

感谢愿意一起把「今天吃什么」做得更好！无论是修 Bug、补菜单数据、改进界面还是完善文档，都欢迎。

## 开始之前

- 先读一遍 [PROJECT_GUIDE.md](PROJECT_GUIDE.md)，里面有 UI 规范、模块划分和迭代记录。
- 小步修改：一个 Issue / PR 只解决一件事，方便 review。
- 不确定方向时先开 Issue 讨论，避免白做。

## 开发环境

- Android Studio 最新稳定版（支持 AGP 9.5 / compileSdk 37）
- JDK 17+（推荐 Android Studio 自带 JBR）
- Android SDK Platform 37
- 构建命令：`gradlew.bat :app:assembleDebug`（Windows）或 `./gradlew :app:assembleDebug`

## 代码约定

- Kotlin 官方代码风格；新增独立功能尽量放到单独的 `.kt` 文件，避免单个文件继续膨胀。
- Compose 界面约定：
  - 所有可点击元素使用 `indication = null` + `.clip(shape)` + 轻按压缩放，不要出现默认的灰色矩形 ripple。
  - 不要对文字组件直接使用 `blur`。
  - 底部导航栏 `ui/LiquidGlassBottomBar.kt` 已定型，非明确需求不要改。
- 保持纯本地：除非 Issue 里讨论过，不要引入后端、账号体系或新的系统权限。
- 不提交 `build/`、`local.properties`、`.idea/`、截图 / 日志等本地产物（`.gitignore` 已覆盖，提交前请 `git status` 检查）。
- 每完成一个功能，在 `PROJECT_GUIDE.md` 补一行记录。

## 报告 Bug

请使用 [Bug 反馈模板](https://github.com/maybe1002/what-to-eat-today/issues/new?template=bug_report.md)，尽量附上机型、Android 版本、复现步骤和截图。

## 提交 Pull Request

1. Fork 仓库并新建分支：`feat/xxx` 或 `fix/xxx`；
2. 本地运行 `gradlew.bat :app:assembleDebug` 确认 0 编译错误；
3. 涉及界面改动的，请附上改前 / 改后截图（或 GIF）；
4. 在 PR 描述中说明「改了什么」「怎么验证的」，并关联相关 Issue；
5. Commit 信息建议使用 `feat:`、`fix:`、`docs:`、`chore:` 前缀。

提交 PR 即表示你同意以 [MIT License](LICENSE) 授权你的贡献。
