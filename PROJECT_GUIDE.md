# 今天吃什么（Android / Kotlin + Jetpack Compose）

## 项目信息

- 包名：`com.example.whattoeattoday`
- 架构：MVVM（`WhatToEatViewModel` + `WhatToEatUiState`）
- 持久化：`SharedPreferences`（`MealStorage`），不引入 Room
- 桌面小组件：`widget/DishWidget.kt`（Jetpack Glance，使用 `PreferencesGlanceStateDefinition` 自管状态）

## UI 与交互规范（严格遵守）

- 风格：Apple 暖系液态玻璃（奶油白底 + 暖色光斑 + 高通透玻璃卡片 + `1.dp` 高光渐变描边）。
- 点击反馈：所有按钮、标签、底栏 Tab 必须使用 `indication = null` + `.clip(shape)` + 轻微按压缩放（严禁出现默认灰色矩形 ripple）。
- 模糊规则：严禁把 `blur` 直接套在文字组件上。
- 底部导航栏：`ui/LiquidGlassBottomBar.kt`（已定型，非明确要求不要改动）。

## 已完成核心功能

- 吃什么 / 喝什么双模式切换（顶部 Segmented Control + 冰度/甜度建议）
- 80+ 内置菜品与饮品库（`data/DefaultMenuDataKt`）
- 精细筛选、摇一摇抽签、二选一 PK、盲盒三连抽
- 今日排除、7 天屏蔽、常驻忌口、收藏加权、自己做食材提示
- 抽签音效与震动反馈、搜附近（`geo:` Intent）、历史记录与统计、Glance 桌面小组件
- 设置页（首页顶栏齿轮进入）：强调色 7 套预设，**默认「纯白」极简**（炭黑主按钮/圆钮 + 浅灰白 tint 标签 + 中性灰光斑，老用户已选值不受影响）/ 深浅模式 / 光斑强度 / 玻璃通透度 / 震动反馈 / 抽签节奏
- 底栏光学液态玻璃：滑动水滴形变 + 棱镜色散描边 + API 33+ AGSL 微折射（低版本自动降级）
- 自定义取色面板：HSB 三滑杆 + 十六进制输入 + 实时组件预览 + 快捷色圆点
- 家常菜谱（新建 `data/RecipeData.kt` + `ui/RecipeSheet.kt`）：26 道「自己做」菜的食材勾选/复制、分步做法与贴士；入口在抽签结果「查看菜谱」与菜单页自制菜卡的「菜谱」
- 视觉基调 2.0：纯白纸背景（#F7F7F9）、极轻阴影 + 0.5dp 细边卡片、顶/底羽化渐隐遮罩、磨砂白弹窗
- 首页 3.0 紧凑排版：23sp 单行标题 + 两个 38dp 圆形图标钮、44dp 双段条、柔光问号圆、底部两枚扁平胶囊（盲盒/已排除）、底部 116dp 滚动留白
- 小组件 2.0：配色绑定 App 外观（`MealSettings` 深浅/强调色/自定义色 → `WarmGlassColors.withAppearance` 派生 `WidgetPalette`），1dp 细边圆角卡 + 强调色「换一个」按钮；推荐改用 `pickDishForMeal` 四因子引擎；外观/收藏/菜单变更时 VM 调 `DishWidget().updateAll` 自动刷新
- 应用图标：黑底白碗+骰子+筷子（绿底 Android 默认图标已替换为 `mipmap-*/ic_launcher_dish*.png`，自适应图标 `mipmap-anydpi-v26/ic_launcher_dish*.xml` + `drawable/ic_launcher_dish_bg.xml`，Manifest 已指向新资源；旧 `ic_launcher*` 资源保留未引用）
- 懂我抽签引擎（新建 `data/DishPickEngine.kt`）：喜爱×新鲜感(按吃饭记录条数)×场合×本顿否决、四档逐层放宽 + 人话理由；每顿 3 次换菜额度 + 三出口（就吃这个/自己点一道/这顿不吃了，`ui/HandPickDishDialog.kt`）；新增永久不吃（`permanent_blocked_ids_json`），旧防重复开关改为冷却降权

## 开发约定

- 只修改本次任务涉及的最小文件集，不要推倒重写或修改无关页面。
- 新增独立功能尽量新建单独 `.kt` 文件，避免主文件膨胀。
- 修改后保持 0 编译错误，不要为了测试反复截图死循环。

## UI 文件拆分

- `ui/WhatToEatApp.kt`（237 行）：主入口 Scaffold / 背景玻璃容器、页面与模式路由、底部导航栏挂载、音效 / 震动 / 摇一摇副作用。
- `ui/HomeDrawScreen.kt`（1396 行）：抽签首页、吃什么 / 喝什么切换、筛选行、结果卡片、盲盒三连抽、快捷操作与饮品首页。
- `ui/MenuManageScreen.kt`（399 行）：菜单管理列表、搜索、菜品 / 饮品增删改、恢复默认菜单、菜单导入 / 导出 JSON。
- `ui/PkAndHistoryScreens.kt`（772 行）：二选一 PK 页面、历史记录列表与饮食统计卡片。
- `ui/AppDialogs.kt`（1016 行）：精细筛选、忌口 / 排除 / 屏蔽、菜品编辑、偏好设置、菜单导入导出等通用弹窗与抽屉。
- `ui/AppPreviews.kt`（237 行）：全部 `@Preview` 预览函数与预览数据辅助函数。
- `ui/SettingsScreen.kt`（新建）：设置页，外观四项 + 抽签与反馈开关；入口是首页顶栏齿轮。
- `ui/theme/GlassTheme.kt`（新建）：六套强调色调色板 + `LocalGlassTheme`，换色只在这里改。
- `ui/LiquidGlassShader.kt`（新建）：API 33+ 的 AGSL 凸面透镜与青-品色散，低版本返回 null 走纯 Compose 降级。
- 协作方式
- 本项目由 dsh 与 MiniMax 在同一工作区轮流接力开发（不会同时改文件）。
- 每次接手先读本文件和本次任务指定的源码文件，只做最小必要修改，不要顺手重构无关模块。
- 每完成一个独立改动后，顺手更新本文件中对应的 1 行记录，方便下一位搭档接手。
