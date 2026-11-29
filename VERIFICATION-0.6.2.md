# 0.6.2 仅下载版：验证记录

日期：2026-11-22（Asia/Shanghai）。本记录仅描述本次源码、构建产物和静态验证，不将历史 0.6.0 实机目录实验当作本版本结果。

## 目标与适用范围

- 保留 COUI 2.1.0 设置界面，并将“启用机型伪装”与“仅下载资源、不安装到手环”的保护绑定。
- 严格接受 `com.mi.health` 的以下版本名/版本号组合：`3.59.1/359001`、`3.59.2/359002`、`3.61.0/361000`；不接受名字、版本号互相不匹配或未知版本。
- 3.61.0 使用用户提供的 APK 做只读差分：154153769 字节，SHA-256 `0a741c885939d264aeaa2f0fd3f412f381211eb08e43f8b585e35280777bc68a`。
- 模块包名、LSPosed 作用域和配置键保持不变。APK 的 minSdk=26、targetSdk=29；带纳秒 FD 校验的保护模式要求 Android 8.1/API27+，以及可共享配置的 LSPosed API93+。

## 构建与 JVM 测试

使用项目 Wrapper、JBR21、Android SDK37 和本机只影响下载路由的 Google Maven init-script；工程中仍保留官方仓库。

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --offline --init-script ..\downloads\coui-2.1.0\local-google-mirror.init.gradle --console=plain
```

最后一次构建 `BUILD SUCCESSFUL in 38s`。14 个测试组，共 **84 个用例，0 失败、0 错误、0 跳过**：

| 测试组 | 用例数 |
|---|---:|
| ConfigContractTest | 2 |
| DownloadedResourceSourceTest | 9 |
| DownloadedResourceStoreTest | 11 |
| FaceEditContextTest | 6 |
| DownloadOnlyJsPatcherTest | 14 |
| HookRegistrationTest | 4 |
| JsBundlePatcherTest | 4 |
| ModelPolicyTest | 4 |
| ObservedPromiseTest | 5 |
| OpenedFileOwnershipTest | 4 |
| ResourceStagingTest | 7 |
| SettingsValuesTest | 4 |
| SourceFingerprintTest | 5 |
| WatchFaceDownloadPathsTest | 5 |

这些测试覆盖路径边界、原字节保留、缓存删除/重命名、同路径新文件、变更检测、引用计数、独立 FD 所有权、关闭错误/并发/重复关闭、开启验证器 Error、Promise 原样转发、版本映射和嵌套编辑上下文。它们运行在 JVM，**不是 Android Os/MediaStore 或 Xposed 回调的运行期测试**。

## React 脚本静态验证

- 原在线 dial、3.59.1/3.59.2 内置 dial、3.61.0 内置 dial，共四套经过完整 SHA 校验的脚本；每套五处唯一、非重叠的变更点。
- 两条下载管线在已有 HTTP 成功及本地文件检查之后提前完成，仅下载分支不进入预安装、安装、解压后安装或“安装成功”状态更新。
- 单独完成事件有仅下载标记，避免走原安装成功清理；原下载请求、model、试用、license/sign、HTTP 非成功和文件错误分支不改写。
- 3.61.0 common 的实际 Axios 参数语义、四版 dial 和完整文件缓存管线均经过独立重建及字节比较；9 份完整产物通过 Node `--check`。
- 92 个目录请求情境来自自写参数模型，不是实际 React Native 应用、后端接口或购买流程运行。完整厂商脚本和原始 APK 不包含在可分享源码包里。

## 原生保护与资源生命周期

- 所有必要方法、字段、回调及资源观察接口先完整预检；18 项注册包括传输守卫、资源观察、缓存保护、两个精确编辑上下文，不是“18 个安装入口”。注册失败回滚且不启用目录伪装。
- 普通表盘文件仅拒绝 type1/subtype0；准备包仅拒绝 type4/id4；channel101 原始数据按目标版本的完整 protobuf 解析器判断，解析失败时拒绝而不是发送。
- 3.59.x 使用 `oyt.L(byte[])`；3.61.0 使用 `cku.M(byte[])`。字段 e/f 仍是 protobuf 的 type/id，不能沿用旧混淆类名或仅匹配固定字节串。
- Huami 同时拦截本地和 Binder proxy 安装路径；不允许先发准备包或 transaction49 后才报告失败。
- type3 图片/字体只在两个已经验证的表盘编辑同步上下文中拒绝，不全局关闭图库、字体、固件或一般 BLE 流量。
- 源资源先持有独立只读 FD，再在单后台线程复制、双重字节哈希及 fstat 校验；最多 33 个句柄槽、32 个排队任务、单文件 128MiB。
- Android 的公开 `FileInputStream(FileDescriptor)` 不拥有 `Os.open` FD。因此显式 owner-close 在成功、异常、重复及队列关闭时负责公开 `Os.close`；不使用隐藏 `(fd,true)` 构造。
- 只在验证私有副本后释放该次缓存保护，公共导出失败仍保留私有副本。Android29+ 通过 MediaStore 导出原字节至 `Download/MiFitness-DownloadOnly`；旧版只使用应用原有已授权权限，不请求或绕过权限。

## 产物签名、打包与独立审阅

- 模块 APK：`io.github.mifitness.bandspoof`，versionCode8/versionName0.6.2；minSdk26/targetSdk29，未请求 INTERNET。
- 采用与历史 0.6.0/0.6.1 相同的本地调试证书，v2/v3 签名和 16KiB zip 对齐检查通过；证书 SHA-256 `13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f`。私钥不进入交付包。
- 最终 APK：13643552 字节，SHA-256 `7e24f16c82391a2b3be44e2d342366f9ce8e32951fdbc52ee63408843774f7a4`。
- 五个 DEX 中确认包含新的保护、FD/Promise/编辑上下文和实际 COUI 实现（4507 个 COUI 类定义）；没有把 compileOnly 的 Xposed 框架类打包进 APK。
- 原模块入口资源及离线机型目录与 0.6.0 原 APK 逐字节一致。
- 独立原生审阅已关闭 R1–R5：真实字段类型、同路径事件的独立 FD、变更检测、Android raw FD 显式 owner-close、交接 Error 与 permit finally。结论只覆盖实际读取的源码和三个静态 APK，不是设备通过声明。
- 分享源码不包含原小米 APK、完整厂商脚本、构建缓存、local.properties 或任何 keystore；最后审阅和 JS 冻结的源码摘要在打包前再次核对。

## 必须保留的未验证边界

本次 **没有在实体手机或手环上安装、启动、下载、购买或发送任何资源**。以下仍待获授权的 Android 测试环境验证：

1. LSPosed 实际加载、方法命中、目标类加载时序及回调线程行为。
2. Android `Os.open/fstat/close` 的真实生命周期和 MediaStore 导出。
3. UI 日/夜模式的真实屏幕呈现、实际 React 下载完成事件，以及手环没有收到准备包/文件。
4. 未匹配 SHA 的热更新脚本、其它进程、其它设备协议、EcoDeviceContact 或 Miot 插件独立 RNFS 等未证明路径。

因此交付物是可构建、经静态和 JVM 回归验证的测试版，不是已实机证实的“所有路径绝不写入”保证。下载是否被小米允许仍取决于原授权和服务接口；模块不提供格式转换、跨硬件兼容、付费绕过或强行获取资源。
