# 资料来源与依据

3.61.0原APK为com.mi.health/361000，SHA-256为0a741c885939d264aeaa2f0fd3f412f381211eb08e43f8b585e35280777bc68a。实际nested COMMON/DIAL全文SHA见[兼容表](COMPATIBILITY.md)。

反编译/DEX核对覆盖FaceApiRequestV2四组方法、RN/YRN loader、设备页预览、DialMarket导航、deviceInfo和下载/签名分流。3.59.2与3.61.0原生签名保持相同；内部目录API主体核对SHA为d6caa2ff433829e4a849b42c8c36cb464603f11a19781c1758d456f7d0c56755。未发现需要猜测product.model的新字段。

原生预览与RN内部目录分开判断。0.7.5选取已知DIAL明文边界和独立缓存，未知运行脚本保持不动。公开摘要保留方法名、机制与hash，不分发APK/DEX、完整反编译类或完整原始/派生JS。自有实现与测试含实施所需的有限匹配片段，不代表厂商源码获开源许可。

## 机型目录

补充来自用户指定的[firmware-archives-public](https://github.com/hrk666666/firmware-archives-public)，固定[提交8a657294085ca5f54466fcd00175605c1ef9e1bb](https://github.com/hrk666666/firmware-archives-public/tree/8a657294085ca5f54466fcd00175605c1ef9e1bb)，时间2026-11-27T11:07:05Z。核对README、docs/devices-map.json和docs/data.json中的名称及完整代号。

原27条完整保留，新增56条，共83条；新增catalog_only且表盘能力未知。51个完整点分别名均覆盖；102个零售名/裸代号/硬件ID不直接当作model；无虚构地区/产品ID。

上游README将其README、工作流脚本等仓库元数据声明为MIT，并明确设备映射来自[zxor-org/OronBox](https://github.com/zxor-org/OronBox)的xiaomi_wearable_catalog.dart（AGPL-3.0）。本项目保留该出处；该MIT说明不被扩大解释为全部映射数据的统一许可。本次公开整理附[OronBox原许可证和版权声明](../LICENSES/OronBox-AGPL-3.0.txt)，不引入其协议、芯片或Dart行为实现。第三方依赖另见[组件声明](../THIRD_PARTY_NOTICES.md)。项目自己的统一源码许可证尚未指定，附带第三方许可证不自动为全部项目源码选定许可。
