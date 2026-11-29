# 0.7.1：补齐原厂试用请求的机型同步

2026-11-27。适用本次核实的 小米运动健康3.59.2 / 359002、手环9 Pro→手环10。版本0.7.1-trialmodel，versionCode17。

## 结论和证据强度

0.7.0的下载model修正确实遗漏了试用：它要求isTrial严格等于false，原厂试用按钮传入true，因而不会进入那段修正。0.7.1让两种布尔值共用原来的model同步规则，仍完整保留isTrial本身。

这是已证实的客户端遗漏；尚未证明它是服务器-8的唯一原因，也尚未完成0.7.1试用下载的实机验证。用户已明确反馈0.7.0可实际下载跨机型免费资源，该反馈作为此前版本的运行证据保留。

## 本次日志，22:39–22:40

归档LSPosed_20261127_224014.zip，SHA256：


2f5b0bbb9251b8bd76c8de5e4196b0c6962ed609a491e7b7f9b7715a07498e98

主日志modules_2026-11-27T20-55-05.855047.log，SHA256：e810a458807ddcfc3415afa386fbcc602bba2333372004089cfeedab09c2b7a9。原归档成员时间分隔符是冒号，提取文件名仅替换为连字符。主日志27395–27474的80条模块记录与verbose中的80条记录相同，去重后只计一份。

| 项目 | 观察结果 |
|---|---|
| 目标/配置 | 目标versionCode359002；主进程PID17716；spoof=true |
| 保护 | 18项注册ACTIVE；不等于已经触发拦截 |
| 模型修正 | MODELTEST70：DIAL 3c9d66da… APPLIED，随后文件加载重定向 |
| COMMON观察 | 5a739cf1… APPLIED，存在COMMON_READY |
| PAID_DOWNLOAD分类请求 | 6次，HTTP均200；分类名不等于资源收费或试用性质 |
| 解密后业务结果 | 4次code=-8，缺result和下载配置；2次code=0，含result/downloadInfo/configFile/configFileV2 |
| 文件链 | 两次code=0附近分别有FILE_REQUEST及FILE_RESULT HTTP200、metadataComplete=true |

相邻时间链：22:39:01.154→-8；03.695→-8；08.730→0→文件结果；51.948→-8；56.834→0→文件结果；22:40:02.824→-8。日志seq不是请求关联ID，上述是邻近时序展示。原日志时间文本无时区后缀，沿用本地时间，不推算UTC。

日志未记录model、isTrial、表盘身份，不能逐条硬映射为免费或试用。FILE_RESULT的元数据也不能单独证明完整落盘、导出或安装。另有两份未知SHA跳过，角色未确认；DIAL的BIZPATCH69 UNSUPPORTED_SHA仅属于详情观察器，不覆盖前面的MODELTEST70 APPLIED。APPLIED只表示内存文本生成，不等于相应调用已执行。

## 从原厂JS核实的调用关系

核实两份完整原始DIAL：

- builtin：c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153。
- 实际热更新：3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96。

两份文件各有两个六字段下载构造点。manager链的isTrial来自原requestInstallStream传参，model来自初始化时保存的manager.model；初始化复用并不比较model，不能认定它与当前deviceInfo对象始终同步。详情链的试用按钮以true进入同一个下载函数，普通下载以false进入；详情链model来自它自己的deviceInfo。两个调用点不是同一个对象，但每个调用点的true/false共享同一model表达式。

0.7.0在构造完原请求对象之后检查isTrial===false及model===来源；因此true请求必然被该修正规则排除。0.7.1仅把试用条件扩为typeof isTrial==="boolean"，继续要求model===来源。model已为目标、第三种model、非布尔试用值、停用及同机型模式的本次变换均保持原状。false也可用于其他原流程，不能据此判断免费或权益。

## 本次改动边界

- 只对上述两个完整SHA、各自两个唯一完整锚点进行原子变换；缺失、重复、错误哈希均保留已保护文本。
- 原六字段对象先按原方式构造，再浅复制并仅替换model；isTrial、did、id、albumChildId、promotionId原值保留，原getter求值次数和异常/异步续执行有回归。
- 保留原试用资格、购买、license/sign、signWatchFace完整模块、服务端业务code/结果，以及原有18项保护注册和只下载模式。
- 新标记MODELTEST71及__MI_FITNESS_DOWNLOAD_MODEL71_V1__。BIZDIAG69观察协议沿用。MODELTEST71 APPLIED仍只是生成成功。
- 不扩展其他未知bundle、接口或应用版本。具体离线结果和最终APK签名见VERIFICATION-0.7.1.md。

## 安装和一次复测

1. 用本次同证书APK覆盖0.7.0，核对模块版本0.7.1-trialmodel / 17；无需卸载、降级或清空小米运动健康数据。
2. 保持目标应用3.59.2 / 359002、来源手环9 Pro、目标手环10和原来的账户/网络。确认远端配置已保存，再强制停止并重新打开目标应用。
3. 选择账户本来可试用、此前失败的同一付费表盘，只点原厂“试用”一次。记录具体时间与完整结果，不进行购买或额外重试。
4. 若成功，确认下载目录是否实际产生新文件；获取文件不等于可安装到9 Pro，本版仍为只下载模式。若失败，保留原提示。
5. 导出从该次启动到结果的完整LSPosed日志ZIP，并提供时间、表盘名称和结果。日志应能看到MODELTEST71；如有未知SHA或仍为-8，需要继续依据新证据判断。

此轮没有操作手机、账户、手环或真实服务器。0.7.1的实际试用下载、文件持久化和设备运行仍待复测。
