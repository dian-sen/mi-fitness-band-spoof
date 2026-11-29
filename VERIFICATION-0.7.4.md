# 0.7.4-requesttrace 验证记录

日期：2026-11-28。新增内容是下载调用点诊断，不是已验证的 3.61.0 下载修复。

## 本轮实际执行

| 项目 | 结果 |
|---|---|
| Gradle | :app:testDebugUnitTest :app:assembleDebug --console=plain；45 项任务全部执行成功，4 分 38 秒 |
| JVM 单元测试 | 28 组 / 211 项；失败、错误、跳过均为 0 |
| 完整原文 Java 夹具 | 3 个完整 SHA、6 个同/跨机型管线；93 项检查通过 |
| 可重跑请求探针验证 | 9 条命令全部返回 0；12 份完整 JS 语法检查，6 组字节级逆变换 |
| 请求探针行为回归 | 834 场景 / 61138 检查；未处理 Promise 拒绝 0；观察器普通 getter 调用 0 |
| 资产/文件加载器模拟回归 | 51 场景 / 473 检查；失败 0 |
| 与 0.7.3 派生输出比较 | 5 个输出逐字节哈希不变；2 个 receiver-ready DIAL 输出因新增诊断有意变化 |
| 工具链 | JDK 21、SDK 37、Gradle 9.4.1 Wrapper |

请求探针测试编译真实生产 Java，再执行实际生成脚本中提取的两个 RPC 表达式及完整详情/本地下载续执行函数。覆盖原请求对象和 RPC Promise 身份、冻结参数、原 next 标签、原异常对象及属性读取顺序、试用/非试用、原 -8/缺失结果/许可解析/网络拒绝/本地异常、旧诊断记录不变、描述符访问器/代理异常、桥缺失/拒绝、32 个 REQUEST 与逆序 RETURN。HTTP、RNFS、原生回调与异步环境均是模拟，不是 Android/RN/Hermes/服务器验证。

旧 0.7.2 的更大离线矩阵作为历史证据保留，本轮没有整套重跑，不把旧计数冒充本轮结果。原 model 同步、18 项保护、旧 COMMON 观察器、资产工厂跟踪及权限相关代码按源码基线逐字节核对。

## 最终 APK

- 包名 io.github.mifitness.bandspoof；0.7.4-requesttrace / 20；minSdk26、targetSdk29。
- Modern API/service 102，CatalogHook 入口及 com.mi.health 作用域；无 Legacy 入口、无内嵌框架 API 类。
- 5 个 DEX；4507 个 COUI 类定义；RequestCallsitePatcher、RequestCallTrace、REQPATCH74、REQTRACE74 以及实际回归的完整 logger 字节均在最终 APK 内。
- 4 ABI 的原生库未压缩；ZIP 数据偏移按 16 KiB 对齐；ELF PT_LOAD 对齐均至少 16 KiB。
- 沿用升级测试证书 SHA-256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f；v2/v3 和 zipalign 核验通过。源码不包含签名私钥。
- 文件大小：13577974 字节；SHA-256：fa28d46c575df799634398d235deedca64692948dd8b6ef62ffe542e6698a804。

## 诊断与结论边界

本轮归档的最后一次失败进程已经出现内置 COMMON_READY，并有已支持 DIAL 的 MODELTEST72 APPLIED 与加载重定向，但 HTTP 200 之后业务内容仍未观察到。其他非伪装进程的 FILE_RESULT 不能算跨机型成功，也不单独证明持久化完成。最新归档止于 08:54:17.845，未覆盖到报告的 08:55。此前其他版本的 -8 不能直接用于本轮。

REQPATCH74 APPLIED 只证明字符串生成。REQTRACE74 REQUEST/RETURN 才是调用点元数据；RETURN 只在原 yield 正常恢复后记录，不包装原 RPC Promise。local 是单个 JS 探针状态内 1–32 的临时编号，不是网络请求 ID，也不跨进程/上下文唯一。每状态最多 64 事件，Java 每进程最多接受 128 条；缺少标记仍有多种可能，不能单独证明未执行。

观察器只读取自有数据属性描述符，不调用普通 getter；代理描述符陷阱仍可能执行，抛错时分类 OPAQUE 或放弃记录。日志不输出真实 model、did、表盘 ID、URL、账号令牌、license、sign 或响应正文；受限 RNFS.exists 独立诊断会额外执行存在性检查。

未做实机安装、真实 API102 绑定、联网/权益/购买/试用、真实 RN 工厂回调、Android 文件持久化、BLE 或 UI 验证。crossModelDownloadFixed、androidRuntimeVerified、serverReasonVerified、requestTraceOnDeviceVerified 均为 false。
