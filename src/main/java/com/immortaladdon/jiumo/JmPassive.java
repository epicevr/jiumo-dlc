package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcRegistrar;
import com.immortaldlc.core.DlcBuffs;
import com.immortaldlc.core.DlcCombat;
import com.immortaldlc.core.DlcEffects;
import com.immortaldlc.core.DlcPlayerData;
import com.tearhpi.immortal.combat.DamageContext;
import com.tearhpi.immortal.combat.DamageElement;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** 醉魔被动与天赋触发：伤害加成、醉酒获取/衰减、心碎真伤、溅射、控卡连锁。 */
public final class JmPassive {

    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final Map<UUID, double[]> LAST_SKILL = new ConcurrentHashMap<>();

    private JmPassive() {
    }

    static boolean inInternal() {
        return DEPTH.get() > 0;
    }

    static void runInternal(Runnable action) {
        int prev = DEPTH.get();
        DEPTH.set(prev + 1);
        try {
            action.run();
        } finally {
            if (prev == 0) {
                DEPTH.remove();
            } else {
                DEPTH.set(prev);
            }
        }
    }

    public static void attach(DlcRegistrar r) {
        r.onEntityDamagedPre((entity, ctx) -> {
            if (JmOrderGuard.eventsEnabled()) {
                damagePre(entity, ctx);
            }
        });
        r.onEntityDamaged((entity, ctx, amount) -> {
            if (JmOrderGuard.eventsEnabled()) {
                damagePost(entity, ctx, amount);
            }
        });
        r.onCritical((player, target, ctx) -> {
            if (JmOrderGuard.eventsEnabled()) {
                critical(player, target, ctx);
            }
        });
        r.onKill((player, target) -> {
            if (JmOrderGuard.eventsEnabled()) {
                kill(player, target);
            }
        });
    }

    // ------------------------------------------------------------ 伤害前

