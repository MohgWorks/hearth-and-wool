package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/** Wool, fur and scarf materials: leather-like, enchantability 15, a little less armor than leather. */
public record ModArmorMaterial(String name, int durabilityMultiplier, int boots, int legs, int chest, int helmet,
                               TagKey<Item> repair) implements ArmorMaterial {
    @Override
    public int getDurabilityForType(final ArmorItem.Type type) {
        int base = switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return base * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(final ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> this.helmet;
            case CHESTPLATE -> this.chest;
            case LEGGINGS -> this.legs;
            case BOOTS -> this.boots;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(this.repair);
    }

    @Override
    public String getName() {
        return HearthAndWool.MOD_ID + ":" + this.name;
    }

    @Override
    public float getToughness() {
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
