# Tweakin-N

[English](README.md) / [下载 JAR](https://github.com/Noblecraft-R-D/Tweakin-N/releases/download/v9.0.0-N.26.3-dev.1/Tweakin-N-9.0.0-N.26.3-dev.1.jar) / [下载源码](https://github.com/Noblecraft-R-D/Tweakin-N/archive/refs/heads/main.zip) / [构建 JAR](#构建-jar)

我们把 sachingorkar 的 [Tweakin](https://github.com/sachingorkar102/Tweakin) 移植到了 Paper 26.3，命名为Tweakin-N，由 Noblecraft R&D 维护。
原插件的特性可参考作者的旧Spigot页面：https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/

## 配置与权限

- 输入 `/twn` 或 `/tw toggle` 打开菜单。
- OP 默认有 `tweakin.command.*`。只给管理菜单和调参权限时，分别授予 `tweakin.command.toggle` 和 `tweakin.command.set`。玩法的 `check-permissions` 默认关闭。需要单独限制时，打开对应项的权限检查，节点见配置注释。需要排除的世界填在该项的 `black-list-worlds` 里。

## 玩法和默认设置

下面的参数是开启玩法后的默认值。正常服速下 20 tick 是 1 秒。

### 方块和建造

| 配置键 | 玩法 |
|---|---|
| `anvil-repair` | 拿铁块右键受损的铁砧。一个铁块修一级。 |
| `better-ladder` | 空手潜行右键梯子的一端，快速上下。拿梯子右键可以往下接。 |
| `reach-around` | 站在边缘往外搭方块，或在脚下的方块下方继续放。用 `/togglereacharound` 切换。 |
| `trowel` | 用泥刀右键放置方块，材料从快捷栏里随机选。 |
| `rotation-wrench` | 用扳手右键转动原木、活塞、楼梯等方块。 |
| `bottled-cloud` | 在 Y 190–210 用玻璃瓶装云。放出云后，拿方块右键云就能在空中放第一块。 |
| `fast-leaf-decay` | 树叶开始自然消失时，附近符合条件的树叶也会在 10 秒内消失。 |
| `burn-vine-tip` | 用打火石右键藤蔓底端，阻止它继续蔓延。 |
| `recyclable-wax` | 用斧头给铜块刮蜡时，掉落一份蜜脾。 |
| `block-always-drops` | 末影箱可以直接掉落。玻璃、玻璃板和紫水晶母岩默认仍需精准采集。 |
| `custom-shaped-portals` | 黑曜石和哭泣的黑曜石可以混用，门框也可以做成 L 形。默认最大宽 20、高 40。 |
| `noteblock-mob-sounds` | 把支持的生物头颅挂在音符盒侧面，敲击时播放对应的生物音效。 |
| `better-sign-edit` | 空手潜行右键编辑告示牌。已上蜡的牌子不能改。 |
| `shear-item-frame` | 用剪刀右键装有物品的展示框，隐藏框体。 |
| `better-armorstands` | 新盔甲架带手臂。看向盔甲架输入 `/as` 打开编辑器，内置 22 个姿势。 |
| `armorstand-wand` | 拿魔杖对空右键，编辑附近的盔甲架。需要同时开启 `better-armorstands`。 |

### 背包、合成和工具

| 配置键 | 玩法 |
|---|---|
| `shulker-box-preview` | 在背包里 Shift + 右键打开潜影盒或末影箱。潜影盒默认允许存取，`preview-only` 可改为只读。 |
| `lava-bucket-trash-can` | **物品会直接销毁。** 用光标拿着物品，右键背包里的熔岩桶，没有二次确认。 |
| `lapis-in-table` | 关闭附魔台后保留青金石和待附魔物品。下一位使用者也能取走。 |
| `better-grindstone` | 砂轮上格放附魔物品，下格放一本普通书，把附魔转到书上。 |
| `armored-elytra` | 铁砧左边放胸甲，右边放鞘翅，默认消耗 10 级。 |
| `armor-right-click` | 右键盔甲，和身上对应部位的装备交换。 |
| `crafting-table-on-stick` | 在背包里 Shift + 右键便携工作台，打开 3×3 合成界面。 |
| `infinity-water-bucket` | 把水桶和无限附魔书放进铁砧，默认消耗 2 级。放水冷却 10 tick。 |
| `infinite-firework` | 对着方块发射烟花，不消耗火箭。不能用来给鞘翅加速。 |
| `mini-blocks` | 用切石机做迷你方块，默认配方文件里有 196 种。 |
| `more-recipes` | 在 `more-recipes/more-recipes.yml` 里另选需要的配方。批量染床一次产出 8 张，只有这批床可堆叠到 8。 |
| `auto-recipe-unlock` | 玩家进服时自动解锁配方。 |
| `lectern-page-reset` | 关闭讲台后，书翻回第一页。 |
| `cauldron-concrete` | 把混凝土粉末丢进装水的炼药锅，整组变成混凝土。 |
| `cauldron-mud` | 把泥土丢进装水的炼药锅，整组变成泥巴。 |

### 生物和种植

| 配置键 | 玩法 |
|---|---|
| `chicken-shearing` | 拿剪刀右键成年鸡获得羽毛。鸡会受伤，剪刀冷却 10 tick。 |
| `grab-chicken` | 空手右键成年鸡，抱着它时获得缓降。空手点方块放下。 |
| `pat-dogs` | 空手潜行右键坐下的狼，有机会给它回血。冷却 60 tick，猫默认关闭。 |
| `slime-in-bucket` | 空桶右键装入最小的史莱姆，左键方块放出。拿在手上可以探测史莱姆区块。 |
| `poison-potato-usage` | 给幼年动物喂毒马铃薯，默认有 10% 的概率让它停止生长。 |
| `animal-flee` | 打到牛、羊等动物后，它们会躲开攻击者。默认记住玩家 10 秒。 |
| `silence-mobs` | 用名为 `Silence` 的命名牌让生物静音，`Unsilence` 恢复。 |
| `shear-name-tag` | 潜行用剪刀右键取回命名牌。只对开启后用命名牌取名的生物生效。 |
| `mob-heads` | 玩家击杀生物时有几率掉头颅。掉率见 `mob-heads/heads.yml`，内置 201 种头颅。 |
| `villager-follow-emerald` | 手持绿宝石块吸引附近村民。 |
| `villager-death-message` | 村民死亡时在聊天栏提示地点。 |
| `wandering-trader-announcement` | 流浪商人出现时通知附近玩家，默认范围 60 格。 |
| `confetti-creepers` | 苦力怕引爆时默认有 10% 的概率改放烟花。 |
| `hoe-harvesting` | 潜行用锄头破坏作物时，连同附近的作物一起收割。范围随锄头材质变化。 |
| `better-bone-meal` | 骨粉也能用于仙人掌、甘蔗、下界疣和睡莲。 |

### 出行和战斗

| 配置键 | 玩法 |
|---|---|
| `jumpy-boats` | 坐在船上按跳跃键。默认力度 0.32，冷却 15 tick。 |
| `nether-portal-coords` | 拿指南针右键下界传送门，记下另一维度对应的坐标。按实际世界名设置 `world-pairs`，默认比例 8。 |
| `compass-work-everywhere` | 拿指南针进入下界或末地，指南针会指向到达的位置。 |
| `better-recovery-compass` | 在制图台上格放追溯指针，下格放空地图，生成当前维度的上次死亡地点地图。 |
| `coordinate-hud` | 在动作栏显示坐标、朝向和时间，每 2 tick 更新。用 `/togglehud` 切换。 |
| `swing-through-grass` | 隔着草丛攻击后面的生物。 |
| `snowball-knockback` | 雪球和鸡蛋命中时产生击退，默认倍率 0.8。 |
| `water-extinguish` | 喷溅水瓶能扑灭附近玩家和生物身上的火，默认范围 2 格。 |
| `elytra-bombing` | 滑翔时拿打火石或火焰弹右键，投下一枚背包里的 TNT。冷却 60 tick。 |
| `storm-channeling` | 在 Y 310–320 投出引雷三叉戟，飞到 Y 350–365 时触发雷雨，额外消耗 100 点耐久。 |
| `broadcast-sound-nerf` | 超过 40 格时，过滤凋灵生成、末影龙死亡和末地传送门开启的全局音效。 |

## 构建 JAR

当前版本为 `9.0.0-N.26.3-dev.1`。仓库里提供我们改动的代码、补丁和测试。构建时会从 [Tweakin 9.0.0 的源码快照](https://github.com/sachingorkar102/Tweakin/tree/8921ad8ce28a8edaffae67273baaa0c982a41634) 取出原文件，并从原作者的 [Tweakin 9.0.1](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) 中读取命令库、语言文件和可选插件的兼容类。

在 Windows 上准备好 Git、Node.js 22 或更新版本、JDK 25 和 PowerShell 7，设置好 `JAVA_HOME`。把下面的路径换成已经启动过的 Paper 26.3 build 258 目录和原版插件文件，在仓库根目录运行构建命令。脚本只从 Paper 目录读取编译依赖。

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar'
```

第一次构建需要联网获取上游源码和 JetBrains annotations。生成的插件是 `target/Tweakin-N-9.0.0-N.26.3-dev.1.jar`。补丁格式和复测条件见[构建说明](BUILD.md)。
