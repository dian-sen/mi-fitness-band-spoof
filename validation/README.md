# 离线验证程序

当前执行范围和用户反馈见[验证说明](../docs/VALIDATION.md)；[构建文档](../docs/BUILDING.md)给出可移植命令。普通Gradle构建/JVM单测无需厂商APK。

- run_catalog75.py：调用者提供三份已知DIAL与3.61.0 COMMON，编译真实Java管线、全文语法检查及catalog75_behavior.cjs。
- run_request74.py：三份已知DIAL的REQUEST/RETURN观察、原调用/结果与完整流程对比。
- asset72/run_asset72.py：真实资产/文件管线加明确Android/RN JVM替身，--java-home或JAVA_HOME选择JDK。
- VendorFixtureCheck.java、ModelFixtureCheck.java与其余.cjs：保留的历史全文、model、响应及业务观察回归程序。旧计数不等于本版全部重跑。

完整原文SHA见[兼容表](../docs/COMPATIBILITY.md)。生成全文、class与临时缓存仅位于各子目录build下，不进入公共源码。运行结果还可能生成本机绝对路径，提交前检查。

公开整理移除了历史机器运行JSON/JSONL/log、重复编号源码和大量厂商反编译审计原文；完整自有实现与验证程序保留，公开依据汇总到[资料来源](../docs/RESEARCH.md)。
