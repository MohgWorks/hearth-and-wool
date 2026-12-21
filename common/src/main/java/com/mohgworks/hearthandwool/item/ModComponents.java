package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

public final class ModComponents {
    /** Marks an armor piece as Fur-Lined. A lined piece keeps the wearer from freezing, like leather. */
    public static DataComponentType<Unit> FUR_LINED;

    private ModComponents() {}

    public static void register() {
        FUR_LINED = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, HearthAndWool.id("fur_lined"),
                DataComponentType.<Unit>builder().persistent(Codec.unit(Unit.INSTANCE)).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)).build());
    }

    public static boolean isFurLined(ItemStack stack) {
        return FUR_LINED != null && stack.has(FUR_LINED);
    }
}
