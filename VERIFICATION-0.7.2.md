# 0.7.2-361compat 验证记录

2026-11-28。修正已确认的3.61.0适配覆盖缺口；实际跨型下载仍待设备验证。用户已报告上一版0.7.1在3.59.2试用正常，不能替代本轮联调。

## 实际执行结果

| 检查 | 结果 |
|---|---|
| Gradle9.4.1 / JDK21 / SDK37 | testDebugUnitTest + assembleDebug，45任务成功，2分51秒 |
| JVM | 26组 / 201项，失败、错误、跳过均0 |
| 四份完整原文观察管线 | 208检查，含新COMMON e899 |
| 三份DIAL模型完整管线 | 125检查，含新DIAL 5df3 |
| 生成全文语法 | 36份node --check通过 |
| 原观察器 | 2452检查，未处理Promise拒绝0 |
| 原er/tr详情 | 84场景 / 3831检查 |
| 启动/动作/属性 | 198场景 / 2137检查 |
| -8等错误兼容 | 19场景 / 800检查 |
| 三DIAL请求矩阵 | 1698场景 / 78459检查 |
| 三DIAL完整响应函数矩阵 | 180场景 / 11055检查，未处理Promise拒绝0 |
| assets工厂与实际生产类的独立模拟 | 50场景 / 458检查，失败0；逐项证据见validation/asset72/asset-checks.jsonl |
| 机型目录 | 83条，旧27对象保持，新增56条能力未确认 |

完整回归45条命令最终均退出0。首次并行构建时请求矩阵有一项未带底层异常的断言失败；增加异常诊断后单独运行及完整重跑均通过，未改生产代码或放宽断言。没有证据确定首次失败的底层原因，不能把其归因为生产缺陷或明确归为超时。

请求矩阵覆盖5种model、9种isTrial、6组其他值及getter异常/缺promotion，保留原六字段构造、原对象、getter次数、请求次数、异步continuation和完整signWatchFace模块。响应矩阵执行原完整er/tr与两份or/ir；HTTP响应、原生下载及异步环境均为模拟。3.61.0 DIAL详情观察器仍unsupported，未虚增阶段数。

## 最终APK

- io.github.mifitness.bandspoof，0.7.2-361compat / 18；min26、target29、compile37。
- Modern API/service102；入口及com.mi.health作用域存在，无Legacy入口/类型和嵌入框架API定义。
- 5 DEX、4507个COUI类；新AssetBundleHooks/Path、MODELTEST72和新两SHA均在最终DEX中；旧71模型标记缺席。APK内目录与当前源码逐字节一致。
- 四ABI库ZIP不压缩、数据偏移16KiB对齐、ELF PT_LOAD至少16KiB；zipalign检查通过。
- apksigner v2/v3验证通过，与0.7.1同测试证书，可覆盖升级。源码不含私钥。
- 证书SHA256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- APK SHA256：bfd5484d60c421ee16cd41cb2fd4fe5d6b46b19ac5a92b0ef19f98c12a70cb3d
- APK字节：13577974

## 独立审查与范围

log0004独立核对122条去重事件；js361直接核对APK嵌套原文、全文SHA、两个构造点、原COMMON桥及签名模块不变；native361核对精确原生契约和loader语义；catalog361核对仓库完整代号、去重和能力声明；asset-tests72以实际生产类加JVM替身测试工厂和回退。全部材料仅作为静态或离线证明。

原18项保护和关键安装/传输、缓存、权益、业务观察实现与0.7.1基线字节相同。新增assets桥经同一SHA及原子保护管线，不直接信任文件名或未知69c9…脚本；替换loader工厂对象不意味着两种loader的全部内部行为等价。原sourceURL和sync标志保留；loadScript返回字符串会从assetURL变为派生文件名，原APK中已核实的RN/YRN两个runJSBundle消费者均忽略该返回值。最终Android/RN行为需要实测。

目录固定于用户指定固件仓库提交8a657294085ca5f54466fcd00175605c1ef9e1bb，新增行watchface:null/catalog_only:true，未补造ID/地区/能力。源码保留151个基线文件；变更、新文件和逐文件指纹见source-diff.txt/source-sha256.json。

未分发目标APK、原厂完整JS、生成全文、用户原始日志、私钥、local.properties、构建缓存。本轮未安装或操作实体设备、未调用真实目标API、未验证API102/RN运行、账户试用资格、Os/MediaStore/BLE/UI及实际文件持久化。复测见COMPAT-3.61.0-0.7.2.md。
