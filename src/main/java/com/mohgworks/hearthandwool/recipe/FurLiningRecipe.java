package com.mohgworks.hearthandwool.recipe;

import com.mohgworks.hearthandwool.item.FurLining;
import com.mohgworks.hearthandwool.item.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Any armor piece + Fur Lining = the same piece, Fur-Lined. Enchantments, trims, dye and
 * durability carry over because the result is a copy of the armor.
 */
public class FurLiningRecipe extends CustomRecipe {
    public static final RecipeSerializer<FurLiningRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(FurLiningRecipe::new);

    public FurLiningRecipe(final ResourceLocation id, final CraftingBookCategory category) {
        super(id, category);
    }

    private static boolean isLining(ItemStack stack) {
        return stack.is(ModItems.FUR_LINING);
    }

    public static boolean canBeLined(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || !stack.isDamageableItem() || FurLining.isFurLined(stack)) return false;
        return stack.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot().getType() == EquipmentSlot.Type.ARMOR;
    }

    @Override
    public boolean matches(final CraftingContainer input, final Level level) {
        boolean hasArmor = false;
        boolean hasLining = false;
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) continue;
            if (!hasLining && isLining(stack)) {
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
    public ItemStack assemble(final CraftingContainer input, final RegistryAccess registries) {
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty() && !isLining(stack) && canBeLined(stack)) {
                ItemStack result = stack.copyWithCount(1);
                FurLining.setFurLined(result, true);
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(final int width, final int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<FurLiningRecipe> getSerializer() {
        return SERIALIZER;
    }
}
