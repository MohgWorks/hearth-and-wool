package com.mohgworks.hearthandwool.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GrindstoneMenu.class)
public interface GrindstoneMenuAccessor {
    @Accessor("repairSlots")
    Container hearthandwool$getRepairSlots();

    @Accessor("resultSlots")
    Container hearthandwool$getResultSlots();
}
