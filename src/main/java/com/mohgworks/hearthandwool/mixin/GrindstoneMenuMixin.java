package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.item.FurLining;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A single Fur-Lined piece in the grindstone comes out without its lining (and, as usual,
 * without its non-curse enchantments). The lining itself is handed back in GrindstoneResultSlotMixin.
 */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Inject(method = "createResult", at = @At("TAIL"))
    private void hearthandwool$removeLining(CallbackInfo ci) {
        GrindstoneMenuAccessor accessor = (GrindstoneMenuAccessor) this;
        ItemStack input = accessor.hearthandwool$getRepairSlots().getItem(0);
        ItemStack additional = accessor.hearthandwool$getRepairSlots().getItem(1);
        if (!input.isEmpty() && !additional.isEmpty()) return;
        ItemStack item = !input.isEmpty() ? input : additional;
        if (item.getCount() != 1 || !FurLining.isFurLined(item)) return;
        ItemStack result = accessor.hearthandwool$getResultSlots().getItem(0);
        result = result.isEmpty() ? item.copy() : result.copy();
        FurLining.setFurLined(result, false);
        accessor.hearthandwool$getResultSlots().setItem(0, result);
    }
}
