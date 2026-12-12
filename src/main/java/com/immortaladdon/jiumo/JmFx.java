package com.immortaladdon.jiumo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

/** 小型表现工具：高亮、距离等。 */
public final class JmFx {

    private JmFx() {
    }

    public static void glowing(LivingEntity entity, int seconds) {
        if (entity == null || seconds <= 0) {
            return;
        }
        try {
            MobEffect glow = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "glowing"));
            if (glow != null) {
                com.immortaldlc.core.DlcEffects.playerEffect(entity, glow, seconds, 0);
            }
        } catch (Throwable ignored) {
        }
    }
}
