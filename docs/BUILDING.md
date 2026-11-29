# 构建与开发

当前源码版本为 **0.7.7-adaptive / versionCode 23**，applicationId/namespace 保持 `io.github.dian_sen.bandspoof`。当前构建、测试、签名及产物检查结果统一见 [VERIFICATION-0.7.7.md](../VERIFICATION-0.7.7.md)；下列命令是复现入口，不表示它们已经在本轮执行或通过。

| 工具/依赖 | 版本 |
| --- | --- |
| JDK | 21，Java 源/目标 17 |
| Gradle Wrapper | 9.4.1 |
| Android Gradle Plugin | 9.2.1 |
| Compose compiler plugin | 2.4.10 |
| Android SDK | compileSdk 37；Build Tools 37.0.0 |
| COUI KMP | 2.1.0 |
| libxposed API/service | 102.0.0，API 为 compileOnly |

设置 JAVA_HOME，安装 SDK 并用 ANDROID_HOME 或本地 local.properties 配置路径；不要提交机器配置。首次构建需要下载 Wrapper/Maven 依赖。

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

Linux/macOS 使用 chmod +x gradlew 后运行 ./gradlew 及相同参数。输出 app/build/outputs/apk/debug/app-debug.apk；报告 app/build/reports/tests/testDebugUnitTest/。普通构建/JVM 单测不需要厂商 APK。

## 适配回归与全文验证

0.7.7 的检查应分别覆盖未知/失配应用版本对、原生完整签名的缺失与歧义、脚本指纹的缺失与歧义、能力独立降级、18 项保护的完整提交与失败回滚，以及精确历史组合 3.59.1/359001、3.59.2/359002 的旧目录行为。未知 SHA 还需检查相关完整 Metro factory/id/deps、顶层有效注册集合、全局模块 ID 唯一性、数值 ID/依赖的 canonical/safe integer 边界、已审阅外层 runtime envelope、指令序言保留、隐藏/重复注册与不确定语法拒绝；生产入口不能退回短锚点。跨型 DIAL 的下载保护和基础缓存须整体成功，同型与 COMMON 的独立观察器、可选组失败后的已保护字节及最终无变化时原 loader 也应单独验证。注册成功、脚本生成和真实业务成功是不同证据层级，不能互相替代。当前执行范围和实际结果以 [验证说明](VALIDATION.md)及本版核验记录为准，不把历史测试数量写成本版结果。

下列保留的全文 runner 需要自备[兼容表](COMPATIBILITY.md)中对应精确 SHA 的原文、Python 3、JDK 21 和 Node。它们用于既有基线回归，不自动证明未知脚本或所有热更新均兼容；原验证环境曾使用 Node 24。命令中替换本机路径：

~~~text
python validation/run_catalog75.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> <builtin361000-common> --java-home <JDK21> --node <node>
python validation/run_request74.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> --java-home <JDK21> --node <node>
python validation/asset72/run_asset72.py <builtin361000-common> <builtin361000-dial> --java-home <JDK21>
python validation/run_legacy77.py --baseline <0.7.6-source-tree> --java-home <JDK21> <original-bundle> [<more-original-bundles> ...]
~~~

当前重新审阅的七份真实原文矩阵是三份 COMMON（3.59.2 builtin、已取得在线版、3.61.0 builtin）与四份 DIAL；各能力覆盖见[兼容表](COMPATIBILITY.md#当前脚本模板的实际覆盖)。3.59.1 COMMON 仅保留 LEGACY_COMMON 精确全文 SHA 旧路径，没有重新审阅完整 fixture，不是新增未知 SHA 模板，也不在这七份矩阵内。矩阵范围不是执行通过数，实际结果仅以本版核验记录为准。

生成全文、class 及临时缓存留在 validation 子目录 build 中，不提交。旧 tools/build-sdk-debug.ps1 及 UI 自动化脚本仅供历史追溯，不用于当前 Modern/COUI 构建或新设置页。

## 发行签名与发布

0.7.6 已实际发布并成功收录于 LSPosed 官网；用户已授权发布 0.7.7-adaptive /23，tag 为 `23-0.7.7-adaptive`，沿用既有分发仓库，无需重新申请收录。实际远端状态以[发布说明](PUBLISHING.md)链接的 GitHub 与 LSPosed 分发 Release 页面为准，不能仅凭授权或本地产物认定已发布。

0.7.5 旧包 APK 保留在历史发行页；它与当前包不能覆盖升级。0.7.7 沿用 0.7.6 的包名；同包覆盖安装仍要求签名匹配。既有发行 APK 使用原发行证书，本版实际产物是否沿用及其 SHA-256、签名 v2/v3、16 KiB 对齐检查结果须查本版核验记录，不从旧版结论推定。

私钥不随源码。自行/CI debug 构建通常使用不同证书，不能覆盖发行 APK，也不宣称二进制逐字节可复现。CI 只构建测试，不自动签发既有证书的发行资源。
