# 0.7.11-export /27 验证记录

版本 `0.7.11-export`，versionCode 27，永久包名 `io.github.dian_sen.bandspoof`。本版基于已实测正常的 0.7.10，仅修复表盘资源导出可靠性与失败恢复，不改变伪装机型、下载、试用、资格及授权逻辑。全部结果均为本地离线工程验证；没有新增 Android/LSPosed 真机或线上业务验证。

## 产物

- APK：`MiFitness-BandSpoof-0.7.11-export.apk`，13,623,229 字节。
- SHA-256：`f78104f1ac5176e92258acdbc1e5a7cc3e4d0a0f319817460b555ceab8b31c18`。
- 沿用既有发行证书；APK v2/v3 签名、单签名者、ZIP 与全部 ELF 16 KiB 对齐检查通过。
- Manifest：`io.github.dian_sen.bandspoof` / 27 / `0.7.11-export`，minSdk 26、targetSdk 29、compileSdk 37。
- Modern libxposed API 102：入口 `io.github.dian_sen.bandspoof.CatalogHook`，`minApiVersion=102`、`targetApiVersion=102`、`staticScope=true`，作用域 `com.mi.health`；未内嵌框架 API 类。
- 四 ABI（arm64-v8a、armeabi-v7a、x86、x86_64）齐备；新增 `PendingExports`、`ScopedResourceCleanup`、`ResourceCleanupHooks`、`PrepareResourceIdentity` 等类均在实际 DEX 中核验。

## 本轮实际验证

| 验证 | 结果 | 边界 |
| --- | --- | --- |
| Gradle Wrapper 9.4.1 / JDK 21 / AGP 9.2.1 | `:app:testDebugUnitTest :app:assembleDebug` 成功；41 组 / 295 项 JVM 单测，失败、错误、跳过均为 0 | 主机 JVM 与 APK 构建 |
| 资源导出与清理专项 | 112 项 JUnit 全部通过，0 失败 | 真实 `DownloadOnlyResources`、`DownloadedResourceExport`、`DownloadedResourceStore`、`ScopedResourceCleanup`、`PendingExports`、`ReactDownloadObserver`；Android/MediaStore/RNFS 为故障注入桩 |
| 文件身份 | 每次以 `os.stat(..., follow_symlinks=False)` 取 `st_dev:st_ino`，不缓存 | 测试专用替身；生产要求真实 NIO `fileKey`，缺失即保留 |
| 原生合同与 18 项保护 | 3 组协议合同 + 1 组歧义 fixture，163 场景 / 8,631 断言通过 | 目标类为验证 fixture |
| 机型请求 | 782 场景，61,515 条断言通过 | 以 0.7.9 为基线，运行本版生产代码及完整 COMMON 3.62 五个模块，网络和平台接口由测试桩提供 |
| 历史诊断对照 | 6,978 条断言通过 | 重新对比 0.7.8 与 0.7.9，仅验证当时的只读诊断变化 |

各套件覆盖范围有重叠，数字分别列出。0.7.10 的自适配矩阵、旧目录、请求、资产与完整输出数据见[历史验证记录](VERIFICATION-0.7.10.md)。本版对照 0.7.10 的生产源码，仅改动 DownloadOnlyGuard、DownloadOnlyResources、DownloadedResourceExport、ScopedResourceCleanup，新增 PendingExports。机型选择、请求、试用及授权代码保持一致。

## 修复内容与失败边界

