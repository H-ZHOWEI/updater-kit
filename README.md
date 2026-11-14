# UpdaterKit · Android 应用内更新

一行依赖 + 三行代码，给你的 Android App 加上「每次打开自动检查新版本 → 弹窗提示 → 应用内下载 → 拉起安装」的完整闭环。
版本清单直接来自 **GitHub Releases**，不需要服务器、不需要后端接口。

> 这套实现是从「哔哩听 BiliListen」v1.3 → v1.20 的真实迭代里提炼的，把踩过的坑（启动不弹窗、静默失败、CDN 下载失败、安装失败）全部固化成了默认行为。

## 特性

| 能力 | 说明 |
| --- | --- |
| 每次打开都检查 | `onResume` 触发，有新版本直接弹窗；**没有 12 小时冷却**，检查失败也不写冷却时间戳 |
| 多镜像兜底 | 直连 `api.github.com` 失败自动轮换 `ghproxy.net` / `gh-proxy.com` / `gh.api.99988866.xyz` |
| 短超时检查 | 独立客户端 8s 连接 / 10s 读取，启动瞬间网络没就绪也不会把弹窗卡没 |
| 区分失败与最新 | 手动检查失败会说「检查更新失败：网络连接失败」，不会骗你说「已是最新」 |
| 长超时下载 | 独立客户端读超时 120s，8MB 安装包在弱网下不会被 30s 截断 |
| 镜像 + 重试 | 原始地址 → 3 个镜像，每个重试 2 次，任一成功即返回 |
| 大小校验 | 下载完成校验 `>1KB` 且长度等于 Release 里的 size，不符删掉重试 |
| 记住跳过 | 「跳过此版本」只对当前版本生效，新版本发布自动重新提醒 |
| 免配置安装 | 库自带 `REQUEST_INSTALL_PACKAGES` 权限与 FileProvider（authority 自动拼 `应用包名`） |
| 中文错误 | 所有失败都给中文原因 + 重试 / 浏览器下载兜底，不弹英文异常 |

## 30 秒接入

**1）把 `updater/` 目录复制到你的项目根目录下**（与 `app/` 同级）

**2）`settings.gradle.kts` 加一行**

```kotlin
include(":updater")
```

**3）`app/build.gradle.kts` 加一行**

```kotlin
dependencies {
    implementation(project(":updater"))
}
```

**4）`Application.onCreate()` 初始化**

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        UpdaterKit.init(
            UpdaterKit.Config(
                owner = "你的GitHub用户名",
                repo = "你的仓库名",
                appName = "YourAppName"
            )
        )
    }
}
```

**5）首页 Activity 的 `onResume()` 里检查**

```kotlin
override fun onResume() {
    super.onResume()
    UpdaterKit.autoCheck(this)   // 库内部已做防抖、窗口就绪、同版本进程内只弹一次
}
```

**6）想给它一个入口（「关于」页 / 设置页按钮）**

```kotlin
UpdaterKit.checkManually(this)      // 手动检查：无论有无新版都会给 Toast 反馈
UpdaterKit.openDownloadPage(this)   // 浏览器打开 Releases 页（下载失败兜底）
```

就这 6 步，剩下的接入都在库内部完成。

## 其他引入方式

### A. 预编译 AAR（不想把源码放进仓库）

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(files("libs/updater-kit-1.0.0.aar"))
}
```

AAR 在仓库 `dist/updater-kit-1.0.0.aar`，也可以从 [Releases](https://github.com/H-ZHOWEI/updater-kit/releases/latest) 下载。

### B. Maven 坐标（真正的一行依赖）

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://raw.githubusercontent.com/H-ZHOWEI/updater-kit/main/maven-repo") }
    }
}
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("com.updaterkit:updater-kit:1.0.0")
}
```

> 国内网络访问 `raw.githubusercontent.com` 可能不稳。**推荐方式 1（源码模块）**，不依赖任何网络仓库，永远能编。

### C. 本仓库自带示例

`sample/` 是一个可直接运行的接入示例：

```bash
./gradlew :sample:assembleDebug
```

## API 速查

```kotlin
// 初始化（Application 里调用一次）
UpdaterKit.init(UpdaterKit.Config(
    owner = "H-ZHOWEI",          // GitHub 用户名/组织
    repo = "BiliListen",         // 仓库名
    appName = "BiliListen",      // 展示名 + UA + 安装包文件名前缀
    assetSuffix = ".apk",        // Release 里资产的扩展名
    assetKeyword = "",           // 多个资产时按关键词筛选（如 "arm64"）
    useMirrors = true,           // 国内镜像兜底，默认开
    extraCheckUrls = emptyList(),// 自定义版本清单地址（高级用法，见下）
    autoCheckOnResume = true,    // 关掉可临时停用自动检查
    respectSkipVersion = true    // 是否尊重「跳过此版本」
))

