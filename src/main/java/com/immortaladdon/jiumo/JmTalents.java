package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcRegistrar;
import com.immortaldlc.api.DlcTalent;
import com.tearhpi.immortal.profession.ProfessionService;
import com.tearhpi.immortal.profession.Talent;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** 10 条天赋：3 专属 + 7 通用。 */
public final class JmTalents {

    public static Talent ETERNAL_LOVE;
    public static Talent GODDESS_WRATH;
    public static Talent THOUSAND_CUPS;

    public static Talent VALOR;
    public static Talent LAST_STAND;
    public static Talent DEMON_FAVOR;
    public static Talent DEMON_HORN;
    public static Talent BLACK_RABBIT;
    public static Talent EXECUTIONER;
    public static Talent CHAIN_DETONATE;

    private static final Map<String, Talent> BY_ID = Collections.synchronizedMap(new LinkedHashMap<>());

    private JmTalents() {
    }

    public static void register(DlcRegistrar r) {
        if (ETERNAL_LOVE != null) {
            return;
        }
        ETERNAL_LOVE = define(r, "eternal_love", "永恒之爱", 7, true, "生存,伤害",
                "烛火耗尽时不立刻死亡，进入「她的怀抱」：15 秒无敌、醉酒度锁定 99、全技能无冷却；"
                        + "期间击杀挚爱或 Boss 则重燃 1 盏烛火复活，否则死亡。每局限 1 次。");
        GODDESS_WRATH = define(r, "goddess_wrath", "女神之怒", 6, true, "伤害",
                "超醉状态下「呕吐之吻」变为三段灌注，每段独立结算真实伤害；三段期间吐魂倒计时不暂停。");
        THOUSAND_CUPS = define(r, "thousand_cups", "千杯不醉", 6, true, "资源,生存",
                "醉酒度上限 +30；吐魂倒计时延长至 12 秒；醉酒度清零时获得「回甘」："
                        + "10 秒内每秒 +2 醉酒度、每秒回复 3% 最大生命。");

        VALOR = define(r, "valor", "愈战愈勇", 4, false, "连击",
                "每段连击使伤害 +4%，最多 15 层（+60%）。");
        LAST_STAND = define(r, "last_stand", "背水一战", 3, false, "生存",
                "生命低于 35% 时受到伤害 -18%、受到治疗 +15%。");
        DEMON_FAVOR = define(r, "demon_favor", "恶魔偏爱", 5, false, "伤害",
                "对处于负面效果的敌人暴击伤害 +80%。");
        DEMON_HORN = define(r, "demon_horn", "恶魔角", 3, false, "资源",
                "技能耗蓝 -15%；击杀回复 5% 最大法力。");
        BLACK_RABBIT = define(r, "black_rabbit", "黑兔子的常客", 4, false, "经济",
                "金币获取 +15%；商店价格 -10%。");
        EXECUTIONER = define(r, "executioner", "处决者", 4, false, "伤害",
                "对生命低于 30% 的敌人伤害 +20%；击杀回复 3% 最大生命。");
        CHAIN_DETONATE = define(r, "chain_detonate", "连锁引爆", 6, false, "技能",
                "技能击杀引发 4 格爆炸，造成该次技能伤害 200% 的范围伤害，可连锁触发。");

        JiumoDLC.LOGGER.info("[Jiumo] 天赋就绪：{} 条", BY_ID.size());
    }

    private static Talent define(DlcRegistrar r, String key, String title, int rarity,
                                 boolean exclusive, String tags, String description) {
        String id = "jiumo_" + key;
        DlcTalent talent = r.talent(id)
                .title(title)
                .theme(JmProf.DLC)
                .rarity(rarity)
                .exclusive(exclusive)
                .tags(tags.split(","))
                .description(description)
                .icon("jiumo_" + key)
                .register();
        Talent handle = talent.handle();
        if (handle != null) {
            BY_ID.put(id, handle);
        }
        return handle;
    }

    public static Talent byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static Collection<Talent> all() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static boolean has(ServerPlayer player, Talent talent) {
        if (talent == null || player == null || !JmOrderGuard.talentsEnabled()) {
            return false;
        }
        try {
            return ProfessionService.has(player, talent);
        } catch (Throwable t) {
            return false;
        }
    }
}
