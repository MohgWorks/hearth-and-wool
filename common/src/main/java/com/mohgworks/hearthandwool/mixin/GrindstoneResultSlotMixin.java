package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.item.ModComponents;
import com.mohgworks.hearthandwool.item.ModItems;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The grindstone's result slot: taking an unlined piece out of a lined one gives the Fur Lining back. */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void hearthandwool$giveLiningBack(Player player, ItemStack carried, CallbackInfo ci) {
        if (player.level().isClientSide() || ModComponents.isFurLined(carried)) return;
        if (!(player.containerMenu instanceof GrindstoneMenu menu)) return;
        GrindstoneMenuAccessor accessor = (GrindstoneMenuAccessor) menu;
        ItemStack input = accessor.hearthandwool$getRepairSlots().getItem(0);
        ItemStack additional = accessor.hearthandwool$getRepairSlots().getItem(1);
        boolean single = input.isEmpty() != additional.isEmpty();
        ItemStack item = input.isEmpty() ? additional : input;
        if (single && ModComponents.isFurLined(item)) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.FUR_LINING), Prediction.SERVER_ONLY);
        }
    }
}
