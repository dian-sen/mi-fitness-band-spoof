# 0.7.3 资产工厂诊断与复测

版本：0.7.3-assettrace，versionCode 19。目标应用版本：小米运动健康 3.61.0 / 361000。

## 目的与结论

本版只补充资产 bundle 工厂回调的有界诊断记录，用于分辨“回调未观察到”“原工厂结果未通过模块门槛”“资源未能改写”“改写后调用文件工厂失败”等路径。它不修复未知 bundle，也不声称跨机型下载已恢复。

本次收到的日志中，当前进程发出四次付费下载请求并收到 HTTP 200，但 Java 回调业务 payload 未观察到；同一时段记录到两个未知 bundle 摘要，未确认其属于 COMMON 或 DIAL。日志中的资产工厂仅有注册记录，没有当前复现对应的资产回调轨迹；归档也没有覆盖用户报告的整个 02:15–02:17 区间。因此仍无法定位下载失败原因。HTTP 200 不是业务成功的证据。

## 新日志标记

新增格式为：

- ASSETTRACE73 #<id> ENTER source=ASSET
- ASSETTRACE73 #<id> SKIP source=ASSET reason=<category>（至多一条）
- ASSETTRACE73 #<id> OUTCOME source=ASSET state=<state>

同一资产工厂回调内的三类记录共享本进程递增编号。它不是网络请求 ID，不能用来把资产加载和某个下载请求做一对一关联。每进程最多记录前 16 次资产工厂回调；后续回调保持原处理但不新增这些轨迹。若资源被拒绝，类别只会是固定值，例如 unknown_sha256、size_out_of_bounds、download_only_group_rejected 或 anchor_or_markers_rejected，不会在这条新轨迹中输出 URL、文件路径、bundle 摘要或正文。

结局状态包括 ORIGINAL_THROWABLE、ORIGINAL_RESULT_REJECTED、ARGUMENTS_REJECTED、NO_REDIRECT、REDIRECTED、FILE_FACTORY_REJECTED、PATCH_ERROR。REDIRECTED 仅表示模块生成了受保护的派生文件并成功创建替代 loader；它不证明 RN/Hermes 执行了脚本、服务端接受请求、文件已下载/保存或手环安装成功。没有新轨迹也不单独证明回调没有执行，日志采集范围和本进程 16 次预算都可能影响可见性。

脱敏承诺仅针对新增的 ASSETTRACE73 记录。0.7.2 继承的其他日志仍可能包含 SHA 摘要；请勿在公开渠道发布账号令牌、license/sign、私钥或完整账号数据。

## 行为与保护边界

新增代码不扩充已知 SHA 白名单，不改 JS 变换、来源/目标机型选择、trial/did/id、购买/权益、license/sign、网络响应、下载结果，也不放宽现有只下载保护。追踪器的初始化、输出和收尾失败均被隔离，不应改变原工厂结果或原始异常。原资产 factory 仅在既有全 SHA、大小、锚点和保护门槛通过后才可能改为文件 loader；sourceURL 与同步标志仍按原值传递。

## 复测步骤

1. 在当前 3.61.0 环境覆盖安装同证书 0.7.3，确认模块仍只作用于 com.mi.health，随后强制停止并重新打开应用。不要降级，也不要清空应用数据。
2. 只重试一次此前失败的免费表盘下载流程；不要购买或重复触发付费流程。
3. 记录准确时间、页面/表盘名称以及是否出现“网络连接状态异常，请重试”。从模块进程启动前后开始，导出覆盖该操作直到结果出现的完整 LSPosed 日志 ZIP。
4. 保留新 ASSETTRACE73 行的原始顺序。不要将 #id 当网络请求 ID；同时保留其前后约 30 秒的模块行和完整进程启动信息。

将新日志与复测时间一并提供后，ENTER/SKIP/OUTCOME 可用于判断资产工厂观察到了什么；仍需与现有 bundle SHA 和原生/RN 调用证据交叉核对。不得仅凭 REDIRECTED 宣称问题已修复。COMPAT-3.61.0-0.7.2.md 仍记录 3.61.0 兼容与机型目录的历史依据。

## 验证限制

本版已执行 27 组 / 206 项 JVM 单元测试，以及 51 场景 / 473 检查的桌面 JVM 集成模拟。集成测试使用模拟 Android AssetManager、React Native 工厂和 HookEngine；它不运行实体 Android、LSPosed、真实 RN/Hermes 或服务端。3.61.0 实机效果和真实下载原因仍未验证。
