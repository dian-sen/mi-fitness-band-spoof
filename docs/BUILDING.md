# 构建与开发

| 工具/依赖 | 版本 |
| --- | --- |
| JDK | 21，Java源/目标17 |
| Gradle Wrapper | 9.4.1 |
| Android Gradle Plugin | 9.2.1 |
| Compose compiler plugin | 2.4.10 |
| Android SDK | compileSdk37；实际使用Build Tools37.0.0 |
| COUI KMP | 2.1.0 |
| libxposed API/service | 102.0.0，API为compileOnly |

设置JAVA_HOME，安装SDK并用ANDROID_HOME或本地local.properties配置路径；不要提交机器配置。首次构建需要下载Wrapper/Maven依赖。

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

Linux/macOS使用chmod +x gradlew后运行./gradlew及相同参数。输出app/build/outputs/apk/debug/app-debug.apk；报告app/build/reports/tests/testDebugUnitTest/。普通构建/JVM单测不需要厂商APK。

## 全文验证

自备[兼容表](COMPATIBILITY.md)列出的精确SHA原文，需要Python3、JDK21、Node（实际验证Node24）。命令中替换本机路径：

~~~text
python validation/run_catalog75.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> <builtin361000-common> --java-home <JDK21> --node <node>
python validation/run_request74.py <builtin359002-dial> <hot359002-dial> <builtin361000-dial> --java-home <JDK21> --node <node>
python validation/asset72/run_asset72.py <builtin361000-common> <builtin361000-dial> --java-home <JDK21>
~~~

生成全文、class及临时缓存留在validation子目录build中，不提交。历史计数不是每版新增重跑；范围见[验证说明](VALIDATION.md)。旧tools/build-sdk-debug.ps1及UI自动化脚本仅供历史追溯，不用于当前Modern/COUI构建或新设置页。

## 发行签名

公开发行复用用户成功的原0.7.5 APK：SHA-256为8b97e9b80605c9449d7c22d6c1db5aa57219a26f4d775c6f239b8a537308e289；证书SHA-256为13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f。v2/v3及16KiB对齐已核对。

私钥不随源码。自行/CI debug构建通常使用不同证书，不能覆盖发行APK，也不宣称二进制逐字节可复现。CI只构建测试，不自动签发既有证书的发行资源。
