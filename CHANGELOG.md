# 更新记录 / 与 BJ-MapEdit 的对应关系

本文件记录 `ChestShop` 与原始模组 `BJ-MapEdit` 的版本、提交及箱子商店功能的同步状态。后续 `BJ-MapEdit` 有新的商店提交时，按本文件末尾的流程同步并在此追加记录。

## 版本对应表

| ChestShop 版本 | BJ-MapEdit 版本 | 参照分支 | 对应 BJ 提交 | 同步日期 | 说明 |
| --- | --- | --- | --- | --- | --- |
| 2.0.0 | 1.26.0 及以后 | 1.21.1 | `c6b4008` 之后 | 初始导入 | 已含 `023ebbd`、`047431d`、`f8df046`、`afa2f2f` |
| 2.1.0 | 1.28.0 | 1.21.11（逻辑基准） | `e93d278` | 2026-12-07 | 补齐 `c9e1dd9` 末影箱，完成 1.28.0 商店对齐 |

## 商店提交对齐表

| 提交 | 日期 | 功能 | 关键实现点 | ChestShop 状态 |
| --- | --- | --- | --- | --- |
| `023ebbd` | 2026-11-21 | 可翻页、严格匹配物品的箱子商店编辑器 | 分页、严格匹配、`ShopEditorScreen` | 已对齐（初始导入） |
| `047431d` | 2026-11-22 | 大箱子 / 大陷阱箱容器 | `large_chest` / `large_trapped_chest`、`BIG_TAG`、配对校验 | 已对齐（初始导入） |
| `f8df046` | 2026-11-25 | 按钮指令执行 / 轮换 / 选择 / 重置 | `ShopData` 的 `ACTION/CYCLE/SELECT/RESET`、`Option`、`group`、`defaultOn`、`offCommand`；`ShopPack.cycleSlot/selectSlot/resetSlot/actionSlot`；`ShopEditorScreen.drawCycleOptions/drawSelectPanel` | 已对齐 |
| `afa2f2f` | 2026-11-26 | 内置箱子界面与按钮画板、去格子、名称字体背景 | `ShopPaintScreen`、`ShopGuiArt`、`ShopData.guiFont/hiddenMask/draftGuiPixels/lockHidden`、`sp_*` 语言键 | 已对齐 |
| `c9e1dd9` | 2026-12-03 | 末影箱容器支持 | `ShopData.ender()`、`ShopCompat` 末影箱谓词、`ShopPack` 的 `ender_open/ender_off/ender_clean` 与 `EnderItems` 填充、编辑器/画板限制 | 已于 2.1.0 同步 |

## 商店文件映射表

| BJ-MapEdit | ChestShop |
| --- | --- |
| `common/.../client/screen/ShopEditorScreen.java` | `common/.../client/screen/ShopEditorScreen.java` |
| `common/.../client/screen/ShopPaintScreen.java` | `common/.../client/screen/ShopPaintScreen.java` |
| `common/.../client/widget/ShopData.java` | `common/.../client/widget/ShopData.java` |
| `common/.../client/widget/ShopPack.java` | `common/.../client/widget/ShopPack.java` |
| `common/.../client/widget/ShopCompat.java` | `common/.../client/widget/ShopCompat.java` |
| `common/.../client/widget/ShopGuiArt.java` | `common/.../client/widget/ShopGuiArt.java` |
| `common/.../client/widget/ItemModels.java` / `ResourcePacks.java` / `UiTheme.java` | 同名（共享 UI，按需比对） |
| `common/src/main/resources/assets/bj_mapedit/lang/*.json` | `common/src/main/resources/assets/chestshop/lang/*.json` |

## 标识符替换规则

- 包名：`cn.erindax.bjmapedit` → `cn.chestshop`
- 命名空间：`bj_mapedit` → `chestshop`
- 数据包 / 记分板前缀：`bjshop` → `chestshop`
- GUI API：`GuiGraphics` → `GuiGraphicsExtractor`；`ResourceLocation` → `Identifier`
- 保留 ChestShop 自有扩展：`ShopHomeScreen`、`ShopOpenItemScreen`、`VirtualShopMenu`、`ShopItemOpener`、价格 / 经验 / 记分板交易、分页 detect
- 末影箱谓词：采用 `items entity @s enderchest.N`（与现有组件谓词一致）；若目标版本不支持，回退为 `data entity @s EnderItems[{Slot:Nb,components:{"minecraft:custom_data":{chestshop:{}}}}]`

## 后续同步流程

```powershell
# 1) 列出上次同步点之后改动商店文件的提交
git -C orign/BJ-MapEdit log --oneline <上次同步提交>..origin/1.21.11 -- `
  common/src/main/java/cn/erindax/bjmapedit/client/screen/ShopEditorScreen.java `
  common/src/main/java/cn/erindax/bjmapedit/client/screen/ShopPaintScreen.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ShopData.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ShopPack.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ShopCompat.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ShopGuiArt.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ItemModels.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/ResourcePacks.java `
  common/src/main/java/cn/erindax/bjmapedit/client/widget/UiTheme.java

# 2) 查看单个提交的具体改动
git -C orign/BJ-MapEdit show <提交哈希> -- <商店文件路径>

# 3) 按“标识符替换规则”移植到 ChestShop，并编译验证

# 4) 在本文件“版本对应表”“商店提交对齐表”追加一行，并更新 gradle.properties 的 mod_version
```
