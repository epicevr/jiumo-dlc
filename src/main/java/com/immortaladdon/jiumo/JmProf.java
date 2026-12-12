package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcProfession;
import com.immortaldlc.api.DlcRegistrar;
import com.immortaldlc.core.DlcBuffs;
import com.immortaldlc.core.DlcCombat;
import com.immortaldlc.core.DlcEffects;
import com.immortaldlc.core.DlcPlayerData;
import com.tearhpi.immortal.combat.DamageElement;
import com.tearhpi.immortal.profession.Profession;
import com.tearhpi.immortal.profession.ProfessionActive;
import com.tearhpi.immortal.profession.ProfessionSavedData;
import com.tearhpi.immortal.profession.ProfessionService;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** 职业「酒诡」与核心资源：醉酒度、烛火、吐魂、超醉、挚爱烙印。 */
public final class JmProf {

    public static final String NS = JiumoDLC.NS;
    public static final String PATH = "the_femme";
    public static final String TITLE = "酒诡";
    public static final String ICON = "jiumo_profession";
    public static final int COLOR = 0xFF8C1C3A;

    static final String K_DRUNK = "jiumo.drunk";
    static final String K_CANDLES = "jiumo.candles";
    static final String K_VOMIT = "jiumo.vomit";
    static final String K_SUPER = "jiumo.super";
    static final String K_INVULN = "jiumo.invuln";
    static final String K_BELOVED = "jiumo.beloved";
    static final String K_EMBRACE = "jiumo.embrace";
    static final String K_EMBRACE_SAVED = "jiumo.embrace.saved";
    static final String K_EMBRACE_USED = "jiumo.embrace.used";
    static final String K_ICEPICK = "jiumo.icepick";
    static final String K_BLESS = "jiumo.bless";
    static final String K_COMBAT = "jiumo.combat";
    static final String K_LAST_DECAY = "jiumo.decay";
    static final String K_INIT = "jiumo.init";
    static final String K_IMMUNE = "jiumo.immune";
    static final String K_REGAIN = "jiumo.regain";

