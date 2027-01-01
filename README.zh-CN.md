# Tweakin-N

[English](README.md) / [下载 JAR](https://github.com/Noblecraft-R-D/Tweakin-N/releases/download/v9.0.0-N.26.3-dev.5/Tweakin-N-9.0.0-N.26.3-dev.5.jar) / [下载源码](https://github.com/Noblecraft-R-D/Tweakin-N/archive/refs/heads/main.zip) / [构建 JAR](#构建-jar)

我们把 sachingorkar 的 [Tweakin](https://github.com/sachingorkar102/Tweakin) 移植到了 Paper 26.3，命名为Tweakin-N，由 Noblecraft R&D 维护。
原插件的特性可参考作者的旧Spigot页面：https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/

## 配置与权限

- 从 `dev.2` 起，在 `plugins/Tweakin-N/config.yml` 中将 `language: en_US` 改为 `language: zh_CN`，执行 `/tw reload` 即可全服切换到简体中文。默认语言为英文，命令和配置键保持不变。
- 输入 `/twn` 或 `/tw toggle` 打开菜单。
- OP 默认有 `tweakin.command.*`。只给管理菜单和调参权限时，分别授予 `tweakin.command.toggle` 和 `tweakin.command.set`。玩法的 `check-permissions` 默认关闭。需要单独限制时，打开对应项的权限检查，节点见配置注释。需要排除的世界填在该项的 `black-list-worlds` 里。

## 玩法和默认设置

下面的参数是开启玩法后的默认值。正常服速下 20 tick 是 1 秒。

### 方块和建造

| 配置键 | 玩法 |
|---|---|
| `anvil-repair` | 手持铁块右键受损的铁砧，每消耗一个铁块就修复一级。潜行时不会触发。 |
| `better-ladder` | 空手潜行右键梯子的顶端或底端，快速到达另一端。手持梯子右键已有的梯子，可在底部加一节。 |
| `reach-around` | 手持方块，在平台边缘对空右键向外搭建，也可以在脚下的方块底面再接一块。用 `/togglereacharound` 切换。 |
| `trowel` | 手持泥刀右键方块，泥刀会从快捷栏随机选取一个方块，放在你点击的那一面。 |
| `rotation-wrench` | 用扳手右键转动原木、活塞、楼梯等方块。 |
| `bottled-cloud` | 在 Y 190–210 手持玻璃瓶对空右键装云。拿着云瓶对空右键放出云，再手持方块右键云，就能在空中放下第一块。 |
| `fast-leaf-decay` | 当一片树叶开始自然消失时，附近符合自然消失条件的树叶也会在 10 秒内消失。玩家放置的持久树叶不受影响。 |
| `burn-vine-tip` | 用打火石右键藤蔓底端，阻止它继续蔓延。 |
| `recyclable-wax` | 用斧头给铜块刮蜡时，掉落一份蜜脾。 |
| `block-always-drops` | 生存模式下，即使没有精准采集，挖掉末影箱也会掉落箱子本身。玻璃、玻璃板和紫水晶母岩默认仍需精准采集。 |
| `custom-shaped-portals` | 下界传送门的门框可以混用黑曜石和哭泣的黑曜石，也可以搭成 L 形。默认最大宽 20 格、高 40 格。 |
| `noteblock-mob-sounds` | 把支持的生物头颅挂在音符盒侧面。音符盒奏响时会发出该生物的声音，音高随音符盒的调音变化。 |
| `better-sign-edit` | 空手潜行右键编辑告示牌。已上蜡的牌子不能改。 |
| `shear-item-frame` | 用剪刀右键装有物品的展示框，只隐藏框体，物品仍然可见。 |
| `better-armorstands` | 新盔甲架带手臂。看向盔甲架输入 `/as` 打开编辑器，内置 22 个姿势。 |
| `armorstand-wand` | 需同时开启 `better-armorstands`。手持魔杖对空右键，编辑最近的盔甲架。潜行时对空右键可再次编辑上一个盔甲架。 |

### 背包、合成和工具

| 配置键 | 玩法 |
|---|---|
| `shulker-box-preview` | 在背包里 Shift + 右键打开潜影盒或末影箱。潜影盒默认允许存取，`preview-only` 可改为只读。 |
| `lava-bucket-trash-can` | 用光标拿起物品，右键自己背包里的熔岩桶。**光标上的整组物品会立即销毁，无需确认。** 熔岩桶会保留。 |
| `lapis-in-table` | 关闭附魔台后保留青金石和待附魔物品。下一位使用者也能取走。 |
| `better-grindstone` | 在砂轮上格放附魔物品，下格放一本普通书，即可将附魔转到书上。**取出附魔书会消耗原物品。** |
| `armored-elytra` | 在铁砧左格放胸甲、右格放鞘翅，消耗 10 级经验合成带护甲的鞘翅。把成品丢在地上，让铁砧落在上面可将两者拆开。 |
| `armor-right-click` | 在背包里右键一件盔甲，或用主手拿着它对空右键，就能与身上同一部位的装备互换。 |
| `crafting-table-on-stick` | 在背包里按住 Shift 右键便携工作台，打开 3×3 合成界面。普通工作台默认不支持这个快捷键。 |
| `infinity-water-bucket` | 在铁砧左格放水桶、右格放无限附魔书，消耗 2 级经验合成无限水桶。放水后桶里仍有水，冷却 10 tick。 |
| `infinite-firework` | 手持插件的无限烟花右键方块，可反复发射，不能给鞘翅加速。普通烟花火箭仍会消耗。 |
| `mini-blocks` | 用切石机把方块做成迷你摆件。成品是带对应方块贴图的玩家头颅，默认有 196 种配方。 |
| `more-recipes` | 在 `more-recipes/more-recipes.yml` 里另选需要的配方。批量染床一次产出 8 张，只有这批床可堆叠到 8。 |
| `auto-recipe-unlock` | 玩家进服时，自动解锁配方书中尚未学会的配方。 |
| `lectern-page-reset` | 读完讲台上的书并关闭阅读界面后，书会自动翻回第一页。 |
| `cauldron-concrete` | 把混凝土粉末丢进装水的炼药锅，整组变成混凝土。 |
| `cauldron-mud` | 把泥土丢进装水的炼药锅，整组变成泥巴。 |

### 生物和种植

| 配置键 | 玩法 |
|---|---|
| `chicken-shearing` | 用剪刀右键成年鸡，每次掉落 1 根羽毛，鸡会受伤。剪刀冷却 10 tick。剪过的鸡死亡时默认不再掉落羽毛。 |
| `grab-chicken` | 空手右键成年鸡，抱着它时获得缓降。空手点方块放下。 |
| `pat-dogs` | 空手潜行右键已驯服且坐下的狼，有机会为它恢复生命值。同一只狼的抚摸冷却为 60 tick。猫默认不启用此功能。 |
| `slime-in-bucket` | 主手拿空桶右键最小的史莱姆将它装入桶中，左键方块放出。装好配套资源包后，在 Y 256 以下进入史莱姆区块时，手里的史莱姆桶会变换外观。 |
| `poison-potato-usage` | 给幼年动物喂毒马铃薯，每次有 10% 的概率让它中毒并停止长大。 |
| `animal-flee` | 牛、羊等动物被玩家近战击中后，接下来的 10 秒内，只要攻击者靠近到 10 格以内，它们就会逃开。 |
| `silence-mobs` | 用改名为 `Silence` 的命名牌右键生物使其静音，用 `Unsilence` 恢复声音。默认保留命名牌和生物原名。 |
| `shear-name-tag` | 潜行时手持剪刀右键生物，移除它的名字并取回命名牌。只对开启此功能后用命名牌命名的生物生效。 |
| `mob-heads` | 玩家击杀生物时有几率掉头颅。掉率见 `mob-heads/heads.yml`，内置 201 种头颅。 |
| `villager-follow-emerald` | 主手或副手拿着绿宝石块，附近的村民会跟随你。正在交易或睡觉的村民不会跟随。 |
| `villager-death-message` | 村民死亡时在聊天栏提示地点。 |
| `wandering-trader-announcement` | 流浪商人出现时通知附近玩家，默认范围 60 格。 |
| `confetti-creepers` | 苦力怕引爆时有 10% 的概率只放烟花，取消这次爆炸。 |
| `hoe-harvesting` | 潜行时用锄头收割作物，周围同一高度的作物也会被破坏，包括未成熟的作物。木锄、石锄和铁锄的范围为 3×3 格，钻石锄和下界合金锄为 5×5 格。 |
| `better-bone-meal` | 骨粉能让仙人掌和甘蔗长高，加快下界疣生长，还能让睡莲向附近的水面蔓延。 |

### 出行和战斗

| 配置键 | 玩法 |
|---|---|
| `jumpy-boats` | 坐在船上按下跳跃键，船会载着你一起跳起来。水面和陆地上都能起跳。默认跳跃力度为 0.32，冷却 15 tick。 |
| `nether-portal-coords` | 主手拿指南针右键下界传送门的紫色区域，记录另一维度的换算坐标。到达目标维度后，对空右键开始追踪。按实际世界名设置 `world-pairs`，X、Z 坐标默认按 8 倍换算。 |
| `compass-work-everywhere` | 主手拿着普通指南针穿过传送门进入下界或末地，指南针会指向你在该维度的落脚点。 |
| `better-recovery-compass` | 在你上次死亡的世界使用制图台，上格放追溯指针，下格放空地图，生成死亡地点附近的地图。**取出地图会消耗两件材料。** |
| `coordinate-hud` | 在动作栏显示坐标、朝向和时间，每 2 tick 更新。用 `/togglehud` 切换。 |
| `swing-through-grass` | 隔着草丛攻击后面的生物。 |
| `snowball-knockback` | 雪球和鸡蛋命中目标时会造成击退，默认击退倍率为 0.8。命中生物或玩家还会造成 0.5 点伤害。 |
| `water-extinguish` | 喷溅水瓶落地后，能扑灭落点周围 2 格内玩家和生物身上的火。 |
| `elytra-bombing` | 用鞘翅滑翔时，手持打火石或火焰弹对空右键，消耗背包里的 1 个 TNT 并将其点燃投下。冷却 60 tick。 |
| `storm-channeling` | 在 Y 310–320 用主手向上投出剩余耐久超过 100 点的引雷三叉戟。三叉戟飞到 Y 350–365 时会引发雷雨，额外消耗 100 点耐久。 |
| `broadcast-sound-nerf` | 凋灵生成、末影龙死亡或末地传送门开启时，距离事发地点超过 40 格的玩家听不到对应的全局音效。 |

## 构建 JAR

当前版本为 `9.0.0-N.26.3-dev.5`。仓库里提供我们改动的代码、补丁和测试。构建时会从 [Tweakin 9.0.0 的源码快照](https://github.com/sachingorkar102/Tweakin/tree/8921ad8ce28a8edaffae67273baaa0c982a41634) 取出原文件，并从原作者的 [Tweakin 9.0.1](https://www.spigotmc.org/resources/tweakin-1-17-1-21-7.93444/) 中读取命令库、语言文件和可选插件的兼容类。

在 Windows 上准备好 Git、Node.js 22 或更新版本、JDK 25 和 PowerShell 7，设置好 `JAVA_HOME`。把下面的路径换成已经启动过的 Paper 26.3 build 258 目录和原版插件文件，在仓库根目录运行构建命令。脚本只从 Paper 目录读取编译依赖。

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar'
```

第一次构建需要联网获取上游源码和 JetBrains annotations。生成的插件是 `target/Tweakin-N-9.0.0-N.26.3-dev.5.jar`。补丁格式和复测条件见[构建说明](BUILD.md)。
