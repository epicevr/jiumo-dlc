package com.immortaladdon.jiumo;

import com.immortaldlc.core.DlcBuffs;
import com.immortaldlc.core.DlcCombat;
import com.immortaldlc.core.DlcEffects;
import com.immortaldlc.core.DlcPlayerData;
import com.tearhpi.immortal.effect.PlayerDebuffs;
import com.tearhpi.immortal.profession.ProfessionCombat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** 六张酒诡卡：查验 / 恶魔的祝福 / 错乱之钟 / 破杯碎局 / 呕吐之吻 / 清醒冰锥。 */
public final class JmCards {

    public static final String INSPECT = "inspect";
    public static final String BLESSING = "blessing";
    public static final String CLOCK = "clock";
    public static final String CUPBREAK = "cupbreak";
    public static final String KISS = "kiss";
    public static final String ICEPICK = "icepick";

    public static final String[] ORDER = {INSPECT, BLESSING, CLOCK, CUPBREAK, KISS, ICEPICK};
    public static final String[] TITLES = {"查验", "恶魔的祝福", "错乱之钟", "破杯碎局", "呕吐之吻", "清醒冰锥"};

    private JmCards() {
    }

    public static String id(int index) {
        return index >= 0 && index < ORDER.length ? ORDER[index] : null;
    }

    public static int cooldownTicks(String id) {
        return switch (id) {
            case INSPECT -> JmBalance.INSPECT_CD_TICKS;
            case BLESSING -> JmBalance.BLESS_CD_TICKS;
            case CLOCK -> JmBalance.CLOCK_CD_TICKS;
            case CUPBREAK -> JmBalance.CUPBREAK_CD_TICKS;
            case KISS -> JmBalance.KISS_CD_TICKS;
            case ICEPICK -> JmBalance.ICE_CD_TICKS;
            default -> 0;
        };
    }

    public static int threshold(ServerPlayer player, String id) {
        return switch (id) {
            case INSPECT -> JmBalance.INSPECT_REQ;
            case BLESSING -> JmBalance.BLESS_REQ;
            case CLOCK -> JmBalance.CLOCK_REQ;
            case CUPBREAK -> JmBalance.CUPBREAK_REQ;
            case KISS -> JmProf.upgraded(player) ? JmBalance.KISS_REQ_UPGRADED : JmBalance.KISS_REQ;
            default -> JmBalance.ICE_REQ;
        };
    }

    public static int cooldownLeft(ServerPlayer player, String id) {
        if (JmProf.superDrunk(player)) {
            return 0;
        }
        long now = player.m_9236_().m_46467_();
        long last = DlcPlayerData.stamp(player, "jiumo.cd." + id);
        if (last <= 0L) {
            return 0;
        }
        long left = cooldownTicks(id) - (now - last);
        return (int) Math.max(0L, left);
    }

    public static void resetCooldowns(ServerPlayer player) {
        for (String id : ORDER) {
            DlcPlayerData.setStamp(player, "jiumo.cd." + id, 0L);
        }
    }

    public static boolean cast(ServerPlayer player, int index) {
        String id = id(index);
        if (id == null || !JmProf.is(player)) {
            return false;
        }
        if (!JmOrderGuard.eventsEnabled()) {
            return false;
        }
        int need = threshold(player, id);
        if (JmProf.drunk(player) < need) {
            JmProf.message(player, "§7醉酒度不足 " + need + "，无法使用「" + TITLES[index] + "」。");
            return false;
        }
        if (cooldownLeft(player, id) > 0) {
            JmProf.message(player, "§7「" + TITLES[index] + "」冷却中。");
            return false;
        }
        boolean ok = switch (id) {
            case INSPECT -> inspect(player);
            case BLESSING -> blessing(player);
            case CLOCK -> clock(player);
            case CUPBREAK -> cupbreak(player);
            case KISS -> kiss(player);
            case ICEPICK -> icepick(player);
            default -> false;
        };
        if (ok && !JmProf.superDrunk(player)) {
            DlcPlayerData.setStamp(player, "jiumo.cd." + id, player.m_9236_().m_46467_());
        }
        JmNetwork.sync(player);
        return ok;
    }

