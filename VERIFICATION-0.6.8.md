# 0.6.8-detaildiag 验证记录

本次于2026-11-25完成源码、离线行为、构建及最终包检查。没有操作实体设备、账号或真实服务器。

## 实际执行

- Gradle 9.4.1 / JDK21 / Android SDK37：:app:testDebugUnitTest :app:assembleDebug --rerun-tasks --console=plain，45个任务全部执行，BUILD SUCCESSFUL。
- 23组189项JVM单元；失败、错误、跳过均0。
- 已核原SHA的359002 common/dial，跨型与同型四条管线：120项检查；覆盖锚缺失/重复、SHA拒绝、幂等、保护标记和严格模式。
- 10份完整JS经node --check通过。
- 2443项元数据/锚点行为检查；未处理Promise拒绝0。覆盖全23阶段128总限额、8单阶段限额、未知阶段及桥异常。
- 实际完整详情er/tr函数片段：84场景3831检查。对比变换前后原请求实参、事件、结果、回调、异常及元数据阶段。包含空/畸形result、无配置、可选license异常、桥不可用/抛错/拒绝和晚就绪。原生桥和异步运行时由测试模拟。
- 独立静态审查未发现阻断本次诊断交付的新实质缺陷。审查者没有独立重跑上述测试。

## 最终APK

- 包名io.github.mifitness.bandspoof，0.6.8-detaildiag / 14；min26、target29、compile37。
- 官方Modern API/service102，入口与scope元数据存在；5DEX，COUI类定义4507个；未打包Legacy类型或框架API实现。
- 4ABI原生库均为ZIP未压缩、16KiB数据对齐，ELF PT_LOAD对齐至少16KiB；zipalign -c -P 16 4通过。
- apksigner verify通过v2/v3；与0.6.7交付包同测试证书。
- 证书SHA256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- 最终APK SHA256：b2230155b0a88659c065d2ae011c0f355967a0861bf98f17ddd5ff33f71667c2
- APK字节数：13561590

Gradle默认debug证书与旧版不同，最终交付包已用既有测试证书重新签名并复验。源码不含该密钥；用户本地重建默认会用自己的证书。

## 差异与交付检查

与已交付0.6.7源码ZIP逐项比对，原116项均保留；业务保护、请求/授权处理没有扩展改写。实际变化见source-diff.txt和checks.json。另附本版指南、验证脚本与脱敏结果；不附用户原日志、原厂完整JS、目标App APK、密钥、账号数据或local.properties。

## 尚未证明的部分

- 没有本版Android/RN stage实机闭环；BIZPATCH68 APPLIED仅表示生成了观察变换。
- 不能将HTTP200当业务成功，也不能将UNOBSERVED当服务端拒绝。
- 不能证明跨机型下载恢复、原生文件成功导出、实际试用购买、BLE或真实手环安装。
- 本版业务观察只支持两个已核359002原始脚本；未知脚本不放宽改写。

一次复现与具体阶段含义见[本版指南](<DETAIL-DIAGNOSTIC-0.6.8.md>)。
