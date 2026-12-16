# 更新记录

## 0.7.11-export /27（项目与 LSPosed Release 已发布）

- 修复表盘资源偶发未导出：RNFS 成功下载不再因清理资格失败而跳过归档；同一路径的后续成功下载可导出最新内容，缓存 ZIP 仅在原解压成功后导出。
- 公共导出失败时保留已验证的私有副本。待处理标记写入成功后，重启目标应用可补导出，每次最多 16 份。恢复不会删除原应用缓存或再次请求下载。
- 清理与归档解耦：只有本次新建 ZIP／解压目录、完整导出读回与发布确认、原解压成功、精确 blocked 路径或 prepare 包唯一关联且清单哈希一致时才删除；历史、并发、失败、身份不明和无对应业务事件一律保留，历史文件租约不被提前释放。
- 兼容目录创建时间退化为修改时间的文件系统。身份或内容核验失败时保留原件。
- 未特殊处理 band11，保留所有配置机型的通用逻辑、真实设备身份、授权签名、付费／试用结果和原响应；未知 cc62 脚本继续拒绝。
- 本版通过 295 项 Gradle 单测、112 项资源测试、163 个原生保护场景及 782 个机型请求场景。详见[验证记录与复测步骤](VERIFICATION-0.7.11.md)。尚未真机复测。

## 0.7.10-download-cleanup /26（本地交付，未发布）

- 修复已审 COMMON 3.62 paid 下载链路的通用 model 同步：在原 data ?? params 选择之后、原转换和加密之前，只对满足精确契约的 SOURCE 顶层 model 同步为配置 TARGET，不特判 band11，不改变原 payload/config、trial 布尔值与类型、paid/trial 资格、授权、license/sign、did、真实身份或原返回码。
- 日志对照：PID14500 跨型 11 次 paid SOURCE（8 TRUE、3 FALSE）均 -8，而详情已 TARGET；PID17758 同型 TRUE/FALSE 各一次 code0 且有 downloadInfo，后续 FILE HTTP200 与 BLOCKED call 是文件响应和安装阻断，不是网络下载失败。不据此认定 -8 的唯一原因或宣称已解决。
- 成功导出后的清理仅涉及本次新 zip 与新解压目录：关闭写入后读回核验、公共发布状态确认（MediaStore pending=0 并复查）、原解压成功及精确唯一资源关联缺一不可。失败、历史、并发和不确定对象保留；公共导出和私有备份保留。
- 未知 cc62 脚本继续拒绝，完整原生契约、脚本能力门控及全部 18 项保护不放宽；永久包名与 Modern API 102 保持。
- 历史离线结果和签名信息见 [0.7.10 验证记录](VERIFICATION-0.7.10.md)。
- 新增[日志诊断与四项真机复测](<LOG-DIAGNOSIS80.md>)：跨型、同型、导出失败、历史/并发。只收集脱敏事件元数据，不索要 did、license 或原始 payload，不将私日志放入源码包。

## 0.7.9-362-chain /25（历史本地诊断交付）

- 在已审 COMMON362 加密前与原解析后增加 COMMONREQ79 有界只读 REQUEST/RETURN/ERROR 观测，用 localId 关联 modelClass、trial 类别、原 code 和结果存在位；该版不改变 paid 下载 model 规则，不承诺解决 -8。见[历史诊断](<LOG-DIAGNOSIS79.md>)。

## 0.7.8-362-compat /24（3.62.0 本地适配交付）

- 基于已在项目与 LSPosed 分发 Release 实际发布的 0.7.7-adaptive；本次只交付本地适配，不自动外发，不重新申请 LSPosed 收录。
- 目标为用户提供的 3.62.0/362000/com.mi.health APK；静态来源与 SHA-256 见[兼容说明](docs/COMPATIBILITY.md)。
- 定位 DeviceContactImpl.call 的 packet 契约变更：新 vxu/M，旧 oyt/L、cku/M；本轮按精确完整且唯一的原生契约核验，不按相似类名猜选 parser，全部 18 项安装保护仍为伪装前提。
- 3.62.0 原生 vxu/M 完整契约与 18 项保护、COMMON common362-axios1243-v1 结构计划分别完成离线核验；DIAL 与既有已审阅在线样本逐字节相同。测试边界和结果见 VERIFICATION-0.7.8.md。
- 永久保留 io.github.dian_sen.bandspoof、Modern API 102、paid/trial、did、license/sign、真实响应、原授权与真实设备身份边界；未知、缺失、歧义或不完整契约继续 fail closed。
- 本版实际命令、测试数、构建、证书与产物哈希仅以 [VERIFICATION-0.7.8.md](VERIFICATION-0.7.8.md) 为准，不沿用历史数；不操作设备、不执行目标应用网络业务、不发布。以下历史条目保留原有版本与记录语境。

