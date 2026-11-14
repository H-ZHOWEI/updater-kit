# 更新日志

## v1.0.0（2026-11-14）

首个可复用版本，能力提炼自「哔哩听 BiliListen」v1.3 → v1.20 的实战迭代。

### 新增
- `UpdaterKit` 门面：`init()` / `autoCheck()` / `checkManually()` / `openDownloadPage()` / `progress`
- `Config` 配置：owner / repo / appName / assetSuffix / assetKeyword / useMirrors / extraCheckUrls / autoCheckOnResume / respectSkipVersion
- 版本检查：GitHub Releases API + 3 个国内镜像轮换 + 独立 8s/10s 短超时客户端 + JSON 合法性校验
- 三态检查结果 `CheckResult`：`Latest` / `Available` / `Failed`，手动检查能区分「已是最新」与「网络失败」
- 下载：独立 120s 长超时客户端、原始地址 + 3 镜像、每地址重试 2 次、64KB 流式写入、进度 StateFlow、大小校验
- 安装：`REQUEST_INSTALL_PACKAGES` + FileProvider（authority 自动拼包名）+ Android 8+ 未知来源权限引导
- 弹窗：发现新版本 / 更新说明 / 进度条 / 失败后变「重试 + 浏览器下载」
- 「跳过此版本」：只对当前版本生效，新版本发布自动重新提醒
- 自动检查策略：每次 onResume 检查、同进程同版本只弹一次、失败静默且不写冷却
- 附带 `sample/` 接入示例、预编译 AAR、Maven 仓库目录、README 与操作指引

### 修复（相对参考实现的旧做法）
- 修复「启动时从不自动提示更新」：检查从 onCreate 改到 onResume + decorView.post
- 修复「网络失败被误报为已是最新」：返回值改为三态
- 修复「下载进度走完但校验不过」：新增大小校验与半截文件清理
