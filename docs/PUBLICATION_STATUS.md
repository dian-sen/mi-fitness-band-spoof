# 发布状态

## 0.7.11-export（2026-12-17）

当前公开版本为 0.7.11-export / versionCode 27，tag `27-0.7.11-export`。项目 Release 于 2026-12-15T11:41:22Z 公开，LSPosed 分发 Release 于 2026-12-16T16:10:03Z 公开。下列状态已从 Release API、匿名下载和官方目录分别核验。

| 项目 | 已核验状态 |
| --- | --- |
| [发行源码](https://github.com/dian-sen/mi-fitness-band-spoof/tree/27-0.7.11-export) | tag 固定在 `3ab89a383ff4d0254c34ed0048a6e2742e1196b6`；源码 ZIP 297 个文件与该提交核验一致，构建输入 128 个 |
| [项目 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/27-0.7.11-export) | 非草稿、非预发行、已设为 latest；七份附件的大小和远端 SHA-256 均已核验 |
| [LSPosed 分发 Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/27-0.7.11-export) | 非草稿、非预发行、已设为 latest；提供同一 APK 和 `SHA256SUMS.txt`，两份附件的大小和远端 SHA-256 均已核验 |
| [分发说明提交](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/commit/b642185323f3f62151f418b5c49c01e08e3e9597) | `main` 与 tag 指向 `b642185323f3f62151f418b5c49c01e08e3e9597`；README 和 SUMMARY 均已匿名读回，与准备内容一致 |
| 公开 APK 下载 | 两个仓库的公开下载 URL 均返回 HTTP 200、13,623,229 字节，SHA-256 与本地签名产物一致 |
| [官方模块目录](https://modules.lsposed.org/module/io.github.dian_sen.bandspoof/) | 本次抓取 HTTP 200，模块说明已含 0.7.11，但 latest stable 和发行下载列表仍为 0.7.7-adaptive；尚未确认 0.7.11 下载入口同步 |

- APK SHA-256：`f78104f1ac5176e92258acdbc1e5a7cc3e4d0a0f319817460b555ceab8b31c18`。
- 源码 ZIP SHA-256：`0cda909f1bd748c6a595ee50c0bce1c3ffac8fbfbb47c86e7813b8bebbc4d775`。
- APK 既有证书 SHA-256：`13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f`；v2/v3 签名、Modern API 102 元数据、四 ABI 和 16 KiB 对齐均已核验。
- 本次发布未新增 Android/LSPosed 真机或线上业务验证。295 项 JVM 测试、112 项导出清理测试、163 个原生保护场景及 782 个机型请求场景的具体边界见 [0.7.11 验证记录](../VERIFICATION-0.7.11.md)。
- 发布后的 `main` 文档提交不改变上述 tag、签名 APK 或源码 ZIP。Release 附件中的发布前验证标记是构建和源码推送时的历史快照。

## 0.7.7-adaptive（2026-11-30）

当前版本为 0.7.7-adaptive / versionCode 23，tag 23-0.7.7-adaptive。用户已明确授权发布，下列状态于 2026-11-29T17:32:05.380260+00:00 独立读回确认。

| 项目 | 已核验状态 |
| --- | --- |
| [发行源码](https://github.com/dian-sen/mi-fitness-band-spoof/tree/29784181f481b30800818047528da776fc12a2b4) | 221 份发行文件逐项核验 Git blob 与权限，保留既有发布状态文档；未 force-push |
| [项目 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/23-0.7.7-adaptive) | 非草稿、非预发行，已设为 latest；7 份附件均已匿名下载逐字节和 SHA-256 核验 |
| [LSPosed 分发 Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/23-0.7.7-adaptive) | 非草稿、非预发行，已设为 latest；APK 与校验清单均已匿名下载核验，APK 与项目发行完全一致 |
| 分发说明 | 既有分发仓库 README 与 SUMMARY 已更新并读回；没有重新申请模块或改动旧版发行 |
| [官方目录](https://modules.lsposed.org/module/io.github.dian_sen.bandspoof/) | 既有目录已收录；本次抓取尚未确认新版本下载入口，索引同步独立于仓库发布 |

- APK SHA-256：a136fe7a8df5f41facfe358b621969a7a864bfe64aad1a65cae5eeb62c1f983c。
- 源码 ZIP SHA-256：3e76115a12e8170f57fe59d55eb379c11080e7dee151cf42b1d6e728f64107ff。
- 245 项 JVM 测试、102 原生场景、342 自适配场景及旧版全文回归等离线工程证据见 [验证记录](../VERIFICATION-0.7.7.md)。本版没有 Android/LSPosed 设备实测，不保证任意未来版本兼容。
- 保留包名 io.github.dian_sen.bandspoof 与既有签名，同包同证的 0.7.6 可覆盖升级；API102、全部 18 项安装保护、原购买/试用/授权及设备身份边界不变。
- main 上本次发布状态文档更新不改动发行 tag、APK 或源码 ZIP；归档中的发布标记是本地验收时的历史快照。

## 0.7.6 历史发布快照（2026-11-29）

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
