package com.mohgworks.hearthandwool.fabric;

import com.mohgworks.hearthandwool.Common;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public class HearthAndWoolFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Common.addTooltip(stack, lines));
    }
}
