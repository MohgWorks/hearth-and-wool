package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.effect.ModEffects;
import com.mohgworks.hearthandwool.item.ModComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /**
     * You can't freeze while Warmth is on, or while wearing a Fur-Lined armor piece
     * (it counts as freeze-proof, the same as a leather one).
     */
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void hearthandwool$keepWarm(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (ModEffects.isWarm(self)) {
            cir.setReturnValue(false);
            return;
        }
        for (ItemStack stack : self.getArmorSlots()) {
            if (ModComponents.isFurLined(stack)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
