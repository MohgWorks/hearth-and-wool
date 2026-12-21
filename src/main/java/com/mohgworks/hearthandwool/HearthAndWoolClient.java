package com.mohgworks.hearthandwool;

import com.mohgworks.hearthandwool.item.FurLining;
import com.mohgworks.hearthandwool.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client-only hooks: the "Fur-Lined" tooltip line and the wool dye tint. */
public final class HearthAndWoolClient {
    private static final Component FUR_LINED_TOOLTIP = Component.translatable("item.hearthandwool.fur_lined.tooltip").withStyle(ChatFormatting.AQUA);

    private HearthAndWoolClient() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent event) -> {
            if (FurLining.isFurLined(event.getItemStack())) {
                event.getToolTip().add(Math.min(1, event.getToolTip().size()), FUR_LINED_TOOLTIP);
            }
        });
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(HearthAndWoolClient::woolColor,
                ModItems.KNIT_BEANIE, ModItems.WOOL_SWEATER, ModItems.WOOL_TROUSERS, ModItems.WOOL_SCARF));
    }

    /** Colors the dyeable layer (tint index 0) of the wool clothes; other layers stay as drawn. */
    private static int woolColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 && stack.getItem() instanceof DyeableLeatherItem dyeable ? dyeable.getColor(stack) : -1;
    }
}
