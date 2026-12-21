package com.mohgworks.hearthandwool.item;

import net.minecraft.world.item.ItemStack;

/** A Fur-Lined armor piece carries a flag in its NBT and keeps the wearer from freezing, like leather. */
public final class FurLining {
    public static final String TAG = "hearthandwool_fur_lined";

    private FurLining() {}

    public static boolean isFurLined(ItemStack stack) {
        return !stack.isEmpty() && stack.getTag() != null && stack.getTag().getBoolean(TAG);
    }

    public static void setFurLined(ItemStack stack, boolean lined) {
        if (lined) {
            stack.getOrCreateTag().putBoolean(TAG, true);
        } else if (stack.getTag() != null) {
            stack.removeTagKey(TAG);
        }
    }
}
