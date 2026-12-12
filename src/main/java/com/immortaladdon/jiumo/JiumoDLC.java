package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcApi;
import com.immortaldlc.api.DlcRegistrar;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/** 酒诡 The Femme：醉酒度 → 爆槽吐魂 → 烛火免死，挚爱烙印与六张酒诡卡。 */
@Mod(JiumoDLC.MODID)
public final class JiumoDLC {

    public static final String MODID = "jiumo";
    public static final String NS = "jiumo";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static DlcRegistrar R;

    public JiumoDLC(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        JmNetwork.register();
        try {
            R = DlcApi.registrar(NS);
            R.packName("酒诡");
            JmBuffs.register(R);
            JmProf.register(R);
            JmTalents.register(R);
            JmEvents.attach(R);
        } catch (Throwable t) {
            LOGGER.error("[Jiumo] 内容注册失败", t);
        }
        bus.addListener(JmEvents::commonSetup);
    }
}
