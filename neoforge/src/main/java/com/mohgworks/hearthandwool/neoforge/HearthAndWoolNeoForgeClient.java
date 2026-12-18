package com.mohgworks.hearthandwool.neoforge;

import com.mohgworks.hearthandwool.Common;
import com.mohgworks.hearthandwool.HearthAndWool;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = HearthAndWool.MOD_ID, dist = Dist.CLIENT)
public class HearthAndWoolNeoForgeClient {
    public HearthAndWoolNeoForgeClient(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) -> Common.addTooltip(event.getItemStack(), event.getToolTip()));
    }
}
