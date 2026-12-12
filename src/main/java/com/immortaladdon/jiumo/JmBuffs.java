package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcEffect;
import com.immortaldlc.api.DlcRegistrar;
import com.tearhpi.immortal.attribute.ModAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** 酒诡自定义状态：醉倒、查验、心碎、超醉、破杯碎局、三种酒杯、宿醉、碎甲。 */
public final class JmBuffs {

    /** 减益：醉倒，自身持续挂 2 层脆弱（Boss 时长减半）。 */
    public static DlcEffect DRUNK_FALL;
    /** 减益：查验标记，受到暴击伤害 +35%（升级 +80%）。 */
    public static DlcEffect INSPECT;
    /** 增益：心碎，攻击附带 2% 最大生命真实伤害。 */
    public static DlcEffect HEARTBREAK;
    /** 增益：超醉，伤害 ×1.5 且酒诡卡无冷却。 */
    public static DlcEffect SUPER;
    /** 增益：破杯碎局，格挡成功反弹伤害。 */
    public static DlcEffect CUPBREAK;
    public static DlcEffect DRINK_SWEET;
    public static DlcEffect DRINK_FLAME;
    public static DlcEffect DRINK_HELL;
    /** 减益：宿醉（仅未升级时吐魂期间生效）。 */
    public static DlcEffect HANGOVER;
    /** 减益：碎甲，额外减伤 -50%。 */
    public static DlcEffect SHATTER;

    private JmBuffs() {
    }

    public static void register(DlcRegistrar r) {
        if (DRUNK_FALL != null) {
            return;
        }
        DRUNK_FALL = r.effect("drunk_fall")
                .title("醉倒")
                .description("自身持续挂 2 层「脆弱」（受到伤害提高），Boss 时长减半。")
                .harmful(true)
                .color(0x7A1F3D)
                .maxLevel(1)
                .tickInterval(20)
                .onTick((entity, level) -> {
                    if (entity instanceof net.minecraft.world.entity.Mob mob) {
                        com.immortaldlc.core.DlcEffects.fragile(mob, 2.0);
                        com.immortaldlc.core.DlcEffects.fragile(mob, 2.0);
                    }
                })
                .icon("jiumo:textures/mob_effect/drunk_fall.png")
                .register();

        INSPECT = r.effect("inspect")
                .title("查验")
                .description("受到的暴击伤害 +35%（升级 +80%）。")
                .harmful(true)
                .color(0xC9A227)
                .maxLevel(100)
                .noMobHud()
                .icon("jiumo:textures/mob_effect/inspect.png")
                .register();

        HEARTBREAK = r.effect("heartbreak")
                .title("心碎")
                .description("攻击附带目标最大生命 2% 的真实伤害。")
                .color(0xE0486E)
                .maxLevel(1)
                .undispellable()
                .icon("jiumo:textures/mob_effect/heartbreak.png")
                .register();

        SUPER = r.effect("super_drunk")
                .title("超醉")
                .description("伤害 ×1.5，酒诡卡无冷却。")
                .color(0xFF3B30)
                .maxLevel(1)
                .undispellable()
                .attribute(ModAttributes.IMMORTAL_PLAYER_EXTRA_MDAMAGE, JmBalance.SUPER_DAMAGE_BONUS,
                        AttributeModifier.Operation.MULTIPLY_TOTAL)
                .icon("jiumo:textures/mob_effect/super_drunk.png")
                .register();

        CUPBREAK = r.effect("cupbreak")
                .title("破杯碎局")
                .description("3 秒内格挡成功反弹该次伤害并击碎攻击者护甲。")
                .color(0x8FA6C8)
                .maxLevel(1)
                .undispellable()
                .icon("jiumo:textures/mob_effect/cupbreak.png")
                .register();

        DRINK_SWEET = r.effect("drink_sweet")
                .title("甜露")
                .description("受到伤害 -15%（随酒杯强度成长）。")
                .color(0xF2A5C0)
                .maxLevel(1)
                .icon("jiumo:textures/mob_effect/drink_sweet.png")
                .register();

        DRINK_FLAME = r.effect("drink_flame")
                .title("烈焰酒")
                .description("攻击力 +80%（随酒杯强度成长），攻击附带灼烧。")
                .color(0xFF7A1A)
                .maxLevel(1)
                .icon("jiumo:textures/mob_effect/drink_flame.png")
                .register();

        DRINK_HELL = r.effect("drink_hell")
                .title("地狱生命之水")
                .description("攻击 100% 溅射 5 格。")
                .color(0x4B0F1E)
                .maxLevel(1)
                .icon("jiumo:textures/mob_effect/drink_hell.png")
                .register();

        HANGOVER = r.effect("hangover")
                .title("宿醉")
                .description("攻击力 -20%（升级后不再获得）。")
                .harmful(true)
                .color(0x6B6B6B)
                .maxLevel(1)
                .invisible()
                .attribute(ModAttributes.IMMORTAL_ATTACK_DAMAGE, -0.20,
                        AttributeModifier.Operation.MULTIPLY_TOTAL)
                .icon("jiumo:textures/mob_effect/hangover.png")
                .register();

        SHATTER = r.effect("shatter")
                .title("碎甲")
                .description("额外减伤 -50%（即受到伤害 +50%）。")
                .harmful(true)
                .color(0x9A9A9A)
                .maxLevel(1)
                .attribute(ModAttributes.IMMORTAL_PLAYER_EXTRA_PROTECTION, 0.50,
                        AttributeModifier.Operation.MULTIPLY_TOTAL)
                .icon("jiumo:textures/mob_effect/shatter.png")
                .register();
    }
}