## 0.7.7-adaptive /23 — 2026-11-29（发布已获用户授权）

- 将应用版本名/码从全局适配开关改为诊断信息；未知或失配版本对本身不禁用整个模块。
- 原生能力按实际完整签名核验；未知 SHA 脚本需顶层有效 Metro 注册集合、全局唯一模块 ID、canonical/safe integer 数值 ID/依赖、已审阅外层 runtime envelope、完整 factory/id/deps 逐字节指纹、精确锚点和原子组。未知外层或不确定语法保留原 loader，生产入口无短锚点回退。
- 新增未知 SHA 模板为三份 COMMON 与四份 DIAL，能力覆盖各不相同；3.59.1 COMMON 仅保留 LEGACY_COMMON 全文 SHA 旧目录路径，不在新增模板/七份矩阵中。跨型 DIAL 的下载保护与基础缓存整体提交，可选组失败保留已保护字节；同型允许独立观察。
- 全部 18 项保护仍须完整注册并提交后才开启伪装；不放宽安装/传输边界。
- 已知精确版本对 3.59.1/359001、3.59.2/359002 保持旧 DIAL catalog=false 行为，其他版本（含 unknown）允许脚本独立检测。
- 保留 Modern API 102、paid/trial、did、license/sign、原授权结果和真实设备身份；永久使用 io.github.dian_sen.bandspoof。
- 当前构建、测试及产物证据见 [VERIFICATION-0.7.7.md](VERIFICATION-0.7.7.md)；不沿用历史通过数。本版验证仅离线，未操作手机或执行目标应用线上业务。
- 修正文档发布状态：0.7.6 已实际发布且 LSPosed 官网收录成功；0.7.7 的发布流程已获用户授权，tag 为 `23-0.7.7-adaptive`，实际状态以[发布记录](docs/PUBLISHING.md)链接的 GitHub 与 LSPosed 分发 Release 页面为准；沿用既有收录，无需重新申请。此前 3.59.1/3.59.2/3.61.0 用户反馈不等于本版实机验证。

## 0.7.6-owner-package /22

- 为满足 LSPosed 自动命名空间要求，将模块 applicationId/namespace 迁移为 io.github.dian_sen.bandspoof。
- 沿用 0.7.5 已成功的表盘目录、3.59.x/3.61.0 机型同步、试用/下载路径与 18 项保护，不改业务 Hook。
- 新包与旧包是独立安装，设置不自动迁移；旧 0.7.5 Release 保持不变。

## 0.7.5-dialcatalog /21 — 2026-11-28

- 修复3.61.0外部预览与内部市场目录分流，新增V361-only20路由/23调用点、7个缓存隔离。
- 保留3.59.1/3.59.2目录、试用、下载及全部18项保护。
- 30组/222项JVM单测及全文回归通过。
- 2026-11-28用户确认3.61.0适配成功。公共整理不改变生产代码或APK。

## 0.7.4-requesttrace /20

增加已知DIAL下载REQUEST/RETURN有限元数据观察，保留原Promise和结果。

## 0.7.3-assettrace /19

增加有界资产工厂追踪，保持原factory结果和异常。

## 0.7.2-361compat /18

加入3.61.0已知DIAL下载model、COMMON观察与资产路径，机型扩展83条。此时内部市场问题尚未完全修复。

## 0.7.1-trialmodel /17

修复primitive true试用请求遗漏；true/false原值保留。用户随后确认3.59.2试用正常。

## 0.7.0-modeltest /16

在交互下载六字段精确调用点同步model，保留其他字段与独立签名路径。

## 0.6.4–0.6.9

补充下载、业务、详情及在线COMMON诊断，保留原错误，不给未知业务码编造定义。

## 0.6.3及更早

建立Modern102、原子远程配置、原生四组目录/COMMON白名单、同型仅下载、安装保护和原文件保留。

旧版文档按版本号保留，描述各自研发时状态。
