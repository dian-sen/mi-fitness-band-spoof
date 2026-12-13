# 0.7.8-362-compat 验证记录

版本：0.7.8-362-compat /24。永久包名 io.github.dian_sen.bandspoof。本次于2026-12-11针对用户提供的 com.mi.health 3.62.0 /362000 完成本地适配、独立审阅、回归、同证书签名及静态验包；没有操作手机或发布到外部平台。

## 失效原因及修复

目标APK SHA-256：0ff1a091c7732bfd5d09f82dfd94124e381577d045d0f70fba47e22193b475fa，大小156040564字节。

1. DeviceContactImpl通信参数改为vxu，解析入口为M(byte[])。新增V362候选，继续要求唯一完整契约及全部18项安装保护注册提交，不依版本号盲目启用。原回调和安装阻断逻辑未改。
2. COMMON的Axios模块1243及新增依赖2631改变，旧完整指纹和局部变量不再匹配。新增common362-axios1243-v1完整注册结构计划及精确参数槽映射，没有新增整份COMMON SHA放行。
3. DIAL与旧已审热更新样本逐字节相同，继续旧计划。

COMMON：6526811字节，SHA4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53。
DIAL：7372268字节，SHA3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96。

## 实际验证

| 范围 | 结果 |
| --- | --- |
| Gradle及JVM | 35套件、245测试，失败/错误/跳过均0 |
| 用户APK DEX完整契约 | 123断言，18注册点及4目录入口；packet语义另7断言 |
| 三套原生协议及歧义/回滚 | 163场景、8631断言通过 |
| 目录全文业务 | Java198检查；Node894场景、19357检查通过 |
| 请求回归 | 9个命令全部退出0 |
| 资产及RN/YRN路径 | 53场景、498检查通过 |
| 旧版完整输出对比 | 相对0.7.7的28组合逐字节相同 |
| 原自适配完整矩阵 | 342场景、4259 Java断言；123输出覆盖108种字节，语法检查通过；68项指令序言语义通过 |
| 3.62专用管线 | candidate584断言、110次完整字节检查；16未知SHA同结构案例、34拒绝案例通过 |
| 3.62专用旧输出对比 | 32组旧输出逐字节相同，明确排除以前不支持的新COMMON |
| 3.62真实COMMON模块执行 | 244场景、5013断言；90输出语法检查和8项strict VM通过 |

真实COMMON测试执行完整模块1243/1244/1245/1247/2631的请求/响应Promise链、原encryptParameters及序列化、RC4与签名路径。检查白名单路径、GET/POST、data/params、同型/跨型、非来源model、其他host、错误及响应；仅顶层model按允许规则变更，did、isTrial、paid、license、sign、嵌套model、精度ID、原始响应及异常保留。Bind-Device-Info仍包含真实来源model/name/firmware/原did摘要。网络传输、Android/native桥、设备/凭据/时间、Babel边缘及Node crypto接口为明确假件；这些结果不等于Android/LSPosed设备或服务端授权实测。

各测试的源码哈希、fixture哈希及最终构建输入已交叉核对，验证期间未变更。原生和JS适配均经独立完整差异审阅通过；旧安装保护、元数据、真实身份与授权边界保留。

## 产物

APK：MiFitness-BandSpoof-0.7.8-362-compat.apk，13606845字节。
SHA-256：5b5dbcbb35ef2522890fde365fda0863c9be6f2b075ac2d419513a8208098e17。

沿用原证书，签名v2/v3、四ABI ELF及ZIP16KiB对齐检查通过。Modern API102入口与作用域正确，未打包框架API。可覆盖同包同证的0.7.7。

源码只含显式清单的自有实现、资源、测试与文档，不含目标APK、厂商全文、私钥、SDK配置和构建输出。归档逐文件回读、复制APK哈希及SHA256SUMS由交付程序检查。完整本地证据不作为厂商原文随源码分发。

## 复现与边界

源码validation/native362提供DEX合同和packet语义静态核验；validation/native-adaptive提供真实安装器离线故障矩阵；validation/compat362提供新COMMON真实模块和管线测试。旧catalog/request/asset/adaptive/legacy入口保留。需自行提供对应合法APK/脚本、旧基线、JDK21及Node/Python；普通Gradle单测不依赖厂商样本。

本版尚无真机实测，不保证任意未来版本兼容；未知、缺失或歧义继续保守降级。没有推送仓库或创建Release。
