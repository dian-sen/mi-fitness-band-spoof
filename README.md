# 表盘商店机型选择

**0.7.11-export / versionCode 27** 改进同一路径重复下载、缓存解压和公共目录写入失败时的导出行为。只有在导出、解压和资源归属都核验成功后，模块才会清理本次新建的缓存。详见[本版验证记录与真机复测步骤](VERIFICATION-0.7.11.md)。

这是小米运动健康的 Modern LSPosed 模块：选择表盘市场机型，保存下载的原始表盘资源，并阻断向设备安装这些资源。永久包名为 `io.github.dian_sen.bandspoof`。

[English](README.en.md) · [中文资料入口](README.zh-CN.md) · [安装操作](docs/USAGE.md) · [适配版本](docs/COMPATIBILITY.md) · [构建](docs/BUILDING.md) · [更新记录](CHANGELOG.md) · [发行与 LSPosed](docs/PUBLISHING.md)

[已发布版本 APK 与完整源码](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [项目仓库](https://github.com/dian-sen/mi-fitness-band-spoof) · [反馈问题](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

0.7.11 /27 已通过[项目 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/27-0.7.11-export)和现有[LSPosed 分发 Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/27-0.7.11-export)公开。项目 Release 提供完整源码、验证和校验附件；分发 Release 提供同一签名 APK 与 `SHA256SUMS.txt`。官方目录页面最近仍显示 0.7.7，目录同步独立于仓库发布。

## 导出与恢复

- 下载的原始文件保存在 `Download/MiFitness-DownloadOnly/`。相同内容可复用已验证的公共文件。没有新下载事件的缓存 ZIP 在原应用成功解压并复核文件身份后尝试补导出。
- 公共导出失败时，若私有副本和待处理标记都已保存，下次启动小米运动健康可重试。恢复只读取待处理副本，每次最多尝试 16 份，不触发新的下载或试用。
- 队列已满或私有归档失败时，模块保留原件，此时可能没有可重试副本。排查前请保留应用数据。

## 0.7.10 的机型同步与历史日志

- 通用 model 同步：在已审 COMMON 3.62 的原始 `data ?? params` 选择之后、转换和原加密之前，对精确 paid 下载接口中满足条件的顶层 `model=SOURCE` 同步为配置的 TARGET。规则使用来源/目标配置，不特判 band11；仅接受原布尔 `isTrial`，其值与类型保持不变。未知结构仍保留原路径。
- 现有日志中，跨型 PID14500 的详情请求已为 TARGET，但 11 次 paid 下载请求仍为 SOURCE（trial TRUE 8 次、FALSE 3 次），全部返回 `code=-8`、无 result/downloadInfo。同型 PID17758 的 TRUE/FALSE 各一次为 `code=0` 且有 downloadInfo，随后文件 HTTP 200、`DeviceContactImpl.call` 被安装保护阻断。这不能解释为那两次网络下载失败，也不能证明 model 是 `-8` 的唯一原因。
- 未知 `cc62fd56…` 脚本继续按完整能力检查拒绝；未扩大白名单或降低指纹、原生完整契约和全部 18 项保护要求。
- 清理仅限本次新建 zip 和新建解压目录：必须成功导出并关闭写入流、读回核对长度与摘要，确认公共发布状态（MediaStore `IS_PENDING=0` 并复查），原解压成功且资源能精确唯一关联，才能删除。历史、并发、失败或不确定对象保留；公共导出和已核验私有备份保留。详见[清理条件与复测](LOG-DIAGNOSIS80.md#成功导出后的清理条件)。

paid/trial 资格、原授权、license/sign 签名、did、真实设备身份、原始响应和错误码均保持；安装保护不伪造安装成功。公开文档仅记录脱敏结论和日志行号，原始私日志、原始 payload、厂商完整脚本及凭据不放入源码包。

## 功能和环境

- 来源与目标不同：在已核验的目录、详情及交互下载入口同步目标机型。
- 来源与目标相同：仅下载模式，保持真实机型目录；诊断分类优先显示 SOURCE，不能据此认定同步失败。
- 原始资源经核验后优先导出至 `Download/MiFitness-DownloadOnly`；全部 18 项保护注册并提交后才开启伪装。
- 83 条机型预设，其中固件档案补充的 56 条明确标注表盘能力未确认，不代表全部实测。

| 项目 | 范围与判定 |
| --- | --- |
| 目标应用 | `com.mi.health`，主进程 |
| 历史验证基线 | 3.59.1 / 359001、3.59.2 / 359002、3.61.0 / 361000，见[适配表](docs/COMPATIBILITY.md) |
| 本轮修复目标 | 3.62.0 / 362000 的已审链路；离线工程验证，不代表本版上机通过 |
| 运行时适配 | 版本名/码用于诊断；按实际原生签名和脚本能力指纹核验 |
| 框架 | Modern libxposed API 102 及官方远程配置；Legacy-only API 93 不支持 |
| Android | 文件保留路径要求 Android 8.1 / API 27 或更新；APK minSdk 26 |
| 永久模块包名 | `io.github.dian_sen.bandspoof` |

未知或失配的版本名/码本身不禁用整个模块，也不构成兼容承诺。原生能力须匹配完整唯一签名；未知脚本须通过顶层有效 Metro 注册集合、全局模块 ID 唯一性、canonical/safe integer ID 与依赖、已审外层 runtime envelope、相关完整 factory/id/deps 指纹、精确锚点和原子组检查。未知外层或不确定语法保留原 loader，生产入口无短锚点回退。缺失、歧义或不完整的能力独立降级，必要保护不齐时不开启伪装。

已知精确版本对 3.59.1/359001、3.59.2/359002 保持旧 DIAL catalog=false 行为，其他组合按脚本自身检测。跨型 DIAL 下载保护与基础缓存须整体成功；同型可保留保护并独立观察。继承自 0.7.7 的未知 SHA 模板为三份 COMMON 与四份 DIAL，覆盖各不相同；3.59.1 COMMON 仅保留 LEGACY_COMMON 全文 SHA 旧路径，不在新增七份矩阵中。详见[适配范围](docs/COMPATIBILITY.md)和[架构](docs/ARCHITECTURE.md)。

## 快速使用

1. 安装已经核验版本、包名与证书的本地 APK 或已发布 APK，在框架中启用模块，作用域选择小米运动健康。/27 构建与签名 APK 检查已确认通过，证据见本版验证记录；安装时仍须核对实际产物，不能混用旧 APK。
2. 打开模块并等待框架连接；多个框架存在时选择实际使用的一个。
3. 来源选择真实机型，目标选择商店机型；只下载当前机型资源时设为相同。
4. 保存并等待远程提交成功，然后强制停止、重开小米运动健康。
5. 从内部表盘市场获取已有资格的表盘，按[真机核对要点](VERIFICATION-0.7.11.md#附录真机核对要点)核对公共文件及缓存。

设备页保留真实设备名称是正常现象。界面“已启用”、Hook 注册或单项日志命中不证明业务成功；跨型资源可下载也不代表适合安装到真实设备。完整操作与恢复见[操作指南](docs/USAGE.md)。

## 验证与构建

| 检查 | 本轮已确认结果 |
| --- | --- |
| 通用 model 同步 | 782 个场景、61,515 条断言通过（0.7.10 起未改动） |
| 资源导出与清理专项 | 112 项通过 |
| 原生能力与保护 | 163 个场景、8,631 条断言通过 |
| Gradle JVM 单测 | 41 组共 295 项，失败、错误、跳过均为 0 |
| 构建、签名 APK 检查 | **PASS**（本轮最新确认）；精确命令和产物证据见 [VERIFICATION-0.7.11.md](VERIFICATION-0.7.11.md) |
| 本版 Android/LSPosed 真机及服务端 | **无新增验证** |

[本轮验证报告](VERIFICATION-0.7.11.md)记录签名、校验值和已知限制。旧版自适配及全文回归数据保留在[0.7.10 验证记录](VERIFICATION-0.7.10.md)。

使用 JDK 21、Android SDK 37 和仓库内 Gradle 9.4.1 Wrapper：

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

普通构建不需要厂商 APK。额外全文回归需自备精确 SHA 的脚本。Windows 测试专用的文件身份参数见[构建说明](docs/BUILDING.md)。源码不含私钥、本机 SDK 配置或原始私日志。

0.7.6 将 applicationId 从 `io.github.mifitness.bandspoof` 改为永久的 `io.github.dian_sen.bandspoof`；新旧包独立安装，设置不自动迁移。同包升级仍须证书匹配，自行 debug 构建通常不能覆盖已有发行 APK。见[迁移说明](docs/OWNER-PACKAGE-MIGRATION.md)和[构建说明](docs/BUILDING.md)。

项目尚未选定统一源码许可证。公开可读不表示已选择某个开源许可证；第三方声明见[许可说明](THIRD_PARTY_NOTICES.md)，设备目录出处见[资料来源](docs/RESEARCH.md)。
