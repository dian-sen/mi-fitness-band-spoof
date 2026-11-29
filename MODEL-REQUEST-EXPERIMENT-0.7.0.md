# 3.59.2 反编译结论与 0.7.0-modeltest 实验说明

2026-11-27。已完成指定 APK 的定点反编译、RN 完整源码比对及客户端单变量实验。**这是一份可复测的实验交付，尚未确认跨机型下载成功，也未确定业务码 -8 的服务端含义。**

## 本轮确认了什么

输入为 com.mi.health 3.59.2 / 359002，APK SHA256：112e603b8342cb134402a6dcabdf3ec16fd5171ec65a1d5f7cb7efd83cb0995d，150771625 字节，证书 SHA256：c9009d01ebf9f5d0302bc71b2fe9aa9a47a432bba17308a3111b75d7b2149025。从 APK 内两份嵌套归档提取的 COMMON / DIAL 与现有原文件逐字节相等，没有把旧 3.61.0 的反编译产物当作本版证据。输入及各 DEX/内置包的指纹记录于 validation/reverse-source-inventory.json。

使用校验过分发 ZIP 摘要的 JADX 1.5.7，对下载服务、请求 DTO、设备模型桥、响应错误处理等 11 个相关类做定点反编译，并用原 DEX 指令/注解交叉核对。10 类退出码 0；FaceHelperImpl 有一个区域栈溢出和另一个未还原的方法，但本轮研究的 signWatchFace 协程完整，并有原始指令支持。因此不能称整个 APK 或全部类无损还原。类清单及退出状态见 validation/jadx-targeted-manifest.json；完整厂商反编译源码未放入模块源码包。

此前用户同机型对照中，跨机型请求得到 HTTP200，但解密后的业务响应为 code=-8、缺少 result/downloadInfo；同机型得到 code=0、下载配置并进入文件 HTTP200。HTTP200 不是业务授权成功。文件 HTTP200 也不证明已落盘或安装。

反编译和 JS 全文比对发现：

1. 普通原生下载入口仍是 GET /ops/v1/paidwatchface/download。请求 DTO 包含 did、model、id、is_trial、album_child_id；成功响应才提供 download_info、license、sign。RN 通过 COMMON Axios/XHR → NetworkingModule → OkHttp，原生界面通过 FaceApiRequestV2/Retrofit；只修改原生 FaceApiRequestV2 不能据此覆盖 RN 请求。
2. 设备 model 来自当前真实设备的 deviceInfo.device.model；product.model 是另一个字段。旧模块已改目录/详情读取的 model，但两个 RN 下载调用仍从原设备或管理器构造 model。离线执行完整 COMMON 请求入口也确认目录和下载的 model 可以不同。这是可复现实验的客户端不一致，尚不是 -8 的因果证明。
3. signWatchFace 也使用同一 paid download API，且 isTrial=false；它不是独立资源接口。为了避开该用途，本版没有在公共 HTTP 入口或全局设备模型上改 model。
4. 没有找到该业务 -8 的可靠客户端映射。原生响应处理保留服务器 code/msg；本地下载器的 -1 至 -6 和其他 SDK 的 -8 不能套用到此接口。能力、设计师 license、打包任务 API 的存在，也不证明它们可替代商店下载授权。

## 本版实际改变

新增 DownloadRequestModelPatcher，只针对下面两份完整 DIAL 原文摘要，各选两个已经核对的交互下载调用：

| 来源 | 完整 SHA256 |
|---|---|
| 3.59.2 内置 DIAL | c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153 |
| 用户运行时曾加载的热更新 DIAL | 3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96 |

每处保留原六字段对象构造和异步调用；当对象的 isTrial 严格等于 false，且 model 严格等于设置中的来源代号时，浅复制该对象，仅将 model 设为目标代号。来源=目标、停用、其他 model、其他 isTrial 值都不做这次变换。新补丁不写 did/id/isTrial/albumChildId/promotionId，不改响应 code/result、下载 URL、加密、license 或 sign；原 getter 的读取次数、异常和续执行标签保留。

**isTrial=false 不等于免费、已购买或有资格。** 既有仅下载流本来就有 false 调用，本版没有据此推断账户权益；所有服务端判断仍由原接口执行。signWatchFace 所在完整模块逐字节不变，未改其四字段请求。18 项原生保护注册、JS 仅下载停止点、原文件保留与导出逻辑也未修改。跨机型资源即便下载成功，也不能据此认定可装入真实手环。

变换顺序为已有仅下载保护 → 跨型缓存保护 → 本次 model 实验 → 可支持的原有诊断观察器。要求完整原文 SHA256 相符，两个完整锚点在原文和受保护文本中均唯一且不重叠；任一个缺失/重复即整组拒绝，并保留已有保护结果。原文件不覆盖，派生缓存仍按最终输出摘要命名。

源码入口见 app/src/main/java/io/github/mifitness/bandspoof/DownloadRequestModelPatcher.java 与 BundleFilePatcher.java。版本为 0.7.0-modeltest / 16，与 0.6.9 使用同一测试签名证书，可覆盖升级。

## 日志如何判读

本版新增 MODELTEST70，最多记录八种不同的 DIAL 摘要/状态组合，不记录账号、设备号、请求内容或资源链接。

- APPLIED：内存中生成了两处文本变换；它发生在缓存写入和脚本加载之前，**不证明 RN 执行、实际请求已采用目标 model 或服务器已接受**。
- UNSUPPORTED_SHA：该 DIAL 不在本实验两份全文摘要内。
- ANCHORS_REJECTED：原文或受保护文本未通过完整条件，保留原保护结果。
- ERROR：可选实验出错，原保护结果仍保留。

原 BIZDIAG69/COMMON_READY/PARSED 与文件请求观察保留。热更新 DIAL 3c9 的原有 BIZPATCH69 仍可能是 UNSUPPORTED_SHA，因为本轮没有扩大详情诊断观察器；MODELTEST70 对它的适配和 BIZPATCH69 的观察覆盖是两个独立条件。缺少 DIAL 阶段不代表没有执行。

## 只需一次的新版本复测

1. 保持当前小米运动健康 3.59.2 / 359002，覆盖安装本版模块；不要卸载、降级或清空目标 App 数据。
2. 在框架保持 com.mi.health 作用域；模块来源选小米手环9 Pro、目标选小米手环10，保存并确认远端提交成功，再强制停止和重开小米运动健康。
3. 使用账户原本可获取的同一款免费表盘，点一次“下载并使用”；本模块仍按仅下载模式处理。不要用购买或额外试用来验证。
4. 记录点击和结果的准确时刻、是否出现原错误、系统下载目录是否有原文件；导出从本次启动到结果的完整 LSPosed 日志 ZIP。成功标准至少要区分业务 code=0 + downloadInfo、文件请求完成、实际保存文件；不能只看 APPLIED 或转圈。

若仍为 -8，本轮单变量尝试未证明有效，应依据新日志决定下一步；不要把失败码改成成功或猜测资源 URL。未进行真实服务器、实体手机、RN 执行、导出、BLE 或手环安装验证。

本版的实际离线计数、APK 指纹、签名/结构和可重跑范围见 [验证记录](VERIFICATION-0.7.0.md)。旧诊断文档仅保留为历史。
