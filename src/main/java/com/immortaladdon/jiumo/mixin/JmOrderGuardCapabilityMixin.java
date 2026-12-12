package com.immortaladdon.jiumo.mixin;

import com.immortaladdon.jiumo.JmOrderGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 向序衡 0.4.6+ 的能力目录登记酒诡：事件受 DCR 管理、无独立武器。 */
@Pseudo
@Mixin(targets = "com.immortaladdon.orderguard.content.ContentCapabilityCatalog", remap = false)
abstract class JmOrderGuardCapabilityMixin {

    @Inject(method = "supported(Ljava/lang/String;Lcom/immortaladdon/orderguard/content/ContentCategory;)Z",
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void jiumo$supportsEvents(String profession, @Coerce Object category,
                                             CallbackInfoReturnable<Boolean> result) {
        if (category instanceof Enum<?> value && "EVENT".equals(value.name())
                && JmOrderGuard.supportsEvents(profession)) {
            result.setReturnValue(true);
        }
    }

    @Inject(method = "noWeapons(Ljava/lang/String;)Z", at = @At("HEAD"), cancellable = true,
            require = 0, remap = false)
    private static void jiumo$noIndependentWeapons(String profession, CallbackInfoReturnable<Boolean> result) {
        if (JmOrderGuard.PROFESSION.equals(profession) && JmOrderGuard.installed()) {
            result.setReturnValue(true);
        }
    }
}
