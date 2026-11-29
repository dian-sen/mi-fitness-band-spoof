# 0.6.5-netdiag 验证边界

这是透明网络元数据观察版，不宣称已修复跨机型试用或3.61商店。

- 隔离副本Wrapper：21 suites / 150 tests / 0 failures / 0 errors / 0 skipped。
- 实际COUI classDefs：4507；DEX：5；API102仅compileOnly，无API定义打包或Legacy类型引用。
- Modern三META、包名/版本11、SDK26/29、无INTERNET权限检查通过。
- 4 ABI原生库均stored/16KiB对齐；签名v2/v3通过，证书与旧版相同。
- APK SHA256：`14d652998341c012472ceab6f6be450ad94df4832f9bfaecfe83f8a0997c60df`。
- 95份primary与0.6.3、99份旧0.6.4source均冻结；仅4继承文件改变（两README、版本、入口追加观察调用）。18门、同型、JS补丁/白名单、文件保存/验证、原资格实参源码保持。
- 独立静态审阅F1误归属关闭且三源SHA一致；嵌套未匹配/metadata失败mask，body identity绑定；未绑定gzip明确UNOBSERVED，不能推断业务码。
- 新增纯JVM路径、code形状、脱敏、并发、identity/mask回归；未在Android实际网络桥或org.json/body回调上执行集成测试。
- 没有实体设备安装、HTTP、试用、蓝牙、gzip实机或COUI截图测试；trialBusinessCodeObserved=false。
- 原用户ZIP/日志/SQLite/厂商APK/原脚本、私钥、缓存、local.properties不进入source。

请按[网络复现指南](<NETWORK-DIAGNOSTIC-0.6.5.md>)提供同次新NETDIAG65/DIAG64，不清健康DB，不放宽授权/未知脚本。
