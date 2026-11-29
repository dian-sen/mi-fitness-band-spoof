# 0.6.9-hotdiag：09:09 日志结论与一次复现

这次日志确认了上一版观察器没有覆盖实际加载的 COMMON。0.6.9 修复这个诊断缺口，并补上详情动作的前置离线观察；尚无证据证明跨机型下载恢复。版本码 15，包名 io.github.mifitness.bandspoof，与 0.6.8 交付 APK 使用同一测试证书。

## 本次能确认的事实

来源是用户提供的 LSPosed_20261125_091025.zip，以及付费表盘试用、免费表盘下载均显示“网络连接状态异常，请重试”的截图。主证据为 modules_2026-11-25T09-07-31.591068.log：

- 第1693–1698行：应用359002受支持、伪装启用、18个安装保护ACTIVE、网络探针和BIZDIAG68接收器就绪。
- 第1706行，09:09:19.184：BIZPATCH68 bundle=COMMON state=UNSUPPORTED_SHA；实际源摘要为下列5a摘要。紧随的redirected=true是既有保护/目录补丁的文件重定向，不代表业务观察器已应用或执行。
- 第1935–1962行和2368–2386行：两簇共8次探针分类为PAID_DOWNLOAD的请求均为HTTP200，回调均为payloadObserved=false、originalFailed=false、binding=UNOBSERVED。verbose中的相同内容是副本，不能再算8次。日志不能将两簇请求精确对应到两张截图或免费/付费操作。
- 全部当前日志未见BIZDIAG68 seq业务阶段，也没有DIAL的BIZPATCH68记录。因此无法确定响应业务码、配置选择、license解析或文件阶段在哪一步失败；也不能认定DIAL没有执行。

HTTP200只证明这些被观察请求的HTTP状态。截图提示同时可能来自本地网络状态检查和后续异常，不能据此认定服务器网络故障、支付问题或机型拒绝。

## 本版代码修复

1. 新增实际5a COMMON的独立精确全文SHA计划。已经找到并逐字符核对完整原件；不按应用版本或短片段猜测兼容性。
2. 在COMMON原有__r(90)、__r(1)依次返回后发送COMMON_READY。收到该记录才能支持“执行到启动尾部，且观察桥与接收链贯通”；缺失仍可能是加载、执行或投递问题。
3. 在真实详情动作$n的忙碌判断之前增加DETAIL_ACTION；仅在原if(it)选择离线路径后增加DETAIL_ACTION_OFFLINE。原网络判断读取React捕获的isNetworkAvailable状态，该状态来自NetInfo.isConnected。探针不重新读取网络、不替换状态，不绕过原忙碌、元数据或权限判断。
4. 严格元数据协议从6字段同步为9字段，增加hasDownloadInfo、hasConfigFile、hasConfigFileV2。下载配置仅检查已有对象的自有数据属性；不执行getter，不记录URL、正文、账号、设备号、license或sign。false表示没有观察到合格的自有数据属性，不能概括成服务器从未返回配置。

JS与原生均为26阶段，单阶段最多8条、总计128条；未知阶段不消耗预算。九字段完整且类型合法才接收，标记总长最多512字符。旧观察点保留，仅协议标记改为69。原paid参数、授权资格、业务结果、异常、URL选择和18个安装保护均保留。

## 观察器接受的完整原始SHA256

| 脚本 | SHA256 |
|---|---|
| 359002 builtin COMMON | 6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899 |
| 本次实际加载 COMMON | 5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa |
| 已核359002 builtin DIAL | c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153 |

本次没有DIAL加载证据；支持其本地原件不等于已经验证设备实际加载它。两类COMMON各要求6个唯一锚点、5处替换；DIAL要求18个唯一锚点、16处替换。原文件与保护补丁后的锚点都要完整，任一缺失、重复或交叠即整组放弃。现有加载hook只覆盖两种已核file loader签名，尚未验证其它加载途径。

## 一次复现

1. 保持当前小米运动健康3.59.2/359002，覆盖安装0.6.9-hotdiag。不要卸载、清空应用数据或降级；此前已有降级引起Room数据库版本冲突的记录。
2. 确认框架中模块启用且作用域为com.mi.health。模块设置保持真实来源为手环9 Pro、目标为手环10，保存并等远端提交确认成功。
3. 强制停止小米运动健康，再重新打开。选择一款原本有权下载的免费跨机型表盘，点击一次“下载并使用”。记下操作时间、是否立即弹错及错误出现前是否显示下载进度。
4. 导出从这次应用启动到失败后的完整LSPosed日志ZIP，并附一张结果截图。无需购买或反复尝试不同表盘。

## 新日志如何判读

| 记录 | 能支持的结论 |
|---|---|
| BIZDIAG69 receiverReady=true | 原生观察hook注册成功；不证明JS调用 |
| BIZPATCH69 ... APPLIED | 已生成观察变换；不证明原loader成功执行 |
| COMMON_READY | COMMON执行到启动尾，且该次观察已被原生接收 |
| DETAIL_ACTION_OFFLINE | 详情动作的原JS网络状态为falsy并走前置离线返回；不能当服务器业务码 |
| PARSED + 三个结构标志 | 此观察点已见的响应结构；hasUrl=false仍可能是尚未选择URL |
| DETAIL_RPC_RETURN / DETAIL_RESULT / DETAIL_URL | 请求返回、原结果和URL选择的推进位置；非零code不能脱离原分支直接判拒绝 |
| DETAIL_RPC_EXCEPTION | 原try区间异常，可能来自返回后的本地处理，不必然是HTTP请求失败 |
| DETAIL_LICENSE_OK | 已走过当前license处理；不代表获得额外授权。license缺省等正常分支也可能没有该记录 |
| DETAIL_FILE_START / OK / ERROR | 详情原生下载调用/回调阶段；不等于已导出、BLE传输或手环安装成功 |

seq只表示本地日志输出顺序，不是HTTP请求ID。没有stage时需先排查加载和观察链，不能推断业务没运行。验证命令、签名与限制见[本版验证记录](<VERIFICATION-0.6.9.md>)。
