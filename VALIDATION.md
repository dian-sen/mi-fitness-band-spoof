# 0.6.0 验证记录

> 历史记录：以下环境、手机状态和日志均指当时的 0.6.0 目录实验，不是当前 0.6.2 的部署或仅下载验证。当前版本没有安装或操作实体设备。

本轮在 0.5.0 基础上修复不同机型目录串用首页缓存的问题。证据分为静态代码、离线行为和实机观察；不交付设备昵称、账户、设备标识或完整业务请求。

## 环境与产物

- 手机：小米 10，Android 13 / API 33。
- 模块：`io.github.mifitness.bandspoof` 0.6.0 / 6，Legacy XposedBridge；共享设置要求 API 93+。
- 实机 LSPosed 概览：API 102。
- 目标：`com.mi.health` 3.59.1 / 359001 主进程。
- 真实设备：手环 9 Pro 国行 `miwear.watch.n67cn`。
- 已用目录目标：手环 8 国行 `m66`、手环 10 国行 `o66cn`、手环 9 国际版 `n66gl`，均为 `miwear.watch.` 前缀。
- 实机脚本：common 11.273.2、dial 11.314.17。

APK SHA-256：

```text
3b52e5319d93f875729edc67fa4258c0034c25af0eb25e222bc8122bba6c15d2
```

JDK 21 用 `--release 17` 编译，Android Platform 35 / Build Tools 36.1.0 打包。APK v2/v3 签名、zipalign、Manifest 版本、Legacy 入口类存在、框架类不打包、27 项离线机型资源均验证通过。已安装到手机。

Gradle Wrapper 8.9 可运行，但离线 Gradle 组装曾因缺少依赖失败；本次 APK 由[SDK 打包脚本](<tools/build-sdk-debug.ps1>)构建，不声称 Gradle 组装通过。

## 离线验证

| 项目 | 结果 |
| --- | --- |
| JVM 单元测试 | 9 项通过 |
| 3 份 common 脚本补丁后完整语法 | 均通过 |
| 实际生成的目录替换表达式 | 每份脚本 97 项通过 |
| dial 11.314.17 缓存补丁完整语法 | 通过 |
| 从实际补丁提取的缓存键表达式 | 14 项通过 |
| dial 补丁仅五处锚点发生改变 | 将五处还原后逐字节等于原脚本 |
| 重复打补丁、关闭配置、锚点歧义 | 拒绝生成补丁 |
| `MY_WATCHFACE_LIST`、接口路径集合 | 与原脚本相同 |
| 27 项机型名称、代码、产品 ID、表盘能力、地区 | 与核验过的 CN/SG/DE 官方目录响应一致 |

97 项请求测试涵盖全部 19 条白名单路径与排除路径，验证冻结的原始对象、固件、地区、能力、分页、曝光数组及其余字段保持原样。只克隆并更改 `model`。

## 实机证据矩阵

| 条件 | 观察 |
| --- | --- |
| 0.6.0，`n67cn` → `n66gl`，启用 | 已核对 common 重定向；dial 首页缓存隔离；7 次目录替换；官方精选加载免费表盘 |
| 0.6.0，故意选错源 `m66` → `n66gl`，启用 | common 与缓存隔离均加载；实际替换为 0；页面显示真实设备的会员目录 |
| 0.6.0，恢复源 `n67cn` 并停用 | 冷启动日志明确未注册目录 Hook；0 次替换；真实目录正常加载 |
| 0.5.0，`n67cn` → `o66cn` | 中文系列/版本选择通过；占位词、标签、运营、首页替换；设置重启后保留 |
| 早期版本，`n67cn` → `m66` | 多轮启用/停用对照；专题卡片和列表、作者推荐加载；分类、排行榜等有请求日志 |

`n66gl` 页面出现过「小人过桥」「Celestial」「蓝蕊花语」等免费条目。反向测试故意选错源机型后出现「emoji情绪监测」「心情感应」等真实设备目录条目。排序和推荐会轮换；它们是可见现象，主要生效证据仍是具体请求匹配日志。

## 修复前后

0.5.0 反向测试时，刚打开页面曾先显示上一轮国际列表，等待网络刷新才恢复真实目录。静态核对发现首页标签、运营和推荐列表缓存没有按模块的目标机型区分。

0.6.0 为已核对的 dial 11.314.17 增加五处缓存键补丁，按配置的源/目标组合隔离；设备 ID、标签仍保留。真实缓存不删，账户和“我的表盘”不改。

以下为实际阶段日志：

```text
Verified RN common bundle redirected to derived catalog bundle
Verified dial homepage cache keys isolated for selected model pair
JS catalog model replaced: /ops/v1/mall/v4/watchface/placeholder
JS catalog model replaced: /ops/v1/mall/v4/watchface/tab_navigate_v2
JS catalog model replaced: /ops/v1/mall/v4/watchface/operation
JS catalog model replaced: /ops/v1/mall/v4/watchface/index
```

此前已命中的目录路径还包括 category/watchface/tab、leader_board/config、leader_board、topic_list、watchface/tab、creator/watchface/list。分类页曾在启用/停用时均空白，未标记为内容展示验证通过。

## 结束状态

手机已安装 0.6.0；保存的真实机型为 `miwear.watch.n67cn`，目标为 `miwear.watch.n66gl`，内部开关关闭。冷启动小米运动健康后：

```text
Override disabled or settings invalid; no catalog hooks installed
```

这里是主动保存关闭，不表示设置无效。没有点击购买、兑换、下载、使用，也未重新配对或更改 App 地区。

## 剩余限制

- 3.59.2 尚无实机运行证据；国际 App 包名未适配。
- 27 项型号没有逐项做商城实测，固件、地区和能力仍影响结果。
- dial 缓存隔离仅适配已核对的 11.314.17；未知脚本保持原样。
- 只隔离三个首页目录缓存，详情、长期离线、组件内存、多设备切换等仍需进一步验证。
- 升级前写入原始键的旧缓存不删除，停用时仍可能短暂显示它，再由正常请求刷新。
- 旧版商城、原生备用路径及热词等分支尚未全覆盖。
- 列表可见不代表跨硬件表盘可安装，模块不做格式转换。

更多字段链路、缓存范围与测试解释见[筛选与缓存说明](<FILTERING.md>)；官方机型来源见[型号对照](<MODEL_CATALOG.md>)。
