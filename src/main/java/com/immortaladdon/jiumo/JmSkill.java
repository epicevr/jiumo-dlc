package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcSkill;
import com.immortaldlc.core.DlcBuffs;
import com.immortaldlc.core.DlcCombat;
import com.immortaldlc.core.DlcEffects;
import com.immortaldlc.core.DlcPlayerData;
import com.tearhpi.immortal.attribute.ModAttributes;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerPlayer;

/** 主动「亡者干杯」：随机饮下一杯，超醉时三杯全饮。 */
public final class JmSkill implements DlcSkill {

    public static final String K_SWEET_RATE = "jiumo.sweet.rate";
    public static final String K_FLAME_RATE = "jiumo.flame.rate";
    public static final String K_FLAME_BURN = "jiumo.flame.burn";
    public static final String K_HELL_RATE = "jiumo.hell.rate";

    @Override
    public String title() {
        return "亡者干杯";
    }

    @Override
    public String icon() {
        return "jiumo_skill";
    }

    @Override
    public int cooldownTicks(int level) {
        return (int) Math.round(JmBalance.SKILL_CD_SECONDS * 20.0);
    }

    @Override
    public int manaCost(int level) {
        return JmBalance.SKILL_MANA;
    }

    @Override
    public int manaCost(ServerPlayer player, int level) {
        int cost = JmBalance.SKILL_MANA;
        if (JmTalents.has(player, JmTalents.DEMON_HORN)) {
            cost = (int) Math.ceil(cost * 0.85);
        }
        return cost;
    }

    @Override
    public String description(int level, int battles) {
        double scale = JmBalance.drinkScale(level);
        return "瞬发，从三杯酒中随机饮下一杯（持续 12s）：\n"
                + "【甜露】醉酒 +1，回复 30% 最大生命，受到伤害 -" + pct(JmBalance.SWEET_DR_BASE * scale) + "。\n"
                + "【烈焰酒】醉酒 +9，攻击力 +" + pct(JmBalance.FLAME_ATK_BASE * scale)
                + "，攻击附带每秒攻击力 ×" + String.format(Locale.ROOT, "%.2f", JmBalance.FLAME_BURN_RATE) + " 的灼烧（5s）。\n"
                + "【地狱生命之水】醉酒 +15，刷新全部酒诡卡冷却，攻击 100% 溅射 5 格。\n"
                + "「超醉」期间施放改为三杯全饮，三种效果全拿。";
    }

    @Override
    public String upgradeDescription() {
        return "每级：酒杯增益强度 +4%；醉酒度上限 +2；呕吐之吻真伤系数 +1.5。";
    }

    @Override
    public boolean cast(ServerPlayer player, int level) {
        if (!JmProf.is(player) || !JmOrderGuard.eventsEnabled()) {
            return false;
        }
        // 蹲下按职业主动键：不施放技能，改为烙印挚爱（返回 false，不扣蓝、不进冷却）
        if (player.m_6144_() || player.m_6047_()) {
            net.minecraft.world.entity.LivingEntity target =
                    JmCards.target(player, JmBalance.MARK_RANGE, 0.70);
            if (target != null) {
                JmProf.markBeloved(player, target);
            } else {
                JmProf.message(player, "§7视线内没有可以烙印的目标。");
            }
            return false;
        }
        boolean superDrunk = JmProf.superDrunk(player);
        boolean sweet = false;
        boolean flame = false;
        boolean hell = false;
        if (superDrunk) {
            sweet = true;
            flame = true;
            hell = true;
        } else {
            int pick = ThreadLocalRandom.current().nextInt(3);
            sweet = pick == 0;
            flame = pick == 1;
            hell = pick == 2;
        }
        if (sweet) {
            drinkSweet(player, level);
        }
        if (flame) {
            drinkFlame(player, level);
        }
        if (hell) {
            drinkHell(player, level);
        }
        JmProf.consumeBless(player);
        JmNetwork.sync(player);
        return true;
    }

