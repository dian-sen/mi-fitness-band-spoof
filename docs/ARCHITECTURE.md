# 实现架构

## 初始化

CatalogHook在目标主进程读取一次原子远程配置；enabled/source_model/target_model必须来自完整合法的同一映射。不使用本地草稿补缺。精确版本不匹配时停止。

18项原生保护必须完整注册并提交后，才能启用目录伪装。覆盖已核对的准备/安装、设备传输、原始protobuf、Huami本地/IPC、窄范围下载观察/清理及编辑器上下文，不全局封禁BLE、字体或其他业务。

## 原生预览与RN目录

设备页外部预览通过FaceApiRequestV2四组读取：operation-list的model参数槽3；V4/V2/detail槽0。其他参数和回调保留。实际APK中3.59.2/3.61.0签名相同，DEX序号变化不是新Hook依据。

内部市场从useDeviceInfo取得deviceInfo.device.model，在DIAL构造请求，再经COMMON Axios转换字段、序列化、加密和发送。原生V4命中不能证明RN目录覆盖。没有证据要求全局替换product.model或真实绑定身份。

0.7.5在已知DIAL的20条读取路由/23调用点前，只复制普通/null原型对象的属性描述符并替换准确匹配来源值的自有可枚举model数据属性。不求值普通getter，保留原对象、其他字段、Promise和异常。Proxy trap仍可能执行，不能保证恶意Proxy无副作用。

两个POST均为目录feed读取。新层排除installed-metadata，原COMMON22路由行为保留。7个市场缓存键加入机型对与__cat75，原did/feed组成和“我的表盘”缓存保持。

## 变换与下载

完整原文SHA、UTF-8、8MiB上限和唯一锚点核对后：仅下载→旧缓存→交互下载model同步→旧业务/请求观察→仅V361的目录/缓存层→最终输出SHA派生文件。原文件不覆盖，拒绝时保留已完成保护的输出。未知69c9等脚本不猜测放行。

RN/YRN精确文件loader只替换文件参数。已知资产在原factory成功后才转保护文件loader，保留sourceURL/sync；返回字符串由asset URL变成派生文件名，已核对消费方忽略它，但不能声称所有Android行为完全等价。

交互下载原六字段构造后，只有isTrial为primitive boolean且model准确匹配来源时同步model。did/id/isTrial/albumChildId/promotionId保持，独立signWatchFace四字段调用不套用。原资格、授权、签名、响应与错误不修改。

下载在准备、解包、安装前截停。描述符、fstat、双哈希和有界后台复制保留原资源，验证副本按内容地址保存，随后尝试MediaStore导出。

CATPATCH75 APPLIED只证明字符串生成；CATTRACE75证明目录调用点改写。REQTRACE74局部ID不是网络请求ID。COMMON_READY、注册成功、HTTP200都不能单独证明业务成功。新增诊断输出有限枚举、业务码和布尔值，不输出原始model/did/URL/授权内容。