    private static void damagePre(LivingEntity entity, DamageContext ctx) {
        try {
            if (inInternal() || ctx == null) {
                return;
            }
            if (entity instanceof ServerPlayer player && JmProf.is(player)) {
                int drunk = JmProf.drunk(player);
                if (drunk > JmBalance.DRUNK_SOFT_CAP) {
                    ctx.multiplyFinalDamage("jiumo:drunk_taken",
                            1.0 + (drunk - JmBalance.DRUNK_SOFT_CAP) * JmBalance.TAKEN_PER_POINT_OVER_CAP);
                }
                if (ctx.getAttacker() != null && JmProf.isBeloved(player, ctx.getAttacker())) {
                    ctx.multiplyFinalDamage("jiumo:beloved_in", JmBalance.BELOVED_INCOMING);
                }
                return;
            }
            if (!(ctx.getAttacker() instanceof ServerPlayer player) || !JmProf.is(player)) {
                return;
            }
            LivingEntity target = entity;
            if (JmProf.isBeloved(player, target)) {
                ctx.multiplyFinalDamage("jiumo:beloved_out", JmBalance.BELOVED_OUTGOING);
            }
            // 「醉倒」的受伤加成由 12 层核心「脆弱」承载（约 ×1.96），此处不再重复叠乘
            if (JmTalents.has(player, JmTalents.EXECUTIONER)
                    && target.m_21223_() < target.m_21233_() * JmBalance.EXECUTIONER_HP) {
                ctx.multiplyFinalDamage("jiumo:executioner", 1.0 + JmBalance.EXECUTIONER_DMG);
            }
            if (JmTalents.has(player, JmTalents.VALOR)) {
                int combo = Math.min(DlcCombat.combo(player), JmBalance.VALOR_MAX_STACKS);
                if (combo > 0) {
                    ctx.multiplyFinalDamage("jiumo:valor", 1.0 + combo * JmBalance.VALOR_PER_COMBO);
                }
            }
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] damagePre 异常", t);
        }
    }

    // ------------------------------------------------------------ 伤害后

    private static void damagePost(LivingEntity entity, DamageContext ctx, double amount) {
        try {
            if (inInternal() || amount <= 0.0 || ctx == null) {
                return;
            }
            if (entity instanceof ServerPlayer player && JmProf.is(player)) {
                JmProf.markCombat(player);
                JmProf.addDrunk(player, JmBalance.GAIN_HURT);
                if (JmBuffs.CUPBREAK != null && DlcBuffs.has(player, JmBuffs.CUPBREAK)) {
                    // 本体格挡判定在无武器/服务端强制起手时不稳定：3 秒窗口内首次被击中即视为格挡成功
                    net.minecraft.world.entity.Entity attacker = ctx.getAttacker();
                    if (attacker instanceof LivingEntity living) {
                        double base = Math.max(amount, ctx.getRequestedDamage());
                        double reflect = base * JmBalance.cupbreakReflect(
                                JmProf.upgraded(player), JmProf.level(player));
                        runInternal(() -> DlcCombat.hitAbsoluteNoCooldown(player, living, reflect));
                        if (living instanceof Mob mob && JmBuffs.SHATTER != null) {
                            DlcBuffs.applyTicks(mob, JmBuffs.SHATTER, JmBalance.SHATTER_SECONDS * 20, 1);
                        }
                        DlcBuffs.remove(player, JmBuffs.CUPBREAK);
                        JmProf.message(player, "§b破杯碎局：反弹 "
                                + String.format(java.util.Locale.ROOT, "%.0f", reflect) + " 点伤害。");
                    }
                }
                return;
            }
            if (!(ctx.getAttacker() instanceof ServerPlayer player) || !JmProf.is(player)) {
                return;
            }
            JmProf.markCombat(player);
            JmProf.addDrunk(player, JmBalance.GAIN_HIT);
            if (!(entity instanceof Mob mob) || !com.tearhpi.immortal.profession.ProfessionCombat.enemy(mob)) {
                return;
            }
            boolean melee = ctx.isMelee();
            if (!melee) {
                double[] stamp = LAST_SKILL.get(player.m_20148_());
                if (stamp == null || stamp[1] != player.m_9236_().m_46467_()) {
                    LAST_SKILL.put(player.m_20148_(), new double[]{amount, player.m_9236_().m_46467_()});
                }
            }
            if (melee && JmBuffs.HEARTBREAK != null && DlcBuffs.has(player, JmBuffs.HEARTBREAK)) {
                double trueDamage = mob.m_21233_() * JmBalance.HEARTBREAK_TRUE_RATIO;
                // 近战命中时目标仍在无敌帧内，普通真实伤害会被吞掉；用无视无敌帧的绝对真伤
                runInternal(() -> DlcCombat.hitAbsoluteNoCooldown(player, mob, trueDamage));
            }
            if (melee && JmBuffs.DRINK_FLAME != null && DlcBuffs.has(player, JmBuffs.DRINK_FLAME)) {
                DlcEffects.burn(mob, JmProf.attackOf(player) * JmSkill.flameBurnRate(player));
            }
            if (melee && JmBuffs.DRINK_HELL != null && DlcBuffs.has(player, JmBuffs.DRINK_HELL)) {
                splash(player, mob);
            }
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] damagePost 异常", t);
        }
    }

    private static void splash(ServerPlayer player, LivingEntity center) {
        runInternal(() -> {
            for (Mob other : player.m_9236_().m_45976_(Mob.class,
                    center.m_20191_().m_82400_(JmBalance.HELL_SPLASH_RADIUS))) {
                if (other == center || !other.m_6084_()
                        || !com.tearhpi.immortal.profession.ProfessionCombat.enemy(other)) {
                    continue;
                }
                DlcCombat.hitPlain(player, other, DamageElement.FIRE, JmSkill.hellRate(player),
                        "jiumo:hell_splash");
            }
        });
    }

    // ------------------------------------------------------------ 暴击

    private static void critical(ServerPlayer player, LivingEntity target, DamageContext ctx) {
        try {
            if (inInternal() || !JmProf.is(player) || target == null) {
                return;
            }
            if (JmBuffs.INSPECT != null && DlcBuffs.has(target, JmBuffs.INSPECT)) {
                int percent = DlcBuffs.level(target, JmBuffs.INSPECT);
                if (percent > 0) {
                    ctx.multiplyFinalDamage("jiumo:inspect_crit", 1.0 + percent / 100.0);
                }
            }
            if (JmTalents.has(player, JmTalents.DEMON_FAVOR) && hasDebuff(target)) {
                ctx.multiplyFinalDamage("jiumo:demon_favor", 1.0 + JmBalance.DEMON_FAVOR_CRIT);
            }
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] critical 异常", t);
        }
    }

    private static boolean hasDebuff(LivingEntity target) {
        try {
            return !DlcBuffs.active(target).isEmpty();
        } catch (Throwable t) {
            return false;
        }
    }

    // ------------------------------------------------------------ 击杀

    private static void kill(ServerPlayer player, LivingEntity target) {
        try {
            if (!JmProf.is(player)) {
                return;
            }
            JmProf.addDrunk(player, -JmBalance.LOSS_KILL);
            if (JmProf.isBelovedIdentity(player, target)) {
                JmProf.killBeloved(player);
                JmProf.embraceSaved(player);
            }
            if (JmProf.isBoss(target)) {
                JmProf.embraceSaved(player);
            }
            if (JmTalents.has(player, JmTalents.DEMON_HORN)) {
                DlcEffects.addMana(player, (int) Math.ceil(
                        DlcEffects.maxMana(player) * JmBalance.DEMON_HORN_MANA_RATIO / 100.0));
            }
            if (JmTalents.has(player, JmTalents.EXECUTIONER)) {
                DlcEffects.heal(player, player.m_21233_() * JmBalance.EXECUTIONER_HEAL);
            }
            if (JmTalents.has(player, JmTalents.CHAIN_DETONATE)) {
                chain(player, target, 0);
            }
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] kill 异常", t);
        }
    }

    private static void chain(ServerPlayer player, LivingEntity dead, int depth) {
        if (depth > JmBalance.CHAIN_DEPTH) {
            return;
        }
        double[] stamp = LAST_SKILL.get(player.m_20148_());
        if (stamp == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if (now - (long) stamp[1] > 20L) {
            return;
        }
        double damage = stamp[0] * JmBalance.CHAIN_RATE;
        runInternal(() -> {
            for (Mob other : player.m_9236_().m_45976_(Mob.class,
                    dead.m_20191_().m_82400_(JmBalance.CHAIN_RADIUS))) {
                if (other == dead || !other.m_6084_()
                        || !com.tearhpi.immortal.profession.ProfessionCombat.enemy(other)) {
                    continue;
                }
                DlcCombat.hitFlatTrue(player, other, damage, "jiumo:chain");
            }
        });
    }

    static void clearRuntime(ServerPlayer player) {
        if (player != null) {
            LAST_SKILL.remove(player.m_20148_());
        }
    }

    static void clearAll() {
        LAST_SKILL.clear();
    }
}