    static final String PASSIVE =
            "获得「醉酒度」槽（上限 100）与 1 盏「烛火」。每 1 点醉酒度：攻击力 +2%、暴击伤害 +1%；"
                    + "醉酒度 ≥50 时，每超出 1 点受到伤害 +0.5%。\n"
                    + "攻击命中 +1 醉酒度、受击 +2、击杀 -3，脱战每 5 秒 -2。\n"
                    + "醉酒度爆槽后进入 8 秒「吐魂」倒计时：未在倒计时内降低醉酒度，则消耗 1 盏烛火清空醉酒度"
                    + "（无烛火则直接死亡）；烛火免死时回复 30% 生命并获得 3 秒无敌，并对周围造成已损失生命 ×8 的冲击波。\n"
                    + "醉酒度达到 25/50/75 依次解锁「查验」「错乱之钟」「呕吐之吻」等酒诡卡（快捷键瞬发）。\n"
                    + "蹲下 + 按职业主动技能键可标记一名敌人为「挚爱」（同时仅 1 名，换目标需脱战或击杀）："
                    + "你对挚爱伤害 +40%，挚爱对你伤害 +20%；击杀挚爱获得 8 秒「心碎」，攻击附带目标最大生命 2% 的真实伤害。\n"
                    + "【酒诡卡】快捷键瞬发，按醉酒度门槛解锁（超醉期间无冷却）：\n"
                    + "查验（25 醉 / 8s）：高亮房间内敌人并标记 15s，目标受到的暴击伤害 +35%。\n"
                    + "恶魔的祝福（25 醉 / 15s）：下一杯的醉酒度与增益 ×2；对敌人使用则使其醉倒 6s（Boss 3s），期间持续挂 2 层脆弱。\n"
                    + "错乱之钟（50 醉 / 20s）：锁定 8 格内普通敌人 6s，Boss 免疫。\n"
                    + "破杯碎局（50 醉 / 18s）：清除自身负面；3s 内格挡成功则反弹该次伤害 400%，并使攻击者碎甲（减伤 -50%，8s）。\n"
                    + "呕吐之吻（75 醉 / 45s）：把全部醉酒度灌入目标，造成 醉酒×45×暴击伤害 的真实伤害；击杀且溢出 ≥50% 最大生命时获得 50 金币并返还 30 醉酒。\n"
                    + "清醒冰锥（无门槛 / 30s）：醉酒 -30，本局醉酒度上限 -5，6s 内免疫一切负面效果。";
    static final String PASSIVE_UPGRADED =
            "醉酒度上限提升至 150；每点醉酒度收益提升为攻击力 +2.5%、急速 +1.2%；烛火 +1。\n"
                    + "解锁「超醉」：爆槽后 8 秒内酒诡卡无冷却、伤害 ×1.5。\n"
                    + "「呕吐之吻」醉酒度门槛降至 60；不再获得「宿醉」虚弱。\n"
                    + "攻击命中 +1 醉酒度、受击 +2、击杀 -3，脱战每 5 秒 -2；醉酒度 ≥50 时每超出 1 点受到伤害 +0.5%。\n"
                    + "爆槽后进入 12 秒「吐魂」：未降醉则消耗 1 盏烛火清空醉酒度并回复 30% 生命、获得 3 秒无敌"
                    + "（无烛火直接死亡；已损失生命 ×8 冲击波）。\n"
                    + "挚爱：你对挚爱伤害 +40%，挚爱对你伤害 +20%；击杀挚爱获得 8 秒「心碎」（攻击附带 2% 最大生命真伤）。\n"
                    + "【酒诡卡】快捷键瞬发，醉酒门槛解锁（超醉期间无冷却）：\n"
                    + "查验（25 醉 / 8s）：高亮房间内敌人并标记 15s，目标受到暴击伤害 +80%。\n"
                    + "恶魔的祝福（25 醉 / 15s）：下一杯的醉酒度与增益 ×5；对敌使其醉倒（Boss 3s），持续挂 2 层脆弱。\n"
                    + "错乱之钟（50 醉 / 20s）：锁定 8 格内普通敌人 12s，Boss 免疫。\n"
                    + "破杯碎局（50 醉 / 18s）：清除自身负面；3s 内格挡成功反弹该次伤害 1000%，并使攻击者碎甲 8s。\n"
                    + "呕吐之吻（60 醉 / 45s）：灌入全部醉酒度，造成 醉酒×(45+1.5×等级，上限 90)×暴击伤害 的真实伤害；击杀溢出 ≥50% 最大生命时 +50 金币并返还 30 醉酒。\n"
                    + "清醒冰锥（无门槛 / 30s）：醉酒 -30，本局上限 -5，6s 内免疫一切负面效果。";

    public static DlcProfession DLC;
    public static Profession PROFESSION;

    private JmProf() {
    }

    public static void register(DlcRegistrar r) {
        if (DLC != null) {
            return;
        }
        DLC = r.profession(PATH)
                .title(TITLE)
                .icon(ICON)
                .color(COLOR)
                .passive(PASSIVE)
                .passiveUpgraded(PASSIVE_UPGRADED)
                .skill(new JmSkill())
                .register();
        PROFESSION = DLC.handle();
        JiumoDLC.LOGGER.info("[Jiumo] 注册职业 {} ordinal={}", TITLE,
                PROFESSION == null ? -1 : PROFESSION.ordinal());
    }

    public static boolean registered() {
        return PROFESSION != null;
    }

    public static boolean matches(@Nullable Profession profession) {
        return profession != null && profession == PROFESSION;
    }

    public static boolean is(@Nullable ServerPlayer player) {
        return player != null && matches(ProfessionService.profession(player));
    }

    /** 职业持有且本体事件系统可用（统一入口，便于降级）。 */
    static boolean active(@Nullable ServerPlayer player) {
        return is(player);
    }

    public static boolean upgraded(ServerPlayer player) {
        try {
            return ProfessionSavedData.get(player.m_20194_()).upgraded();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int level(ServerPlayer player) {
        try {
            return Math.max(0, ProfessionActive.upgrades(player));
        } catch (Throwable t) {
            return 0;
        }
    }

    // ------------------------------------------------------------ 醉酒度

    public static int drunk(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_DRUNK));
    }

    public static int drunkMax(ServerPlayer player) {
        boolean upgraded = upgraded(player);
        return JmBalance.drunkMax(upgraded, level(player),
                JmTalents.has(player, JmTalents.THOUSAND_CUPS),
                DlcPlayerData.number(player, K_ICEPICK));
    }

