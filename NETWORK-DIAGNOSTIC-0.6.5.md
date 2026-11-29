# 0.6.5-netdiag：试用下载网络阶段观察

本版仍是**诊断版，不宣称修好跨机型下载或 3.61 目录**。它在 0.6.4 的 COUI 界面、同机型下载、目录替参、18 处安装阻断及文件保存上，追加可选的只读网络元数据观察。旧 0.6.4、0.6.3 交付与主工程未改动。

## 当前已确认和未确认的内容

- 09:12、09:19、09:21 新日志中的实际版本都是 `359002`（3.59.2），不能当作 3.61.0 的复测。
- 同机型那组已记录文件 HTTP 200 和完整文件元数据；两组跨机型已有目录/详情替参，但没有实际 paid 请求的业务码。
- 原“网络连接状态异常，请重试”是多个失败分支共用提示，不能据此断言断网、资格拒绝或安装阻断造成错误。
- paid 请求使用初始化实例的 `this.model`，目录请求只改克隆参数。这是值得检查的源码差异，**不是现场值或服务器规则的证明**；本版不强改 paid 的 model、did 或试用字段。

## 新观察范围

仅观察目标应用标准 React Native 网络桥中精确路径：

```text
/ops/v1/mall/paidwatchface/download
```

- `sendRequestInternal`：只记是否命中该路径，不记完整 URL、查询参数或 headers。
- 原同步 `onResponse`：只记有限 HTTP 状态值，保存原 `Response.body()` 对象引用。这个 getter 不消费内容。
- 原 `ResponseBody.string()` **调用完成后**：仅当 receiver 与该原 body 引用一致，且返回字符串不超过 65536 字符，读取顶层有限整数 `code`。不再次调用 `string()`，不替换原结果。
- 每层回调均建立隔离范围；不匹配和元数据读取失败的嵌套回调也屏蔽父范围，防止把其他接口的 body 误归到本次下载。
- 原失败回调只记异常类别，绝不记异常 message。原请求、返回值、异常和 Promise 原样保留。
- 四处观察须完整预检并成组注册。观察安装失败透明回滚；已激活的 18 处下载/安装安全防线不受影响。

**观测缺口：** 如果原回调用 gzip 等方式重新包装出另一个 body 对象，本版不尝试猜测其来源，跳过 CODE；回调标为 `binding=UNOBSERVED`。这不是业务码为零，也不是服务端拒绝。密文、没有 code、类型不符及过大正文也分别标形状，不能当作资格判断。其他网络栈、异步消费和未知脚本路径可能不经过此桥。

## 日志字段

`NETDIAG65` 每进程总上限 64 条、每种事件上限 8 条；原 `DIAG64` 仍为总 128/每种 8 条。

```text
NETDIAG65 #1 REGISTER ready=true
NETDIAG65 #2 REQUEST pathClass=PAID_DOWNLOAD
NETDIAG65 #3 HTTP status=200
NETDIAG65 #4 CODE codeClass=ZERO code=0
NETDIAG65 #5 CALLBACK payloadObserved=true originalFailed=false binding=ORIGINAL_REFERENCE
```

- `CODE NON_ZERO` 仅表示观察到有限整数非零码，不预设错误含义。
- `CODE ZERO` 不保证后续配置、license 解析或文件下载成功。
- `NOT_JSON` / `MISSING` / `NON_INTEGER` / `TOO_LARGE` / `UNOBSERVED` 均是未知或观测限制，不是资格结论。
- `FAILURE stage=TRANSPORT type=...` 只代表捕获了原桥的异常类型。
- 没有 REQUEST/HTTP/CODE，仍可能是桥前签名/JS 错误、其他入口或日志缺口；不能据“没有事件”定位根因。

不会记录请求/响应正文、did、license、sign、账号、路径、完整 URL、model 值，也不把用户原日志或厂商 APK 放入源码交付。

## 建议复现

1. 保持同一 Mi Fitness 版本、账号、表盘和网络，每组只操作一次；启用模块后结束并重启目标进程，让日志预算重新开始。
2. 实际手环 9 Pro → 目标手环 10，打开详情、点击试用/下载，记下分钟与结果。
3. 相同实际/目标型号，再测同一表盘；随后 9 Pro → 国际版，重复同样步骤。
4. 导出含模块日志的新 LSPosed ZIP，并说明每组实际版本、源/目标型号、操作时间。测试 3.61.0 请单独提供 `VERSION versionCode=361000` 的那一轮。

**不要清理健康数据库，不要带数据来回降级，不要取消安装阻断来“试一下”。** 旧日志已发现 Room 8→7 迁移失败，不能用破坏数据的方法绕过。观察仍不授予额外试用、购买或下载资格。

## 构建与验证边界

沿用真实 Modern API/service 102.0.0、COUI 2.1.0、compile/min/target SDK 37/26/29。下载安全防线需要 Android 8.1+。必须使用支持实际 API 102 的框架；配置连接状态不等于具体 Hook 命中。

单元/构建/静态 APK 检查记录在 `VERIFICATION-0.6.5.md`；没有在实体设备、服务器、真实网络桥或 gzip 路径上执行验证。
