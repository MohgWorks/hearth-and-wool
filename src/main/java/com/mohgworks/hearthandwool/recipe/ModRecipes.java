package com.mohgworks.hearthandwool.recipe;

import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.RegisterEvent;

public final class ModRecipes {
    private ModRecipes() {}

    public static void register(RegisterEvent.RegisterHelper<RecipeSerializer<?>> helper) {
        helper.register(HearthAndWool.id("fur_lining"), FurLiningRecipe.SERIALIZER);
    }
}
