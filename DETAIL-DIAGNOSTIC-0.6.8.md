# 0.6.8-detaildiag：日志结论与一次复现

## 已经确认的事实

本版是完成离线验证的诊断增强版，versionCode=14。可以修复观测缺口；尚不能证明“小米手环9 Pro伪装手环10”已能下载。

2026-11-25 这批日志中的目标App实际versionCode=359002；BIZDIAG67接收器注册成功，18个安装前置保护先激活，V4目录读取发生来源机型改写。01:49:18.151至01:49:29.171共有8次PAID_DOWNLOAD请求，均收到HTTP 200；回调均为payloadObserved=false、originalFailed=false、binding=UNOBSERVED。另一日志重复这些请求，不能算16次。

没有业务stage、配置选择或文件下载结果可供判断。HTTP 200不表示业务成功；UNOBSERVED表示旧观察器没有读到正文，不能解释成服务端拒绝。DIAG64还存在序号缺口，所以未见文件阶段也不能证明没有发起下载。精确日志定位：56.740486.log第8698–8716、9172–9173、9689–9691、9803–9805行。原始日志不放进交付包。

## 这次完成的修补

1. 补齐已核定359002 dial脚本中的详情页er/tr下载路径。旧版主要观察另一个class/service路径，不能代表详情页实际执行。
2. 新增11个DETAIL阶段，覆盖进入、离线分支、请求返回、result、配置选择、可选license处理边界、请求/本地续程异常、原生文件调用与完成/失败回调。
3. 增加BIZPATCH68，报告观察变换是否生成，避免把旧“Verified dial”当成观察补丁已应用。
4. 桥未就绪时不提前扣减JS观察预算，避免有限日志额度在通道可用前被耗尽。桥真正可用后的限制仍为总128条、每阶段8条。
5. 补充全23阶段触顶、未知阶段不耗额、异常载荷、配置为空、license解析失败、桥抛错/拒绝及回调行为回归。

保留原paid请求的did/model/isTrial及其他参数、原result与URL选择表达式、可选license/sign处理、错误和回调语义。没有修改购买/试用资格、原响应或18个安装保护，没有拼造URL。未知全文SHA或锚点缺失/重复时保持已有保护输出。原输入脚本不覆盖，派生缓存仍按最终输出SHA命名。

## 你只需做一次复现

1. 覆盖安装本次0.6.8-detaildiag测试APK。与交付的0.6.7同包同测试证书；不需要卸载。LSPosed保留模块启用及小米运动健康作用域，按管理器提示重启。
2. 保持当前健康App 3.59.2 / 359002；不要降级或清除健康数据。此前Room数据库8→7崩溃属于另一个问题。
3. 模块沿用真实手环9 Pro → 手环10配置，确认远端保存成功后，强制停止并重开小米运动健康。
4. 选一个此前失败、账户本来有权获取或试用的跨机型表盘，点一次下载/试用，记下表盘名和时间。
5. 随后导出从本次启动到点击结束的LSPosed完整日志ZIP。需要版本行、脚本SHA/重定向、BIZPATCH68、BIZDIAG68，以及原NETDIAG65/文件记录。无需抓包证书，不用读取私有目录或解除安装阻断。

## 下一份日志如何判读

| 记录 | 能证明什么 | 不能据此证明什么 |
|---|---|---|
| BIZDIAG68 receiverReady=true | 原生元数据接收器注册完成 | 观察脚本命中或实际执行 |
| BIZPATCH68 state=APPLIED | 字符串变换已生成；该行早于缓存写入 | 缓存写入/加载完成或下载成功 |
| RECEIVER_UNAVAILABLE | 本次未注入观察器 | 原业务失败 |
| ANCHORS_REJECTED / ERROR | 本次观察变换未采用 | 服务端拒绝 |
| UNSUPPORTED_SHA / 原bundle跳过记录 | 不在观察或原保护支持范围 | 应当放宽未知脚本检查 |
| DETAIL_ENTER | 详情流程观察调用已到接收器 | paid请求已成功 |
| DETAIL_RPC_RETURN | 原await已返回，可观察到返回对象的有限元数据 | 业务码含义或授权通过 |
| DETAIL_RESULT | 原result已读取，hasResult说明非null/undefined | result结构完整 |
| DETAIL_URL | 原表达式已选择configFile或configFileV2，hasUrl说明非空字符串 | 链接有效、请求已发出或内容可安装 |
| DETAIL_LICENSE_BEGIN / OK | 已到可选license表达式前/后 | 一定存在license或授权有效 |
| DETAIL_RPC_EXCEPTION | 已进入原catch；请求或本地续程可能抛错 | 一定是网络RPC错误或服务器拒绝 |
| DETAIL_FILE_START | 即将调用原生startDownload | 原生接收成功或文件已存在 |
| DETAIL_FILE_OK / ERROR | 原生完成/错误回调进入 | 成功导出或手环安装成功 |

没有stage时仍归为观测缺失，不下业务结论。DETAIL_RPC_RETURN的非零code也不自动等于原分支拒绝：详情原函数直接读取result，需要结合后续阶段及原分支解释。code=0同样不能证明license、文件或导出成功。缺少阶段可能来自流程、限额、日志遗漏或未覆盖路径，单靠缺失不能定位。

PARSED阶段不探测配置URL，hasUrl=false是未探测默认值。只有URL_SELECTED / FILE_START / DETAIL_URL / DETAIL_FILE_START的hasUrl来自原已选择值。LICENSE_OK / DETAIL_LICENSE_OK在无license时也可出现，因为原表达式是可选执行。seq是进程内事件序号，不是请求关联ID；不要并发多次点击后强行一一配对。

## 观察范围与隐私

只对原始全文SHA已核定的3.59.2脚本追加业务观察：

- common：6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899
- dial：c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153

BIZDIAG68只记录固定stage、类型、有限int32业务码及hasResult/hasUrl/hasLicense，另有进程序号；BIZPATCH68只增加bundle类型、源码SHA及有限状态。不输出响应正文、URL、账号、设备标识、license或sign。脚本经原RNFSManager.exists发送固定保留marker及六项元数据；不写文件、不联网、不await诊断，也不替换原exists参数、Promise或返回。

3.61或未知远程脚本不属于本版新增业务观察覆盖。保留的目录适配范围不等于所有下载路径都已覆盖。

## 验证与剩余边界

已通过23组189项JVM单元、120项已知原脚本管线、10份完整JS语法、2443项元数据/锚点行为，以及真实详情函数片段84个场景3831项检查。详情检查使用模拟原生桥和异步运行时，未执行Android/RN整合、用户账号/服务器、真实试用购买或实体手环操作。

最终APK与0.6.7证书一致，v2/v3签名验证和16KiB原生库对齐通过。具体构建、结构、指纹见[验证记录](<VERIFICATION-0.6.8.md>)。
