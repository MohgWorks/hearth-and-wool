package com.mohgworks.hearthandwool.recipe;

import com.mohgworks.hearthandwool.item.ModComponents;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;

/**
 * Any armor piece + Fur Lining = the same piece, Fur-Lined. Enchantments, trims, dye and
 * durability carry over because the result is a copy of the armor.
 */
public class FurLiningRecipe extends CustomRecipe {
    public static final MapCodec<FurLiningRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(Ingredient.CODEC.fieldOf("lining").forGetter(r -> r.lining)).apply(i, FurLiningRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, FurLiningRecipe> STREAM_CODEC =
            Ingredient.CONTENTS_STREAM_CODEC.map(FurLiningRecipe::new, r -> r.lining);
    public static final RecipeSerializer<FurLiningRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final Ingredient lining;

    public FurLiningRecipe(final Ingredient lining) {
        this.lining = lining;
    }

    public static boolean canBeLined(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || !stack.isDamageableItem() || ModComponents.isFurLined(stack)) return false;
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) return false;
        EquipmentSlot slot = equippable.slot();
        return slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != 2) return false;
        boolean hasArmor = false;
        boolean hasLining = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) continue;
            if (!hasLining && this.lining.test(stack)) {
                hasLining = true;
            } else if (!hasArmor && canBeLined(stack)) {
                hasArmor = true;
            } else {
                return false;
            }
        }
        return hasArmor && hasLining;
    }

    @Override
    public ItemStack assemble(final CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty() && !this.lining.test(stack) && canBeLined(stack)) {
                ItemStack result = stack.copyWithCount(1);
                result.set(ModComponents.FUR_LINED, Unit.INSTANCE);
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<FurLiningRecipe> getSerializer() {
        return SERIALIZER;
    }
}
