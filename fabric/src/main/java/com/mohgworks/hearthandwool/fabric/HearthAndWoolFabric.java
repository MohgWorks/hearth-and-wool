package com.mohgworks.hearthandwool.fabric;

import com.mohgworks.hearthandwool.Common;
import com.mohgworks.hearthandwool.HearthAndWool;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class HearthAndWoolFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        HearthAndWool.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Common.TAB_KEY, FabricCreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (source.isBuiltin()) {
                Common.extraPool(key, registries).ifPresent(builder::pool);
            }
        });
    }
}
