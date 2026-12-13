# 0.7.10-download-cleanup /26 日志诊断与真机复测

本轮为**本地交付，未发布**。工程改动完成了已审 COMMON 下载链路的通用 model 同步，以及满足全部核验条件后的本次临时文件清理。已有日志证明跨型下载参数与详情参数不同步；它不能证明 model 是服务端 `-8` 的唯一原因，也不能证明本版已解决 `-8`。**本版没有新增 Android/LSPosed 真机或服务端验证。**

## 日志依据与结论

行号取自当次导出的 operation-evidence.json，其指向原始模块日志 log/modules_2026-12-12T19:05:31.589165.log；原始日志仅保留在本地证据区，不进入源码包。以下数字是该原始日志行号，按 PID 与 COMMONREQ79 localId 配对，不混合不同进程；不把这些旧运行证据当作 /26 上机结果。原始私日志与证据索引留在本地证据区，不复制进源码包；此文仅保留必要的脱敏元数据和定位。

| 证据 | 原日志行号 | 可确认的事实 |
| --- | --- | --- |
| 跨型启动 PID14500 | 20917、20920 | CONFIG complete/enabled/spoof=true；18 项保护 active |
| 已审 COMMON 命中 | 20936 | COMMON sha4335c08f…b1b53，APPLIED |
| 跨型详情 | 20980、21043 | DETAIL_V4 REQUEST，localId=12、24，modelClass=TARGET |
| 未知脚本拒绝 | 20948、21072 | 两进程均 capabilities_rejected，sha cc62fd56343294efd77d952bdd6943e519125c3f434ad88f9370c09fb2d1456a |
| 同型启动 PID17758 | 21055、21058、21067 | spoof=false；18 项保护 active；同一已审 COMMON APPLIED |

PID14500 有 **11 对 PAID_DOWNLOAD REQUEST/RETURN**，均 GET/PARAMS、modelClass=SOURCE。其中 trial TRUE 8 次、FALSE 3 次，全部 `code=-8`、`hasResult=false`、`hasDownloadInfo=false`：

| localId | trial | REQUEST 行 | RETURN 行 |
| --- | --- | --- | --- |
| 10 | FALSE | 20963 | 20970 |
| 11 | FALSE | 20972 | 20979 |
| 16 | TRUE | 20985 | 20993 |
| 17 | TRUE | 20995 | 21002 |
| 18 | TRUE | 21004 | 21011 |
| 19 | TRUE | 21013 | 21020 |
| 20 | TRUE | 21022 | 21029 |
| 21 | TRUE | 21031 | 21038 |
| 22 | TRUE | 21039 | 21040 |
| 23 | TRUE | 21041 | 21042 |
| 27 | FALSE | 21045 | 21047 |

PID17758 同型模式的两对 paid 请求仍分类为 SOURCE（来源与目标相同，分类优先比较 SOURCE），但均 `code=0`、`hasResult=true`、`hasDownloadInfo=true`：

| localId / trial | REQUEST 行 | RETURN 行 | FILE_REQUEST 行 | FILE_RESULT 行 | BLOCKED 行 |
| --- | --- | --- | --- | --- | --- |
| 11 / TRUE | 21307 | 21340 | 21341 | 21511 | 21512 |
| 19 / FALSE | 22167 | 22174 | 22175 | 22176 | 22177 |

两次 FILE_RESULT 都是 `httpStatus=200 metadataComplete=true`，随后 `DeviceContactImpl.call` 被保护阻断。这条链上已经有下载信息和文件 HTTP200，后续 BLOCKED 是安装/准备阶段保护，不能笼统称为“网络下载失败”；HTTP200 也不能独自证明完整导出、解压或清理成功。

详情 TARGET 与 paid SOURCE 的差异支持修复已审链路中的通用 model 同步；同型成功是对照证据，不是单变量服务端因果实验。未知 cc62 脚本的类别、内容和完整能力不能仅凭 SHA 猜测，本轮未放宽其拒绝。`-8` 没有在此赋予未经证实的官方含义，原始 code 与失败仍须返回应用。

## 通用 model 同步与保留边界

规则使用来源/目标配置，**不特判 band11**。只有已审 COMMON 3.62 完整模块契约通过，且原 `data ?? params` 选出的普通对象满足精确 Watch paid 下载路由、GET/POST、own enumerable 顶层 `model=SOURCE` 与原始布尔 `isTrial`，才克隆该 payload 并把 model 设为 TARGET。同步位于原转换、精度处理和原加密之前；保留原 payload/config、描述符、原型和嵌套引用。其他 route/host、非布尔 trial、隐藏或继承属性、accessor、数组和未知结构保留原路径。

paid/trial 资格、isTrial 原值与类型、授权、license/sign、did、绑定 header、真实设备身份、原始响应、Promise 和异常均保持原逻辑。未知 cc62 拒绝、完整原生签名和全部 18 项保护不放宽；不能通过伪造 code0 或安装成功掩盖失败。

## 成功导出后的清理条件

只有以下条件全部成立，才允许清理**本次新建 zip 和本次新建解压目录**：

1. 本次下载完成与原 Promise 成功已确认，资源归档完成；导出写入流关闭后重新打开并读回核对长度及 SHA-256。
2. 公共导出实际可读。MediaStore 路径须确认 `IS_PENDING=0`，复查发布状态并再次读回；仅设置 pending=0 或输出流写入成功均不充分。非 MediaStore 路径也须读回核验实际公共文件。
3. 原始解压过程成功，且原成功回调交付成功；解压观察器只观察，不改原参数、结果或异常。
4. 本次 generation 的下载、解压、被阻断的资源路径/准备信息能够精确唯一关联，且待删对象仍是本次创建的对象；缺失、歧义、替换或并发冲突均拒绝删除。

