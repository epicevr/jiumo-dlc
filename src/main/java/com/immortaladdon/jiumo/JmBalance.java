package com.immortaladdon.jiumo;

/** 「酒诡」集中数值表：醉酒度、烛火、吐魂/超醉、挚爱烙印、六张酒诡卡与十天赋。 */
public final class JmBalance {

    private JmBalance() {
    }

    // ---- 醉酒度 ----
    public static final int DRUNK_MAX_BASE = 100;
    public static final int DRUNK_MAX_UPGRADED = 150;
    public static final int DRUNK_MAX_PER_LEVEL = 2;          // 每战斗等级 +2
    public static final int DRUNK_MAX_THOUSAND = 30;          // 千杯不醉 +30
    public static final int DRUNK_SOFT_CAP = 50;              // ≥50 开始受伤加成
    public static final double ATK_PER_POINT_BASE = 0.02;     // 每点 +2% 攻击
    public static final double ATK_PER_POINT_UPGRADED = 0.025;
    public static final double CRITDMG_PER_POINT_BASE = 0.01; // 每点 +1% 暴伤
    public static final double CRITDMG_PER_POINT_UPGRADED = 0.012;
    public static final double HASTE_PER_POINT_UPGRADED = 0.012; // 升级后每点 +1.2% 急速（攻速）
    public static final double TAKEN_PER_POINT_OVER_CAP = 0.005; // 超过 50 每点受伤 +0.5%
    public static final int GAIN_HIT = 1;
    public static final int GAIN_HURT = 2;
    public static final int LOSS_KILL = 3;
    public static final int DECAY_PER_STEP = 2;
    public static final int DECAY_INTERVAL_TICKS = 100;       // 脱战每 5s -2

    // ---- 烛火与吐魂 ----
    public static final int CANDLES_BASE = 1;
    public static final int CANDLES_UPGRADED = 2;
    public static final int VOMIT_TICKS_BASE = 160;           // 8s
    public static final int VOMIT_TICKS_UPGRADED = 240;       // 12s
    public static final double CANDLE_HEAL = 0.30;
    public static final int CANDLE_INVULN_TICKS = 60;         // 3s
    public static final double SHOCKWAVE_BASE = 8.0;          // 已损失生命 ×8
    public static final double SHOCKWAVE_PER_LEVEL = 0.5;
    public static final double SHOCKWAVE_RADIUS = 8.0;
    public static final int SUPER_TICKS = 160;                // 8s
    public static final double SUPER_DAMAGE_BONUS = 0.50;     // 伤害 ×1.5

    // ---- 挚爱烙印与心碎 ----
    public static final double BELOVED_OUTGOING = 1.40;       // 你对挚爱 +40%
    public static final double BELOVED_INCOMING = 1.20;       // 挚爱对你 +20%
    public static final int HEARTBREAK_TICKS = 160;           // 8s
    public static final double HEARTBREAK_TRUE_RATIO = 0.02;  // 攻击附带 2% 最大生命真伤
    public static final double MARK_RANGE = 16.0;
    public static final int MARK_GLOW_SECONDS = 60;

    // ---- 主动：亡者干杯 ----
    public static final double SKILL_CD_SECONDS = 25.0;
    public static final int SKILL_MANA = 60;
    public static final int DRINK_TICKS = 240;                // 12s
    public static final double DRINK_GROWTH_PER_LEVEL = 0.04; // 每级酒杯强度 +4%
    public static final double SWEET_DR_HEAL = 0.30;
    public static final double SWEET_DR_BASE = 0.15;
    public static final double FLAME_ATK_BASE = 0.80;
    public static final double FLAME_BURN_RATE = 0.60;        // 每秒攻击力×0.6，持续 5s
    public static final double HELL_SPLASH_RATE = 1.00;       // 攻击 100% 溅射 5 格
    public static final double HELL_SPLASH_RADIUS = 5.0;

    // ---- 酒诡卡 ----
    public static final int INSPECT_REQ = 25;
    public static final int INSPECT_CD_TICKS = 160;           // 8s
    public static final int INSPECT_SECONDS = 15;
    public static final double INSPECT_CRIT_BASE = 0.35;
    public static final double INSPECT_CRIT_UP = 0.80;
    public static final double INSPECT_CRIT_PER_LEVEL = 0.045;
    public static final double INSPECT_RADIUS = 32.0;

    public static final int BLESS_REQ = 25;
    public static final int BLESS_CD_TICKS = 300;             // 15s
    public static final double BLESS_MULT_BASE = 2.0;
    public static final double BLESS_MULT_MAX = 5.0;
    public static final double BLESS_MULT_PER_LEVEL = 0.3;
    public static final int FALL_SECONDS = 6;
    public static final int FALL_SECONDS_BOSS = 3;

    public static final int CLOCK_REQ = 50;
    public static final int CLOCK_CD_TICKS = 400;             // 20s
    public static final int CLOCK_SECONDS_BASE = 6;
    public static final int CLOCK_SECONDS_UP = 12;
    public static final double CLOCK_RADIUS = 8.0;

