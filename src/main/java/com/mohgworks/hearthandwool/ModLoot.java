package com.mohgworks.hearthandwool;

import com.mohgworks.hearthandwool.item.ModItems;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Hot cocoa and honey milk turn up in igloo and snowy village chests. */
final class ModLoot {
    private static final ResourceLocation IGLOO = new ResourceLocation("chests/igloo_chest");
    private static final ResourceLocation SNOWY_HOUSE = new ResourceLocation("chests/village/village_snowy_house");

    private ModLoot() {}

    static Optional<LootPool> extraPool(ResourceLocation table) {
        if (!table.equals(IGLOO) && !table.equals(SNOWY_HOUSE)) return Optional.empty();
        return Optional.of(LootPool.lootPool()
                .name("hearthandwool_warm_drinks")
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.HOT_COCOA).setWeight(3)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                .add(LootItem.lootTableItem(ModItems.HONEY_MILK).setWeight(2)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                .add(EmptyLootItem.emptyItem().setWeight(3))
                .build());
    }
}
