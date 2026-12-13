# 适配版本与实测范围

当前源码版本为 **0.7.11-export /27**，永久包名 `io.github.dian_sen.bandspoof`，目标主进程 `com.mi.health`。本轮针对 3.62.0 COMMON362 的下载机型不同步和下载后精确清理进行修复；配置机型通用，不对米环 11 特判。18 项保护、实际合同与完整脚本指纹门槛保留，未知 cc62 DIAL 仍拒绝。详见 [0.7.10 日志诊断](../LOG-DIAGNOSIS80.md)及本分支的新增导出验证记录。下文旧版适配记录属于历史证据，不能代替本版真机验证。

## 版本基线与证据范围

| 应用版本 | versionCode | 证据与状态 |
| --- | --- | --- |
| 3.59.1 | 359001 | 用户此前确认目录、试用、下载正常；已知精确版本对保持旧 DIAL catalog=false 行为 |
| 3.59.2 | 359002 | 用户此前确认目录、primitive true/false 交互试用及下载正常；已知精确版本对保持旧 DIAL catalog=false 行为 |
| 3.61.0 | 361000 | 0.7.5 增加 DIAL 20 路由/23 调用点与 7 缓存隔离；2026-11-28 用户确认适配成功 |
| 3.62.0 | 362000 | 本轮用户 APK 静态身份已确认；原生新 packet 完整契约与不同的 COMMON 需独立核验；DIAL 与已审阅在线原文逐字节相同，不代表整版或实机通过 |
| 其他或版本名/码失配 | 含 unknown | 不因版本元数据本身全局禁用；按实际原生和脚本能力检测，未承诺整版兼容 |

本轮用户输入 APK 为 `mi-health-3.62.0.apk`，静态确认为 `com.mi.health` / `3.62.0` / `362000`，输入 SHA-256 为 `0ff1a091c7732bfd5d09f82dfd94124e381577d045d0f70fba47e22193b475fa`。这只是目标 APK 的输入身份，不是模块产物校验。

DeviceContactImpl.call 的 packet 契约从旧 `oyt`/`L`、`cku`/`M` 变为 `vxu`/`M`；本轮已按声明类、访问形态、参数、返回及必要回调完成完整唯一契约静态核验，不能因旧类短名仍存在而猜选 parser。全部 18 项保护仍须完整提交，未知、缺失、歧义或不完整契约 fail closed。3.62.0 builtin DIAL 与已审阅在线 DIAL 原文逐字节相同；不同的 builtin COMMON 已通过独立 `common362-axios1243-v1` 结构计划、真实模块离线执行与精确槽检查验证，没有新增整份 COMMON SHA 放行。实际结果与无设备验证的边界见本版核验记录。

历史用户反馈保留各自版本语境。本轮用户反馈 0.7.10 的伪装、下载和试用正常，但公共目录的副本可能缺失；0.7.11 的导出改动尚未由手机复测。实际本地验证见 [0.7.11 记录](../VERIFICATION-0.7.11.md)，不外推所有账号、区域、框架或热更新均兼容。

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

以下保留为可复核的历史原文清单，**不是 0.7.8 的全局 SHA 允许名单或通用兼容保证**。各变换/诊断的能力覆盖集合不同，也不能将八份文件理解为每个诊断阶段都支持。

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

下表保留继承自 0.7.7 的三份 COMMON 与四份 DIAL 模板基线，列出能力契约，不是本轮测试计数表。3.62.0 COMMON 已由独立结构计划核验，不作为旧全文 SHA 模板；3.62.0 DIAL 的同字节关系也不增加独立模板。实际应用仍取决于配置、诊断接收器就绪、完整指纹、精确锚点与原子组；本版实际范围见核验记录。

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
