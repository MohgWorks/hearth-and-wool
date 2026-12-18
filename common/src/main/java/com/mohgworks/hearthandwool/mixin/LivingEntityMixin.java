package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.effect.ModEffects;
import com.mohgworks.hearthandwool.item.ModComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** A Fur-Lined armor piece counts as freeze-proof, the same as a leather one. */
    @Inject(method = "isWearingFreezeImmuneWearables", at = @At("RETURN"), cancellable = true)
    private void hearthandwool$furLined(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        LivingEntity self = (LivingEntity) (Object) this;
        for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
            ItemStack stack = self.getItemBySlot(slot);
            if (ModComponents.isFurLined(stack)) {
                cir.setReturnValue(true);
                return;
            }
        }
    }

    /** Warmth: you can't freeze, so powder snow and the Freezing effect don't build up the meter. */
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void hearthandwool$warmthStopsFreezing(CallbackInfoReturnable<Boolean> cir) {
        if (ModEffects.isWarm((LivingEntity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    /** Warmth also keeps new Freezing effects (potions, arrows, Frostbite hits) from landing. */
    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void hearthandwool$warmthBlocksFreezingEffect(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (effect.is(MobEffects.FREEZING) && ModEffects.isWarm((LivingEntity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
