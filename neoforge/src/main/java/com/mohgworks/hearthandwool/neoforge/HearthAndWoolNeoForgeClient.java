package com.mohgworks.hearthandwool.neoforge;

import com.mohgworks.hearthandwool.Common;
import com.mohgworks.hearthandwool.HearthAndWool;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import com.mohgworks.hearthandwool.item.ModItems;

@Mod(value = HearthAndWool.MOD_ID, dist = Dist.CLIENT)
public class HearthAndWoolNeoForgeClient {
    public HearthAndWoolNeoForgeClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) -> Common.addTooltip(event.getItemStack(), event.getToolTip()));
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(Common::woolColor,
                ModItems.KNIT_BEANIE, ModItems.WOOL_SWEATER, ModItems.WOOL_TROUSERS, ModItems.WOOL_SCARF));
    }
}
