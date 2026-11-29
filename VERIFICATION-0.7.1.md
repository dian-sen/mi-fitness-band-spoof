# 0.7.1-trialmodel 验证记录

2026-11-27。本轮修正0.7.0条件遗漏：仅在两个核实的完整DIAL SHA及指定调用点，将原primitive boolean true/false的source-model请求副本同步为target。**客户端修正已完成，0.7.1实际试用下载仍待设备验证。** -8的服务端定义未知。

## 实际验证结果

| 检查 | 结果 |
|---|---|
| Gradle9.4.1 / JDK21 / SDK37 | testDebugUnitTest + assembleDebug，45项任务成功，4分5秒 |
| JVM | 24组 / 196项，失败/错误/跳过均0 |
| 3份完整原文、原保护与观察管线 | 170检查 |
| 2份DIAL、跨型/同型完整模型管线 | 84检查 |
| 全文JS语法 | 26份node --check通过 |
| 原观察器行为 | 2452检查，未处理Promise拒绝0 |
| 原实际er/tr流 | 84场景 / 3831检查 |
| 启动/动作/属性与原流程 | 198场景 / 2137检查 |
| -8等兼容响应 | 19场景 / 800检查 |
| 两DIAL、两个调用点model请求矩阵 | 1132场景 / 52306检查 |
| builtin/hot完整响应函数矩阵 | 120场景 / 8478检查，未处理Promise拒绝0 |
| 显式原文件路径CLI | 3条命令退出0 |

请求矩阵覆盖5种model、9种isTrial、6组其他值，额外检查true/false的getter异常和缺promotion；验证请求仅一次、原六字段构造先执行、按条件浅复制、原payload/manager/deviceInfo不变、awrap/next6或12保留。数字/字符串/包装Boolean不触发同步。完整signWatchFace模块和完整跨型/同型文件也比较。响应矩阵执行builtin生成全文内的完整er/tr以及热更新完整or/ir原文，仅在模拟环境中一次性绑定对应变量，以原生产替换对核实safe与experiment只差这次构造点变换；覆盖两布尔、两种配置选择和完成回调路由、-8/-17、缺失/空结果、成功、坏license、请求/原生异常。**两DIAL的请求与完整响应函数均测试；hot的observed全文等于experiment，未虚增详情观察记录。**

所有响应、桥和异步环境是模拟，无真实服务器请求。196项单元测试和离线矩阵不等于试用授权成立、文件落盘或实体手环可用。

## 最终APK核验

- io.github.mifitness.bandspoof，0.7.1-trialmodel / 17；min26 / target29 / compile37。
- Modern API/service102，入口和com.mi.health作用域齐全；无Legacy入口/类型和嵌入框架API定义。
- 5 DEX、4507个COUI类定义；最终DEX含26阶段BIZ69及MODELTEST71/71模型标记，旧70模型标记缺席。
- 四ABI库ZIP不压缩、数据偏移16KiB对齐，ELF PT_LOAD至少16KiB；zipalign -c -P16 4通过。
- apksigner verify v2/v3通过；与已交付0.7.0同证书，可覆盖升级。源码不含私钥，默认重建使用其他debug证书时不能同证书覆盖。
- 证书SHA256：13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- APK SHA256：4c874b1c65b065f27644d6f03ffc3c7bbfe7e04059f88d70b1c75f9a54f3f7b2
- APK字节：13561590

## 审查与来源

以已交付0.7.0源码146文件为基线，全部保留。生产仅三个文件的五个原行变化：模型条件/marker、日志标签及版本号；JUnit期望和两份独立JS回归随之更新。其余生产文件与基线字节一致，18项保护保持；精确差异和指纹见checks.json/source-diff.txt/source-sha256.json。trial-source71独立审查原厂调用关系与最终生产差异，未见阻断项；trial-log2240核对日志80条重复；trial-tests71独立编写本次请求/响应回归。

原始用户日志、原厂完整JS、生成全文、目标APK、私钥、local.properties与缓存未加入源码。trial-runtime-summary.json仅保留计数、来源哈希和限制；完整80事件证据保留在本地分析目录。旧版报告和JSON仅供历史追踪，当前数据以本文件为准。

用户反馈0.7.0免费资源实际下载成功；11月27日日志6请求/HTTP200，4次-8无配置、2次0有配置并接文件结果。model/isTrial未记录，不能逐条标成试用或免费；APPLIED不是调用执行证据，文件元数据也不是持久化证明。**本轮没有安装或操作设备、没有实际联网试用，0.7.1实机效果未验证。**

复测步骤见TRIAL-MODEL-SYNC-0.7.1.md。
