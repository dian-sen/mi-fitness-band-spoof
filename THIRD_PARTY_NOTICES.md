# 第三方组件

## COUI KMP 2.1.0

0.6.1 引入、0.6.3 保留的设置界面使用 [COUI KMP](https://github.com/suqi8/coui)（suqi8 与贡献者）。直接使用 Maven Central 的 `coui-ui-android` 和 `coui-preference-android`，未修改 COUI 源码。[发布版本许可](https://repo.maven.apache.org/maven2/io/github/suqi8/coui/kmp/coui-ui-android/2.1.0/coui-ui-android-2.1.0.pom)为 Apache License 2.0。AndroidX / Compose 依赖保留其各自声明。

## Modern libxposed 102.0.0

0.6.3 使用真实官方 `io.github.libxposed:api:102.0.0`（compileOnly，由框架提供）及 `io.github.libxposed:service:102.0.0`（implementation，运行时含 interface IPC 依赖），未修改 SDK。API 与 service 发布 POM 声明 Apache License 2.0。

- [API 仓库与许可证](https://github.com/libxposed/api/blob/master/LICENSE)
- [Service 仓库与许可证](https://github.com/libxposed/service/blob/master/LICENSE)

源码包附 [Apache License 2.0 全文](<LICENSES/Apache-2.0.txt>)；APK 保留构建产物中的组件许可信息。没有把 compileOnly 的 Xposed API 实现打包成自带框架，也没有夹带 Legacy API。

目标应用 APK 和提取的私有脚本仅用于本地兼容性分析，不随交付源码分发。实现及测试中的必要有限匹配片段不表示厂商源码取得开源许可。本项目未改写任何第三方购买、试用资格或服务端授权响应。

## 设备名称与代号来源

原27项来自实际核对的官方目录；新增56项来自[firmware-archives-public固定提交](https://github.com/hrk666666/firmware-archives-public/tree/8a657294085ca5f54466fcd00175605c1ef9e1bb)的README、docs/devices-map.json及docs/data.json。该上游README将README/工作流等元数据声明为MIT，同时明确设备映射源自[zxor-org/OronBox](https://github.com/zxor-org/OronBox)（AGPL-3.0）。保留这些来源及原始声明，不将上游的MIT描述扩大为全部设备映射统一许可。

OronBox许可证保留Copyright © 2026 OrPudding和[AGPL-3.0全文](LICENSES/OronBox-AGPL-3.0.txt)。映射仅用来核对代号/名称；新增项能力未知，不分发固件、设备协议或Dart行为实现。详见[资料来源](docs/RESEARCH.md)。

## 构建与其他依赖

AndroidX/Compose、Kotlin、Gradle Wrapper及其传递依赖保留各自声明；版本见构建脚本与[构建文档](docs/BUILDING.md)。本项目没有修改这些组件源码，也没有把第三方Apache-2.0或AGPL-3.0文本当作项目统一源码许可。项目统一源码许可证尚未选定。
