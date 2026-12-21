package com.mohgworks.hearthandwool;

import com.google.gson.JsonParser;
import com.mohgworks.hearthandwool.item.ModComponents;
import com.mohgworks.hearthandwool.item.ModItems;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

/** Shared bits the loader entrypoints hook up. */
public final class Common {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, HearthAndWool.id("hearthandwool"));
    public static final Component TAB_TITLE = Component.translatable("itemGroup.hearthandwool");
    public static final Component FUR_LINED_TOOLTIP = Component.translatable("item.hearthandwool.fur_lined.tooltip").withStyle(ChatFormatting.AQUA);

    private static final ResourceKey<LootTable> IGLOO = chest("chests/igloo_chest");
    private static final ResourceKey<LootTable> SNOWY_HOUSE = chest("chests/village/village_snowy_house");

    private Common() {}

    public static ItemStack tabIcon() {
        return new ItemStack(ModItems.HOT_COCOA);
    }

    public static void fillTab(Consumer<Item> output) {
        ModItems.ALL.forEach(output);
    }

    /** Adds the "Fur-Lined" line under the item name. */
    public static void addTooltip(ItemStack stack, List<Component> lines) {
        if (ModComponents.isFurLined(stack)) {
            lines.add(Math.min(1, lines.size()), FUR_LINED_TOOLTIP);
        }
    }

    /** Colors the dyeable layer (tint index 0) of the wool clothes; other layers stay as drawn. */
    public static int woolColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 ? 0xFF000000 | net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, ModItems.WOOL_COLOR) : -1;
    }

    /** Hot cocoa and honey milk turn up in igloo and snowy village chests. */
    public static Optional<LootPool> extraPool(ResourceKey<LootTable> table, HolderLookup.Provider registries) {
        if (!table.equals(IGLOO) && !table.equals(SNOWY_HOUSE)) return Optional.empty();
        String json = """
                {"rolls":1,"entries":[
                  {"type":"minecraft:item","name":"hearthandwool:hot_cocoa","weight":3,
                   "modifier":{"type":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":3}}},
                  {"type":"minecraft:item","name":"hearthandwool:honey_milk","weight":2,
                   "modifier":{"type":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":2}}},
                  {"type":"minecraft:empty","weight":3}]}""";
        return LootPool.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), JsonParser.parseString(json))
                .resultOrPartial(error -> HearthAndWool.LOGGER.error("[Hearth & Wool] Bad loot pool for {}: {}", table.location(), error));
    }

    private static ResourceKey<LootTable> chest(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(path));
    }
}
