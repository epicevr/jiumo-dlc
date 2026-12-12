package com.immortaladdon.jiumo.client;

import com.immortaladdon.jiumo.JiumoDLC;
import com.immortaladdon.jiumo.JmCards;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** 酒诡卡与挚爱烙印的快捷键。 */
@Mod.EventBusSubscriber(modid = JiumoDLC.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JmKeys {

    public static final String CATEGORY = "key.categories.jiumo";

    public static final KeyMapping[] CARDS = new KeyMapping[JmCards.ORDER.length];

    private JmKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        int[] keys = {
                GLFW.GLFW_KEY_Z,
                GLFW.GLFW_KEY_X,
                GLFW.GLFW_KEY_C,
                GLFW.GLFW_KEY_G,
                GLFW.GLFW_KEY_B,
                GLFW.GLFW_KEY_N
        };
        for (int i = 0; i < JmCards.ORDER.length; i++) {
            CARDS[i] = new KeyMapping("key.jiumo.card." + JmCards.ORDER[i],
                    InputConstants.Type.KEYSYM, keys[i], CATEGORY);
            event.register(CARDS[i]);
        }
    }
}
