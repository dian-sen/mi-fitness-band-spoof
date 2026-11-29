# 0.7.0-modeltest 验证记录

2026-11-27。已反编译和核对指定3.59.2 APK，实施两个下载调用点的model单变量实验，完成构建、离线回归和最终包核验。**尚未证明服务器接受跨机型请求或已下载保存资源；-8的具体业务定义仍未知。**

## 本轮实际通过

| 验证 | 结果 |
|---|---|
| Gradle9.4.1 / JDK21 / SDK37 | :app:testDebugUnitTest :app:assembleDebug --console=plain；45项任务执行成功 |
| JVM单元测试 | 24组 / 196项，失败、错误、跳过均0 |
| 原有3份全文SHA脚本、6条保护/观察管线 | 170检查 |
| 新增2份DIAL全文SHA、跨型/同型完整管线 | 84检查 |
| 生成全文JS语法 | 26份node --check通过 |
| 原有元数据/锚点行为 | 2452检查，未处理Promise拒绝0 |
| 原有实际er/tr详情流 | 84场景 / 3831检查 |
| 原有启动、动作入口、结构与属性安全 | 198场景 / 2137检查 |
| 原有-8缺结果响应兼容 | 19场景 / 800检查 |
| 新增model请求行为 | 746场景 / 34642检查 |
| 新增实际er/tr响应比较 | 42场景 / 3484检查，未处理Promise拒绝0 |
| 交付脚本显式原文件路径复验 | 两条命令均退出0 |

请求矩阵使用实际导出的生产替换对，覆盖两份DIAL、两个调用点、5种model、6种isTrial、6组其他字段和getter抛错/次数；核对原对象不变、仅合规条件浅复制model、原response身份和next=6/12、signWatchFace整模块字节保留、跨型恰两处插入加单个标记、同型实验全文不变。响应比较使用生成全文中的实际er/tr函数、合成-8/-17/空结果/成功/坏license及拒绝，核对其他参数、URL、license/sign状态、异常与事件保留。

首次新增Java全文测试把sign作为任意子串计数，误将Object.assign新增字符计入；已改为.sign属性计数，生产代码未因此修改。独立JS脚本的精确全文期望也明确计入唯一注释标记。全部最终结果通过后才打包。CLI可移植性修改仅在回归脚本，不影响已签APK，修改后显式路径再次通过。

module3592-audit独立只读复核两份原文计划、管线顺序、sign模块完整保留及10个关键旧源码指纹；未发现阻断项。其他代理分别复核原生链并编写独立JS请求行为测试。最终整合和构建由lead完成。

## 最终APK

- io.github.mifitness.bandspoof，0.7.0-modeltest / 16；min26、target29、compile37。
- Modern API/service102，入口与com.mi.health作用域齐全；无Legacy入口或类型、无嵌入框架API定义。
- 5 DEX、4507个COUI类定义；最终DEX含26阶段69观察协议、MODELTEST70、新类和实验标记，旧68观察协议缺席。
- 4ABI原生库ZIP不压缩，数据偏移16KiB对齐，ELF PT_LOAD至少16KiB；zipalign -c -P16 4通过。
- apksigner verify通过v2/v3；使用与0.6.9相同测试证书，支持覆盖升级。源码包不含私钥，本地默认debug重建通常会换证书。
- 证书SHA256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- APK SHA256：0b842967a1f70f16701a36c35e3eca3dd8d902ec8f8f79c4122516983ca14408
- APK字节：13561590

## 交付来源和限制

以0.6.9已交付源码ZIP的130个文件为基线，保留全部原文件；旧历史指南/验证结果不作为本轮证明。已有生产文件仅改BundleFilePatcher接入和版本，新加DownloadRequestModelPatcher及7项JVM测试；另更新当前说明和离线验证材料。精确变化见checks.json和source-diff.txt。

源码包含Gradle wrapper、测试、原文件指纹和定点反编译清单，不含原厂完整JS、生成的全文JS、目标APK、用户日志、私钥、local.properties、构建或Gradle缓存。JADX11类中10类退出0，FaceHelperImpl有1个区域溢出和另一个方法缺体；signWatchFace研究段完整且以原DEX交叉确认，不声称全APK完整还原。

所有JS响应、原生桥和异步上下文是模拟。没有操作手机、账户或手环，没有发真实服务器请求。MODELTEST70 APPLIED仅表示内存文本生成；热更新3c9的旧详情观察仍可能UNSUPPORTED_SHA。安装保护未取消。跨机型下载成功和文件保存、RN真实执行、API102设备绑定、导出及BLE均待实测，不能把本地检查当成跨机型修复确认。

复测条件和步骤见[反编译与实验说明](MODEL-REQUEST-EXPERIMENT-0.7.0.md)。
