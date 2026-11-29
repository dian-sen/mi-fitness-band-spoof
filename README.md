# 表盘商店机型选择

小米运动健康的 Modern LSPosed 模块：选择表盘市场机型，保存下载的原始表盘资源，并阻断向设备安装这些资源。

**当前版本：0.7.7-adaptive / versionCode 23，tag `23-0.7.7-adaptive`；发布流程已获用户授权。** 实际上传与公开状态以 [GitHub Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases)和[既有 LSPosed 分发 Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases)页面为准。0.7.6-owner-package 已实际发布并成功收录于 LSPosed 官网；本次沿用既有收录，无需重新申请。当前构建与验证证据见 [VERIFICATION-0.7.7.md](VERIFICATION-0.7.7.md)和[验证说明](docs/VALIDATION.md)。

[English](README.en.md) · [安装操作](docs/USAGE.md) · [适配版本](docs/COMPATIBILITY.md) · [构建](docs/BUILDING.md) · [更新记录](CHANGELOG.md) · [发行与 LSPosed](docs/PUBLISHING.md)

[已发布版本 APK 与完整源码](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [项目仓库](https://github.com/dian-sen/mi-fitness-band-spoof) · [反馈问题](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

发布授权不等于远端发布已经完成。此前用户确认 3.59.1、3.59.2 的目录、试用与下载正常，并于 2026-11-28 确认 3.61.0 适配成功；这些是既有版本反馈，**不等于本次 0.7.7 已完成实机验证**。本版验证仅离线，未操作手机或执行目标应用线上业务；发布操作与设备验证分别记录。

## 功能和环境

- 来源与目标不同：在已核验的目录、详情及交互下载入口同步目标机型。
- 来源与目标相同：仅下载模式，保持真实机型目录。
- 下载原文件经验证后优先导出到 Download/MiFitness-DownloadOnly；全部 18 项保护注册并提交后才开启伪装。
- 保留 paid/trial 资格、did、license/sign、原授权及服务端成功/失败结果，不全局修改真实设备身份。
- 83 条机型预设；其中固件档案补充的 56 条明确标注表盘能力未确认，不代表全部实测。

| 项目 | 范围与判定 |
| --- | --- |
| 目标应用 | com.mi.health，主进程 |
| 已有验证基线 | 3.59.1 / 359001；3.59.2 / 359002；3.61.0 / 361000，详见适配表 |
| 运行时适配 | 版本名/码用于诊断；按实际原生签名和脚本能力指纹核验 |
| 框架 | 实现 Modern libxposed API 102 及官方远程配置能力的框架 |
| Android | 文件保留路径要求 Android 8.1 / API 27 或更新；APK minSdk 26 |
| 永久模块包名 | io.github.dian_sen.bandspoof |

Legacy-only API 93 框架不能加载本版。未知或失配的应用版本名/码本身不再禁用整个模块，也不构成兼容承诺：原生能力必须匹配完整签名；未知脚本必须通过顶层有效 Metro 注册集合、全局模块 ID 唯一性、数值 ID/依赖的 canonical/safe integer 检查、已审阅外层 runtime envelope，以及相关完整 factory/id/deps 的逐字节指纹、精确锚点和原子组。未知外层或不确定语法保留原 loader，生产入口没有短锚点回退。缺失、歧义或不完整的能力独立降级，保留对应原应用行为；必要保护不齐时不开启伪装。已知精确版本对 3.59.1/359001、3.59.2/359002 保持旧 DIAL catalog=false 行为，其他版本（含 unknown）按脚本自身检测。跨型 DIAL 的下载保护与基础缓存必须整体成功；同型可保留保护并独立观察。新增未知 SHA 模板为三份 COMMON 与四份 DIAL，能力覆盖各不相同；3.59.1 COMMON 仅保留 LEGACY_COMMON 全文 SHA 旧路径，不在新增模板/七份矩阵中。详见[适配范围](docs/COMPATIBILITY.md)和[架构](docs/ARCHITECTURE.md)。

## 快速使用

1. 安装与已核验交付物或公开 Release 对应的 APK，在框架中启用模块，作用域选择小米运动健康。
2. 打开模块并等待框架连接；多个框架存在时选择实际使用的一个。
3. 来源选择真实机型，目标选择商店机型；只下载当前机型资源时设为相同。
4. 保存并等待远程提交成功，然后强制停止、重开小米运动健康。
5. 进入内部表盘市场，使用账户原有免费、已购或试用资格获取资源。

设备页继续显示真实设备名称是正常现象。某一能力跳过不表示所有能力都不可用，界面显示“已启用”也不证明 Hook 或业务已命中。跨机型资源可下载不代表它能安装到真实设备。完整操作及恢复见[指南](docs/USAGE.md)。

## 包名与构建

0.7.6 将应用 ID 从 io.github.mifitness.bandspoof 更改为 io.github.dian_sen.bandspoof；新旧包是独立安装，不自动继承设置。**0.7.7 及后续版本永久沿用新包名**，与 0.7.6 同包升级仍需签名匹配。详见[迁移说明](docs/OWNER-PACKAGE-MIGRATION.md)和[适配计划](docs/ADAPTATION_PLAN.md)。

仓库提供完整 Android 实现、资源、Wrapper、JVM 测试和离线验证程序。带旧版本号的报告保留各自研发时的历史含义，不批量改写为本版结论。使用 JDK 21、Android SDK 37 和 Gradle 9.4.1：

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

本版实际执行的命令、测试数、构建结果及 APK 校验以 [VERIFICATION-0.7.7.md](VERIFICATION-0.7.7.md)为准，不沿用旧版通过数。普通构建不需要厂商 APK；额外全文基线回归需要调用者自备精确 SHA 的脚本。既有发行 APK 使用原发行证书；自行 debug 构建通常不能覆盖它。源码不含私钥、凭据或本机 SDK 配置。

项目尚未选定统一源码许可证。公开可读不表示已选择某个开源许可证；第三方组件声明见[许可说明](THIRD_PARTY_NOTICES.md)，设备目录出处见[资料来源](docs/RESEARCH.md)。