    private static void drinkSweet(ServerPlayer player, int level) {
        double scale = scale(player, level);
        int gain = (int) Math.round(JmBalance.GAIN_HIT * scale);
        JmProf.addDrunk(player, Math.max(1, gain));
        DlcEffects.heal(player, player.m_21233_() * JmBalance.SWEET_DR_HEAL);
        DlcBuffs.applyTicks(player, JmBuffs.DRINK_SWEET, JmBalance.DRINK_TICKS, 1);
        DlcPlayerData.setNumber(player, K_SWEET_RATE, (int) Math.round(JmBalance.SWEET_DR_BASE * scale * 1000));
        JmProf.message(player, "§d甜露：回复生命，" + pct(JmBalance.SWEET_DR_BASE * scale) + " 减伤。");
    }

    private static void drinkFlame(ServerPlayer player, int level) {
        double scale = scale(player, level);
        JmProf.addDrunk(player, Math.max(1, (int) Math.round(9 * scale)));
        DlcBuffs.applyTicks(player, JmBuffs.DRINK_FLAME, JmBalance.DRINK_TICKS, 1);
        DlcPlayerData.setNumber(player, K_FLAME_RATE, (int) Math.round(JmBalance.FLAME_ATK_BASE * scale * 1000));
        DlcPlayerData.setNumber(player, K_FLAME_BURN, (int) Math.round(JmBalance.FLAME_BURN_RATE * scale * 1000));
        JmProf.message(player, "§6烈焰酒：攻击力 +" + pct(JmBalance.FLAME_ATK_BASE * scale) + "，攻击附带灼烧。");
    }

    private static void drinkHell(ServerPlayer player, int level) {
        double scale = scale(player, level);
        JmProf.addDrunk(player, Math.max(1, (int) Math.round(15 * scale)));
        JmCards.resetCooldowns(player);
        DlcBuffs.applyTicks(player, JmBuffs.DRINK_HELL, JmBalance.DRINK_TICKS, 1);
        DlcPlayerData.setNumber(player, K_HELL_RATE, (int) Math.round(JmBalance.HELL_SPLASH_RATE * scale * 1000));
        JmProf.message(player, "§4地狱生命之水：酒诡卡冷却刷新，攻击 100%×" + pct(scale) + " 溅射 5 格。");
    }

    /** 酒杯强度：等级成长 × 恶魔的祝福倍率（取一次后消耗）。 */
    static double scale(ServerPlayer player, int level) {
        double bless = JmProf.blessMultiplier(player);
        double base = JmBalance.drinkScale(level);
        return bless > 0.0 ? base * bless : base;
    }

    /** 读当前酒杯倍率（千分比）。 */
    public static double sweetRate(ServerPlayer player) {
        return DlcPlayerData.number(player, K_SWEET_RATE) / 1000.0;
    }

    public static double flameRate(ServerPlayer player) {
        return DlcPlayerData.number(player, K_FLAME_RATE) / 1000.0;
    }

    public static double flameBurnRate(ServerPlayer player) {
        int value = DlcPlayerData.number(player, K_FLAME_BURN);
        return value > 0 ? value / 1000.0 : JmBalance.FLAME_BURN_RATE;
    }

    public static double hellRate(ServerPlayer player) {
        int value = DlcPlayerData.number(player, K_HELL_RATE);
        return value > 0 ? value / 1000.0 : JmBalance.HELL_SPLASH_RATE;
    }

    static double criticalDamage(ServerPlayer player) {
        try {
            return Math.max(1.0, player.m_21133_(
                    ModAttributes.IMMORTAL_PLAYER_CRITICAL_DAMAGE.get()));
        } catch (Throwable t) {
            return 1.5;
        }
    }

    private static String pct(double ratio) {
        return String.format(Locale.ROOT, "%.0f%%", ratio * 100.0);
    }

    /** 攻击力数值（供酒诡卡/溅射使用）。 */
    static double attack(ServerPlayer player) {
        return DlcCombat.attack(player);
    }
}
