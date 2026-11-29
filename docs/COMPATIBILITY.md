# 适配版本与实测范围

模块包名io.github.dian_sen.bandspoof，当前0.7.6-owner-package/22；目标com.mi.health主进程。包名迁移不改变机型Hook行为；与旧io.github.mifitness.bandspoof版本并列安装且设置隔离。

| 应用版本 | versionCode | 实现与用户反馈 |
| --- | --- | --- |
| 3.59.1 | 359001 | 原目录与仅下载路径保留；用户确认目录、试用、下载正常 |
| 3.59.2 | 359002 | 保留目录与primitive true/false交互下载同步；用户确认正常 |
| 3.61.0 | 361000 | 增加DIAL20路由/23调用点与7缓存隔离；2026-11-28用户确认0.7.5适配成功 |

测试背景为小米手环9Pro伪装手环10。用户反馈不等于所有设备、账号、区域、框架、热更新或表盘格式的完整矩阵。本次公开整理没有再次操作实体设备。

必须实际具备Modern libxposed API102与官方远程配置。minSdk26、targetSdk29、compileSdk37；可靠文件保留路径要求Android8.1/API27或更新。4 ABI原生库已检查16KiB ZIP/ELF对齐，它不替代各系统实测。

未知应用版本、版本对失配或未知脚本全文SHA不猜测适配。原文清单见下表；不同变换/诊断的覆盖集合不同，不能把表内八份文件理解为所有诊断阶段均支持。

| 类型 | 原文来源 | SHA-256 |
| --- | --- | --- |
| COMMON | 3.59.1 builtin | 33dc558e77900a564081611c57b0801b93a4c1cb63b4ca84ab8fca90af1773bb |
| COMMON | 3.59.2 builtin | 6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899 |
| COMMON | 已取得在线版本 | 5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa |
| COMMON | 3.61.0 builtin | e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6 |
| DIAL | 3.59.1 builtin | cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181 |
| DIAL | 3.59.2 builtin | c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153 |
| DIAL | 已取得在线版本 | 3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96 |
| DIAL | 3.61.0 builtin | 5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622 |

新DIAL目录层只支持后三份已核对正文，且仅V361启用。没有诊断事件不直接证明业务未执行。

机型目录83条：原27条对象和顺序保留，补充56条完整代号。新增标记catalog_only、watchface能力未知；不虚构产品ID或地区。详见[资料来源](RESEARCH.md)。