    public static final int CUPBREAK_REQ = 50;
    public static final int CUPBREAK_CD_TICKS = 360;          // 18s
    public static final int CUPBREAK_SECONDS = 3;
    public static final double CUPBREAK_REFLECT_BASE = 4.0;   // 400%
    public static final double CUPBREAK_REFLECT_UP = 10.0;    // 1000%
    public static final double CUPBREAK_REFLECT_PER_LEVEL = 0.6;
    public static final double SHATTER_PROTECTION = -0.50;    // 减伤 -50%（即受伤 +50%）
    public static final int SHATTER_SECONDS = 8;

    public static final int KISS_REQ = 75;
    public static final int KISS_REQ_UPGRADED = 60;
    public static final int KISS_CD_TICKS = 900;              // 45s
    public static final double KISS_COEF_BASE = 45.0;
    public static final double KISS_COEF_PER_LEVEL = 1.5;
    public static final double KISS_COEF_MAX = 90.0;
    public static final double KISS_OVERFLOW_RATIO = 0.50;
    public static final int KISS_GOLD = 50;
    public static final int KISS_REFUND = 30;

    public static final int ICE_REQ = 0;
    public static final int ICE_CD_TICKS = 600;               // 30s
    public static final int ICE_DRUNK = 30;
    public static final int ICE_MAX_PENALTY = 5;
    public static final int ICE_IMMUNE_SECONDS = 6;

    // ---- 天赋 ----
    public static final int ETERNAL_EMBRACE_TICKS = 300;      // 15s
    public static final int EMBRACE_LOCK_DRUNK = 99;
    public static final double VALOR_PER_COMBO = 0.04;
    public static final int VALOR_MAX_STACKS = 15;
    public static final double LAST_STAND_HP = 0.35;
    public static final double LAST_STAND_DR = 0.18;
    public static final double LAST_STAND_HEAL = 0.15;
    public static final double DEMON_FAVOR_CRIT = 0.80;
    public static final long DEMON_HORN_MANA_RATIO = 5L;
    public static final double EXECUTIONER_HP = 0.30;
    public static final double EXECUTIONER_DMG = 0.20;
    public static final double EXECUTIONER_HEAL = 0.03;
    public static final double CHAIN_RADIUS = 4.0;
    public static final double CHAIN_RATE = 2.00;
    public static final int CHAIN_DEPTH = 3;

    /** 醉酒度上限（升级 150 + 每级 2 + 千杯不醉 30 - 清醒冰锥惩罚）。 */
    public static int drunkMax(boolean upgraded, int level, boolean thousandCups, int icePenalty) {
        int max = upgraded ? DRUNK_MAX_UPGRADED : DRUNK_MAX_BASE;
        max += Math.max(0, level) * DRUNK_MAX_PER_LEVEL;
        if (thousandCups) {
            max += DRUNK_MAX_THOUSAND;
        }
        return Math.max(10, max - Math.max(0, icePenalty));
    }

    public static int vomitTicks(boolean upgraded, boolean thousandCups) {
        return upgraded || thousandCups ? VOMIT_TICKS_UPGRADED : VOMIT_TICKS_BASE;
    }

    public static int candleMax(boolean upgraded) {
        return upgraded ? CANDLES_UPGRADED : CANDLES_BASE;
    }

    /** 酒杯强度倍率：1 + 4%/级。 */
    public static double drinkScale(int level) {
        return 1.0 + Math.max(0, level) * DRINK_GROWTH_PER_LEVEL;
    }

    public static double inspectCrit(boolean upgraded, int level) {
        double target = upgraded ? INSPECT_CRIT_UP : INSPECT_CRIT_BASE;
        return Math.min(target, INSPECT_CRIT_BASE + Math.max(0, level) * INSPECT_CRIT_PER_LEVEL);
    }

    public static double blessMultiplier(int level) {
        return Math.min(BLESS_MULT_MAX, BLESS_MULT_BASE + Math.max(0, level) * BLESS_MULT_PER_LEVEL);
    }

    public static int clockSeconds(boolean upgraded) {
        return upgraded ? CLOCK_SECONDS_UP : CLOCK_SECONDS_BASE;
    }

    public static double cupbreakReflect(boolean upgraded, int level) {
        double target = upgraded ? CUPBREAK_REFLECT_UP : CUPBREAK_REFLECT_BASE;
        return Math.min(target, CUPBREAK_REFLECT_BASE + Math.max(0, level) * CUPBREAK_REFLECT_PER_LEVEL);
    }

    public static double kissCoef(int level) {
        return Math.min(KISS_COEF_MAX, KISS_COEF_BASE + Math.max(0, level) * KISS_COEF_PER_LEVEL);
    }

    public static double shockwaveMultiplier(int level) {
        return SHOCKWAVE_BASE + Math.max(0, level) * SHOCKWAVE_PER_LEVEL;
    }
}
