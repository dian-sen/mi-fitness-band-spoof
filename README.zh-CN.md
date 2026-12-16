# 中文资料入口

当前公开版本为 **0.7.11-export / versionCode 27**，永久包名为 `io.github.dian_sen.bandspoof`。本轮修复成功下载后的可靠导出、失败恢复与本次文件精确清理，不特判 band11，也不改变真实身份或授权逻辑。项目 Release 和 LSPosed 分发 Release 已发布；构建、295 项 JVM 单测与签名 APK 检查 PASS；没有新增真机验证，不承诺 `-8` 已解决。

## 导出与恢复

公共目录为 `Download/MiFitness-DownloadOnly/`。写入失败后，已校验并带待处理标记的私有副本可在目标应用重启后补导出。队列满或私有归档失败时保留原件，重启不保证恢复。

## 历史日志与验证范围

- 跨型 PID14500：详情已 TARGET，11 次 paid 请求仍 SOURCE（8 次 trial TRUE、3 次 FALSE），均返回 -8、无 result/downloadInfo。同型 PID17758：TRUE/FALSE 各一次 code=0 且有 downloadInfo，随后 FILE HTTP 200 与 BLOCKED call 是文件响应和安装阻断，不是网络下载失败。这不能证明 model 是 -8 的唯一原因。
- model 同步仅在完整已审 COMMON 3.62 契约内执行，按来源/目标配置克隆合格 payload 的顶层 model；保留原 `isTrial` 值和类型、paid/trial 资格、授权、license/sign、did、真实身份、原始返回和异常。未知 cc62 脚本仍拒绝，不扩大名单；全部 18 项安装保护不放宽。
- 仅当成功导出关闭写入并读回核验、公共发布确认（MediaStore `IS_PENDING=0`）、原解压成功及精确唯一资源关联全部成立，才删除本次新 zip 和新解压目录。失败、历史、并发和不确定对象保留；公共导出与私有备份保留。
- 0.7.11 已通过 295 项 JVM 单测、112 项导出和清理测试、163 个原生保护场景及 782 个机型请求场景。见[本版验证记录](VERIFICATION-0.7.11.md)。

## 使用与文档

仍需 Modern libxposed API 102 和远程配置，作用域为 `com.mi.health` 主进程。来源选择真实机型，目标选择商店机型；同型为仅下载模式。保存远程配置成功后强制停止并重开目标应用。未知或不完整原生签名/脚本能力继续 fail closed，不因陌生版本字符串全局禁用，也不自动支持陌生脚本。

0.7.6 起沿用永久包名；同包升级须证书兼容，旧包名独立安装与设置隔离见[迁移说明](<docs/OWNER-PACKAGE-MIGRATION.md>)。本次 /27 已同步到项目与 LSPosed 分发 Release；官方目录最近仍显示 0.7.7，目录同步独立于仓库发布。

- [主说明](<README.md>) · [English](<README.en.md>)
- [0.7.11 真机复测](VERIFICATION-0.7.11.md#附录真机核对要点) · [0.7.10 历史诊断](LOG-DIAGNOSIS80.md)
- [更新记录](<CHANGELOG.md>)
- [安装与恢复](<docs/USAGE.md>) · [能力与历史兼容范围](<docs/COMPATIBILITY.md>)
- [构建与签名](<docs/BUILDING.md>) · [架构](<docs/ARCHITECTURE.md>) · [验证方法](<docs/VALIDATION.md>)
- [发布与 LSPosed](<docs/PUBLISHING.md>)

复测只需脱敏 PID、localId、modelClass、trial 类别、原 code、下载结果存在位及清理阶段；不索要 did、license/sign、token 或原始 payload。原始私日志不放入源码包。旧版报告仅描述对应历史状态。
