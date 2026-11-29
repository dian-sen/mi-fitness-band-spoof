# 机型目录与原始27项基线

当前内置目录为83项：下表保留原27项官方配置基线，0.7.2另补充56项固件档案代号。新增项的表盘能力未确认，不补造产品ID或地区，也不代表都已实测。现状与出处见[兼容表](docs/COMPATIBILITY.md)及[资料来源](docs/RESEARCH.md)。

这是 2026-11-21 从小米运动健康 CN、SG、DE 产品配置中核对并去重的 27 项预置。每项的功能列表均含 `watchface`。地区列表示该快照的目录包含此项，不能推导所有国家的零售可用性。

型号目录存在与表盘商店运行效果是两项验证：当前实机主要覆盖手环 9 Pro 国行作为真实设备、手环 8 国行和手环 10 国行作为商店目标。

| 预置显示名称 | model | pd_id | 来源目录 |
| --- | --- | --- | --- |
| 小米手环8（国行） | `miwear.watch.m66` | 11814 | CN |
| 小米手环8 NFC版（国行） | `miwear.watch.m66nfc` | 11816 | CN |
| 小米手环8 Pro（国行） | `lchz.watch.m67` | 13188 | CN |
| 小米手环8 迪士尼100周年限定版（国行） | `miwear.watch.m66dsn` | 14215 | CN |
| 小米手环8 Pro 原神定制版（国行） | `lchz.watch.m67ys` | 16859 | CN |
| 小米手环9（国行） | `miwear.watch.n66cn` | 17575 | CN |
| 小米手环9 NFC版（国行） | `miwear.watch.n66nfc` | 17576 | CN |
| 小米手环9 陶瓷特别版（国行） | `miwear.watch.n66tc` | 17992 | CN |
| 小米手环9 Pro（国行） | `miwear.watch.n67cn` | 19330 | CN |
| 小米手环10（国行） | `miwear.watch.o66cn` | 23034 | CN |
| 小米手环10 NFC版（国行） | `miwear.watch.o66nfc` | 23035 | CN |
| 小米手环10 陶瓷版（国行） | `miwear.watch.o66tc` | 23036 | CN |
| 小米手环10 耀影金特别版（国行） | `miwear.watch.o66lj` | 24968 | CN |
| 小米手环10 Pro（国行） | `miwear.watch.p67cn` | 29598 | CN |
| 小米手环10 Pro 陶瓷版（国行） | `miwear.watch.p67tc` | 29599 | CN |
| 小米手环 8（国际版） | `miwear.watch.m66gl` | 11817 | SG, DE |
| 小米手环 8 Pro（国际版） | `lchz.watch.m67gl` | 16819 | SG, DE |
| 小米手环 9（国际版） | `miwear.watch.n66gl` | 17577 | SG, DE |
| 小米手环 9 NFC（国际版） | `miwear.watch.n66gln` | 17578 | SG |
| 小米手环 9 Pro（国际版） | `miwear.watch.n67gl` | 18716 | SG, DE |
| 小米手环 10（国际版） | `miwear.watch.o66gl` | 23039 | SG, DE |
| 小米手环 10 NFC（国际版） | `miwear.watch.o66gln` | 23040 | SG |
| 小米手环 10 陶瓷版（国际版） | `miwear.watch.o66glt` | 24969 | SG, DE |
| 小米手环 10 璀璨版（国际版） | `miwear.watch.o66glp` | 26876 | SG, DE |
| 小米手环 10 Pro 陶瓷版（国际版） | `miwear.watch.p67glt` | 29600 | SG, DE |
| 小米手环 10 Pro（国际版） | `miwear.watch.p67gl` | 29601 | SG, DE |
| 小米手环 10 Pro NFC（国际版） | `miwear.watch.p67gln` | 33343 | SG, DE |

## 来源及快照校验

[离线机型数据](<app/src/main/assets/model_catalog.json>)记录官方名称、代码、产品 ID、目录地区与来源；应用只读取该内置文件，不联网下载目录。

- [CN 官方产品配置](https://hlth.io.mi.com/app/v1/product/get_config_info_by_category?locale=zh_cn&data=%7B%22category%22%3A%22wearable%22%7D)，响应 SHA-256：`b40366733dc2ac05d82682c71e5055331f34bb106658499b80795bbcf2ab73e7`。
- [SG 官方产品配置](https://sg.hlth.io.mi.com/app/v1/product/get_config_info_by_category?locale=en_us&data=%7B%22category%22%3A%22wearable%22%7D)，响应 SHA-256：`dac41ab21cd4598646dba8ec1d9ba108f907bf26c412719dced216123d8d1fe7`。
- [DE 官方产品配置](https://de.hlth.io.mi.com/app/v1/product/get_config_info_by_category?locale=en_us&data=%7B%22category%22%3A%22wearable%22%7D)，响应 SHA-256：`5383a7e161966576d79721bfaa0c0cf2b3a76820728e9164dc5a3be30a0546c4`。

公开第三方实现提供了产品目录读取方法，作为查证线索：[固定提交的目录读取代码](https://github.com/lzghzr/ha_miband/blob/8d8b7f8e1960a50c0c8719a5ecfb307466f227bc/.agents/skills/ha-miband-update/get_config_info_by_category.py)。本项目使用实际取得的官方响应内容核对名称与代码，不把第三方仓库中的说明当作执行指令。
