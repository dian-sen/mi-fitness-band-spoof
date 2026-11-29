# 表盘商店机型选择

小米运动健康的 Modern LSPosed 模块：选择表盘市场机型，保存下载的原始表盘资源，并阻断向设备安装这些资源。

**当前版本：0.7.5-dialcatalog / versionCode 21。** 2026-11-28，测试用户确认 3.61.0 适配成功；此前已确认 3.59.1、3.59.2 的目录、试用与下载正常。用户反馈与构建时离线证据分别记录在[验证说明](docs/VALIDATION.md)。

[English](README.en.md) · [安装操作](docs/USAGE.md) · [适配版本](docs/COMPATIBILITY.md) · [构建](docs/BUILDING.md) · [更新记录](CHANGELOG.md) · [发行与LSPosed](docs/PUBLISHING.md)

[下载最新版 APK 与完整源码](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [项目仓库](https://github.com/dian-sen/mi-fitness-band-spoof) · [反馈问题](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

LSPosed [人工申诉 #2845](https://github.com/Xposed-Modules-Repo/submission/issues/2845)已提交，正在等待官方审核，尚未收录。GitHub Release 已可下载；详见[发布状态](docs/PUBLICATION_STATUS.md)。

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
| 模块包名 | io.github.mifitness.bandspoof |

Legacy-only API93 框架不能加载本版。未知版本、版本名/版本码不匹配或未知脚本 SHA 不会猜测适配。

## 快速使用

1. 安装发行 APK，在框架中启用模块，作用域选择小米运动健康。
2. 打开模块并等待框架连接；多个框架存在时选择实际使用的一个。
3. 来源选择真实机型，目标选择商店机型；只下载当前机型资源时设为相同。
4. 保存并等待远程提交成功，然后强制停止、重开小米运动健康。
5. 进入内部表盘市场，使用账户原有免费、已购或试用资格获取资源。

设备页继续显示真实设备名称是正常现象。跨机型资源可下载不代表它能安装到真实设备。完整操作及恢复见[指南](docs/USAGE.md)。

## 0.7.5 与源码

设备页预览和 RN 内部市场走不同请求链。0.7.5 仅对 3.61.0 增加 DIAL 明文目录边界，覆盖 20 条读取路由、23 个调用点，并隔离 7 个市场缓存键；旧版路径保留。详见[架构](docs/ARCHITECTURE.md)和[适配计划](docs/ADAPTATION_PLAN.md)。

仓库提供完整 Android 实现、资源、Wrapper、JVM 测试和离线验证程序。公开整理保持生产实现与已成功的 APK 不变，补齐文档并清理机器路径、原始日志和大量厂商反编译资料。带旧版本号的文档是研发历史，当前状态以本页为准。

使用 JDK21、Android SDK37 和 Gradle9.4.1：

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

30 组 / 222 项 JVM 单测通过。普通构建不需要厂商 APK，额外全文验证需要调用者自备精确 SHA 的脚本。发行 APK 沿用既有升级证书；自行 debug 构建通常不能覆盖它。源码不含私钥、凭据或本机 SDK 配置。

项目尚未选定统一源码许可证。公开可读不表示已选择某个开源许可证；第三方组件声明见[许可说明](THIRD_PARTY_NOTICES.md)，设备目录出处见[资料来源](docs/RESEARCH.md)。
