package com.immortaladdon.jiumo.mixin;

import com.immortaladdon.jiumo.JmProf;
import com.immortaladdon.jiumo.JmTalents;
import com.tearhpi.immortal.shop.ShopService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 黑兔子的常客：酒诡购买时商店价格 -10%。（本体购买流程内 price 局部变量，槽位 4） */
@Mixin(value = ShopService.class, remap = false)
abstract class JmShopPriceMixin {

    @ModifyVariable(method = "purchase", at = @At("STORE"), index = 4, remap = false)
    private static int jiumo$discountPrice(int price, ServerPlayer player, ResourceLocation id) {
        try {
            if (price > 0 && JmProf.is(player) && JmTalents.has(player, JmTalents.BLACK_RABBIT)) {
                return Math.max(1, (int) Math.round(price * 0.90));
            }
        } catch (Throwable ignored) {
        }
        return price;
    }
}