失败、历史、并发和不确定对象保留；公共导出及已验证私有备份保留。没有扫描清空下载目录、按相似文件名猜资源或按超时删除历史缓存的授权。导出失败时即使已有私有备份也不得据此清理来源。单独的 BLOCKED、FILE HTTP200、observer ready 或 prepare matched 均不是删除充分条件。

本版真机复测应识别以下**实际日志文本**，不要把阶段名称缩写误认为原日志标签：

| 阶段 | 应观察的日志 | 解释 |
| --- | --- | --- |
| 解压观察器准备 | `CLEANUP80 unzip observer ready` | 观察器已注册；不代表解压成功 |
| 唯一准备关联 | `CLEANUP80 prepare matched generation=…` | 精确匹配到本次 operation；unmatched 时保留原件 |
| 公共导出完成 | `resource export closed-readback-published sha256=…` | 输出已关闭、读回核验并完成公开发布 |
| 清理核验成功 | `resource cleanup generation=… verified=true` | 该 generation 的清理通过核验；与前述条件合并判断 |

这是 CLEANUP80 观察链的四个阶段，后两个实际前缀为 resource。它们异步出现时不强行要求固定打印顺序，按同 PID、操作时间、generation 和受控单次动作核对。无完成证据就记录“未确认”，不把日志缺失当成成功。

## 本轮离线验证

| 验证项 | 已确认结果 | 证据 |
| --- | --- | --- |
| 通用 model 同步 | 782 场景，61,515 断言通过（Java 7+46，VM 61,462） | [本轮验证记录](VERIFICATION-0.7.10.md)（完整本地报告：validation/model80/report.json） |
| 清理流水线 | 93 项，0 失败 | [本轮验证记录](VERIFICATION-0.7.10.md)（交付 checks.json 含源哈希及测试分类） |
| 原生能力/保护 | 163 场景，8,631 断言通过 | [本轮验证记录](VERIFICATION-0.7.10.md)（交付 checks.json 含合同回归统计） |
| 自适应脚本 | 342 场景，4,259 断言及 68 strict 探针通过 | [本轮验证记录](VERIFICATION-0.7.10.md)（交付 checks.json 含本轮报告定位） |
| 构建、签名 APK 检查 | 全部通过；40组/291项Gradle单测，0失败/错误/跳过 | [本轮验证记录](VERIFICATION-0.7.10.md)包含命令、签名与APK哈希 |
| 本版真机、在线业务 | 无新增验证 | 下列四项仍须实际复测 |

本文件整理已有结果，没有重复运行构建或测试。离线测试、APK 构建和历史日志分别证明各自范围，不能相互替代，更不能据此承诺服务器 -8 已解决。

## 真机复测四项

准备时核对模块 0.7.10-download-cleanup /26、包名/证书、目标应用版本和框架 API；只启用 `com.mi.health` 作用域，保存远程配置成功后强制停止重开。每轮记录新 PID、起止时间及单次动作，先确认 18 项保护与已审 COMMON 加载。不要清除应用数据、解绑、购买资源或消耗额外资格来制造测试；只使用已有合法资格，在授权测试环境执行。本轮文档整理没有操作手机。

| 复测项 | 操作与对照 | 应满足的判据 |
| --- | --- | --- |
| 1. 跨型 | 来源为真实机型、目标为另一商店机型；固定账号/地区/网络及有原资格的资源，打开详情并单次发起下载/试用 | 合格 `COMMONREQ79 route=PAID_DOWNLOAD stage=REQUEST` 应为 `modelClass=TARGET`，`trial=TRUE/FALSE` 与原动作不变；同 PID/localId 的 RETURN 保留原 code。若仍 -8，记录原结果，不宣称已修复；仅业务成功才继续核对导出/解压/清理四阶段。禁止向真实设备安装跨型资源 |
| 2. 同型 | 来源=目标，使用真实机型资源与原有资格；受控核对 TRUE/FALSE 路径，避免无必要重复试用 | paid REQUEST 可分类 SOURCE，trial 原值不变，RETURN 保留原 code；若 code0 有 downloadInfo 后 FILE HTTP200、BLOCKED call，按文件下载与安装保护分别判断。确认导出与私有备份可读，仅本次新临时对象在全部条件成立后消失 |
| 3. 导出失败 | 在可恢复、授权的测试环境制造公共导出写入/读回/发布确认失败；不删除用户文件、不清空存储来制造故障 | 不应出现该失败 operation 的 cleanup verified；本次 zip、已存在或新建的解压目录均保留，已成功建立的私有备份保留。pending 未确认、读回不一致、解压失败或关联失败均不得清理；恢复条件后以新一轮操作验证 |
| 4. 历史与并发 | 先记录历史文件与目录存在性、长度/摘要；在可控环境保留另一个进行中的操作或重名/重复关联对象，再触发本轮下载 | 历史与并发对象及其内容保持；多候选、同路径替换、关联不唯一时保留。即便本轮导出成功，也只能清理唯一确认且无冲突的本次新对象；公共导出和私有备份始终保留 |

反馈仅需版本、PID、时间、localId、route、modelClass、trial 类别、原 code、结果存在位、FILE 状态和上述清理阶段，以及必要的脱敏错误类型。**不索要 did、license/sign、token、完整 URL、账号信息或原始 payload；原始私日志不得放入源码包。** 跨进程不拼接 localId；未命中日志时先核对加载和版本，不能通过放开未知脚本、改授权/签名或篡改返回码来补足结果。
