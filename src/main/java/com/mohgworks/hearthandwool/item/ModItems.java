package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import com.mohgworks.hearthandwool.effect.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegisterEvent;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_WOOL_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_wool_armor"));
    public static final TagKey<Item> REPAIRS_FUR_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_fur_armor"));
    public static final TagKey<Item> WARM_DRINKS = TagKey.create(Registries.ITEM, HearthAndWool.id("warm_drinks"));
    public static final TagKey<Item> COZY_CLOTHING = TagKey.create(Registries.ITEM, HearthAndWool.id("cozy_clothing"));

    /** Undyed wool clothes are a warm red. */
    public static final int WOOL_COLOR = 0xDC4C48;

    // Total armor 5 (leather is 7): a cozy alternative to leather, not an upgrade.
    public static final ModArmorMaterial WOOL = new ModArmorMaterial("wool", 5, 1, 1, 2, 1, REPAIRS_WOOL_ARMOR);
    public static final ModArmorMaterial FUR = new ModArmorMaterial("fur", 5, 1, 1, 2, 1, REPAIRS_FUR_ARMOR);
    public static final ModArmorMaterial SCARF = new ModArmorMaterial("wool_scarf", 0, 0, 0, 0, 0, REPAIRS_WOOL_ARMOR);

    public static Item MUG;
    public static Item MUG_OF_WATER;
    public static Item MUG_OF_HOT_WATER;
    public static Item HOT_COCOA;
    public static Item SPICED_CIDER;
    public static Item PINE_NEEDLE_TEA;
    public static Item HONEY_MILK;
    public static Item KNIT_BEANIE;
    public static Item WOOL_SWEATER;
    public static Item WOOL_TROUSERS;
    public static Item FUR_BOOTS;
    public static Item WOOL_SCARF;
    public static Item FUR_LINING;

    private static RegisterEvent.RegisterHelper<Item> helper;

    private ModItems() {}

    public static void register(RegisterEvent.RegisterHelper<Item> registry) {
        helper = registry;
        MUG = register("mug", new MugItem(new Item.Properties()));
        MUG_OF_WATER = register("mug_of_water", new Item(new Item.Properties().stacksTo(16)));

        MUG_OF_HOT_WATER = drink("mug_of_hot_water", null, false, warmth(30));
        HOT_COCOA = drink("hot_cocoa", food(4, 0.5F), false, warmth(180));
        SPICED_CIDER = drink("spiced_cider", food(3, 0.4F), false, warmth(120), new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0));
        PINE_NEEDLE_TEA = drink("pine_needle_tea", food(1, 0.2F), false, warmth(240));
        HONEY_MILK = drink("honey_milk", food(3, 0.5F), true, warmth(120));

        KNIT_BEANIE = register("knit_beanie", new WoolArmorItem(WOOL, ArmorItem.Type.HELMET, new Item.Properties()));
        WOOL_SWEATER = register("wool_sweater", new WoolArmorItem(WOOL, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
        WOOL_TROUSERS = register("wool_trousers", new WoolArmorItem(WOOL, ArmorItem.Type.LEGGINGS, new Item.Properties()));
        FUR_BOOTS = register("fur_boots", new ArmorItem(FUR, ArmorItem.Type.BOOTS, new Item.Properties()));
        // The scarf has no durability, like the 26.4 version.
        WOOL_SCARF = register("wool_scarf", new WoolArmorItem(SCARF, ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1)));
        FUR_LINING = register("fur_lining", new Item(new Item.Properties()));
        helper = null;
    }

    private static MobEffectInstance warmth(int seconds) {
        return new MobEffectInstance(ModEffects.WARMTH, seconds * 20, 0);
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).alwaysEat().build();
    }

    /** Every warm drink thaws you right away (and keeps your other effects, unlike milk). */
    private static Item drink(String name, FoodProperties food, boolean curesSlowness, MobEffectInstance... effects) {
        Item.Properties properties = new Item.Properties().stacksTo(16);
        if (food != null) properties.food(food);
        return register(name, new DrinkItem(properties, curesSlowness, List.of(effects)));
    }

    private static Item register(String name, Item item) {
        helper.register(HearthAndWool.id(name), item);
        ALL.add(item);
        return item;
    }
}
