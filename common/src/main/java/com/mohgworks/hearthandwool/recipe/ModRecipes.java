package com.mohgworks.hearthandwool.recipe;

import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModRecipes {
    private ModRecipes() {}

    public static void register() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, HearthAndWool.id("fur_lining"), FurLiningRecipe.SERIALIZER);
    }
}