UpdaterKit.autoCheck(activity)      // 每次 onResume 调用
UpdaterKit.checkManually(activity)  // 手动检查（必给反馈）
UpdaterKit.currentVersion(context)  // "1.20"
UpdaterKit.downloadPage(context)    // Releases 页面 URL
UpdaterKit.openDownloadPage(context)
UpdaterKit.versionCompare("1.10", "1.9")  // > 0，版本号按数字分段比较
UpdaterKit.progress                 // StateFlow<Float>，0f..1f，-1f 失败（自定义 UI 用）
```

### 自定义版本清单（不用 GitHub Releases）

`extraCheckUrls` 传入你自己的 JSON 地址，结构按 GitHub Release 兼容即可（`tag_name` / `body` / `assets[].name / browser_download_url / size`）：

```kotlin
UpdaterKit.Config(
    owner = "", repo = "",
    extraCheckUrls = listOf("https://your.domain.com/app/version.json")
)
```

此时不会拼 GitHub API 地址，镜像兜底也自动跳过。

## 对 Release 的要求

库只认这两样东西，发版时注意：

1. **tag 用版本号**：`v1.20` 或 `1.20`（前缀 `v` 会自动去掉）
2. **资产名必须是 ASCII**：例如 `BiliListen-v1.20-release.apk`。中文文件名会被 GitHub API 转义，容易出现「查得到版本、找不到安装包」
3. Release 正文（body）就是弹窗里的更新说明，建议从 `CHANGELOG.md` 对应段落粘贴

## 为什么这么写（别改，除非你知道后果）

| 现象 | 曾经的错法 | 现在的做法 |
| --- | --- | --- |
| 打开 App 从不提示更新 | 检查放在 `onCreate`，对话框被窗口吞掉；还加了 12h 冷却 | 放在 `onResume` + `decorView.post`，且**绝不写冷却时间戳** |
| 手动点才有弹窗 | 启动时网络没就绪，请求卡在 30s 读超时 | 检查用独立的 8s/10s 短超时客户端，失败立刻换镜像重试 |
| 明明网络坏了却说「已是最新」 | `check()` 返回 `null` 被当成「无更新」 | 返回 `CheckResult` 三态，手动检查失败给失败原因 |
| 进度走完但装不上 | `DefaultDataSource` 不带 Referer 之类的业务耦合；下载未校验 | 下载大小校验 + FileProvider + `ACTION_MANAGE_UNKNOWN_APP_SOURCES` |
| 每次都弹同一个版本 | 「跳过」没落地 | SharedPreferences 记 `skipped_version`，仅对该版本生效 |

## 目录结构

```
updater-kit/
├── updater/                    # 库源码（复制这个目录即可接入）
│   └── src/main/
│       ├── java/com/updaterkit/
│       │   ├── UpdaterKit.kt   # 门面：init / autoCheck / checkManually
│       │   ├── UpdateCore.kt   # 检查、下载、安装内核
│       │   ├── UpdateDialog.kt # 更新弹窗（系统 AlertDialog，不挑主题）
│       │   └── UpdateStore.kt  # 「跳过此版本」本地记录
│       ├── res/layout/updaterkit_dialog_update.xml
│       ├── res/xml/updaterkit_paths.xml       # FileProvider 路径
│       └── AndroidManifest.xml                # 权限 + FileProvider（自动合并）
├── sample/                     # 接入示例 App
├── dist/                       # 预编译产物（AAR / 示例 APK）
├── maven-repo/                 # Maven 仓库目录（供坐标引入）
├── README.md
├── 操作指引.md                  # 从零上手：接入 + 发版 + 验证 + 排错
└── CHANGELOG.md
```

## 构建

```bash
# 库（产物 updater/build/outputs/aar/updater-release.aar）
./gradlew :updater:assembleRelease

# 示例 App
./gradlew :sample:assembleDebug
```

环境：AGP 9.4.0 / Gradle 9.6 / Kotlin 2.2（AGP 9 内置 Kotlin）/ compileSdk 37 / minSdk 24 / JVM target 17。

## 版本记录

见 [CHANGELOG.md](CHANGELOG.md)。当前 **v1.0.0**。

## 许可

MIT
