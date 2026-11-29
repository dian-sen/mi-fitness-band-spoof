# 发布状态

记录日期：2026-11-29。GitHub发行与LSPosed审核分别记录；提交申请不等于已上架。

| 项目 | 实际状态 |
| --- | --- |
| [源码仓库](https://github.com/dian-sen/mi-fitness-band-spoof) | 已创建并同步完整Android实现、资源、Wrapper、测试、使用/适配/构建文档 |
| [0.7.5发行页](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/21-0.7.5-dialcatalog) | 已公开，非草稿；5个附件均已匿名下载核验长度与SHA-256 |
| [LSPosed首次申请 #2844](https://github.com/Xposed-Modules-Repo/submission/issues/2844) | 被自动命名空间检查关闭并锁定 |
| [LSPosed人工申诉 #2845](https://github.com/Xposed-Modules-Repo/submission/issues/2845) | 已提交并读回确认，等待官方人工审核；尚未获批或目录收录 |

## 发行资源

- 版本：`0.7.5-dialcatalog` / versionCode `21`。
- 包名：`io.github.mifitness.bandspoof`，保留原升级签名。
- tag：`21-0.7.5-dialcatalog`；发行源码提交：`470a2029b0518ca92f2aa95011312236078a7d3a`。
- 附件：已验证的原APK、完整公共源码ZIP、发行说明、发行清单、[SHA256SUMS.txt](https://github.com/dian-sen/mi-fitness-band-spoof/releases/download/21-0.7.5-dialcatalog/SHA256SUMS.txt)。
- APK SHA-256：`8b97e9b80605c9449d7c22d6c1db5aa57219a26f4d775c6f239b8a537308e289`。

main分支后续的CI配置及发布状态文档提交不改变既有tag、发行APK或源码ZIP；发行清单标明的源码快照保持可核对。

## 审核说明

维护账户为`dian-sen`，现有包名使用`mifitness`命名空间。申诉已明确不声称拥有该GitHub命名空间，请求管理员决定是否允许保留现有包名及升级连续性。不为通过自动校验擅自改包名，也不把申请、申诉或GitHub Release称为LSPosed已上架。

在官方审核完成前，可使用上述GitHub Release。框架、作用域、保存资源及停用恢复方法见[操作指南](USAGE.md)。

## 验证与CI

公开整理后的源码已在本地通过30组/222项JVM测试及51场景/473检查的资产回归；7份派生输出与原发行版本一致。测试用户确认与独立离线验证的范围见[验证说明](VALIDATION.md)。

[GitHub Actions运行记录](https://github.com/dian-sen/mi-fitness-band-spoof/actions)单独展示托管构建结果，不能用本地测试结果冒充托管CI通过。CI debug APK采用CI临时签名，不替换本次沿用原证书的升级APK。
