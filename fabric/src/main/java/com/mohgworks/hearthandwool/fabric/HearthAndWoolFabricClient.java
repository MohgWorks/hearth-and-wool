package com.mohgworks.hearthandwool.fabric;

import com.mohgworks.hearthandwool.Common;
import com.mohgworks.hearthandwool.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

public class HearthAndWoolFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Common.addTooltip(stack, lines));
        ColorProviderRegistry.ITEM.register(Common::woolColor, ModItems.KNIT_BEANIE, ModItems.WOOL_SWEATER, ModItems.WOOL_TROUSERS, ModItems.WOOL_SCARF);
    }
}
