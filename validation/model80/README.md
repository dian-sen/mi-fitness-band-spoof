# 通用下载 model 同步验证

已审 COMMON 3.62 在原始 data ?? params 选择后、原始转换/精度保护/五参加密前，仅对 exact /ops/v1/paidwatchface/download + Watch + GET/POST + own enumerable model=SOURCE + own enumerable isTrial 为原布尔值的普通对象，克隆并设置顶层 model=TARGET。source/target 来自 ModelPolicy，不绑定某款设备。非布尔、继承、隐藏、accessor、数组、未知 route/method/host 均保留原参数。克隆保留数据属性描述符、原型和嵌套引用，不更改原 payload/config。

完整模块 1243/1244/1245/1247/2631 的 registration（factory/id/dependencies/length/SHA-256）须完全匹配。未知 DIAL（日志 cc62...）的既有拒绝保持；未扩充任何名单。COMMON79 仍在原来的加密前位置读取最终 S。

复现：

~~~powershell
$env:MIFITNESS_JDK='<JDK21>'
$env:MIFITNESS_NODE='<path to node executable>'
$env:MIFITNESS_BASELINE='<0.7.9 source tree>'
$env:MIFITNESS_COMMON362='<builtin-common-362000.js>'
python validation/model80/run_model80.py
~~~

最终结果：782 个实际完整 COMMON VM 场景，61,515 条断言（baseline Java 7，candidate Java 46，VM 61,462）；fresh javac --release 17、20 份完整生成 bundle Node syntax 和 VM 均 exit 0；fixture/输入源码/测试源码 hash 全部稳定。详见 report.json；最终不可变运行目录 build/run-1797079789515348000。

基线是 downloads/0.7.9-362-chain/work/mi-fitness-band-spoof；真实 fixture 为 downloads/0.7.8-362-compat/evidence/builtin-common-362000.js，6,526,811 bytes，SHA-256 4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53。完整原文和派生 bundle 仅写入 build。借用 common79 的完整五模块 VM/crypto/平台边界；生产 Java 补丁、case conversion、precision-safe JSON、encrypt/decrypt、bind header 的完整模块实际执行。

覆盖四组不同 source/target（source.model→target.model、hmp.band.9→hmp.band.11、miwear.watch.a1→vendor.device-b2、model_96-x→model.40_y）及各自同型；GET/POST/大小写、data/params/双槽/null/undefined 优先；isTrial true/false/null/数字/字符串/NaN/Infinity/对象/数组/boxed boolean/function/Symbol；真实数组、继承/隐藏属性、抛出 getter；route/host/method 反例；-8/0/缺失结果/原 license/sign/did/paid/isTrial/downloadInfo 完整响应；transport/service/sink/log/bind 失败和 malformed 原路径。比较实际 encryptParameters 五参，只对预期顶层 model 修改计算 expected，再用原加密函数计算 expected transport；headers、nonce、ssecurity、资格字段、完整原响应和原 Error 引用保持。

新日志结论：PID14500 spoof=true，11 次 paid GET/PARAMS SOURCE（8 次 trial=true、3 次 false）均 HTTP 200 后 code=-8，无 result/downloadInfo；DETAIL_V4 已 TARGET。PID17758 spoof=false，true/false 各一次 SOURCE code=0，有下载信息。cc62 DIAL 在两进程都被现有 capabilities gate 拒绝。可证明参数选择不同步及适配拒绝，不能仅凭该日志证明服务器 -8 的唯一业务原因。修复不改变原授权判定或返回码。

18 项 native guard 原本就会拒绝表盘安装/传输/准备并回调失败。该参数修复不把安装阻断变成成功。UI 的统一“网络异常”可能覆盖业务/安装失败，日志里的 paid -8 发生在下载信息出现前；本轮未验证真实服务器下载、付费资格、设备安装、APK 或 Gradle，父代理负责完整流水线及资源清理集成。

生产交付 SHA-256：

- JsBundlePatcher.java: 46a89a13c43759744dd45156bce5c853521385188018e8834c89dd7d02c03cee
- CommonDownloadModelPatcher.java: d0e75309532bcceab0f8e28ff3932b79ddea61ec26b7429524ec5d0e9942641e

固定 Java source 名单须加入 CommonDownloadModelPatcher。common79 旧 paid 五参全等预期由该专项的“仅 model 差异”比较替代；本轮没有改动 common79、root runner、pipeline、resources、observer 或 native guard。
