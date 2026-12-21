package com.mohgworks.hearthandwool;

import com.mohgworks.hearthandwool.effect.ModEffects;
import com.mohgworks.hearthandwool.item.ModComponents;
import com.mohgworks.hearthandwool.item.ModItems;
import com.mohgworks.hearthandwool.recipe.ModRecipes;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class HearthAndWool {
    public static final String MOD_ID = "hearthandwool";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private HearthAndWool() {}

    /**
     * Registers everything into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        ModComponents.register();
        ModEffects.register();
        ModItems.register();
        ModRecipes.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
