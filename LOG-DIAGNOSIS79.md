# 0.7.8 / 小米运动健康3.62.0 真机日志诊断与复测

## 结论

**不能凭商店显示目标机型，认定详情与试用全链路成功；本次也不以旧离线测试证明真机成功。**

本次附件的晚间日志可确认：3个主进程、7次 PAID_DOWNLOAD 请求，全部收到HTTP200，随后解密成功并解析到业务码 -8，均无 result、url、license、downloadInfo、configFile/V2。最接近的失败层是HTTP成功之后的业务响应，而非这7次的DNS/TLS/连接超时。-8的服务端含义、页面“网络连接异常”的映射和是否由参数不匹配引起，现有日志无法定论。

原生详情机型参数确有 SOURCE -> changed=true 命中，因此不能称“详情入口完全没伪装”；但这只证明一个原生入口，不证明RN详情、POST扩展接口、最终下载参数及header全相同。另有未知脚本cc62fd56...被完整能力检查跳过，第二进程还出现size_out_of_bounds；它们的类别、内容和具体页面映射未提供，不可猜测为DIAL、详情bundle或任意放行。

已实施的最小改动是修复观测缺口：0.7.9-362-chain /25在已审 COMMON362 的加密前和原解析后加只读metadata探针，独立于DIAL。它不改变当前机型替换规则、不替换业务码、不伪造试用成功、不改真实设备身份或授权签名；**这是诊断增强版，不是已经解决 -8 的业务修复。**

## 附件与主日志定位

原附件为当次 LSPosed 日志压缩包；SHA-256：3af6fef667b2d8db479cbe5b59745093de5d6343f93e21b870b69b8cdeac9bf9。提取保持字节不变，仅把文件名时间戳冒号改为下划线，映射在本地evidence/log-manifest.json。

主证据原 entry 为 log/modules_2026-12-11T19:42:09.826965.log（M），同次 verbose 为镜像（V），两者不重复计数；原始日志仅保留在本地证据区，不进入源码包。以下时间均2026-12-11 Asia/Shanghai，行号使用M原始文本。log.old及旧崩溃不混入晚间结论。

| 阶段 | M行号 | 实际证据与边界 |
|---|---|---|
|晚间启动PID22598|27580–27595|Modern API102、versionCode362000、配置complete/enabled/spoof=true；V362完整签名；18guard ACTIVE；RN/YRN/asset及4个原生读取注册。knownVersion=false只是历史元数据，不代表关闭|
|COMMON命中|27601、27700、27875|COMMON原sha4335c08f...b1b53，BIZPATCH69 APPLIED，脚本被重定向。不是DIAL/最终请求参数证据|
|另一脚本拒绝|27607|cc62fd56343294efd77d952bdd6943e519125c3f434ad88f9370c09fb2d1456a capabilities_rejected；内容/类别未知|
|另一加载失败|27704|size_out_of_bounds；日志没有长度和脚本身份，不能断定为空、超8MiB或DIAL|
|详情原生命中|27613、27615、27710|READ_DETAIL modelClass=SOURCE changed=true；保留的模型类别日志证明原生slot改写，不显示实际target值、header或所有RN参数|
|商店原生读取|27611、27698、27708、27873、27879|READ_V4 SOURCE changed=true；用户另反馈UI商店显示已改，不能外推下游|
|观测未绑定|27659、27715、27884等|payloadObserved=false、originalFailed=false、binding=UNOBSERVED；后续确有解密/解析，不能解释为没有回包|

|PID|请求时间/行号|HTTP200行号|业务-8行号/最终BIZ seq|
|---|---|---|---|
|22598|22:28:04.839 /27657|27658|27662 /5|
|22598|22:28:08.531 /27664|27665|27669 /9|
|22598|22:28:14.101 /27671|27672|27676 /13|
|24061|22:28:40.744 /27713|27714|27718 /5|
|24061|22:28:42.696 /27720|27721|27725 /9|
|24061|22:28:48.885 /27727|27728|27732 /13|
|27442|22:29:31.383 /27882|27883|27887 /5|

这是按同PID、邻近时序、连续序列和没有重叠调用关联的强观察，但旧日志没有共同requestId/实际isTrial，不能唯一认定每条就是某个具体表盘点击。第三PID没有可见READ_DETAIL；DIAG序号存在跳跃，不以日志缺失直接证明未执行。

早间另一个PID23099在12:46:13合同阶段失败（log/modules_2026-12-11T10:44:15.907134.log:26420–26427），与晚间V362 ACTIVE属于不同启动阶段。日志未记录模块自身versionName/code及APK SHA，0.7.8版本由用户描述和本地交付对应，不能由日志独立认证。full.log只用于进程/UI边界，其swipe-up/settings-force-stop终止不当作模块崩溃；system portaldev重复hook异常不归本模块。

## 参数链路、根因与待确认项

