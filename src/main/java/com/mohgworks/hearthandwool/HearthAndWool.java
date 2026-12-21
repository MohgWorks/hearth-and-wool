package com.mohgworks.hearthandwool;

import com.mohgworks.hearthandwool.effect.ModEffects;
import com.mohgworks.hearthandwool.item.ModItems;
import com.mohgworks.hearthandwool.recipe.ModRecipes;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(HearthAndWool.MOD_ID)
public final class HearthAndWool {
    public static final String MOD_ID = "hearthandwool";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HearthAndWool() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.HIGHEST, HearthAndWool::register);
        MinecraftForge.EVENT_BUS.addListener((LootTableLoadEvent event) ->
                ModLoot.extraPool(event.getName()).ifPresent(pool -> event.getTable().addPool(pool)));
        if (FMLEnvironment.dist == Dist.CLIENT) HearthAndWoolClient.init(modBus);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.MOB_EFFECT, helper -> ModEffects.register(helper));
        event.register(Registries.ITEM, helper -> ModItems.register(helper));
        event.register(Registries.RECIPE_SERIALIZER, helper -> ModRecipes.register(helper));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(id("hearthandwool"), CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.hearthandwool"))
                .icon(() -> new ItemStack(ModItems.HOT_COCOA))
                .displayItems((parameters, output) -> ModItems.ALL.forEach(output::accept))
                .build()));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
