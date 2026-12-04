# 箱子商店

作者：taishoubuzhi

一个用于实现箱子商店功能的 Fabric 模组，适用于 26.2 版本的 Minecraft;

本项目的箱子商店功能基于 **BJ-MapEdit**（BME百编器）模组的对应功能适配 Minecraft 26.2 版本，原作者为 **ErinDax（百家）**。原项目地址：https://github.com/ErinDax/BJ-MapEdit
参考视频：https://www.bilibili.com/video/BV1HbyfzeEAe/

## 功能

- **放置箱子商店**：把准星处的箱子、陷阱箱、木桶或潜影盒变成可翻页、可购买/出售的商店。
- **虚拟箱子商店**：给物品写入商店标记后，右键该物品即可直接打开指定商店，无需放置真实箱子。
- **商店编辑器**：可视化编辑格子、价格、翻页、轮换、选择、重置、函数等按钮。
- **界面画板**：自定义箱子界面背景与按钮贴图，生成资源包并自动启用。
- **开启物品设置**：自定义开启物品的名称、描述、附魔光效、不可破坏，并可一键获取。

## 快捷键

- 小键盘 `+`：打开“箱子商店”主页。
- 主页可以新建商店，或从最近商店列表进入已有商店。
- 商店编辑器内按 `Esc` 返回主页。

## 使用流程

1. 按小键盘 `+` 打开主页，点击“新建商店”。
2. 在编辑器里填写商店 ID 与标题，把物品放进格子并设置类型、价格或指令。
3. 点击“生成数据包”，商店数据会写入存档的 `datapacks` 目录。
4. 点击“放到准星处”，把准星对着箱子或空地放置商店。
5. 右键箱子即可打开商店；翻页、购买、出售都通过箱子界面完成。

## 通过物品打开商店

1. 在商店编辑器中完成编辑并生成数据包。
2. 点击“开启物品设置”，设置名称、描述与外观。
3. 点击“获取物品”，把开启物品拿在手里。
4. 右键该物品即可直接打开对应商店。

## 前置条件

- Minecraft 26.2
- Fabric Loader 0.20.1+
- Fabric API
- Java 25
- 服务器端与客户端都需要安装本模组，才能使用物品打开商店与界面画板。

## 来源与致谢

本项目的箱子商店功能基于 **BJ-MapEdit** 的对应功能适配 Minecraft 26.2 版本。

- 原作者：**ErinDax（百家）**
- 作者主页：https://github.com/ErinDax
- 原项目：https://github.com/ErinDax/BJ-MapEdit
- 参考视频：https://www.bilibili.com/video/BV1HbyfzeEAe/
- 原作者联系方式：GitHub [@ErinDax](https://github.com/ErinDax)，或通过原项目 [Issues](https://github.com/ErinDax/BJ-MapEdit/issues) 联系

原项目采用 ARR（All Rights Reserved，保留所有权利）协议。基于其代码修改或再分发时，请保留原作者署名与来源，并遵守原项目协议。

## 许可

本模组采用 **ARR（All Rights Reserved，保留所有权利）** 许可协议，具体条款见 [LICENSE.md](LICENSE.md)。

本模组与 Mojang Studios、Microsoft 无隶属关系，未获其官方认可或赞助。
