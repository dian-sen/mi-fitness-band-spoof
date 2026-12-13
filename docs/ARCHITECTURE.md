# 实现架构

当前说明对应 0.7.11-export /27，基于 0.7.10 的已审 COMMON 及原生保护合同。本轮只调整本地导出、恢复与清理事件关联；不改变机型选择、授权或原始响应。实际验证见 [0.7.11 记录](../VERIFICATION-0.7.11.md)，历史日志见 [LOG-DIAGNOSIS80.md](../LOG-DIAGNOSIS80.md)。

## 初始化与共同安全前提

CatalogHook 在 com.mi.health 主进程读取一次原子远程配置；enabled/source_model/target_model 必须来自完整合法的同一映射，不使用本地草稿补缺。永久模块身份为 io.github.dian_sen.bandspoof，依赖 Modern API 102 与官方远程配置。版本名/码用于已知基线和诊断，不再作为全局启停开关。

NativeSignatures 按完整 Java 契约核验返回类型、参数类型、静态/实例形态、可 Hook 的实现及必要字段/回调。NativeGuardContract 探测实际完整协议契约；必须恰好一个候选匹配且未发生无法排除歧义的探测错误。缺失、不完整或多个候选均拒绝，不按版本号猜测 protobuf parser。3.62.0 的 DeviceContactImpl.call 使用新 vxu/M packet，旧 oyt/L、cku/M 的类名存在也不能代表旧合同成立；新候选已按完整且唯一的合同核验，不能放宽 18 项保护或版本判断。

DownloadOnlyGuard 在事务中注册全部 18 项保护并提交后才置为 active；注册失败或数量不符时回滚未提交 Hook 并清理资源。只有这一共同安全前提满足后才启用伪装。保护覆盖准备/安装、设备传输、原始 protobuf、Huami 本地/IPC、窄范围下载观察/清理及编辑器上下文，不全局封禁 BLE、字体或其他业务。可选能力的独立降级不能绕过 18 项保护。

## 逐能力检测

原生预览读取、脚本 loader 与脚本变换各自核验能力证据。缺失、歧义或不完整的可选能力单独跳过；对应入口或变换保留原应用行为，其他可用能力不因其失败被全局移除。具体降级粒度以相关完整契约或原子变换组为单位，不能只因某个类/短锚点存在就判为可用。

设备页外部预览使用 FaceApiRequestV2 四组读取能力：operation-list 的 model 参数槽 3，V4/V2/detail 槽 0；其余参数和回调保留。历史 APK 中 3.59.2/3.61.0 签名相同，DEX 序号变化本身不是新 Hook 依据。

内部市场从 useDeviceInfo 取得 deviceInfo.device.model，在 DIAL 构造请求，再经 COMMON Axios 转换字段、序列化、加密和发送。原生 V4 命中不能证明 RN 目录覆盖，也不能作为全局替换 product.model 或真实绑定身份的依据。

## 目录与交互下载

既有 DIAL 目录层包含 20 条读取路由/23 个调用点。只复制普通/null 原型对象的属性描述符，替换准确匹配来源值的自有可枚举 model 数据属性；不求值普通 getter，保留原对象、其他字段、Promise 和异常。Proxy trap 仍可能执行，不承诺恶意 Proxy 无副作用。两个 POST 均为目录 feed 读取；新层排除 installed-metadata，原 COMMON 22 路由行为保留。

精确组合 3.59.1/359001、3.59.2/359002 保持旧 DIAL catalog=false 策略，只关闭 DIAL 目录扩展；基础下载保护、机型对缓存和原生/COMMON 旧路径仍独立保留。其他版本对（含 unknown）允许脚本自身核验，不能视为新版兼容承诺。目录扩展通过时，7 个市场缓存键加入机型对与 __cat75，保留原 did/feed 组成和“我的表盘”缓存。

交互下载在原六字段构造后，仅当 isTrial 为 primitive boolean 且 model 准确匹配来源时同步 model。did/id/isTrial/albumChildId/promotionId 保持；独立 signWatchFace 四字段调用不套用。paid/trial、did、license/sign、原资格、原授权、原签名、响应与错误均不修改。

## 脚本变换、缓存与文件

AdaptiveCapabilityProfile 先保留各能力的已知全文 SHA 旧方案。未知 SHA 则必须通过整份脚本的顶层有效 Metro 注册集合、全局模块 ID 唯一性、canonical 且不超过 9007199254740991 的数值 ID/依赖，以及已审阅外层 runtime envelope 指纹；未知外层、隐藏/重复注册或不能确定的语法继续原 loader。在此基础上，相关完整注册（factory、模块 ID、依赖向量）的长度和 SHA 必须逐字节匹配，再验证精确锚点、次数和原子修改组。生产入口没有短锚点回退，不猜测新压缩器。

继承自 0.7.7 的未知 SHA 模板来自三份 COMMON 与四份 DIAL，但各自能力不同，见[逐模板覆盖](COMPATIBILITY.md#当前脚本模板的实际覆盖)。3.59.1 COMMON 没有重新审阅完整 fixture，仅保留 LEGACY_COMMON 精确全文 SHA 的旧目录路径，不属于七份矩阵或新增未知 SHA 模板。不能从“允许检测 unknown”推导任意未来版本兼容。本轮 3.62.0 DIAL 与既有已审阅在线原文逐字节相同；不同的 COMMON 已按精确结构计划 common362-axios1243-v1 独立核验外层 envelope、Axios/bind/encryption 完整合同与实际输出。DIAL 同字节不作为 COMMON 兼容依据；离线/设备验证边界见本版核验记录。

BundleFilePatcher 对跨机型 DIAL 先整体完成 DownloadOnlyJsPatcher 与 DialCachePatcher；任一失败都不重定向 loader，不能只留下其中一半。同机型 DIAL 可只应用下载保护并独立添加观察器；同机型 COMMON 不改目录参数，可仅添加通过契约与接收器就绪检查的观察器。随后可选的请求 model、请求观察、解密观察和 DIAL 目录扩展分别核验，失败保留已保护字节。最终无有效变换则继续原 loader，不写无变化副本。

文件处理保持有界 UTF-8 输入和 8 MiB 上限，原文件不覆盖。派生文件名和内存复用均以最终输出字节 SHA 为键，配置机型对、目录策略及补丁内容生成不同字节即分开；不按输入 SHA 直接复用，避免 catalog=false 与其他策略串用。

RN/YRN 文件 loader 只替换文件参数。资产适配还需自己的完整 factory 契约和已核验脚本；在原 factory 成功后才转保护文件 loader，保留 sourceURL/sync。返回字符串可由 asset URL 变为派生文件名；历史已核对消费方忽略它，但不宣称所有 Android 或未来消费方行为完全等价。

下载在准备、解包、安装前截停。描述符、fstat、双哈希和有界后台复制保留原资源，验证副本按内容地址保存，随后尝试 MediaStore 导出。不改变原 bin/zip，不制造安装成功；导出失败保留已验证应用私有副本。

## 诊断的证据层级

CATPATCH75 APPLIED 只证明目录字符串生成，CATTRACE75 证明相关目录调用点执行改写；REQTRACE74 的局部 ID 不是网络请求 ID。原生契约通过、Hook 注册、COMMON_READY 和 HTTP 200 都不能独立证明业务成功。诊断应结合同次冷启动能力探测和对应业务事件解读，且不输出原始 model/did/URL/授权内容。版本诊断的 supported=false 仅表示未命中历史版本元数据；nativeGroup=false 仅表示四项原生读取未全部到位，两者都不等于模块全局关闭。实际逐项状态看 Native read capability registered/unavailable。
