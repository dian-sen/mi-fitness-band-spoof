# 发布计划与操作

当前版本0.7.5-dialcatalog，versionCode 21，包名io.github.mifitness.bandspoof。用户已授权按“项目GitHub源码与发行资源 → LSPosed目录”顺序发布。此文是流程，只有真实远端结果才记为完成。

**实际进度（2026-11-29）：** [0.7.5 Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/21-0.7.5-dialcatalog)已公开，5个附件已匿名下载并核对SHA-256；[人工申诉 #2845](https://github.com/Xposed-Modules-Repo/submission/issues/2845)已提交，尚未获批或收录。详见[发布状态](PUBLICATION_STATUS.md)。

## 项目GitHub仓库

1. 确认owner/repo、默认分支和实际写入身份；若已有仓库，先读取分支及文件差异，保留无关内容，不强推覆盖。
2. 同步完整Android源码、资源、Wrapper、测试与文档；不提交私钥、机器配置、厂商APK/完整反编译脚本或用户原始日志。
3. 执行构建/JVM测试，检查公开整理与成功0.7.5生产源码一致。
4. 本版复用已成功反馈的原签名APK，保留0.7.5-dialcatalog/21和原证书。发行tag可统一用21-0.7.5-dialcatalog；上传APK、公共完整源码ZIP与SHA256SUMS.txt，正文使用[发行说明](../RELEASE_NOTES.md)。
5. 读回远端提交、release、资源大小与hash，实际匿名下载核对，不把本地文件或draft当作已公开下载。

CI仅编译和测试，不持有既有发行私钥；生成的CI debug APK使用自己的证书，不替代既有升级资源。

## LSPosed / Xposed Modules Repository

依据[官方表单](https://modules.lsposed.org/submission/)、[申请说明](https://github.com/Xposed-Modules-Repo/submission)、[组织要求](https://github.com/Xposed-Modules-Repo)与[模块校验实现](https://github.com/Xposed-Modules-Repo/modules/blob/master/src/index.ts)核对，流程会更新，操作时以官方页面为准。

1. 项目源仓库发行完成后，核查Xposed-Modules-Repo/io.github.mifitness.bandspoof是否已有条目及维护权限。已有条目直接更新，避免重复申请。
2. 首次申请使用官方表单，标题为[submission] io.github.mifitness.bandspoof，附真实源码/release与简述。自动命名空间校验要求对应mifitness GitHub用户或公开所属组织成员；不满足时按官方appeal流程说明权属。保留升级包名与签名，不为自动通过临时改包名。
3. 自动检查通过后，接受官方发行仓库的maintain邀请。需要时由管理员处理命名空间/权属申诉，不能承诺自动成功。
4. 官方发行仓库放README.md、无扩展名SUMMARY和发行资源；源码仍放项目仓库。设置非空Description为模块显示名，Homepage指向真实支持页面。官方提示该维护角色修改description时使用GitHub网页。
5. Release title必须为0.7.5-dialcatalog，tag为21-0.7.5-dialcatalog，正文为变化说明，发布时一并带最终有效APK；只增补asset可能不触发机器人。
6. 本APK实际minApiVersion=102、targetApiVersion=102，并有META-INF/xposed/module.prop/java_init.list/scope.list。目录识别支持Modern模块，但有效元数据不等于任意框架可运行。
7. 核查实际目录页面及版本、下载资源后再记“已收录”。提交issue、获批、建库、release和网站展示分别记录；项目源release不会自动等同目录发行。

## 项目发布目标

- 源码仓库：https://github.com/dian-sen/mi-fitness-band-spoof ，默认分支main。
- 发行页：https://github.com/dian-sen/mi-fitness-band-spoof/releases ，本版tag为21-0.7.5-dialcatalog。
- 发布身份为仓库所有者dian-sen。现有模块包名io.github.mifitness.bandspoof与该用户名不相同，首次LSPosed申请需要按官方命名空间规则核验或人工申诉；升级包名与签名保留。
- 项目统一源码许可证尚未选定；没有擅自指定MIT/Apache，也不把第三方许可证当作项目统一授权。
