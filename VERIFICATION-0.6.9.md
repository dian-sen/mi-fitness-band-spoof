# 0.6.9-hotdiag 验证记录

2026-11-25：完成新日志分析、精确SHA适配、离线行为、Gradle构建及最终包核验；没有操作手机、账号或真实服务器。下载失败业务根因仍未确定，不能称作已修复下载。

## 实际验证

- Gradle9.4.1 / JDK21 / SDK37：:app:testDebugUnitTest :app:assembleDebug --console=plain；45项任务执行，BUILD SUCCESSFUL。
- 23组189项JVM单元，失败/错误/跳过均0。
- 三份已核全文SHA的COMMON、DIAL、实际COMMON，各跨型/同型共六条补丁管线：170检查。覆盖锚点唯一性、缺失/重复、未知/变更SHA拒绝、幂等、保护标记与严格模式。
- 14份生成脚本通过node --check；元数据和锚点行为2452检查。
- 实际er/tr函数片段：84场景3831检查，比较原paid实参、事件、回调、异常和结果。
- 新增COMMON启动尾、完整详情动作、结构属性安全：198场景2137检查。覆盖启动异常原样传播、忙碌/网络/元数据/权限守卫、跨型与同型、桥缺失/抛错/拒绝、嵌套getter零调用、继承属性不读和9字段类型。
- 三组Node行为测试未处理Promise拒绝均0；测试使用模拟原生桥与异步运行时，不代表真机成功。
- observer-audit独立只读复核新SHA计划、原动作替换、26阶段协议、保护与版本，未发现必须修复项；审查者没有重复执行root的构建。

新增覆盖测试最初错误地把原厂动作当作保护管线输出，忽略既有DOWNLOAD_ONLY替换；已改成比较真实保护输出与观察输出。该测试修正后通过，生产保护代码没有因此改动。

## 最终APK

- io.github.mifitness.bandspoof，0.6.9-hotdiag / 15；min26、target29、compile37。
- Modern API/service102；入口和com.mi.health作用域齐全，无Legacy入口、Legacy类型或打包的框架API定义。
- 5 DEX，4507个COUI类定义；最终DEX已核26阶段、三个新结构键、5a摘要和69协议标记，旧68观察协议缺席。
- 4ABI原生库ZIP未压缩，数据偏移16KiB对齐，ELF PT_LOAD至少16KiB；zipalign -c -P 16 4通过。
- apksigner verify通过v2/v3；与0.6.8交付包同一测试证书，可覆盖升级。私钥未打包，本地默认debug重建通常产生不同证书。
- 证书SHA256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- APK SHA256：cc77589a7cb8253d54f98d30edddaf54f2105012288a2c5b886184e2e3aa1ca2
- APK字节：13574077

## 来源和边界

以0.6.8已交付源码ZIP的125个文件为基线，保留全部原文件。变化详见checks.json与source-diff.txt；新增本版说明、验证和覆盖脚本。源码含Gradle wrapper，不含用户日志、原厂完整JS、目标App APK、签名密钥、local.properties、构建或Gradle缓存。

APPLIED只表示生成文本变换；COMMON_READY若被接收，才支持启动尾与观察链到达。尚未验证设备DIAL实际加载途径、RN执行、业务码/下载配置、在线下载、导出、BLE或手环安装。前置离线阶段仅表示原JS捕获状态走离线分支，不能推定服务器网络故障。一次复现步骤与日志证据见[本版指南](<HOT-COMMON-DIAGNOSTIC-0.6.9.md>)。