- **归档和清理分开判断**。下载状态与字节数符合预期后，当前有效回调会尝试固定文件并排队。即使同一路径复用或身份信息缺失使清理无法进行，仍可尝试复制。过期、重复回调会被拒绝。队列满、无法打开文件或私有写入失败时，模块停止清理。此时可能还没有可恢复的私有副本。
- **同一路径重复下载**。前一次未清理时，新一轮仍可保存新内容。发生路径冲突时保留原件。
- **缓存命中**。没有本次下载事件时，只有原解压成功、目标目录有效且 ZIP 身份复查通过，才尝试复制。此路径无权删除缓存。
- **恢复条件**。私有归档通过校验后先尝试创建待处理标记，再导出到公共目录。公共导出失败时保留私有副本。标记有效且副本可读时，下次小米运动健康进程启用保护后，每次最多尝试补导出 16 份。补导出不重发下载或试用请求，也不删除原应用缓存。
- **用户删除文件后**。正常发布并清除待处理标记后，单纯重启不会从旧归档补回用户删除的公共文件。恢复仅接受专用目录内带有效标记且文件名、长度和 SHA-256 均通过核验的副本。标记写入失败时无法保证恢复，标记清除失败时下次会重新检查公共目录。
- **短暂存储故障**。Android 10 及以上的 MediaStore 插入返回空值时，最多尝试 3 次（含首次），每次插入前检查同名条目及内容。发生异常则结束当次导出，具备有效标记的副本可在下次启动时重试。已有同名文件内容不一致或查询结果不唯一时不会覆盖。
- **清理条件**。必须确认原下载回调已交付、公共文件读回与发布核验成功、原解压成功，并通过精确路径或准备消息唯一关联到本次阻断的资源。删除前复核 ZIP 清单、文件身份和内容。只对本次新建且确认归属的对象执行清理，保留历史对象、私有归档与公共文件。
- **文件身份**。目录创建时间退化为修改时间时，允许在非内容比较中识别同一目录。仍需有效且匹配的文件标识，清理前还会核对文件长度和内容摘要。

未改动：来源/目标机型替换规则、`isTrial` 原值与类型、付费与试用资格、did、license/sign、真实设备身份、原始响应与错误码、18 项安装保护、未知 `cc62…` 脚本的拒绝策略。未伪造安装成功或服务端成功码。

## 复现

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
python validation\cleanup80\run_cleanup80.py --java-home <JDK21> --junit <junit-4.13.2.jar> --hamcrest <hamcrest-core-1.3.jar>
python validation\native-adaptive\run_native_adaptive.py --java-home <JDK21>
~~~

在 Windows 上使用纯 ASCII 项目路径。若测试环境无法读取 NIO 文件标识，为 Gradle 指定 `-Dcleanup80.python` 与 `-Dcleanup80.statScript`，后者指向仓库的 `validation/cleanup80/host_file_identity.py`。生产代码无法确认身份时保留原件。机型和历史对照的输入说明见 [model80](validation/model80/README.md) 和 [common79](validation/common79/README.md)。归档排除了私钥、原始日志、完整厂商脚本和构建缓存。

## 验证边界

- 尚未在 Android / LSPosed 实机测试。文件提供程序、存储权限及事件顺序需要在目标手机核对。
- 服务端 `-8` 的业务原因未在本轮改变；本版不声称已解决。
- 删除采用 Java 路径 API，从最后一次身份核验到 unlink 之间没有原子句柄操作。清理仅限小米运动健康自身的应用外部目录，且需该目录内的并发写入者才能干扰；测试覆盖了替换、并发新增和身份变化，但不能证明系统调用级的原子性。
- 多文件删除不是文件系统事务；删除中途遇到 I/O 错误会停止后续删除，保留已验证的导出与私有副本，不声称可回滚已删除项。
- 本条记录形成于源码推送和发布前的构建验收阶段；当时未创建 tag 或发布 Release。当前公开状态见 [发布状态](docs/PUBLICATION_STATUS.md)，发布不扩大本报告的验证边界。

## 附录：真机核对要点

1. 覆盖安装同包同证 APK，确认版本 0.7.11 / 27；启用模块、作用域 `com.mi.health`，保存配置后强制停止并重开。
2. 使用已有资格获取表盘，再试一次同一路径下载或缓存解压。查看 `Download/MiFitness-DownloadOnly/` 中按内容摘要命名的文件。`resource export closed-readback-published` 表示已核验公共副本，相同内容可复用已有文件。
3. 若出现 `EXPORT81 private copy retained pending=true`，恢复存储条件并重启目标应用，检查 `EXPORT81 pending copy recovered`。若为 `pending=false`、`resource queue full`、`resource snapshot unavailable` 或 `resource retention unavailable`，保留原下载和应用数据，不依赖重启自动恢复。
4. `resource cleanup generation=… verified=true` 记录该次清理通过。精确路径和准备消息均可关联，只有后一条路径会输出 `CLEANUP80 prepare matched`。缓存命中、历史对象和无法确认归属的对象应保留。
5. 如仍失败，提供脱敏日志片段（PID、时间、上述标签与返回码）；不需要提供 did、license、原始 payload 或账号信息。
