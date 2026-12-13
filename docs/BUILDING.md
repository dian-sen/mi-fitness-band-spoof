# 构建与开发

当前源码版本为 **0.7.11-export /27**，永久包名 `io.github.dian_sen.bandspoof`。上次 /26 构建记录见 [VERIFICATION-0.7.10.md](../VERIFICATION-0.7.10.md)。/27 构建和测试以本分支新生成的验证记录为准。在 Windows 上请使用纯 ASCII 项目路径。清理测试读取真实文件身份；Windows 的 NIO fileKey 不可用时，需通过 `-Dcleanup80.python=<绝对 Python 路径>` 和 `-Dcleanup80.statScript=<项目绝对路径>/validation/cleanup80/host_file_identity.py` 向 Gradle 传入测试专用的主机身份查询工具，属性会转交测试 JVM。生产实现没有这种测试替身，身份不明时保留原件。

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

0.7.8 的检查应先独立核验 3.62.0/362000 的新 vxu/M 原生 packet 完整契约、18 项保护及回滚，并对不同的 3.62.0 COMMON 单独审计；DIAL 与已审阅在线原文同字节不能代替 COMMON 证据。还应分别覆盖未知/失配应用版本对、原生完整签名的缺失与歧义、脚本指纹的缺失与歧义、能力独立降级、18 项保护的完整提交与失败回滚，以及精确历史组合 3.59.1/359001、3.59.2/359002 的旧目录行为。未知 SHA 还需检查相关完整 Metro factory/id/deps、顶层有效注册集合、全局模块 ID 唯一性、数值 ID/依赖的 canonical/safe integer 边界、已审阅外层 runtime envelope、指令序言保留、隐藏/重复注册与不确定语法拒绝；生产入口不能退回短锚点。跨型 DIAL 的下载保护和基础缓存须整体成功，同型与 COMMON 的独立观察器、可选组失败后的已保护字节及最终无变化时原 loader 也应单独验证。注册成功、脚本生成和真实业务成功是不同证据层级，不能互相替代。当前执行范围和实际结果以 [验证说明](VALIDATION.md)及本版核验记录为准，不把历史测试数量写成本版结果。

下列保留的全文 runner 需要自备[兼容表](COMPATIBILITY.md)中对应精确 SHA 的原文、Python 3、JDK 21 和 Node。它们用于既有基线回归，不自动证明未知脚本或所有热更新均兼容；原验证环境曾使用 Node 24。命令中替换本机路径：

~~~text
python validation/run_catalog75.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> <builtin361000-common> --java-home <JDK21> --node <node>
python validation/run_request74.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> --java-home <JDK21> --node <node>
python validation/asset72/run_asset72.py <builtin361000-common> <builtin361000-dial> --java-home <JDK21>
python validation/run_legacy77.py --baseline <0.7.6-source-tree> --java-home <JDK21> <original-bundle> [<more-original-bundles> ...]
~~~

继承自 0.7.7 的七份真实原文矩阵是三份 COMMON（3.59.2 builtin、已取得在线版、3.61.0 builtin）与四份 DIAL；各能力覆盖见[兼容表](COMPATIBILITY.md#当前脚本模板的实际覆盖)。3.59.1 COMMON 仅保留 LEGACY_COMMON 精确全文 SHA 旧路径，不是新增未知 SHA 模板，也不在这七份矩阵内。3.62.0 COMMON 有独立结构计划与真实模块执行验证，结果见本版核验记录；它没有加入原七份旧模板矩阵。

生成全文、class 及临时缓存留在 validation 子目录 build 中，不提交。旧 tools/build-sdk-debug.ps1 及 UI 自动化脚本仅供历史追溯，不用于当前 Modern/COUI 构建或新设置页。

## 发行签名与发布

0.7.11 的源码更新已获用户授权；本轮不创建 tag、Release 或新的 LSPosed 分发资源。既有 0.7.7 项目与 LSPosed Release 保留。签名产物信息见 [本版验证记录](../VERIFICATION-0.7.11.md)。

永久包名自 0.7.6 起为 io.github.dian_sen.bandspoof。同包覆盖升级仍须证书匹配；本轮 APK 已核验原发行证书、版本、v2/v3 与 16 KiB 对齐，不把 CI 自签名 APK 当作覆盖升级资源。

私钥不随源码。自行/CI debug 构建通常使用不同证书，不能覆盖发行 APK，也不宣称二进制逐字节可复现。CI 只构建测试，不自动签发既有证书的发行资源。
