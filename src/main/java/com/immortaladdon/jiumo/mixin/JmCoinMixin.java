package com.immortaladdon.jiumo.mixin;

import com.immortaladdon.jiumo.JmProf;
import com.immortaladdon.jiumo.JmTalents;
import com.tearhpi.immortal.coin.CoinService;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 黑兔子的常客：队伍金币收入 +15%（金币为本体全队共享，故按携带天赋的酒诡在场时生效）。 */
@Mixin(value = CoinService.class, remap = false)
abstract class JmCoinMixin {

    @Inject(method = "scaledIncome", at = @At("RETURN"), cancellable = true, remap = false)
    private static void jiumo$coinBonus(MinecraftServer server, long amount,
                                        CallbackInfoReturnable<Long> cir) {
        try {
            long value = cir.getReturnValue();
            if (server != null && value > 0 && teamHasRabbit(server)) {
                cir.setReturnValue(Math.round(value * 1.15));
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean teamHasRabbit(MinecraftServer server) {
        for (var player : server.m_6846_().m_11314_()) {
            if (JmProf.is(player) && JmTalents.has(player, JmTalents.BLACK_RABBIT)) {
                return true;
            }
        }
        return false;
    }
}
