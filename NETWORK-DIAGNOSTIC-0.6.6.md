# 0.6.6-netdiag：修正 paid 路径的观察过滤器

**修复的是诊断盲区，不是已证明修好跨机型试用或 3.61 商店。** 沿用 COUI 2.1.0、真实 Modern API/service 102、同包同证书升级、18 个安装保护门和原资源保存方式。

## 本次有证据的更正

- 用户 00:16（9 Pro→10）、00:17（同型）、00:18（国际版）新日志均为实际 `359002`。三个进程网络观察都 `REGISTER ready=true`，没有 REQUEST/HTTP/CODE/CALLBACK。同型组两个文件请求 HTTP 200；不是 paid 业务码。
- 原始 3.59.2 dial 脚本 SHA256 `c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153`，`requestDownload` 的真实 GET 路径为 **`/ops/v1/paidwatchface/download`**，出现 1 次；`/ops/v1/mall/paidwatchface/download` 出现 0 次。
- 0.6.5 诊断常量错加 `/mall`；精确路径过滤因此不能命中原请求。此前路径单元用例也用了错误路径。这是模块观察代码的错误，不是目标应用的请求路径被改写，也不证明服务器拒绝。
- 0.6.6 只把观察常量更正为原源路径；加入独立 properties fixture，以及旧错误路径拒绝用例。另用同一测试对旧源与修正源做变异验证，防止只靠常量自证。

## 没有改变的部分

不改变 paid 的 did/model/id/isTrial/albumChildId 等实参，不改变购买/试用资格、license/sign、响应或业务码。4 个可选网络 hook 的原参数、返回、异常不写。所有路径/JS 白名单、同型下载、18 个前置写保护和文件保留原样；未知 SHA 仍不宽松改写。

原 `Response.body()` 引用只用于 identity；仅在原同步回调与 receiver 匹配时，读取原 `ResponseBody.string()` 返回字符串的有限顶层 code。不二次消费 body。每层空 Scope 屏蔽父层；未绑定 gzip 新包装、异步或其他网络栈为 UNOBSERVED，不假称已观察业务码。

## 日志格式保持不变

版本码 12，版本名 `0.6.6-netdiag`。线格式仍为 `NETDIAG65`（64 条总预算、每事件 8 条），可复用严格解码器；`DIAG64` 仍 128/8。REGISTER 只证明注册；CODE=0 不代表后续 license/文件成功；NON_ZERO 不自动等于资格拒绝；UNOBSERVED 或缺事件不定位失败。仅固定枚举、有限 code/status、异常类名，无正文、URLquery、模型值、账号或凭据。

## 下一次复现

覆盖安装新包，保留 LSPosed 仅小米运动健康作用域；强行停止目标应用后重新打开，确认新版本启动。用同一账号、同一表盘依次做跨型号、同型、国际版三组，每组独立启动、只触发一次试用/下载，记录屏幕提示及操作时间，导出启动至提示后的完整 LSPosed 日志。先看实际 VERSION、NETDIAG65 REQUEST/HTTP/CODE/CALLBACK，而不是只看 REGISTER。

3.61.0 / 361000 需要独立同次页面/加载器日志；本次新 ZIP 并未覆盖该版本。若继续出现未知脚本 SHA，仍须原始匹配字节，不能猜是某个下载来源或任意扩大白名单。

**不要清小米运动健康数据库、带数据降级、解除安装阻断或修改授权。** 先前归档有 Room 8→7 降级崩溃，和 paid 网络错误分开处理。原日志、厂商 APK/脚本、私钥、缓存不随源码交付。

历史 0.6.5 文档与验证保留在源码中，只代表历史结果；新构建/签名/差异结果以 [0.6.6 验证](<VERIFICATION-0.6.6.md>) 为准。没有实体设备、服务器/试用、蓝牙、gzip 或 COUI 实测。
