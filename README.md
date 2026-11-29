# 表盘商店机型选择

小米运动健康的 Modern LSPosed 模块：选择表盘市场机型，保存下载的原始表盘资源，并阻断向设备安装这些资源。

**当前版本：0.7.6-owner-package / versionCode 22。** 2026-11-28，测试用户确认 3.61.0 适配成功；此前已确认 3.59.1、3.59.2 的目录、试用与下载正常。用户反馈与构建时离线证据分别记录在[验证说明](docs/VALIDATION.md)。

[English](README.en.md) · [安装操作](docs/USAGE.md) · [适配版本](docs/COMPATIBILITY.md) · [构建](docs/BUILDING.md) · [更新记录](CHANGELOG.md) · [发行与LSPosed](docs/PUBLISHING.md)

[下载最新版 APK 与完整源码](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [项目仓库](https://github.com/dian-sen/mi-fitness-band-spoof) · [反馈问题](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

GitHub 项目仓库与 Release 正按新包名更新；LSPosed 将以 dian-sen 身份新建自动审核申请。申请、发行仓库邀请与目录收录是不同阶段，最终状态见[发布说明](docs/PUBLISHING.md)。

## 功能和环境

- 来源与目标不同：在限定目录、详情及交互下载入口同步目标机型。
- 来源与目标相同：仅下载模式，保持真实机型目录。
- 下载原文件经验证后优先导出到 Download/MiFitness-DownloadOnly；启用伪装前先完成全部 18 项保护注册。
- 保留购买与试用资格、授权、签名和服务端原始成功/失败结果。
- 83 条机型预设；其中固件档案补充的 56 条明确标注表盘能力未确认，不代表全部实测。

| 项目 | 支持范围 |
| --- | --- |
| 目标应用 | com.mi.health，主进程 |
| 精确版本 | 3.59.1 / 359001；3.59.2 / 359002；3.61.0 / 361000 |
| 框架 | 实现 Modern libxposed API 102 及官方远程配置能力的框架 |
| Android | 文件保留路径要求 Android 8.1 / API27 或更新；APK minSdk26 |
| 模块包名 | io.github.dian_sen.bandspoof |

Legacy-only API93 框架不能加载本版。未知版本、版本名/版本码不匹配或未知脚本 SHA 不会猜测适配。

## 快速使用

1. 安装发行 APK，在框架中启用模块，作用域选择小米运动健康。
2. 打开模块并等待框架连接；多个框架存在时选择实际使用的一个。
3. 来源选择真实机型，目标选择商店机型；只下载当前机型资源时设为相同。
4. 保存并等待远程提交成功，然后强制停止、重开小米运动健康。
5. 进入内部表盘市场，使用账户原有免费、已购或试用资格获取资源。

设备页继续显示真实设备名称是正常现象。跨机型资源可下载不代表它能安装到真实设备。完整操作及恢复见[指南](docs/USAGE.md)。

## 0.7.6 包名迁移

0.7.6 为满足 LSPosed 自动命名空间校验，将应用 ID 从 io.github.mifitness.bandspoof 更改为 io.github.dian_sen.bandspoof；包名不同，因此这是独立安装，不会覆盖旧版或自动继承设置。机型选择、试用/下载和安装保护实现沿用已成功的 0.7.5。详见[迁移说明](docs/OWNER-PACKAGE-MIGRATION.md)、[架构](docs/ARCHITECTURE.md)和[适配计划](docs/ADAPTATION_PLAN.md)。

仓库提供完整 Android 实现、资源、Wrapper、JVM 测试和离线验证程序。0.7.5 公共整理清理了机器路径、原始日志和厂商反编译资料；0.7.6 在保留其生产 Hook 行为的基础上迁移 applicationId。带旧版本号的文档是研发历史，当前状态以本页为准。

使用 JDK21、Android SDK37 和 Gradle9.4.1：

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

30 组 / 223 项 JVM 单测通过，失败、错误、跳过均为 0。普通构建不需要厂商 APK，额外全文验证需要调用者自备精确 SHA 的脚本。发行 APK 沿用既有升级证书；自行 debug 构建通常不能覆盖它。源码不含私钥、凭据或本机 SDK 配置。

项目尚未选定统一源码许可证。公开可读不表示已选择某个开源许可证；第三方组件声明见[许可说明](THIRD_PARTY_NOTICES.md)，设备目录出处见[资料来源](docs/RESEARCH.md)。
