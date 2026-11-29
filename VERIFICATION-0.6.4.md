# 0.6.4-diag 验证边界

这是只观察定位版，不宣称修复试用或3.61未知脚本。

- 隔离副本Wrapper构建与单元测试：19 suites / 127 tests / 0 failures / 0 errors / 0 skipped。
- 实际COUI classDefs：4507；DEX文件：5；API102仅compileOnly，没有嵌入API定义或Legacy类型引用。
- Modern三META、包名/版本10、SDK26/29、无INTERNET权限检查通过。
- 4 ABI原生库均stored并16 KiB对齐；签名v2/v3通过，与0.6.3相同升级证书。
- APK SHA256：`ae278f6ff9c9145840b9aeaded760376b09418f70616b039fa18252dd18bdb92`。
- 95份主工程文件与旧交付source.zip逐字节核对未改变；诊断仅修改预定日志、界面标识和版本文件。
- paid资格/model/did/license/sign、原响应、同型策略、JS白名单/补丁、文件持有校验源码与0.6.3相同。RNFS仅增加受限路径阶段日志，原完成条件保持。
- 0.6.3的14 full-JS /169离线矩阵为继承证据，本诊断构建没有重新执行那套脚本验证。
- 原用户ZIP、日志、SQLite、厂商APK、原脚本、私钥、缓存、local.properties不进入交付源码。

未执行实体设备安装、HTTP请求、试用、蓝牙或实际COUI UI测试。RNFS HTTP结果不是paid接口业务码。请按[复现说明](<DIAGNOSTIC-0.6.4.md>)提供同次操作日志，不清健康数据、不放宽未知脚本或授权。
