# 0.7.5-dialcatalog 验证记录

> 本文为发布前构建记录，末尾false指构建时独立实机验证范围。2026-11-28用户随后确认3.61.0适配成功；公共整理保留原计数与证据边界，最新反馈见[验证说明](docs/VALIDATION.md)。原219文件完整保留的陈述针对研发交付ZIP；公共源码整理另移除了原始执行证据与大段厂商反编译资料。

日期：2026-11-28。功能改动：仅对 3.61.0 / 361000 增加 DIAL 目录参数同步与独立市场缓存 namespace；不是已确认恢复的实机结果。

## 本轮实际执行

| 项目 | 结果 |
|---|---|
| Gradle | :app:testDebugUnitTest :app:assembleDebug --console=plain 实际构建成功；最终单测 XML 与签名 APK 已独立读回 |
| JVM 单元测试 | 30 组 / 222 项；失败、错误、跳过均为 0 |
| 完整原文 Java / 管线 | 三份完整 DIAL + 3.61.0 COMMON；198 项检查通过，含实际 BundleFilePatcher 的默认/false/true 构造路径 |
| Portable 验证 | 7 条命令全部 exit 0；4 个生成完整脚本 node --check 通过 |
| 目录行为回归 | 894 场景 / 19357 检查；其中 741 基础场景、138 次完整 COMMON factory 调用、15 次真实 category caller 执行 |
| 完整脚本范围 | 三份 DIAL 各 20 路由 / 23 调用；独立整文件正向重建和逆变换逐字节一致；7 个市场缓存键表达式隔离 |
| 原 COMMON 加密边界 | 每个目录导出分别经过完整原始和 production-patched COMMON1243；stringify/encryptParameters 前已是目标克隆，其他字段及原鉴权路径保留 |
| 独立 Axios/CryptoJS 审计 | 使用真实 Axios 1.8.4、原 COMMON factory 与 CryptoJS：4 组合共 92 次目录调用，均在加密前变为 TARGET；另验证 8 次 installed-metadata 调用不被新层覆盖 |
| 资产/文件加载器旧路径 | 桌面 JVM 51 场景 / 473 检查，失败 0；默认构造路径的全部 7 个派生输出 SHA 与 0.7.4 相同 |
| 源码稳定性 | portable 验证前后 13 个生产文件 SHA 不变；旧版入口默认 false，实际版本门控准确匹配 V361 |

完整真实 API factory 与其原 local regenerator、COMMON1243 factory/interceptor、各 DIAL 的真实 category caller 均执行。覆盖原请求 Promise/error/对象身份、字段描述符、冻结/null-proto、普通 getter 0、桥缺失/拒绝、64 条诊断预算后继续替换、同机型/禁用/未知 SHA/锚点漂移/8MiB 拒绝、真实 did/feed 组成及 ownership 缓存不变。代理 descriptor/prototype/ownKeys trap 可能执行任意代码，catch 不能保证对恶意 Proxy 无副作用。

Portable 测试中的 Android I/O、RN/网络桥、case conversion、nonce/auth service 和 crypto/transport 依赖是明确替身；独立 Axios/CryptoJS 组合另执行原加密实现，但适配器仍离线。两者都不是 Android/Hermes/LSPosed、账户权益或服务端验证。旧 0.7.2 和 0.7.4 的整套大矩阵本轮没有全部重跑，不把历史计数作为新增结果。单测会重跑已有 JVM 测试。

## APK 与源码交付

- 包名 io.github.mifitness.bandspoof；版本 0.7.5-dialcatalog / 21；minSdk26、targetSdk29。
- Modern API/service102，CatalogHook 入口与 com.mi.health 作用域；无 Legacy 入口、无内嵌框架 API。
- 5 个 DEX，4507 个 COUI 类定义；两新增类、协议标记及实际测试过的完整目录 helper 模板均在最终 DEX 中。
- 4 ABI 原生库未压缩；ZIP 数据偏移 16 KiB 对齐；ELF PT_LOAD 对齐均至少 16 KiB。
- 升级签名证书 SHA-256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f；v2/v3 与 zipalign 检查通过；不包含签名私钥。
- APK 13577974 字节，SHA-256：8b97e9b80605c9449d7c22d6c1db5aa57219a26f4d775c6f239b8a537308e289。
- 保留全部 219 份 0.7.4 源码归档文件；已知老版 model/COMMON/安装保护/试用与下载同步等实现逐字节保留。新增层只由 3.61.0 版本门控启用。

首次开发回归发现过两处测试断言错误：测试自身 await 读取 Promise.then，以及 queryHuamiFaceDetail 原包装本就构造对象。修正测试基线和身份断言后完整重跑通过，没有为使测试通过修改生产行为。最终 aggregate、生产 SHA 与 command exit code 一并归档。

## 实机边界和复测

用户已明确确认此前模块在 3.59.1 / 3.59.2 的实际功能正常，本版尊重该成功基线；本轮没有再在这些版本做设备回归。最新 20:55 日志只证明下载调用 TARGET/FALSE、TARGET/TRUE、TARGET/FALSE 后均返回原 -8，不证明内部目录已切换，也没有可靠 -8 服务端定义。新层修复的是独立目录边界，真实目录 ID 与下载目标不一致仅为待验证解释。

CATPATCH75 APPLIED 只证明字符串生成；CATTRACE75 的 SOURCE→TARGET 才表示该目录调用点发生改写。它仍不单独证明服务端结果、界面刷新、下载落盘或手环兼容。未知脚本仍不放宽 SHA。未安装手机、未访问真实账户/服务器、未购买或更改权益、未验证 BLE/表盘安装。

请覆盖安装并重启目标进程，不降级、不清数据；先确认内部市场首页/分类/排行是否切换，再测试一款免费和一款账户已有资格的试用表盘。如失败，保留从冷启动开始的完整 LSPosed 日志和准确操作时间。设备名继续显示真实设备不作为目录失败的单独判据。

crossModelDownloadFixed、androidRuntimeVerified、serverReasonVerified、marketCatalogOnDeviceVerified、legacy359RuntimeRetested 均为 false。
