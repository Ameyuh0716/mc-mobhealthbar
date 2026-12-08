# Mob Health Bar（怪物血量条）

Minecraft **1.12.2 Forge 客户端 Mod**：把附近怪物的血量用**原版 Boss 血条**（凋零、末影龙同款样式）画在屏幕正上方，
血条为红色，上方一行显示「怪物名 当前血量 / 最大血量 (百分比) -本次伤害」。

**纯客户端实现，服务器不需要安装，也不会向服务器发送任何数据。**

> 当前版本：**`1.1.0`**

| 项目 | 说明 |
|---|---|
| 版本 | 1.1.0 |
| 游戏版本 | 1.12.2 |
| 加载器 | Forge 14.23.5.2854 / 2860 |
| 侧 | 仅客户端（Client-only） |
| 硬依赖 | 无 |

---

## 目录

- [效果](#效果)
- [功能特性](#功能特性)
- [按键与指令](#按键与指令)
- [配置](#配置)
- [安装](#安装)
- [从源码构建](#从源码构建)
- [项目结构](#项目结构)
- [更新日志](#更新日志)
- [说明与注意事项](#说明与注意事项)

---

## 效果

屏幕正上方居中，按距离由近到远最多叠 N 条（默认 3）：

```
僵尸    18 / 20   (90%)   -3
苦力怕  6.5 / 20  (32%)   -8
骷髅    2 / 20    (10%)   -6
[====== 红色血条 ======------]
```

- 血条贴图直接用原版 `assets/minecraft/textures/gui/bars.png` 的红色那一行（每种颜色 10 像素高：上 5 像素空槽、下 5 像素填充，整条 182×5），所以边框、高光、比例裁切和原版 BOSS 血条完全一致
- 血量数字白色，剩余 ≤30% 变红；百分比灰色；本次伤害黄色，3 秒后消失
- 掉血时血条平滑回落，不是瞬间跳

---

## 功能特性

- **附近生物扫描**：每 tick 扫一次玩家周围（默认 16 格）的生物，按距离排序取最近的 N 只
- **原版血条渲染**：复用原版 bars.png，可选颜色（默认 RED）
- **血量 / 百分比 / 本次伤害**：一行内居中显示，不遮挡血条本体
- **平滑过渡**：血条比例做插值，实体离开/死亡自动清理，不会残留旧数据
- **类型过滤**：默认只显示敌对生物（`IMob`），可关掉改成所有非玩家生物
- **永久开关**：`/sethbar show|hide` 或 `V` 键，状态写进配置文件，重启保持
- **零服务端依赖**：不注册网络通道、不发聊天指令、不改玩家数据

---

## 按键与指令

| 操作 | 说明 |
|---|---|
| `V` | 开 / 关血条（注册在「选项 → 控制 → 怪物血量条」，可改键） |
| `/sethbar show`（或 `on`） | 永久显示血条 |
| `/sethbar hide`（或 `off`） | 永久隐藏血条 |

`/sethbar` 是注册在 Forge `ClientCommandHandler` 上的**客户端指令**：
聊天发送时会被 `GuiScreen.sendChatMessage` 先拦截，命中就直接在客户端执行、不发给服务器。
所以单人和多人服务器都能用，**不需要 OP**，服务器也不会回 `Unknown command`。

---

## 配置

`config/mobhealthbar.cfg`（首次启动生成，改完重进世界生效）：

| 项 | 默认 | 说明 |
|---|---|---|
| `enabled` | true | 是否显示（`V` / `/sethbar` 也会改这一项） |
| `radius` | 16 | 扫描半径（格），1–64 |
| `maxBars` | 3 | 最多同时显示几条，1–10 |
| `offsetY` | 12 | 第一条距屏幕顶部像素，被其他 HUD 挡住就调大 |
| `hostileOnly` | true | 只显示敌对生物；某些 mod 怪不显示就改成 false |
| `showPercent` | true | 血量后面显示百分比 |
| `showDamage` | true | 血量后面显示本次掉血数值 |
| `damageShowTicks` | 60 | 伤害数字显示时长（20 tick = 1 秒） |
| `showDistance` | false | 血量后面附加距离 |
| `smooth` | true | 血条比例平滑过渡 |
| `barColor` | RED | 血条颜色：RED / PINK / BLUE / GREEN / YELLOW / PURPLE / WHITE |

---

## 安装

1. 确认客户端是 **Forge 1.12.2**（14.23.5.2854 或 2860）
2. 把 `MobHealthBar-1.1.0.jar` 放进 `.minecraft/mods`
   （Releases 下载的是这个 ASCII 名；本地构建产物叫 `[雨模组][怪物血量条]MobHealthBar-1.1.0.jar`，两个名字都能用）
3. 启动游戏，进世界后屏幕上方就会出现血条；`V` 开关，`/sethbar hide` 永久隐藏

> 同一个 modid 只能有一个 jar，升级时请先删掉旧版本，否则 FML 会因重复 mod 启动失败。

---

## 从源码构建

需要 **JDK 8**（ForgeGradle 3 + Gradle 4.9，用 JRE 会报 `Could not find tools.jar`）：

```bash
export JAVA_HOME=/path/to/jdk8
./gradlew build --offline      # 首次需要联网拉 ForgeGradle / 反混淆映射
# 产物：build/libs/[雨模组][怪物血量条]MobHealthBar-<version>.jar
```

`reobfJar` 是必须的：MCP 名要重新映射成运行时 srg 名（`func_110143_aJ` 之类），否则进游戏会 `NoSuchMethodError`。

---

## 项目结构

```
src/main/java/com/ameyuh/mobhealthbar/
├── MobHealthBar.java       Mod 入口（clientSideOnly），preInit 读配置
├── HealthBarConfig.java    config/mobhealthbar.cfg 读写
├── HealthBarOverlay.java   每 tick 扫描 + 血量差 / 伤害追踪 + HUD 渲染
├── CommandSethbar.java     /sethbar show|hide 客户端指令
├── KeyBinds.java           V 键开关
└── proxy/                  ClientProxy 注册事件、指令、按键
src/main/resources/
├── mcmod.info
└── assets/mobhealthbar/lang/{en_us,zh_cn}.json
```

---

## 更新日志

### 1.1.0

- 新增：血量后面显示**当前血量百分比**（灰色 `(90%)`）
- 新增：血量后面显示**本次攻击造成的伤害**（黄色 `-8`，默认 3 秒）
- 新增：`/sethbar show` / `/sethbar hide` 永久显示 / 隐藏，单人与服务器通用
- 新增配置：`showPercent`、`showDamage`、`damageShowTicks`
- 扫描频率从每 4 tick 改为每 tick，能抓住最后一击的血量差

### 1.0.0

- 首个版本：屏幕正上方用原版 BOSS 血条样式（红色）显示附近怪物血量与「当前 / 最大」
- 支持多目标叠放、平滑回落、敌对生物过滤、`V` 键开关

---

## 说明与注意事项

- **伤害数值是客户端推算的**：1.12.2 客户端收不到服务器下发的伤害包，这里用「上一次血量 − 这一次血量」计算，
  所以同一 tick 内的多次伤害会合并成一个数，毒 / 火 / 摔落等自然掉血也会计入；怪物回血时会清掉旧数字。
- 血条显示的是**附近**怪物（含墙后），属于 HUD 信息，不是实体渲染。
- 与其他 HUD mod 顶部元素重叠时，调 `offsetY` 即可。
- 如果某些 mod 的怪物不显示，把 `hostileOnly` 改成 `false`（默认用 `instanceof IMob` 判断敌对）。