    public static void setDrunkRaw(ServerPlayer player, int value) {
        int before = drunk(player);
        int max = drunkMax(player);
        int clamped = Math.max(0, Math.min(max, value));
        if (before != clamped) {
            DlcPlayerData.setNumber(player, K_DRUNK, clamped);
            if (before > 0 && clamped == 0) {
                grantRegain(player);
            }
            JmNetwork.sync(player);
        }
    }

    /** 千杯不醉：醉酒度清零时获得 10 秒回甘。 */
    static void grantRegain(ServerPlayer player) {
        if (player != null && JmTalents.has(player, JmTalents.THOUSAND_CUPS)) {
            DlcPlayerData.setNumber(player, K_REGAIN, 200);
        }
    }

    public static void addDrunk(ServerPlayer player, int delta) {
        if (delta == 0 || player == null) {
            return;
        }
        int before = drunk(player);
        int max = drunkMax(player);
        int next = Math.max(0, Math.min(max, before + delta));
        DlcPlayerData.setNumber(player, K_DRUNK, next);
        if (before > 0 && next == 0) {
            grantRegain(player);
        }
        if (delta > 0 && before < max && next >= max) {
            startVomit(player);
        } else if (delta < 0 && before >= max && next < max) {
            clearVomit(player);
        }
        JmNetwork.sync(player);
    }

    // ------------------------------------------------------------ 吐魂 / 超醉

