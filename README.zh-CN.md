# 中文资料入口

当前版本为 **0.7.7-adaptive / versionCode 23**，tag 为 `23-0.7.7-adaptive`，永久包名仍为 `io.github.dian_sen.bandspoof`。用户已授权发布；实际公开状态以[发布记录](docs/PUBLISHING.md)链接的 GitHub 与既有 LSPosed 分发 Release 页面为准，授权本身不代表远端已完成。0.7.6 已发布且已在 LSPosed 官网收录，无需重新申请。

从 0.7.6 升级：同包名且使用同一签名证书的 0.7.7 可覆盖安装并保留模块设置；以实际 APK 证书核验为准。更早旧包名的独立安装和设置隔离属于历史迁移问题，见[历史迁移说明](docs/OWNER-PACKAGE-MIGRATION.md)。仍需 Modern libxposed API 102 和远程配置。

本版按实际能力探测：完整原生契约与脚本证据分别判定。未知 SHA 需核验顶层有效 Metro 注册集合、全局模块 ID 唯一性、数值 ID/依赖的 canonical/safe integer、已审阅外层 runtime envelope 和相关完整 factory/id/deps 指纹、精确锚点及原子组；未知外层或不确定语法保留原 loader，不退回短锚点，能力缺失各自降级；下载保护必须全部注册后才允许相关伪装。未知版本或未知脚本 SHA 既不自动获得支持，也不因版本字符串或全文件 SHA 陌生而直接全局关闭。精确历史组合 3.59.1/359001、3.59.2/359002 关闭 DIAL 目录扩展，其他组合在运行时探测。跨型 DIAL 的下载保护和基础缓存必须整体成功；同型保留保护，可独立观察。新增未知 SHA 模板为三份 COMMON 与四份 DIAL；3.59.1 COMMON 仅保留 LEGACY_COMMON 全文 SHA 旧路径，不属于新增模板或七份矩阵。实测历史不能代替本版真机验证。

- [项目说明](README.md)
- [安装、配置、保存位置及停用恢复](docs/USAGE.md)
- [能力检测与历史实测范围](docs/COMPATIBILITY.md)
- [构建、签名与本地复跑](docs/BUILDING.md)
- [架构与降级边界](docs/ARCHITECTURE.md)
- [适配计划](docs/ADAPTATION_PLAN.md)
- [验证方法](docs/VALIDATION.md)
- [本版验证记录](VERIFICATION-0.7.7.md)
- [更新记录](CHANGELOG.md)
- [发布与 LSPosed 分发状态](docs/PUBLISHING.md)

付费、试用、真实设备 did、授权、签名与真实身份边界不变，不伪造安装成功。带旧版本号的诊断、验证和迁移文档描述研发当时状态；本版实际执行过的检查以本版验证记录为准。
