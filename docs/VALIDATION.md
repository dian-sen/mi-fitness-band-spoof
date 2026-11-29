# 验证说明

## 0.7.7-adaptive 当前验证

- applicationId/namespace 永久为 io.github.dian_sen.bandspoof；versionCode 23；minSdk 26；targetSdk 29；compileSdk 37；Modern libxposed API 102。
- 本版将版本号总开关改为实际能力探测。原生安装保护仍要求唯一、完整的 18 项契约并全部注册提交；可选原生读取、RN/YRN 和 asset 入口分别检测。未知版本号本身不拒绝；无法确认的结构保持原应用行为。
- 本次运行结果、准确计数、签名与归档校验以仓库根目录 [0.7.7 验证报告](../VERIFICATION-0.7.7.md) 为准。下面的 0.7.6/0.7.5 数字均是历史证据，不是本版测试计数。
- 3.59.1/3.59.2/3.61.0 的成功反馈来自用户对先前版本的实测；本版验证仅离线，未操作手机或执行目标应用线上业务；本版发布已获用户授权，实际状态以[发布记录](PUBLISHING.md)链接的 GitHub 与既有 LSPosed 分发 Release 页面为准。发布不等于设备实测，不保证任意未来版本兼容。

## 0.7.6-owner-package 历史验证

- applicationId/namespace: io.github.dian_sen.bandspoof；versionCode 22；minSdk 26；targetSdk 29；compileSdk 37。
- 0.7.6 当时只迁移包身份，既有 Hook 实现沿用用户确认成功的 0.7.5；该次旧包到新包是独立安装，设置不自动迁移。0.7.7 与 0.7.6 保持同包同证。
- 使用 JDK 21、Gradle Wrapper 9.4.1 与 Android SDK 37 执行 :app:testDebugUnitTest :app:assembleDebug --console=plain，45/45 Gradle tasks 成功；JVM 测试 30 组/223 项，失败、错误、跳过均为 0。
- 发行 APK 经既有证书签名，SHA-256 为 4bf29ed4f92356d7433ad38f8afe04c9e45b2c6c054ff5d53437fd886a83f9d8；v2/v3 签名有效，16 KiB 对齐检查通过。APK/源码归档校验见仓库根目录 [0.7.6 验证报告](../VERIFICATION-0.7.6.md)。
- 新包具有 Modern libxposed API 102 元数据，作用域为 com.mi.health；没有 Legacy API93 元数据或内嵌框架 API。
- 本版没有再次在 Android 设备上安装或运行；不把旧包的用户反馈表述为新包实测。发布、LSPosed 自动申请与目录收录状态按 [发布记录](PUBLISHING.md) 分别核验。

## 用户确认

2026-11-28，测试用户确认0.7.5在3.61.0适配成功；此前3.59.1/3.59.2目录、试用和下载成功反馈保留。测试背景是手环9Pro伪装手环10。

这是用户反馈，不是本次整理新增的独立实机验证，也不代表全部设备、区域、账号、框架、热更新或表盘格式。本次没有再次操作手机，没有给服务端-8定义下结论。

## 0.7.5 历史构建时独立检查

| 检查 | 结果 |
| --- | --- |
| Gradle/JVM | 30组/222项，失败、错误、跳过均0 |
| 三DIAL与3.61.0 COMMON | 198项Java管线检查 |
| 目录验证 | 7命令exit0；894场景/19357检查 |
| 完整脚本 | 每份20路由/23调用，正逆变换逐字节一致，7缓存键 |
| 原COMMON/category | 138次factory，15次真实分类调用 |
| 独立Axios/CryptoJS | 4组合92目录调用；8次metadata不被新层覆盖 |
| 资产/文件旧路径 | JVM模拟51场景/473检查；默认7输出与0.7.4相同 |
| 稳定性 | 前后13份生产文件SHA一致 |
| APK | Modern102，5DEX/4507COUI类，4ABI ZIP/ELF16KiB，v2/v3有效 |

覆盖原Promise/error/对象身份、描述符、冻结/null原型、getter0、桥异常、诊断预算、禁用/同型、未知SHA、锚点漂移等。Proxy trap可能执行，不保证恶意代理无副作用。

Android/RN及传输依赖明确模拟；真实Axios/CryptoJS审计的适配器也离线。旧0.7.2/0.7.4大矩阵未在每版全部重跑。

## 0.7.5 历史公开整理

整理后的重新构建和资产回归结果见[公开整理补充验证](RELEASE_VERIFICATION.md)。

以下描述仅指 0.7.5 当时的公开整理：生产实现、资源、构建参数和JVM测试与其成功基线逐字节一致，APK原样复用。0.7.6 已迁移包名、增加包身份断言并重新构建签名，当前验证以本文首节为准。公开文档增加用户确认，原[构建报告](../VERIFICATION-0.7.5.md)的runtime=false保留构建时含义。完整测试程序保留；机器路径、原始日志和大量厂商反编译原文以公共摘要代替。资产验证入口改为可配置JDK，属于测试工具移植。