    // ------------------------------------------------------------ 查验

    private static boolean inspect(ServerPlayer player) {
        int level = JmProf.level(player);
        double crit = JmBalance.inspectCrit(JmProf.upgraded(player), level);
        LivingEntity target = target(player, JmBalance.MARK_RANGE, 0.70);
        for (Mob mob : player.m_9236_().m_45976_(Mob.class,
                player.m_20191_().m_82400_(JmBalance.INSPECT_RADIUS))) {
            if (ProfessionCombat.enemy(mob)) {
                JmFx.glowing(mob, JmBalance.INSPECT_SECONDS);
            }
        }
        if (target != null) {
            DlcBuffs.applyTicks(target, JmBuffs.INSPECT, JmBalance.INSPECT_SECONDS * 20,
                    (int) Math.round(crit * 100.0));
            JmProf.message(player, "§e查验：目标暴露，" + pct(crit) + " 额外暴击伤害（15s）。");
        } else {
            JmProf.message(player, "§e查验：房间内敌人已高亮 15 秒。");
        }
        return true;
    }

    // ------------------------------------------------------------ 恶魔的祝福

    private static boolean blessing(ServerPlayer player) {
        LivingEntity target = target(player, 8.0, 0.70);
        if (target instanceof Mob mob && ProfessionCombat.enemy(mob)) {
            int seconds = JmProf.isBoss(mob) ? JmBalance.FALL_SECONDS_BOSS : JmBalance.FALL_SECONDS;
            DlcBuffs.applyTicks(mob, JmBuffs.DRUNK_FALL, seconds * 20, 1);
            JmProf.message(player, "§5恶魔的祝福：目标醉倒 " + seconds + " 秒，自身持续挂 2 层脆弱。");
            return true;
        }
        double multiplier = JmBalance.blessMultiplier(JmProf.level(player));
        JmProf.setBless(player, multiplier);
        JmProf.message(player, "§5恶魔的祝福：下一杯酒的醉酒度与增益 ×"
                + String.format(java.util.Locale.ROOT, "%.1f", multiplier) + "。");
        return true;
    }

    // ------------------------------------------------------------ 错乱之钟

    private static boolean clock(ServerPlayer player) {
        int seconds = JmBalance.clockSeconds(JmProf.upgraded(player));
        int count = 0;
        for (Mob mob : player.m_9236_().m_45976_(Mob.class,
                player.m_20191_().m_82400_(JmBalance.CLOCK_RADIUS))) {
            if (ProfessionCombat.enemy(mob) && !JmProf.isBoss(mob)) {
                DlcEffects.imprison(mob, seconds);
                count++;
            }
        }
        JmProf.message(player, "§9错乱之钟：锁定 " + count + " 个普通敌人 " + seconds + " 秒。");
        return count > 0;
    }

    // ------------------------------------------------------------ 破杯碎局

    private static boolean cupbreak(ServerPlayer player) {
        PlayerDebuffs.clear(player);
        DlcBuffs.applyTicks(player, JmBuffs.CUPBREAK, JmBalance.CUPBREAK_SECONDS * 20, 1);
        // 进入格挡窗口（服务器侧强制起手），保证 3 秒内真的有格挡判定
        try {
            com.tearhpi.immortal.combat.BlockMechanics.tryStart(player);
        } catch (Throwable ignored) {
        }
        JmProf.message(player, "§b破杯碎局：清除负面，3 秒格挡窗口开启，格挡成功反弹伤害。");
        return true;
    }

    // ------------------------------------------------------------ 呕吐之吻