    public static int vomitTicks(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_VOMIT));
    }

    public static int vomitMax(ServerPlayer player) {
        return JmBalance.vomitTicks(upgraded(player), JmTalents.has(player, JmTalents.THOUSAND_CUPS));
    }

    public static boolean vomiting(ServerPlayer player) {
        return vomitTicks(player) > 0;
    }

    static void startVomit(ServerPlayer player) {
        if (vomiting(player)) {
            return;
        }
        int ticks = JmBalance.vomitTicks(upgraded(player), JmTalents.has(player, JmTalents.THOUSAND_CUPS));
        DlcPlayerData.setNumber(player, K_VOMIT, ticks);
        if (!upgraded(player) && JmBuffs.HANGOVER != null) {
            DlcBuffs.applyTicks(player, JmBuffs.HANGOVER, ticks, 1);
        }
        if (upgraded(player) && JmBuffs.SUPER != null) {
            DlcPlayerData.setNumber(player, K_SUPER, JmBalance.SUPER_TICKS);
            DlcBuffs.applyTicks(player, JmBuffs.SUPER, JmBalance.SUPER_TICKS, 1);
        }
        message(player, "§c醉酒度爆槽！8 秒内降醉，否则烛火熄灭。");
        JmNetwork.sync(player);
    }

    public static void clearVomit(ServerPlayer player) {
        DlcPlayerData.setNumber(player, K_VOMIT, 0);
        DlcBuffs.remove(player, JmBuffs.HANGOVER);
        JmNetwork.sync(player);
    }

    public static int superTicks(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_SUPER));
    }

    public static boolean superDrunk(ServerPlayer player) {
        return superTicks(player) > 0;
    }

    public static int candleCount(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_CANDLES));
    }

    public static int candleMax(ServerPlayer player) {
        return JmBalance.candleMax(upgraded(player));
    }

    public static void setCandles(ServerPlayer player, int value) {
        DlcPlayerData.setNumber(player, K_CANDLES, Math.max(0, Math.min(candleMax(player), value)));
        JmNetwork.sync(player);
    }

    public static int invulnTicks(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_INVULN));
    }

    public static void setInvuln(ServerPlayer player, int ticks) {
        DlcPlayerData.setNumber(player, K_INVULN, Math.max(0, ticks));
    }

    /** 每 tick 推进倒计时；返回是否发生状态变化。 */
    public static void tickStates(ServerPlayer player) {
        if (!is(player)) {
            return;
        }
        ensureInit(player);
        int changed = 0;
        int vomit = DlcPlayerData.number(player, K_VOMIT);
        if (vomit > 0) {
            if (drunk(player) < drunkMax(player)) {
                clearVomit(player);
            } else if (vomit <= 1) {
                DlcPlayerData.setNumber(player, K_VOMIT, 0);
                resolveVomit(player);
                changed = 1;
            } else {
                DlcPlayerData.setNumber(player, K_VOMIT, vomit - 1);
            }
        }
        int sup = DlcPlayerData.number(player, K_SUPER);
        if (sup > 0) {
            DlcPlayerData.setNumber(player, K_SUPER, sup - 1);
            // 超醉：本体主动也保持就绪，兑现「全技能无冷却」
            if (DLC != null) {
                try {
                    ProfessionService.data(player).m_128356_(
                            com.immortaldlc.core.SkillRuntime.readyKey(DLC), 0L);
                } catch (Throwable ignored) {
                }
            }
            if (sup - 1 == 0) {
                DlcBuffs.remove(player, JmBuffs.SUPER);
                changed = 1;
            }
        }
        int inv = DlcPlayerData.number(player, K_INVULN);
        if (inv > 0) {
            DlcPlayerData.setNumber(player, K_INVULN, inv - 1);
        }
        int embrace = DlcPlayerData.number(player, K_EMBRACE);
        if (embrace > 0) {
            if (embrace <= 1) {
                DlcPlayerData.setNumber(player, K_EMBRACE, 0);
                endEmbrace(player);
                changed = 1;
            } else {
                DlcPlayerData.setNumber(player, K_EMBRACE, embrace - 1);
            }
        }
        int immune = DlcPlayerData.number(player, K_IMMUNE);
        if (immune > 0) {
            DlcPlayerData.setNumber(player, K_IMMUNE, immune - 1);
            com.tearhpi.immortal.effect.PlayerDebuffs.clear(player);
        }
        int regain = DlcPlayerData.number(player, K_REGAIN);
        if (regain > 0) {
            int nr = regain - 1;
            DlcPlayerData.setNumber(player, K_REGAIN, nr);
            if (nr > 0 && nr % 20 == 0) {
                DlcEffects.heal(player, player.m_21233_() * 0.03);
                addDrunk(player, 2);
            }
        }
        if (changed != 0) {
            JmNetwork.sync(player);
        }
    }

    static void resolveVomit(ServerPlayer player) {
        DlcBuffs.remove(player, JmBuffs.HANGOVER);
        if (candleCount(player) > 0) {
            candleSave(player, true);
        } else if (tryEmbrace(player)) {
            // 已进入「她的怀抱」
        } else {
            DlcEffects.loseHealth(player, player.m_21233_() * 2.0);
            message(player, "§4烛火已尽，醉酒度吞没了她。");
        }
    }

    /** 消耗烛火：清空醉酒度、回复 30%、3 秒无敌并炸出已损失生命冲击波。 */
    public static boolean candleSave(ServerPlayer player, boolean fromVomit) {
        if (candleCount(player) <= 0) {
            return false;
        }
        double maxHp = player.m_21233_();
        double lost = Math.max(0.0, maxHp - player.m_21223_());
        setCandles(player, candleCount(player) - 1);
        DlcPlayerData.setNumber(player, K_DRUNK, 0);
        DlcPlayerData.setNumber(player, K_VOMIT, 0);
        DlcEffects.heal(player, maxHp * JmBalance.CANDLE_HEAL);
        setInvuln(player, JmBalance.CANDLE_INVULN_TICKS);
        shockwave(player, lost);
        JmNetwork.sync(player);
        message(player, fromVomit
                ? "§6烛火替你挡下吐魂，醉酒度清空（剩 " + candleCount(player) + " 盏）。"
                : "§6烛火熄灭，你从死亡边缘被拉回。");
        return true;
    }

    private static void shockwave(ServerPlayer player, double lost) {
        if (lost <= 0.0) {
            return;
        }
        double damage = lost * JmBalance.shockwaveMultiplier(level(player));
        for (Mob mob : player.m_9236_().m_45976_(Mob.class,
                player.m_20191_().m_82400_(JmBalance.SHOCKWAVE_RADIUS))) {
            if (!com.tearhpi.immortal.profession.ProfessionCombat.enemy(mob)) {
                continue;
            }
            DlcCombat.hitFlatTrue(player, mob, damage, "jiumo:candle_shockwave");
        }
    }

    // ------------------------------------------------------------ 她的怀抱

    public static boolean inEmbrace(ServerPlayer player) {
        return DlcPlayerData.number(player, K_EMBRACE) > 0;
    }

    static boolean tryEmbrace(ServerPlayer player) {
        if (!JmTalents.has(player, JmTalents.ETERNAL_LOVE)
                || DlcPlayerData.flag(player, K_EMBRACE_USED)) {
            return false;
        }
        DlcPlayerData.setFlag(player, K_EMBRACE_USED, true);
        DlcPlayerData.setFlag(player, K_EMBRACE_SAVED, false);
        DlcPlayerData.setNumber(player, K_EMBRACE, JmBalance.ETERNAL_EMBRACE_TICKS);
        DlcPlayerData.setNumber(player, K_INVULN, JmBalance.ETERNAL_EMBRACE_TICKS);
        DlcPlayerData.setNumber(player, K_DRUNK, JmBalance.EMBRACE_LOCK_DRUNK);
        message(player, "§d「亲爱的，死掉吧？」——她的怀抱展开 15 秒：击杀挚爱或 Boss 才能留下。");
        JmNetwork.sync(player);
        return true;
    }

    /** 死亡事件入口：无烛火时尝试进入「她的怀抱」。 */
    public static boolean tryEmbracePublic(ServerPlayer player) {
        return tryEmbrace(player);
    }

    /** 怀抱期间击杀挚爱或 Boss：重燃 1 盏烛火。 */
    public static void embraceSaved(ServerPlayer player) {        if (!inEmbrace(player)) {
            return;
        }
        DlcPlayerData.setFlag(player, K_EMBRACE_SAVED, true);
        message(player, "§d她的怀抱记住了你。");
    }

    private static void endEmbrace(ServerPlayer player) {
        DlcPlayerData.setNumber(player, K_INVULN, 0);
        if (DlcPlayerData.flag(player, K_EMBRACE_SAVED)) {
            setCandles(player, 1);
            DlcPlayerData.setNumber(player, K_DRUNK, 0);
            message(player, "§d你从她的怀抱里回来了，烛火重燃 1 盏。");
        } else {
            DlcEffects.loseHealth(player, player.m_21233_() * 2.0);
            message(player, "§4她的怀抱合上了。");
        }
        JmNetwork.sync(player);
    }

    // ------------------------------------------------------------ 挚爱烙印

    @Nullable
    public static LivingEntity beloved(@Nullable ServerPlayer player) {
        if (player == null) {
            return null;
        }
        String raw = DlcPlayerData.text(player, K_BELOVED);
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            UUID uuid = UUID.fromString(raw);
            if (!(player.m_9236_() instanceof net.minecraft.server.level.ServerLevel level)) {
                return null;
            }
            net.minecraft.world.entity.Entity entity = level.m_8791_(uuid);
            return entity instanceof LivingEntity living && living.m_6084_() ? living : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean isBeloved(@Nullable ServerPlayer player, @Nullable net.minecraft.world.entity.Entity entity) {
        if (player == null || entity == null) {
            return false;
        }
        LivingEntity target = beloved(player);
        return target != null && target == entity;
    }

    /** 死亡时实体已不存活，beloved() 会返回 null；用 UUID 身份判断。 */
    public static boolean isBelovedIdentity(@Nullable ServerPlayer player, @Nullable net.minecraft.world.entity.Entity entity) {
        if (player == null || entity == null) {
            return false;
        }
        String raw = DlcPlayerData.text(player, K_BELOVED);
        return raw != null && !raw.isEmpty() && raw.equals(entity.m_20148_().toString());
    }

    public static boolean markBeloved(ServerPlayer player, LivingEntity target) {
        if (outOfCombatFor(player, 80) || beloved(player) == null) {
            DlcPlayerData.setText(player, K_BELOVED, target.m_20148_().toString());
            JmFx.glowing(target, JmBalance.MARK_GLOW_SECONDS);
            message(player, "§d挚爱烙印：" + target.m_5446_().getString());
            JmNetwork.sync(player);
            return true;
        }
        message(player, "§7已有挚爱，脱战或击杀后才能更换。");
        return false;
    }

    public static void killBeloved(ServerPlayer player) {
        DlcPlayerData.clear(player, K_BELOVED);
        if (JmBuffs.HEARTBREAK != null) {
            DlcBuffs.applyTicks(player, JmBuffs.HEARTBREAK, JmBalance.HEARTBREAK_TICKS, 1);
        }
        JmNetwork.sync(player);
    }

    public static void clearBeloved(ServerPlayer player) {
        if (player != null) {
            DlcPlayerData.clear(player, K_BELOVED);
            JmNetwork.sync(player);
        }
    }

    public static int regainTicks(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_REGAIN));
    }

    // ------------------------------------------------------------ 战斗与衰减

    public static void markCombat(ServerPlayer player) {
        DlcPlayerData.setStamp(player, K_COMBAT, player.m_9236_().m_46467_());
    }

    public static boolean outOfCombatFor(ServerPlayer player, int ticks) {
        long last = DlcPlayerData.stamp(player, K_COMBAT);
        return last <= 0L || player.m_9236_().m_46467_() - last > ticks;
    }

    public static void decayTick(ServerPlayer player) {
        if (drunk(player) <= 0 || !outOfCombatFor(player, 100)) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        long last = DlcPlayerData.stamp(player, K_LAST_DECAY);
        if (last <= 0L) {
            DlcPlayerData.setStamp(player, K_LAST_DECAY, now);
            return;
        }
        if (now - last >= JmBalance.DECAY_INTERVAL_TICKS) {
            DlcPlayerData.setStamp(player, K_LAST_DECAY, now);
            addDrunk(player, -JmBalance.DECAY_PER_STEP);
        }
    }

    // ------------------------------------------------------------ 初始化 / 其它

    public static void ensureInit(ServerPlayer player) {
        if (DlcPlayerData.flag(player, K_INIT)) {
            return;
        }
        DlcPlayerData.setFlag(player, K_INIT, true);
        DlcPlayerData.setNumber(player, K_DRUNK, 0);
        DlcPlayerData.setNumber(player, K_CANDLES, candleMax(player));
        DlcPlayerData.setNumber(player, K_VOMIT, 0);
        DlcPlayerData.setNumber(player, K_SUPER, 0);
        DlcPlayerData.setNumber(player, K_ICEPICK, 0);
        DlcPlayerData.setNumber(player, K_BLESS, 0);
        JmNetwork.sync(player);
    }

    public static void resetRun(ServerPlayer player) {
        DlcPlayerData.clearAll(player);
        ensureInit(player);
    }

    /** 恶魔的祝福剩余倍率（0 表示未生效）。 */
    public static double blessMultiplier(ServerPlayer player) {
        int value = Math.max(0, DlcPlayerData.number(player, K_BLESS));
        return value <= 0 ? 0.0 : value / 100.0;
    }

    public static void setBless(ServerPlayer player, double multiplier) {
        DlcPlayerData.setNumber(player, K_BLESS, (int) Math.round(multiplier * 100.0));
    }

    public static void consumeBless(ServerPlayer player) {
        DlcPlayerData.setNumber(player, K_BLESS, 0);
    }

    public static int icepickPenalty(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_ICEPICK));
    }

    public static void addIcepickPenalty(ServerPlayer player, int amount) {
        DlcPlayerData.setNumber(player, K_ICEPICK, icepickPenalty(player) + amount);
    }

    public static int immuneTicks(ServerPlayer player) {
        return Math.max(0, DlcPlayerData.number(player, K_IMMUNE));
    }

    public static void setImmune(ServerPlayer player, int ticks) {
        DlcPlayerData.setNumber(player, K_IMMUNE, Math.max(0, ticks));
    }

    public static void message(ServerPlayer player, String text) {
        if (player != null) {
            player.m_5661_(Component.m_237113_(text), true);
        }
    }

    /** BOSS 判定：本体 LEADER 级敌人 + 原版两个 BOSS。 */
    public static boolean isBoss(LivingEntity enemy) {
        if (enemy instanceof net.minecraft.world.entity.boss.wither.WitherBoss
                || enemy instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon) {
            return true;
        }
        if (!(enemy instanceof Mob mob)) {
            return false;
        }
        try {
            com.tearhpi.immortal.enemy.EnemyDefinition def =
                    com.tearhpi.immortal.enemy.EnemyRegistry.of(mob);
            return def != null && def.rank() == com.tearhpi.immortal.enemy.EnemyRank.LEADER;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 攻击力（面板，供冲击波/溅射等使用）。 */
    public static double attackOf(ServerPlayer player) {
        return DlcCombat.attack(player);
    }

    static boolean damageElementFire() {
        return DamageElement.FIRE != null;
    }
}
