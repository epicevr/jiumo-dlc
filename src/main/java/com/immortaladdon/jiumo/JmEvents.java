package com.immortaladdon.jiumo;

import com.immortaldlc.api.DlcRegistrar;
import com.tearhpi.immortal.effect.PlayerDebuffs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** 事件汇总：tick、烛火免死、无敌、登录初始化与天赋触发挂载。 */
@Mod.EventBusSubscriber(modid = JiumoDLC.MODID)
public final class JmEvents {

    private JmEvents() {
    }

    public static void attach(DlcRegistrar r) {
        JmPassive.attach(r);
        r.tick(JmEvents::onTick);
        r.stats(JmStats::refresh);
        r.onRunEnd(JmEvents::onRunEnd);
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> JiumoDLC.LOGGER.info(
                "[Jiumo] 酒诡已就绪：{}", JmProf.PROFESSION));
    }

    private static void onTick(ServerPlayer player) {
        if (!JmProf.is(player) || !JmOrderGuard.eventsEnabled()) {
            return;
        }
        try {
            JmProf.tickStates(player);
            JmProf.decayTick(player);
            // 破杯碎局：3 秒窗口内持续维持格挡起手（本体格挡只持续很短）
            if (JmBuffs.CUPBREAK != null && com.immortaldlc.core.DlcBuffs.has(player, JmBuffs.CUPBREAK)
                    && player.m_9236_().m_46467_() % 5L == 0L) {
                try {
                    com.tearhpi.immortal.combat.BlockMechanics.tryStart(player);
                } catch (Throwable ignored) {
                }
            }
            if (player.m_9236_().m_46467_() % 10L == 0L) {
                JmNetwork.sync(player);
            }
        } catch (Throwable t) {
            JiumoDLC.LOGGER.warn("[Jiumo] tick 异常", t);
        }
    }

    private static void onRunEnd(MinecraftServer server) {
        JmPassive.clearAll();
        if (server != null) {
            for (ServerPlayer player : server.m_6846_().m_11314_()) {
                JmPassive.clearRuntime(player);
            }
        }
    }

    // ------------------------------------------------------------ 免死 / 无敌

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !JmProf.is(player)) {
            return;
        }
        if (!JmOrderGuard.eventsEnabled()) {
            return;
        }
        if (JmProf.invulnTicks(player) > 0 || JmProf.inEmbrace(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !JmProf.is(player)) {
            return;
        }
        if (!JmOrderGuard.eventsEnabled()) {
            return;
        }
        if (JmProf.inEmbrace(player)) {
            event.setCanceled(true);
            return;
        }
        if (JmProf.candleCount(player) > 0) {
            if (JmProf.candleSave(player, false)) {
                event.setCanceled(true);
            }
            return;
        }
        if (JmProf.tryEmbracePublic(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !JmProf.is(player)) {
            return;
        }
        if (!JmOrderGuard.eventsEnabled()) {
            return;
        }
        if (JmTalents.has(player, JmTalents.LAST_STAND)
                && player.m_21223_() < player.m_21233_() * JmBalance.LAST_STAND_HP) {
            event.setAmount(event.getAmount() * (float) (1.0 + JmBalance.LAST_STAND_HEAL));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && JmProf.is(player)) {
            JmProf.ensureInit(player);
            JmNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && JmProf.is(player)) {
            JmProf.ensureInit(player);
            JmProf.setInvuln(player, JmBalance.CANDLE_INVULN_TICKS);
            PlayerDebuffs.clear(player);
            JmNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onServerStop(ServerStoppingEvent event) {
        JmPassive.clearAll();
    }
}
