package com.mohgworks.hearthandwool.neoforge;

import com.mohgworks.hearthandwool.Common;
import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(HearthAndWool.MOD_ID)
public class HearthAndWoolNeoForge {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HearthAndWool.MOD_ID);

    public HearthAndWoolNeoForge(IEventBus modBus) {
        // The shared code registers straight into the vanilla registries, which are open while RegisterEvent runs.
        modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> HearthAndWool.register());
        TABS.register(Common.TAB_KEY.location().getPath(), () -> CreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        TABS.register(modBus);
        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) ->
                Common.extraPool(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, event.getName()), event.getRegistries()).ifPresent(pool -> event.getTable().addPool(pool)));
    }
}
