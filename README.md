# 酒诡 · The Femme

Minecraft 1.20.1 / Forge 47.4.23 / Java 17，为《永生》公测 1.3-hotfix1 制作的 DLC 职业。

> 「亲爱的，死掉吧？死掉，然后永远和我在一起。」

醉酒度既是攻击力也是倒计时：爆槽后 8 秒内不降醉，就用一盏烛火买命；没有烛火，就死在牌桌上。
挚爱烙印让你对标记目标更痛，也让它对你更痛。

## 内容

- 1 个职业「酒诡」，通过 `immortal_dlc` 框架注册（modId：`jiumo`）。
- 被动「酩酊之约」：醉酒度 0–100（升级 150）→ 攻击/暴伤成长、爆槽吐魂、烛火免死、挚爱烙印。
- 主动「亡者干杯」：25s 冷却 / 60 法力，随机一杯；超醉时三杯全饮。
- 6 张酒诡卡：查验 / 恶魔的祝福 / 错乱之钟 / 破杯碎局 / 呕吐之吻 / 清醒冰锥（默认 Z X C G B N，可在按键设置改）。
- 烙印挚爱：蹲下 + 按职业主动技能键（默认 R）。不消耗法力、不进冷却。
- 10 条天赋：3 专属 + 7 通用。
- 左下角醉酒度 HUD：醉酒条、50 软上限刻度、烛火，以及六张酒诡卡按醉酒度分段排列（0 / 25 / 50 / 75，升级后亲吻 60）；可用卡金框高亮、冷却压暗并显示剩余秒数，图标右下角实时显示当前按键（跟随按键设置变化）。

## 数值

所有数值集中在 `src/main/java/com/immortaladdon/jiumo/JmBalance.java`；改数值只改这里。

## 构建与安装

```bash
cd "D:/Gong Zuo Qu/jiumo-dlc"
bash build.sh
cp -f dist/jiumo-0.1.0.jar "D:/.minecraft/11111/.minecraft/versions/1.20.1-Forge_47.4.23/mods/"
```

纯 `javac` + `jar`，无 Gradle；依赖本体 jar、`immortal_dlc` 框架与本机 Forge 库。

## 自检

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File selftest.ps1 -TimeoutSeconds 420
```

以 `-Djiumo.selftest=true` 启动并进入测试世界，自动验证：职业注册 → 天赋授予 → 醉酒度属性 → 爆槽吐魂 → 烛火结算 → 六张卡 → 挚爱/心碎。
通过标志：日志出现 `[Selftest] DONE`。

## 目录

| 路径 | 用途 |
| --- | --- |
| `src/main/java/com/immortaladdon/jiumo/` | 职业、醉酒度、烛火、酒诡卡、天赋、网络 |
| `.../jiumo/client/` | HUD 与快捷键 |
| `src/main/resources/assets/immortal/textures/gui/profession/icons/` | 职业/天赋/技能图标 |
| `src/main/resources/assets/jiumo/textures/mob_effect/` | 自定义状态图标 |
| `tools/gen_icons.py` | 占位图标生成 |

## 美术资源

图标取自《酒鬼女神的酒诡》（Drunken Goddess Reflux，Steam app 4150720）官方商店截图与官方主视觉的局部裁切，
用 `tools/gen_icons_from_game.py` 生成；原图版权归 WHO YOU / Alliance Arts 所有，仅作同人 DLC 素材使用，
公开发布前请自行确认授权或替换为自绘素材。

## 序衡（OrderGuard）兼容

- 只读桥 `JmOrderGuard` 通过 `DcrAccess.state().mask("THE_FEMME")` 读取世界内容开关，兼容 0.4.6 与 0.5.x。
- `JmOrderGuardCapabilityMixin` 向序衡能力目录登记：`THE_FEMME` 支持 EVENT 开关、无独立武器。
- 事件开关关闭时，酒诡的 tick、伤害钩子、卡牌、免死、治疗加成全部停用；天赋开关关闭时，所有天赋效果失效（`JmTalents.has` 统一拦截）。
- 不自行重排职业/天赋顺序，布局完全交给序衡。

## 与奶蛙职业 DLC 合集共存

已验证与 `immortal-奶蛙职业DLC合集 0.1.1`（leiyu / stellaraxis / mojian 三职业，含各自 DCR 注入）同时安装：
- 酒诡仍固定在 `ordinal=13`，合集职业注册在 15+，无 ordinal 冲突；
- 合集的 DCR 总线会「写回前合并外部新增条目」，日志确认补入了第三方（含酒诡）条目，不会覆盖；
- 全量自检通过，无新增异常。

## 已知边界

- 「黑兔子的常客」已接本体：购买时价格 −10%（`JmShopPriceMixin`），金币收入 +15%（`JmCoinMixin`）。金币为本体全队共享，因此 +15% 在携带该天赋的酒诡于本局时按全队收入生效。
- 破杯碎局的「格挡窗口×3」以 3 秒反伤窗口近似：期间首次被击中即视为格挡成功并反弹（本体格挡起手不稳定，不再强依赖）。
- 超醉期间会持续把本体主动的冷却置零，六张酒诡卡同步无冷却。
