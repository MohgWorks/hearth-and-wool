package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.item.ModComponents;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A single Fur-Lined piece in the grindstone comes out without its lining (and, as usual,
 * without its non-curse enchantments). The lining itself is handed back in GrindstoneResultSlotMixin.
 */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Inject(method = "computeResult", at = @At("RETURN"), cancellable = true)
    private void hearthandwool$removeLining(ItemStack input, ItemStack additional, CallbackInfoReturnable<ItemStack> cir) {
        if (!input.isEmpty() && !additional.isEmpty()) return;
        ItemStack item = !input.isEmpty() ? input : additional;
        if (item.getCount() != 1 || !ModComponents.isFurLined(item)) return;
        ItemStack result = cir.getReturnValue();
        result = result.isEmpty() ? item.copy() : result.copy();
        result.remove(ModComponents.FUR_LINED);
        cir.setReturnValue(result);
    }
}
