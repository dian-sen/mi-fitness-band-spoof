# 0.6.6-netdiag 验证边界

- Wrapper debug构建成功，21 suites / 152 tests / 0 fail/error/skipped。
- 原始359002脚本paid路径无mall；旧路径变异同组15测试3失败，修正源全通过。独立fixture不从被测常量生成。
- 新APK版本码12、v2/v3同证书、4ABI native .so储存且16KiB对齐；真实COUI/API102元数据，SDK37/26/29。
- 106份旧0.6.5source与95份primary基线冻结；仅5继承文件变化：版本、两README、观察常量、路径测试。PaidDownloadDiagnostics/Scope/入口/18保护/资源/JS/授权实参逐字不变。
- APK SHA256：`f1c8979b77f9ca4c9a2cdf5e93538fd96e9c80b4553aa6c1f1c7e7b744a5fff6`；源码不带厂商APK/脚本、用户日志、私钥、缓存或local.properties。
- 修正的是观察路径，不代表跨型下载、3.61目录或服务器授权已修好。没有校正后实机Hook命中、paid业务码、HTTP/试用/蓝牙/gzip/COUI截图测试。历史0.6.5报告不能当新版实机证明。

请按[新复现指南](<NETWORK-DIAGNOSTIC-0.6.6.md>)提供同次日志；不清健康DB，不解除保护，不放宽权益。
