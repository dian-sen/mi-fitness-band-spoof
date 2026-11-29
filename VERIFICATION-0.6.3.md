# 0.6.3 验证记录

记录日期：2026-11-23。范围：**源码、离线测试、构建与 APK 静态检查**，不是目标设备或服务端通过报告。

## 包身份与同证书升级

| 项目 | 结果 |
|---|---|
| applicationId | `io.github.mifitness.bandspoof` |
| versionName / versionCode | `0.6.3 / 9` |
| min / target / compile SDK | `26 / 29 / 37` |
| 最终测试 APK 大小 | `13,557,693` 字节 |
| APK SHA-256 | `c40c6a6358d385cef80dec3c91e1189dce3a322759416a7da1da658193fa9f60` |
| 证书 SHA-256 | `13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f` |
| 签名方案 | v2 / v3 验证通过；一位签名者，与旧交付证书一致 |
| ZIP/native page alignment | `zipalign -c -P 16 4` 通过 |

本版是 debug 升级测试包，不分发私钥。初次检查脚本误按旧 SDK 的 `Signer #1` 输出前缀匹配证书；SDK37 实际输出 `V3.0 Signer`。没有换钥或重签：修正为证书 SHA-256 字段匹配后，指纹、对齐与清单检查均通过。

## 构建与单元测试

执行项目 Wrapper 的 `:app:testDebugUnitTest :app:assembleDebug`。Windows 本地使用 JBR21、SDK37、Gradle9.4.1。环境内 Google 仓库 TLS 不稳定，使用外部本地 init-script 镜像；项目仓库和交付源码未改成私人镜像，机器路径配置不入源码包。

结果：**BUILD SUCCESSFUL；18 suites / 115 tests / 0 failures / 0 errors / 0 skipped**。

覆盖包括：同机型策略、四类 Native 读取模型参数、Modern 调度时修改实参/保留原异常、提交失败隔离、远端原子快照缺键/错类型/空白 token、文件保留/路径边界/FD 所有权/回滚和既有脚本白名单等。FrameworkBridge 的一个 unnecessary `!!` 提示、Android 的 deprecated versionCode 使用及 SDK 目录重复定位提示不阻塞构建；没有为消除提示而改动已冻结的核心源码或删除 SDK。

## 真实脚本与离线表达式

在独立的新验证目录运行编译后的真实 Java 变换器和文件管线；没有覆盖旧 0.6.2 证据。

- 4 份完整 dial：已捕获在线版、3.59.1 builtin、3.59.2 builtin、3.61.0 builtin。
- 检查完整原始 SHA、5 个独特锚点、异型组合缓存、禁用/未知输入原样、最终输出 SHA 缓存名和原始输入不被改写。
- 同型仍启用仅下载，实际生成下载保护文件；不插入机型缓存变换。3.61.0 common 在同型策略下保持原样。
- 使用完整 3.61.0 common 验证 22 条读取白名单及原有 wrapper/加密位置；未知 main-plugin/RN-sdk 保持原样。
- **14 份完整 JS 输出 `node --check` 通过**。
- **169 项 generated-expression VM 矩阵通过**：22 条白名单，新 3 条仅 GET；原参数与购买/试用资格/license/sign 路径保留。

矩阵是自写的离线表达式用例，不是 RN 应用、HTTP、账户权益或真实服务器集成验证。

## 真实 API102 与配置审阅

依赖固定为真实 `io.github.libxposed:api:102.0.0`（compileOnly）和官方 service102.0.0。入口继承实际 XposedModule；ModernHookEngine 使用实际 hook/Chain 接口、PASSTHROUGH 及显式修改后的参数数组。现代元数据是 minApi102 / targetApi102 / staticScope。

独立审阅对远端配置与本地 mirror 混用问题 F1 做了补核：UI 与入口都只解析同一原子远端 Map；缺键、错类型、无效原始 token 不能被本地草稿补成已启用。合法同型保持 `enabled=true / spoofModel=false`。确认写入失败后不信任 SDK 乐观缓存。F1 在冻结源码中**代码级关闭**；7 个相关文件的最终指纹匹配。

独立审阅没有执行本项目的 Gradle、实际框架或设备测试；115 项回归由主会话执行，不能伪称为第二次独立运行。

## 最终 APK / 源码检查

最终结构化静态报告随交付附上。检查得到 5 份 DEX、4,507 个真实 COUI class definitions；打包的 Xposed API class definitions 为 0，Legacy Xposed 类型引用为 0。入口确实继承官方 XposedModule，三份 Modern 元数据匹配，官方 service 已打包；无 Legacy 入口/元数据、无 INTERNET 权限。原生库 16 KiB 对齐、组件 Apache 许可与 7 份核心冻结指纹均通过。这里统计的是实际 class definitions，而不是把外部 API 引用字符串误算为自带框架。

源码过滤额外排除了本地 `.validation` 原始脚本和编译缓存；它们仍保留在本机，不随交付分发。旧 `tools` 采样/SDK-only 辅助脚本仅作历史资料，不充当本版 Modern/Compose 的构建或实机证明。

旧版 0.6.2 源码与 APK 不覆盖；原始机型资产保留。源码压缩包保留 Wrapper、测试、第三方声明和本说明，排除 build/cache、local.properties、私钥及目标 APK。

## 尚未验证

- 真实 Modern API102 框架发现、绑定、远端 RPC 与目标加载。
- Android Os/fstat、MediaStore、原始下载缓存和 BLE 行为。
- 目标在线目录/详情、报错消失、试用按钮、试用/购买资格及返回响应。
- 真实 COUI 渲染、旋转、操作反馈和手环上的安装边界。

本版仅修补已核实的读取/配置代码路径，不制造试用资格或服务器成功。具体升级和复测顺序见 [中文指南](<README.zh-CN.md>)。若仍有原报错，请保留失败截图、精确版本对、来源/目标机型及同次启动日志；不要提供账号令牌或 license/sign 内容。
