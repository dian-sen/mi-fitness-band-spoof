# 发布状态

记录日期：2026-11-29。当前版本为 `0.7.6-owner-package` / versionCode `22`，当前及后续版本统一使用包名 `io.github.dian_sen.bandspoof`。

| 项目 | 已核验状态 |
| --- | --- |
| [完整源码](https://github.com/dian-sen/mi-fitness-band-spoof/tree/29e579670a50a0b20c72b45e90d443c6d74bf389) | 196 份发行源码、资源、Wrapper、测试和文档已发布；原有远端发布状态文档保留 |
| [项目 0.7.6 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/22-0.7.6-owner-package) | 非草稿、非预发行；11 个附件均已匿名下载核验字节数与 SHA-256 |
| [新自动申请 #2853](https://github.com/Xposed-Modules-Repo/submission/issues/2853) | 由 dian-sen 提交，XposedBot 已批准并关闭 |
| [LSPosed 专用仓库](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof) | 维护邀请已接受，README.md 与 SUMMARY 已发布；仅包含发行说明，不复制完整源码 |
| [LSPosed 0.7.6 Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/22-0.7.6-owner-package) | APK 与 SHA256SUMS.txt 已公开，两份附件均已匿名下载核验；APK 与项目发行逐字节一致 |
| 仓库展示名称 Description | 已通过 GitHub 网页保存为“表盘商店机型选择”；公开 GitHub API 独立读回一致 |
| Home Page 支持链接 | 已通过 GitHub 网页保存为[项目问题反馈](https://github.com/dian-sen/mi-fitness-band-spoof/issues)；网页与公开 API 读回一致 |
| [官方模块目录](https://modules.lsposed.org/module/io.github.dian_sen.bandspoof/) | 2026-11-29 18:02:23（Asia/Shanghai）核验为 HTTP 200，显示正确包名、0.7.6-owner-package 稳定版及 APK/校验文件下载入口，已收录 |

自动批准、接受邀请、仓库发行和网站目录收录均已分别核验完成。早先 17:50 的核验仍为 404，18:02 的官方目录已返回 200；同一时段补全了 Home Page，但没有证据证明该字段变更就是目录开始显示的原因。当前状态为已收录，不再等待目录同步。本次仅补全仓库资料和发布状态文档，现有发行 tag、APK、源码 ZIP 与附件均保持原样。

## 发行与迁移

- 发行 tag：`22-0.7.6-owner-package`；对应源码提交：`29e579670a50a0b20c72b45e90d443c6d74bf389`。main 后续的发布状态文档更新不改动该 tag、APK 或源码 ZIP。
- APK SHA-256：`4bf29ed4f92356d7433ad38f8afe04c9e45b2c6c054ff5d53437fd886a83f9d8`；源码 ZIP SHA-256：`305c641ce71916ffe6036905afe962ee6b100fc70b4246b7d809d2f465b65fa4`。
- 本地构建通过 30 组 / 223 项 JVM 测试；新包尚未完成 Android 真机安装验证。详见[发行验证](../VERIFICATION-0.7.6.md)和[验证说明](VALIDATION.md)。
- 新包与旧包是独立安装，旧设置不自动迁移。先记录机型组合、停用旧模块，再启用新模块并确认 API102 远端保存，最后重启小米运动健康；不清除小米运动健康数据。详见[迁移指南](OWNER-PACKAGE-MIGRATION.md)。

## 历史记录

- [0.7.5 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/21-0.7.5-dialcatalog) 保持原样，使用旧包名 `io.github.mifitness.bandspoof`；其旧版测试数字和源码快照属于该版本。
- [旧申请 #2844](https://github.com/Xposed-Modules-Repo/submission/issues/2844) 曾被命名空间检查关闭；[旧人工申诉 #2845](https://github.com/Xposed-Modules-Repo/submission/issues/2845) 未修改。当前发布改走符合账户命名空间的新包自动申请，已不以旧申诉作为发布前提。
- 包名变更由维护者明确授权。后续版本保留 `io.github.dian_sen.bandspoof`，并同步 Modern 模块入口、配置身份和工具路径。