    private static boolean kiss(ServerPlayer player) {
        LivingEntity target = target(player, 8.0, 0.70);
        if (target == null) {
            JmProf.message(player, "§7呕吐之吻需要一个目标。");
            return false;
        }
        int drunk = JmProf.drunk(player);
        if (drunk <= 0) {
            JmProf.message(player, "§7你没有醉酒度可以灌进去。");
            return false;
        }
        double coef = JmBalance.kissCoef(JmProf.level(player));
        double crit = JmSkill.criticalDamage(player);
        double per = drunk * coef * crit;
        boolean wrath = JmTalents.has(player, JmTalents.GODDESS_WRATH) && JmProf.superDrunk(player);
        int hits = wrath ? 3 : 1;
        double hpBefore = target.m_21223_();
        double maxHp = target.m_21233_();
        JmProf.setDrunkRaw(player, 0);
        for (int i = 0; i < hits; i++) {
            if (!target.m_6084_()) {
                break;
            }
            DlcCombat.hitAbsolute(player, target, per);
        }
        boolean killed = !target.m_6084_();
        double dealt = Math.max(0.0, hpBefore - Math.max(0.0, target.m_21223_()));
        if (killed && dealt >= maxHp * JmBalance.KISS_OVERFLOW_RATIO) {
            com.tearhpi.immortal.coin.CoinService.add(player.m_20194_(), JmBalance.KISS_GOLD);
            JmProf.addDrunk(player, JmBalance.KISS_REFUND);
            JmProf.message(player, "§4超醉斩杀！+ " + JmBalance.KISS_GOLD + " 金币，返还 "
                    + JmBalance.KISS_REFUND + " 醉酒度。");
        } else {
            JmProf.message(player, "§4呕吐之吻：灌入 " + drunk + " 点醉酒度（"
                    + (wrath ? "三段" : "单段") + "）。");
        }
        return true;
    }

    // ------------------------------------------------------------ 清醒冰锥

    private static boolean icepick(ServerPlayer player) {
        JmProf.addDrunk(player, -JmBalance.ICE_DRUNK);
        JmProf.addIcepickPenalty(player, JmBalance.ICE_MAX_PENALTY);
        JmProf.setDrunkRaw(player, JmProf.drunk(player));
        JmProf.setImmune(player, JmBalance.ICE_IMMUNE_SECONDS * 20);
        PlayerDebuffs.clear(player);
        JmProf.message(player, "§b清醒冰锥：醉酒 -" + JmBalance.ICE_DRUNK
                + "，本局醉酒上限 -" + JmBalance.ICE_MAX_PENALTY + "（永久），6 秒免疫负面。");
        return true;
    }

    // ------------------------------------------------------------ 工具

    /** 视线内最近的可攻击目标。 */
    public static LivingEntity target(ServerPlayer player, double range, double minDot) {
        Vec3 eye = player.m_20182_().m_82520_(0.0, 1.62, 0.0);
        Vec3 look = player.m_20252_(1.0f).m_82541_();
        LivingEntity best = null;
        double bestDot = minDot;
        double bestDist = Double.MAX_VALUE;
        LivingEntity nearest = null;
        for (Mob mob : player.m_9236_().m_45976_(Mob.class, player.m_20191_().m_82400_(range))) {
            if (!mob.m_6084_() || !ProfessionCombat.enemy(mob)) {
                continue;
            }
            Vec3 to = mob.m_20182_().m_82520_(0.0, mob.m_20206_() * 0.5, 0.0).m_82546_(eye);
            double dist = to.m_82553_();
            if (dist > range) {
                continue;
            }
            if (dist < bestDist) {
                bestDist = dist;
                nearest = mob;
            }
            double dot = to.m_82541_().m_82526_(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = mob;
            }
        }
        // 没有正对目标时退化为最近敌人，避免瞬发卡因为视角擦边而空放
        return best != null ? best : nearest;
    }

    private static String pct(double ratio) {
        return String.format(java.util.Locale.ROOT, "%.0f%%", ratio * 100.0);
    }
}
