package com.mohgworks.hearthandwool.item;

import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.ItemStack;

/** Dyeable wool clothing. Undyed pieces are a warm red instead of leather brown. */
public class WoolArmorItem extends DyeableArmorItem {
    public WoolArmorItem(final ArmorMaterial material, final Type type, final Properties properties) {
        super(material, type, properties);
    }

    @Override
    public int getColor(final ItemStack stack) {
        return this.hasCustomColor(stack) ? super.getColor(stack) : ModItems.WOOL_COLOR;
    }
}
