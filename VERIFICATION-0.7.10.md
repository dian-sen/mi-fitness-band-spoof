# 0.7.10-download-cleanup /26 验证记录

本版由 0.7.9-362-chain 基线修复通用下载请求的机型同步，增加成功导出后的本次资源清理。永久包名 io.github.dian_sen.bandspoof，目标 com.mi.health 主进程，Modern libxposed API 102。此记录是本轮实际本地验证，未执行 Android/LSPosed 设备安装、目标应用在线业务或外部发布。

## 产物

- APK：MiFitness-BandSpoof-0.7.10-download-cleanup.apk，13,623,229 字节。
- SHA-256：fb756c1141bc96bfcf0ab88daff3712d4df7b6e55794d92dfb679cc2cd3c2103。
- 与原发行版相同证书；APK v2/v3 签名校验、ZIP 和全部 ELF 16 KiB 对齐通过。
- Manifest/构建元数据为 /26；入口 CatalogHook，scope=com.mi.health，Modern API 102；未打包 libxposed API 或旧 XposedBridge 框架类。
- 四 ABI：arm64-v8a、armeabi-v7a、x86、x86_64。新模型、预安装身份、解压观察和清理类均已在实际 DEX 中核验。

## 实际验证

| 验证 | 本轮结果 | 证据边界 |
| --- | --- | --- |
| Gradle Wrapper 9.4.1 / JDK21 / AGP9.2.1 | testDebugUnitTest + assembleDebug 成功；40 组、291 项单测，0失败/错误/跳过 | 主机 JVM 与 APK 构建 |
| COMMON362 通用模型修复 | 782 个完整真实模块 VM 场景，61,515 条断言（Java 53 + VM 61,462） | 实际 1243/1244/1245/1247/2631 模块、真实转换/五参加密/响应链，平台和网络为离线替身；四组跨型/同型配置 |
| 资源清理专项 | 93 项 JUnit，0失败；14 个真实生产类参与 | Android/MediaStore/RNFS 平台边界为故障注入桩；10,736 次 fresh os.stat 身份查询；非真机 |
| 原生合同与保护 | 3 组协议合同 + 1 歧义 fixture；163 场景 /8,631 断言 | 18 项注册事务与失败回滚、原结果和回调；目标类为验证 fixture |
| 自适配矩阵 | 342 场景 /4,259 Java断言；123输出/108独立语法检查；68严格语义断言，0失败 | 未知/漂移/歧义与旧结构降级 |
| 旧目录 | Java198检查；Node894场景/19,357检查 | 原始脚本模块离线执行 |
| 旧请求 | 9条命令全部退出0 | 既有请求路由和保护 |
| 旧资产 | 53场景/498检查，0失败 | 原loader/可选观察/不可用降级 |
| 旧完整输出 | 28组合与0.7.9基线逐字节相等 | 旧已支持样本；新COMMON362行为由模型专项单独核验 |
| 独立源码审阅 | PASS，0开放发现 | 静态审阅，不代替运行验证 |

上述测试覆盖有交集，不能将数量相加声称总独立用例数。模型专项的45个输入已重新按哈希绑定到最终源码；清理、原生、构建和旧回归输入也逐一核对，构建副本与交付源码一致。

## 保真与删除边界

模型改写仅发生在已审完整COMMON362五模块合同、精确 paid download 路径、Watch host、GET/POST、原 own enumerable model=来源和原布尔 isTrial 的组合。data 优先于 params 保持原实现，只有顶层 model 可变为配置目标。did、headers/auth、paid/trial、license/sign、原加密函数、真实响应与异常保持；同型/关闭/未知输入保持基线。不能据此承诺服务器 -8 已消失。

清理要求同一 RNFS 操作的成功和原回调交付、精确 CommonBridge.unzip 压缩包/目标目录出生快照、原 Boolean.TRUE 送达且原方法正常返回、导出关闭后读回、发布后唯一 IS_PENDING=0 行查询与再次内容读回。之后必须由精确 blocked bin 或精确预安装包中的 did/face/bytes 唯一关联到当前下载代际，单 BIN 与 ZIP 清单/哈希一致，再删除本次新 ZIP 和本次新解压目录。预存文件继续持有保护租约，后续 RNFS.unlink 仍被阻止。

导出失败、原回调抛错、未知/缺失/重复事件、文件身份不可验证、同路径代际冲突、并发新增或替换、符号链接、内容/清单不符、队列或关闭状态均不能授权清理。只处理精确记录集合，不按日期或文件名扫描整个 WatchFace。若删除阶段遇到系统 I/O 错误，停止后续删除并保留公开与私有已验证副本；不宣称多文件删除具有文件系统事务回滚能力。

## 构建环境与复现

C盘空间不足的初次运行未作为成功证据。工作区迁移至E盘后补齐175个遗漏文件，321个已有文件哈希一致；原文件保留。Windows Android插件拒绝中文项目路径，因此最终从哈希一致的ASCII路径副本构建。最终build-run与apk-verification记录成功命令和输入哈希。

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug -Dcleanup80.python=<Python绝对路径> -Dcleanup80.statScript=<ASCII项目路径>/validation/cleanup80/host_file_identity.py --console=plain
~~~

Windows测试专用HostFileIdentity每次用os.stat(no-follow)取得st_dev/st_ino，不按路径或时间猜身份；Android生产默认要求真实NIO fileKey，缺失则保留。签名私钥、厂商APK、完整厂商脚本和原始用户日志均不包含于源码包。源码包含Gradle Wrapper、实现、测试和离线runner。额外原文回归需要自备匹配报告SHA的样本。

## 真机待确认

详细行号、11次跨型和2次同型对照及复测步骤见 [LOG-DIAGNOSIS80.md](LOG-DIAGNOSIS80.md)。本轮没有新设备执行证据；服务端 -8 的唯一业务原因、实际清理事件是否全部到达及手机文件系统身份支持，需安装此APK后按该步骤确认。未推送仓库或发布Release。
