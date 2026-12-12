package com.immortaladdon.jiumo;

import com.immortaldlc.core.DlcStats;
import com.tearhpi.immortal.attribute.ModAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 每 tick 刷新醉酒度属性收益与天赋常驻。 */
public final class JmStats {

    private static final String K_ATK = "jm_drunk_atk";
    private static final String K_CDMG = "jm_drunk_cdmg";
    private static final String K_HASTE = "jm_drunk_haste";
    private static final String K_LAST_STAND = "jm_last_stand";
    private static final String K_SWEET = "jm_sweet";
    private static final String K_FLAME = "jm_flame";

    private JmStats() {
    }

    public static void refresh(ServerPlayer player) {
        try {
            if (!JmProf.is(player)) {
                return;
            }
            int drunk = JmProf.drunk(player);
            boolean upgraded = JmProf.upgraded(player);
            double atkPer = upgraded ? JmBalance.ATK_PER_POINT_UPGRADED : JmBalance.ATK_PER_POINT_BASE;
            double critPer = upgraded ? JmBalance.CRITDMG_PER_POINT_UPGRADED : JmBalance.CRITDMG_PER_POINT_BASE;
            DlcStats.set(player, ModAttributes.IMMORTAL_ATTACK_DAMAGE.get(), K_ATK,
                    drunk * atkPer, AttributeModifier.Operation.MULTIPLY_TOTAL);
            DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_CRITICAL_DAMAGE.get(), K_CDMG,
                    drunk * critPer, AttributeModifier.Operation.ADDITION);
            DlcStats.set(player, Attributes.f_22283_, K_HASTE,
                    upgraded ? drunk * JmBalance.HASTE_PER_POINT_UPGRADED : 0.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);
            boolean lowHp = player.m_21223_() < player.m_21233_() * JmBalance.LAST_STAND_HP;
            DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_EXTRA_PROTECTION.get(), K_LAST_STAND,
                    JmTalents.has(player, JmTalents.LAST_STAND) && lowHp ? -JmBalance.LAST_STAND_DR : 0.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);

            // 酒杯强度按施放时的等级/祝福倍率结算（减伤为负值、攻击为正值）
            boolean sweet = JmBuffs.DRINK_SWEET != null
                    && com.immortaldlc.core.DlcBuffs.has(player, JmBuffs.DRINK_SWEET);
            DlcStats.set(player, ModAttributes.IMMORTAL_PLAYER_EXTRA_PROTECTION.get(), K_SWEET,
                    sweet ? -JmSkill.sweetRate(player) : 0.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);
            boolean flame = JmBuffs.DRINK_FLAME != null
                    && com.immortaldlc.core.DlcBuffs.has(player, JmBuffs.DRINK_FLAME);
            DlcStats.set(player, ModAttributes.IMMORTAL_ATTACK_DAMAGE.get(), K_FLAME,
                    flame ? JmSkill.flameRate(player) : 0.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] 属性刷新异常", t);
        }
    }
}
