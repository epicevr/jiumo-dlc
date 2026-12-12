package com.immortaladdon.jiumo;

import com.immortaldlc.core.DlcBuffs;
import com.immortaldlc.core.DlcEffects;
import com.immortaldlc.core.DlcStats;
import com.tearhpi.immortal.attribute.ModAttributes;
import com.tearhpi.immortal.enemy.EnemyDefinition;
import com.tearhpi.immortal.enemy.EnemyRank;
import com.tearhpi.immortal.enemy.EnemyRegistry;
import com.tearhpi.immortal.profession.Profession;
import com.tearhpi.immortal.profession.ProfessionActive;
import com.tearhpi.immortal.profession.ProfessionService;
import com.tearhpi.immortal.profession.Talent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 实机自检：只带 -Djiumo.selftest=true 时运行。 */
@Mod.EventBusSubscriber(modid = JiumoDLC.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JmSelfTest {

    private static final boolean ENABLED = Boolean.getBoolean("jiumo.selftest");
    private static int tick;
    private static boolean done;
    private static Mob dummy;

    private JmSelfTest() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (!ENABLED || done || event.phase != TickEvent.Phase.END || event.getServer() == null) {
            return;
        }
        ServerPlayer player = event.getServer().m_6846_().m_11314_().stream().findFirst().orElse(null);
        if (player == null) {
            return;
        }
        ++tick;
        if (tick < 80) {
            return;
        }
        done = true;
        try {
            run(player);
        } catch (Throwable t) {
            JiumoDLC.LOGGER.error("[Selftest] 异常", t);
        }
        JiumoDLC.LOGGER.info("[Selftest] DONE");
    }

    private static void run(ServerPlayer player) {
        Profession p = JmProf.PROFESSION;
        boolean contains = false;
        for (Profession value : Profession.values()) {
            if (value == p) {
                contains = true;
            }
        }
        JiumoDLC.LOGGER.info("[Selftest] 职业表完整={} ordinal={}", contains, p == null ? -1 : p.ordinal());

        boolean chosen = ProfessionService.choose(player, p);
        if (!chosen) {
            ProfessionService.data(player).m_128405_("Profession", p.ordinal());
            ProfessionService.sync(player);
        }
        JiumoDLC.LOGGER.info("[Selftest] 选择职业={} 当前={}", chosen, ProfessionService.profession(player));

        for (Talent talent : new Talent[]{JmTalents.ETERNAL_LOVE, JmTalents.GODDESS_WRATH,
                JmTalents.THOUSAND_CUPS, JmTalents.VALOR, JmTalents.LAST_STAND, JmTalents.DEMON_FAVOR,
                JmTalents.DEMON_HORN, JmTalents.BLACK_RABBIT, JmTalents.EXECUTIONER, JmTalents.CHAIN_DETONATE}) {
            boolean ok = ProfessionService.grantTalent(player, talent);
            JiumoDLC.LOGGER.info("[Selftest] 授予天赋 {} ok={} has={}",
                    talent.id(), ok, JmTalents.has(player, talent));
        }

        JmProf.ensureInit(player);
        if (Boolean.getBoolean("jiumo.selftest.evolved")) {
            com.tearhpi.immortal.profession.ProfessionSavedData.get(player.m_20194_()).upgrade();
            JmProf.ensureInit(player);
            JiumoDLC.LOGGER.info("[Selftest] 强制升级态 upgraded={}", JmProf.upgraded(player));
        }
        JmProf.setDrunkRaw(player, 60);
        JmStats.refresh(player);
        double atk = player.m_21133_(ModAttributes.IMMORTAL_ATTACK_DAMAGE.get());
        double cdmg = player.m_21133_(ModAttributes.IMMORTAL_PLAYER_CRITICAL_DAMAGE.get());
        JiumoDLC.LOGGER.info("[Selftest] 醉酒={}/{} 攻击={} 暴伤={} 烛火={}/{}",
                JmProf.drunk(player), JmProf.drunkMax(player), atk, cdmg,
                JmProf.candleCount(player), JmProf.candleMax(player));

        int candlesBefore = JmProf.candleCount(player);
        JmProf.setDrunkRaw(player, JmProf.drunkMax(player) - 1);
        JmProf.addDrunk(player, 1);
        JiumoDLC.LOGGER.info("[Selftest] 爆槽 吐魂={}t 超醉={}t",
                JmProf.vomitTicks(player), JmProf.superTicks(player));

        int guard = 0;
        while (JmProf.vomitTicks(player) > 0 && guard++ < 400) {
            JmProf.tickStates(player);
        }
        JiumoDLC.LOGGER.info("[Selftest] 吐魂结算 醉酒={} 烛火 {}->{} 生命={}/{}",
                JmProf.drunk(player), candlesBefore, JmProf.candleCount(player),
                player.m_21223_(), player.m_21233_());

        spawnDummy(player);
        JmProf.setDrunkRaw(player, 100);
        boolean inspect = JmCards.cast(player, 0);
        boolean blessing = JmCards.cast(player, 1);
        boolean clock = JmCards.cast(player, 2);
        boolean cupbreak = JmCards.cast(player, 3);

        if (dummy != null) {
            face(player, dummy);
            boolean marked = JmProf.markBeloved(player, dummy);
            float hpBefore = dummy.m_21223_();
            boolean kiss = JmCards.cast(player, 4);
            JiumoDLC.LOGGER.info("[Selftest] 挚爱={} isBeloved={} 亲吻={} 假人hp {} -> {}",
                    marked, JmProf.isBeloved(player, dummy), kiss, hpBefore, dummy.m_21223_());
            DlcBuffs.applyTicks(player, JmBuffs.HEARTBREAK, 100, 1);
            JiumoDLC.LOGGER.info("[Selftest] 心碎={} 超醉={}",
                    DlcBuffs.has(player, JmBuffs.HEARTBREAK), DlcBuffs.has(player, JmBuffs.SUPER));
        }

        boolean icepick = JmCards.cast(player, 5);
        JiumoDLC.LOGGER.info("[Selftest] 卡牌 查验={} 祝福={} 钟={} 破杯={} 冰锥={}",
                inspect, blessing, clock, cupbreak, icepick);

        JmProf.setDrunkRaw(player, 0);
        DlcEffects.addShield(player, 20);
        DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_ELEMENT_MDAMAGE_FIRE.get(), "selftest_fire",
                0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
        JiumoDLC.LOGGER.info("[Selftest] 收尾 醉酒={} 护盾={}", JmProf.drunk(player), DlcEffects.shield(player));

        // 触发商店/金币类加载，校验两个 Mixin 注入点存在
        try {
            Class<?> shop = Class.forName("com.tearhpi.immortal.shop.ShopService");
            Class<?> coin = Class.forName("com.tearhpi.immortal.coin.CoinService");
            long scaled = com.tearhpi.immortal.coin.CoinService.scaledIncome(player.m_20194_(), 100L);
            JiumoDLC.LOGGER.info("[Selftest] Mixin 加载 ok shop={} coin={} scaled100={}",
                    shop.getSimpleName(), coin.getSimpleName(), scaled);
        } catch (Throwable t) {
            JiumoDLC.LOGGER.error("[Selftest] Mixin 校验失败", t);
        }

        // HUD 状态包往返：确认客户端拿到的 active/数值/冷却没有错位
        try {
            var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
            var probe = new JmNetwork.StatePacket(42, 180, 2, 2, 0, 240, 160, 0,
                    true, true, true, true, new int[]{1, 2, 3, 4, 5, 6});
            JmNetwork.writeState(probe, buf);
            var back = JmNetwork.readState(buf);
            JiumoDLC.LOGGER.info("[Selftest] HUD 包往返 active={} drunk={} max={} 烛火={} 冷却={}",
                    back.active, back.drunk, back.max, back.candles,
                    java.util.Arrays.toString(back.cooldowns));
        } catch (Throwable t) {
            JiumoDLC.LOGGER.error("[Selftest] HUD 包校验失败", t);
        }

        auditEffects(player);
    }

    // ------------------------------------------------------------ 全效果体检

    private static void auditEffects(ServerPlayer player) {
        // 序衡桥 + 能力目录
        try {
            JiumoDLC.LOGGER.info("[Selftest] 序衡 installed={} mask={} events={} talents={}",
                    JmOrderGuard.installed(), JmOrderGuard.mask(),
                    JmOrderGuard.eventsEnabled(), JmOrderGuard.talentsEnabled());
            Class<?> cat = Class.forName("com.immortaladdon.orderguard.content.ContentCapabilityCatalog");
            Class<?> category = Class.forName("com.immortaladdon.orderguard.content.ContentCategory");
            Object event = Enum.valueOf((Class<Enum>) category, "EVENT");
            boolean supported = (boolean) cat.getMethod("supported", String.class, category)
                    .invoke(null, JmOrderGuard.PROFESSION, event);
            boolean noWeapons = (boolean) cat.getMethod("noWeapons", String.class)
                    .invoke(null, JmOrderGuard.PROFESSION);
            JiumoDLC.LOGGER.info("[Selftest] 序衡目录 THE_FEMME supported(EVENT)={} noWeapons={}",
                    supported, noWeapons);
        } catch (Throwable t) {
            JiumoDLC.LOGGER.error("[Selftest] 序衡桥校验失败", t);
        }

        // 天赋：恶魔角耗蓝、黑兔子金币
        int mana = new JmSkill().manaCost(player, 0);
        long scaled = com.tearhpi.immortal.coin.CoinService.scaledIncome(player.m_20194_(), 100L);
        JiumoDLC.LOGGER.info("[Selftest] 天赋 恶魔角耗蓝={}（应为51） 黑兔子金币100->{}（应为115）", mana, scaled);

        // 背水一战：低血量减伤属性
        float hp = player.m_21223_();
        player.m_21153_(player.m_21233_() * 0.2f);
        JmStats.refresh(player);
        double prot = player.m_21133_(ModAttributes.IMMORTAL_PLAYER_EXTRA_PROTECTION.get());
        player.m_21153_(hp);
        JmStats.refresh(player);
        JiumoDLC.LOGGER.info("[Selftest] 天赋 背水一战 低血额外保护={}（0.82=受伤×0.82）", prot);

        // 蹲下 + 职业主动键 → 烙印挚爱（不扣蓝、不进冷却）
        if (dummy != null) {
            purgeOtherEnemies(player);
            face(player, dummy);
            JmProf.clearBeloved(player);
            player.m_20124_(net.minecraft.world.entity.Pose.CROUCHING);
            boolean sneakCast = new JmSkill().cast(player, 0);
            boolean sneakMarked = JmProf.beloved(player) != null;
            player.m_20124_(net.minecraft.world.entity.Pose.STANDING);
            JiumoDLC.LOGGER.info("[Selftest] 蹲下+主动键 施法={} 烙印={} 目标={}",
                    sneakCast, sneakMarked,
                    sneakMarked ? JmProf.beloved(player).m_5446_().getString() : "-");
        }

        // 主动三杯（直接调用，绕过冷却）：超醉态强制三杯全饮
        JmProf.setDrunkRaw(player, 0);
        com.immortaldlc.core.DlcPlayerData.setNumber(player, "jiumo.super", JmBalance.SUPER_TICKS);
        new JmSkill().cast(player, 0);
        com.immortaldlc.core.DlcPlayerData.setNumber(player, "jiumo.super", 0);
        JiumoDLC.LOGGER.info("[Selftest] 亡者干杯 醉酒={} 甜露={} 烈焰={} 地狱={} 酒杯倍率={} 灼烧={} 溅射={}",
                JmProf.drunk(player),
                DlcBuffs.has(player, JmBuffs.DRINK_SWEET),
                DlcBuffs.has(player, JmBuffs.DRINK_FLAME),
                DlcBuffs.has(player, JmBuffs.DRINK_HELL),
                String.format(java.util.Locale.ROOT, "%.2f", JmSkill.scale(player, 0)),
                String.format(java.util.Locale.ROOT, "%.2f", JmSkill.flameBurnRate(player)),
                String.format(java.util.Locale.ROOT, "%.2f", JmSkill.hellRate(player)));

        // 恶魔的祝福：无目标时走自用分支（倍率）
        if (dummy != null) {
            double ox = dummy.m_20185_();
            double oy = dummy.m_20186_();
            double oz = dummy.m_20189_();
            dummy.m_6021_(ox + 48.0, oy, oz);
            JmCards.resetCooldowns(player);
            JmProf.setDrunkRaw(player, 100);
            JmProf.setBless(player, 0);
            boolean blessSelf = JmCards.cast(player, 1);
            double blessMult = JmProf.blessMultiplier(player);
            dummy.m_6021_(ox, oy, oz);
            face(player, dummy);
            JiumoDLC.LOGGER.info("[Selftest] 祝福自用 施放={} 倍率={}（应≈{}）",
                    blessSelf, String.format(java.util.Locale.ROOT, "%.1f", blessMult),
                    String.format(java.util.Locale.ROOT, "%.1f", JmBalance.blessMultiplier(0)));
        }

        // 卡牌：门槛 / 冷却 / 各卡状态（先清冷却，避免上一轮踩 CD）
        JmCards.resetCooldowns(player);
        JmProf.setDrunkRaw(player, 0);
        boolean locked = JmCards.cast(player, 0);
        JmProf.setDrunkRaw(player, 100);
        boolean inspect = JmCards.cast(player, 0);
        boolean inspectAgain = JmCards.cast(player, 0);
        boolean blessing = JmCards.cast(player, 1);
        boolean clock = JmCards.cast(player, 2);
        boolean cupbreak = JmCards.cast(player, 3);
        boolean kissBlocked = JmCards.cast(player, 4);
        int inspectLevel = dummy == null ? 0 : DlcBuffs.level(dummy, JmBuffs.INSPECT);
        boolean fall = dummy != null && DlcBuffs.has(dummy, JmBuffs.DRUNK_FALL);
        int imprisoned = dummy == null ? 0
                : DlcEffects.debuffLevel(dummy, com.tearhpi.immortal.effect.DebuffType.IMPRISONED);
        boolean cup = DlcBuffs.has(player, JmBuffs.CUPBREAK);
        JiumoDLC.LOGGER.info("[Selftest] 卡牌 门槛拦截={} 查验={} 重复冷却拦截={} 祝福={} 钟={} 破杯={} 亲吻={}",
                !locked, inspect, !inspectAgain, blessing, clock, cupbreak, kissBlocked);
        JiumoDLC.LOGGER.info("[Selftest] 卡牌状态 查验层={}（暴伤%{}） 醉倒={} 禁锢层={} 破杯={}",
                inspectLevel, inspectLevel, fall, imprisoned, cup);
        boolean belovedIdentity = dummy != null && JmProf.isBelovedIdentity(player, dummy);
        boolean blocking = com.tearhpi.immortal.combat.BlockMechanics.isBlocking(player);
        JiumoDLC.LOGGER.info("[Selftest] 挚爱身份={}（死亡后判定用） 破杯格挡中={}", belovedIdentity, blocking);
        StringBuilder cds = new StringBuilder();
        for (String id : JmCards.ORDER) {
            cds.append(JmCards.cooldownLeft(player, id) > 0 ? "1" : "0");
        }
        JiumoDLC.LOGGER.info("[Selftest] 卡牌冷却印记={}（六位=查验/祝福/钟/破杯/亲吻/冰锥）", cds);

        // 清醒冰锥：醉酒 -30、上限 -5、免疫
        JmCards.resetCooldowns(player);
        int maxBefore = JmProf.drunkMax(player);
        JmProf.setDrunkRaw(player, 60);
        boolean ice = JmCards.cast(player, 5);
        JiumoDLC.LOGGER.info("[Selftest] 清醒冰锥 施放={} 醉酒={} 上限 {}->{} 免疫t={}",
                ice, JmProf.drunk(player), maxBefore, JmProf.drunkMax(player), JmProf.immuneTicks(player));

        // 千杯不醉：回甘
        JmProf.setDrunkRaw(player, 20);
        JmProf.setDrunkRaw(player, 0);
        JiumoDLC.LOGGER.info("[Selftest] 千杯不醉 回甘t={}（清零后应为200）", JmProf.regainTicks(player));

        // 永恒之爱：无烛火进入怀抱 → 击杀/标记救援 → 重燃烛火
        JmProf.setCandles(player, 0);
        JmProf.setDrunkRaw(player, JmProf.drunkMax(player) - 1);
        JmProf.addDrunk(player, 1);
        int guard = 0;
        while (JmProf.vomitTicks(player) > 0 && guard++ < 400) {
            JmProf.tickStates(player);
        }
        boolean embrace = JmProf.inEmbrace(player);
        JmProf.embraceSaved(player);
        com.immortaldlc.core.DlcPlayerData.setNumber(player, JmProf.K_EMBRACE, 1);
        JmProf.tickStates(player);
        JiumoDLC.LOGGER.info("[Selftest] 永恒之爱 怀抱={} 救援后烛火={}", embrace, JmProf.candleCount(player));

        // 挚爱 / 醉倒 增伤倍率（关闭暴击、清除酒杯增益、用小倍率避免伤害上限）
        if (dummy != null && dummy.m_6084_() && dummy.m_21223_() > 1000.0f) {
            DlcBuffs.remove(player, JmBuffs.DRINK_SWEET);
            DlcBuffs.remove(player, JmBuffs.DRINK_FLAME);
            DlcBuffs.remove(player, JmBuffs.DRINK_HELL);
            DlcStats.set(player, ModAttributes.IMMORTAL_ATTACK_DAMAGE.get(), "selftest_base_atk",
                    1000.0, AttributeModifier.Operation.ADDITION);
            DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_CRITICAL_CHANCE.get(), "selftest_nocrit",
                    -1000.0, AttributeModifier.Operation.ADDITION);
            JmProf.clearBeloved(player);
            double base = damageOnce(player, dummy);
            boolean marked = JmProf.markBeloved(player, dummy);
            double beloved = damageOnce(player, dummy);
            boolean isBeloved = JmProf.isBeloved(player, dummy);
            JmProf.clearBeloved(player);
            DlcBuffs.applyTicks(dummy, JmBuffs.DRUNK_FALL, 200, 1);
            DlcEffects.fragile(dummy, 10.0);
            DlcEffects.fragile(dummy, 10.0);
            boolean fallHas = DlcBuffs.has(dummy, JmBuffs.DRUNK_FALL);
            double fallSeconds = DlcBuffs.secondsLeft(dummy, JmBuffs.DRUNK_FALL);
            JiumoDLC.LOGGER.info("[Selftest] 探针 醉倒前置 has={} 秒={} hp={}",
                    fallHas, String.format(java.util.Locale.ROOT, "%.1f", fallSeconds), dummy.m_21223_());
            double fallDamage = damageOnce(player, dummy);
            DlcBuffs.remove(dummy, JmBuffs.DRUNK_FALL);
            JiumoDLC.LOGGER.info("[Selftest] 探针 挚爱前置={} 挚爱后={} 醉倒has={} 秒={}",
                    marked, isBeloved, fallHas,
                    String.format(java.util.Locale.ROOT, "%.1f", fallSeconds));
            JiumoDLC.LOGGER.info("[Selftest] 增伤 基础={} 挚爱(x1.4)={} 醉倒(脆弱)={} 比例={}/{} marked={} isBeloved={}",
                    String.format(java.util.Locale.ROOT, "%.2f", base),
                    String.format(java.util.Locale.ROOT, "%.2f", beloved),
                    String.format(java.util.Locale.ROOT, "%.2f", fallDamage),
                    String.format(java.util.Locale.ROOT, "%.2f", base > 0 ? beloved / base : 0),
                    String.format(java.util.Locale.ROOT, "%.2f", base > 0 ? fallDamage / base : 0),
                    marked, isBeloved);
            DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_CRITICAL_CHANCE.get(), "selftest_nocrit",
                    0.0, AttributeModifier.Operation.ADDITION);
            DlcStats.set(player, ModAttributes.IMMORTAL_ATTACK_DAMAGE.get(), "selftest_base_atk",
                    0.0, AttributeModifier.Operation.ADDITION);
        }
        JmProf.setDrunkRaw(player, 0);

        // 心碎：标记 → 击杀挚爱 → 应获得心碎
        if (dummy != null && dummy.m_6084_()) {
            JmProf.clearBeloved(player);
            boolean marked = JmProf.markBeloved(player, dummy);
            dummy.m_21153_(1.0f);
            com.immortaldlc.core.DlcCombat.hitAbsoluteNoCooldown(player, dummy, 10.0);
            JiumoDLC.LOGGER.info("[Selftest] 心碎触发 标记={} 击杀={} 心碎={}",
                    marked, !dummy.m_6084_(),
                    DlcBuffs.has(player, JmBuffs.HEARTBREAK));
        }
    }

    private static void purgeOtherEnemies(ServerPlayer player) {
        for (Mob mob : player.m_9236_().m_45976_(Mob.class, player.m_20191_().m_82400_(48.0))) {
            if (mob != dummy && com.tearhpi.immortal.profession.ProfessionCombat.enemy(mob)) {
                mob.m_146870_();
            }
        }
    }

    private static double damageOnce(ServerPlayer player, LivingEntity target) {
        com.immortaldlc.core.DlcCombat.setCombo(player, 0);
        float before = target.m_21223_();
        var ctx = com.immortaldlc.core.DlcCombat.skill(player, target,
                com.tearhpi.immortal.combat.DamageElement.PHYSICAL, 0.1);
        com.immortaldlc.core.DlcCombat.hitNoCooldown(ctx, "jiumo:selftest_probe");
        return Math.max(0.0, before - target.m_21223_());
    }

    private static void face(ServerPlayer player, net.minecraft.world.entity.Entity target) {
        double dx = target.m_20185_() - player.m_20185_();
        double dy = target.m_20186_() + target.m_20206_() * 0.5 - (player.m_20186_() + 1.62);
        double dz = target.m_20189_() - player.m_20189_();
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        player.m_146922_(yaw);
        player.m_146926_(pitch);
    }

    private static void spawnDummy(ServerPlayer player) {
        try {
            EnemyDefinition def = null;
            for (EnemyDefinition candidate : EnemyRegistry.all()) {
                if (candidate.rank() == EnemyRank.NORMAL && candidate.id() > 0) {
                    def = candidate;
                    break;
                }
            }
            if (def == null) {
                return;
            }
            net.minecraft.world.phys.Vec3 pos = new net.minecraft.world.phys.Vec3(
                    player.m_20185_() + 2.0, player.m_20186_(), player.m_20189_());
            Mob mob = EnemyRegistry.spawn(player.m_284548_(), def.id(), pos);
            if (mob == null) {
                return;
            }
            DlcStats.set(mob, ModAttributes.IMMORTAL_MAX_HEALTH.get(), "selftest_hp",
                    1000000.0, AttributeModifier.Operation.ADDITION);
            mob.m_21153_(mob.m_21233_());
            dummy = mob;
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Selftest] 召敌失败", t);
        }
    }
}