1. **已确认的观测缺口，以及待定位的脚本适配拒绝：** 当前留存log/的21个日志和full.log的12-11部分，没有REQTRACE74、MODELTEST72、BIZPATCH69 bundle=DIAL或DIAL_READY。0.7.8的试用model同步/REQUEST74依赖对应完整DIAL结构；已知COMMON有业务code观察，却不记录每请求的final model/isTrial/slot。因此这次无法把详情或试用参数类别与-8唯一绑定。
2. **尚未确认的参数遗漏：** 来源/目标model、最终data/params、原始isTrial类型和真实绑定header未入日志。既有COMMON目录白名单只改顶层model，不改嵌套model；详情读取GET与业务POST语义不同，不能把POST扩展/安装元数据当读目录而宽泛改写。没有证据支持改did、license、sign、资格或真实绑定身份。
3. **已观察到的业务失败：** -8 + 无下载结果；具体可能是业务校验、资格/资源/机型范围或其他服务器规则，不能给-8编造官方定义，也不能称为已经验证的授权失败。
4. **真实网络层：** 这7次有HTTP200和解密成功，不支持由DNS/TLS/超时解释；仍不能排除其他未记录请求或网络中间设施。原始响应message、服务端requestId及客户端完整错误栈尚缺。HTTP200本身也不是业务成功。
5. **未知/超界脚本：** 不清楚cc62...与size_out_of_bounds的业务身份。需要与该次运行对应的实际hot-update index.android.bundle、bundleInfo/版本、长度与SHA。当前APK内置的已审DIAL不是该未知sha，不能拿它替代本次缓存脚本原文。

## 最小实施与不做的改动

新增CommonRequestPatcher/Trace，只在COMMON_362完整profile+1243/1247/2631完整scope指纹成立后，原子加入REQUEST/RETURN/ERROR探针。REQUEST紧邻encryptParameters前、在既有目录选择后，观测最终payload；响应仍由原业务代码解析/返回，探针读取own数据描述符。WeakMap不向原请求加字段，localId按同一config引用对应；64条/32请求限额，重启进程后重新采集。

新标签 COMMONREQ79 只输出固定route/method/slot/localId/modelClass SOURCE/TARGET/OTHER/ABSENT/OPAQUE、trial TRUE/FALSE/OTHER/ABSENT/OPAQUE、stage、int32/null业务code与结果存在位。不会打印model值、did、token、URL、license/sign、正文或异常消息。getter不额外求值，诊断桥异常或Promise拒绝被吞掉；未知/重复/缺失结构只拒诊断并保持此前受保护输出。

**没有改变 paidwatchface/download 的model规则、isTrial真值或类型、did/header、资格校验、签名、原响应或安装阻断。没有把未知cc62直接加入名单。** 下一步业务修复必须以真实script和新COMMONREQ79参数证据确定，不先扩大替换范围。

## 真机复测步骤（由用户在授权测试环境操作；本次未操作手机）

1. 保存当前模块配置、版本页和目标APK版本截图；不要清除小米运动健康数据、解绑设备、降级或购买资源。确认同包同证的诊断APK安装成功，仅作用域com.mi.health，保存框架远程配置并强制停止重开应用。
2. 新建一次日志窗口或记下起始时间。每轮重开进程，先确认V362/18guard ACTIVE与COMMON362加载；记录模块版本0.7.9 /25和目标362000。不要把早间旧启动或另一PID拼到新轮。
3. 固定同一账号、地区、真实设备、网络、来源/目标配置和同一个具有原本试用资格的表盘：依次打开商店、详情，仅点一次试用，记录三次动作时间和提示截图。不要向真实设备安装跨型号资源，不反复消耗试用额度。
4. 对照COMMONREQ79：商店CATALOG/详情DETAIL或DETAIL_V4的GET预期已改目录model类别TARGET；原逻辑排除的POST不强制改。PAID_DOWNLOAD的REQUEST看slot/trial/modelClass；本版本只观察，不自动把SOURCE改TARGET。若已知原DIAL模型同步条件应成立（布尔isTrial且来源model）但COMMON仍SOURCE，再结合该DIAL的结构、命中与真实script确定具体缺口。OTHER可能含多种值，不要猜。
5. 同localId看RETURN：code=-8且无result是业务拒绝；ERROR则结合NETDIAG的具体HTTP或transport异常区分。若最终参数类别符合预期仍-8，提交脱敏服务端错误code/message/requestId与原结果存在摘要确认规则，不修改license/sign/did或伪造code0。
6. 在安全的原机型资源上做来源=目标的对照（安装保护仍保持），必要时停用模块后重开对照原商店/同资格同表盘读取；不在停用保护时安装跨型号资源。每轮一个动作序列、记录新的PID与时间，避免重复试用造成资格变化混淆。
7. 导出这一轮最新LSPosed日志+目标应用相关logcat；只提供COMMONREQ79、NETDIAG、BIZDIAG、loader/guard和错误栈片段即可。若COMMONREQ79没记录，先给加载状态/实际COMMON sha，再排查桥接/结构，而不是宣称缺model。

## 必须补充的材料

- 模块和目标版本、所选来源/目标（可私下提供），每次点击时间及提示截图；不要贴账号、did、license/sign。
- 该次运行的cc62...实际bundle原文与bundleInfo/长度/SHA，及size_out_of_bounds对应文件身份；不能只提供sha。
- 新诊断REQUEST与RETURN/ERROR的同localId链、isTrial类别、slot/modelClass、HTTP或原生网络错误类型。
- 如请求参数正常仍-8，服务端的脱敏error/message/requestId和原资格状态；需要文档或服务端证据才能解释-8。

## 验证说明

本次用户附件提供的是0.7.8真机证据；0.7.9的单测/VM/构建均为离线工程证据，不等于已上机或已经解决试用失败。新增诊断经独立只读审查；测试比较实际COMMON模块的加密五参、header、密文、返回/异常身份和原payload不变，专门覆盖诊断sink异常、getter和-8结果。准确最终数见VERIFICATION-0.7.9.md。本轮只本地交付，未对外发布。
