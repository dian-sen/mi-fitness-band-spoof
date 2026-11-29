# 0.6.7-bizdiag 验证边界

- 离线单元：187例 / 23 suites，失败/错误/跳过均0。
- SDK37，min26/target29，真实Modern API/service102；5DEX、真实COUI、无Legacy类型/内嵌API、4ABI .so 16KiB。
- 同历史证书v2/v3；旧109源项与primary95冻结。只允许6继承项变化和7新文件。
- 两原SHA下的完整JS语法/行为核对见独立JS报告；代码人工差异核对见业务指南。
- 未安装到手机、未调用账号/服务器/试用接口、未验证Android/RN实际业务回调或跨机型修复。
- 注册成功或单元通过不等于业务阶段命中；业务观察只对已知359002原common/dial。
- APK SHA256：`7d690b8c4076b19300508d1544fc39d0d3bf64bc1de23364133841ad1382441f`
