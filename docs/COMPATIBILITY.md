# 适配版本与实测范围

当前版本为 **0.7.7-adaptive / versionCode 23**，永久模块包名 `io.github.dian_sen.bandspoof`，目标为 `com.mi.health` 主进程。0.7.7 发布流程已获用户授权，实际状态以[发布记录](PUBLISHING.md)链接的 GitHub 与既有 LSPosed 分发 Release 页面为准；0.7.6 已实际发布并成功收录于 LSPosed 官网，无需重新申请。包名从 0.7.6 起保持不变，与旧 `io.github.mifitness.bandspoof` 安装及设置隔离。

## 版本基线与证据范围

| 应用版本 | versionCode | 既有实现与历史用户反馈 |
| --- | --- | --- |
| 3.59.1 | 359001 | 用户此前确认目录、试用、下载正常；已知精确版本对保持旧 DIAL catalog=false 行为 |
| 3.59.2 | 359002 | 用户此前确认目录、primitive true/false 交互试用及下载正常；已知精确版本对保持旧 DIAL catalog=false 行为 |
| 3.61.0 | 361000 | 0.7.5 增加 DIAL 20 路由/23 调用点与 7 缓存隔离；2026-11-28 用户确认适配成功 |
| 其他或版本名/码失配 | 含 unknown | 不因版本元数据本身全局禁用；按实际原生和脚本能力检测，未承诺整版兼容 |

既有测试背景为小米手环 9 Pro 伪装手环 10。这些用户反馈不是 0.7.7 实机测试，也不覆盖所有设备、账号、区域、框架、热更新或表盘格式。本版验证仅离线，未操作手机或执行目标应用线上业务。当前构建、测试与产物证据见 [VERIFICATION-0.7.7.md](../VERIFICATION-0.7.7.md)及[验证说明](VALIDATION.md)，不把历史通过数挪作本版结果。

## 运行时能力边界

- 应用版本名/码仅提供基线和诊断信息；不能仅因未知或不匹配而停止全部能力，也不能仅凭已知版本跳过实际核验。
- 原生能力核对实际类、方法/字段的完整契约，包括参数、返回类型、静态/实例形态和必要回调。保护传输协议候选必须完整且唯一；缺失、多个候选或异常不能用版本号猜选 parser。
- 全部 18 项保护必须完整注册并提交，才允许后续伪装；失败时回滚未提交注册。能力独立降级不意味着可以绕过这一共同安全前提。
- 已知全文 SHA 按各能力保留其旧方案；未知 SHA 必须先识别整份脚本的顶层有效 Metro 注册集合，核验全局模块 ID 唯一、数值 ID/依赖为 canonical 十进制且不超过 JavaScript safe integer 上限 9007199254740991，以及已审阅外层 runtime envelope 的指纹。未知外层、隐藏/重复注册或不能确定的语法保守拒绝。
- 在上述整体边界通过后，每项能力仍要求相关完整 Metro 注册（factory、模块 ID、依赖向量）的长度与 SHA 逐字节匹配，并核验精确锚点、出现次数和原子修改组。生产入口没有短锚点回退，也不推测新压缩器或任意未来版本。
- 跨机型 DIAL 的下载保护与基础机型对缓存隔离是共同必需的原子前提，任一不完整即保持整份原 loader；不能降级成只改下载或只改 model。同机型可只保留已核验下载保护，并按独立契约添加观察器。可选能力失败保留已完成保护；最终没有有效变换时继续原 loader。
- DIAL 目录扩展对精确组合 3.59.1/359001、3.59.2/359002 保持 `catalog=false`；其他版本对（含 unknown）允许脚本自身检测。这不关闭已有原生/COMMON 目录、下载保护或基础机型对缓存；DIAL 目录扩展自身仍需能力与原子组核验。

必须实际具备 Modern libxposed API 102 与官方远程配置。minSdk 26、targetSdk 29、compileSdk 37；可靠文件保留路径要求 Android 8.1/API 27 或更新。Legacy-only API 93 框架不能加载本版。历史产物的 4 ABI/16 KiB 对齐检查不替代当前 APK 检查或各系统实测。

## 已知脚本原文基线

以下保留为可复核的历史原文清单，**不是 0.7.7 的全局 SHA 允许名单或通用兼容保证**。各变换/诊断的能力覆盖集合不同，也不能将八份文件理解为每个诊断阶段都支持。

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

## 当前脚本模板的实际覆盖

重新审阅的未知 SHA 模板来源为三份 COMMON 与四份 DIAL。下表列代码中的能力契约，不是本轮测试通过表；实际应用仍取决于配置、诊断接收器就绪、完整指纹、精确锚点与原子组。原文 SHA 对应上表。

| 模板来源 | 可用能力契约 | 额外边界 |
| --- | --- | --- |
| COMMON：3.59.2 builtin | COMMON_CATALOG、DECRYPTED_OBSERVER | 同机型不改目录参数，可仅添加已核验观察器 |
| COMMON：已取得在线版本 | COMMON_CATALOG、DECRYPTED_OBSERVER | 同上 |
| COMMON：3.61.0 builtin | COMMON_CATALOG、DECRYPTED_OBSERVER | 同上 |
| DIAL：3.59.1 builtin | DOWNLOAD_ONLY、CACHE_ISOLATION | 无 REQUEST_MODEL、REQUEST_OBSERVER、DECRYPTED_OBSERVER 或 DIAL_CATALOG 模板 |
| DIAL：3.59.2 builtin | DOWNLOAD_ONLY、CACHE_ISOLATION、REQUEST_MODEL、REQUEST_OBSERVER、DECRYPTED_OBSERVER、DIAL_CATALOG | 精确已知 3.59.2/359002 配置仍关闭 DIAL 目录扩展 |
| DIAL：已取得在线版本 | DOWNLOAD_ONLY、CACHE_ISOLATION、REQUEST_MODEL、REQUEST_OBSERVER、DIAL_CATALOG | 无 DECRYPTED_OBSERVER 模板；目录扩展仍受版本对策略约束 |
| DIAL：3.61.0 builtin | DOWNLOAD_ONLY、CACHE_ISOLATION、REQUEST_MODEL、REQUEST_OBSERVER、DIAL_CATALOG | 无 DECRYPTED_OBSERVER 模板 |

**3.59.1 COMMON 只保留 LEGACY_COMMON 的精确全文 SHA 旧目录路径。** 因没有重新审阅其完整 fixture，不把它列为新增未知 SHA 模板，也不包含在上述七份真实原文矩阵中；不能从历史目录支持外推未知 SHA 或观察器支持。COMMON 同机型观察器未通过核验时继续原 loader，不生成无变化副本。

没有诊断事件不直接证明业务未执行；注册成功、字符串变换成功和 HTTP 200 也都不单独证明目录或下载业务成功。

机型目录 83 条：原 27 条对象和顺序保留，补充 56 条完整代号。新增标记 catalog_only、watchface 能力未知；不虚构产品 ID 或地区。详见[资料来源](RESEARCH.md)。
