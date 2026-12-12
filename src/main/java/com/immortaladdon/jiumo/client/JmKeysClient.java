package com.immortaladdon.jiumo.client;

import com.immortaladdon.jiumo.JiumoDLC;
import com.immortaladdon.jiumo.JmNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 客户端按键轮询：酒诡卡瞬发。挚爱烙印走「蹲下 + 职业主动键」，不占独立键位。 */
@Mod.EventBusSubscriber(modid = JiumoDLC.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class JmKeysClient {

    private JmKeysClient() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc == null || mc.f_91074_ == null || JmKeys.CARDS[0] == null) {
            return;
        }
        for (int i = 0; i < JmKeys.CARDS.length; i++) {
            // 只用 if：consumeClick 在某些 Mixin 环境下可能不递减，while 会把客户端主线程卡死
            if (JmKeys.CARDS[i].m_90857_()) {
                JmNetwork.sendCard(i);
            }
        }
    }
}
