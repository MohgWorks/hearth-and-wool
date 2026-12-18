package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import com.mohgworks.hearthandwool.effect.ModEffects;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_WOOL_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_wool_armor"));
    public static final TagKey<Item> REPAIRS_FUR_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_fur_armor"));
    public static final TagKey<Item> WARM_DRINKS = TagKey.create(Registries.ITEM, HearthAndWool.id("warm_drinks"));
    public static final TagKey<Item> COZY_CLOTHING = TagKey.create(Registries.ITEM, HearthAndWool.id("cozy_clothing"));

    public static final ResourceKey<EquipmentAsset> WOOL_ASSET = asset("wool");
    public static final ResourceKey<EquipmentAsset> FUR_ASSET = asset("fur");
    public static final ResourceKey<EquipmentAsset> SCARF_ASSET = asset("wool_scarf");

    /** Total armor 5 (leather is 7): a cozy alternative to leather, not an upgrade. */
    public static final ArmorMaterial WOOL = new ArmorMaterial(5, defense(1, 1, 2, 1), 15,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, REPAIRS_WOOL_ARMOR, WOOL_ASSET);
    public static final ArmorMaterial FUR = new ArmorMaterial(5, defense(1, 1, 2, 1), 15,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, REPAIRS_FUR_ARMOR, FUR_ASSET);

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

    private ModItems() {}

    public static void register() {
        MUG = register("mug", MugItem::new, new Item.Properties());
        MUG_OF_WATER = register("mug_of_water", Item::new, new Item.Properties().stacksTo(16));

        MUG_OF_HOT_WATER = drink("mug_of_hot_water", null, warmth(30));
        HOT_COCOA = drink("hot_cocoa", food(4, 0.5F), warmth(180));
        SPICED_CIDER = drink("spiced_cider", food(3, 0.4F), warmth(120), new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0));
        PINE_NEEDLE_TEA = drink("pine_needle_tea", food(1, 0.2F), warmth(240));
        HONEY_MILK = drink("honey_milk", food(3, 0.5F), true, warmth(120));

        KNIT_BEANIE = register("knit_beanie", Item::new, new Item.Properties().humanoidArmor(WOOL, ArmorType.HELMET));
        WOOL_SWEATER = register("wool_sweater", Item::new, new Item.Properties().humanoidArmor(WOOL, ArmorType.CHESTPLATE));
        WOOL_TROUSERS = register("wool_trousers", Item::new, new Item.Properties().humanoidArmor(WOOL, ArmorType.LEGGINGS));
        FUR_BOOTS = register("fur_boots", Item::new, new Item.Properties().humanoidArmor(FUR, ArmorType.BOOTS));
        WOOL_SCARF = register("wool_scarf", Item::new, new Item.Properties().stacksTo(1)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).setAsset(SCARF_ASSET).build()));
        FUR_LINING = register("fur_lining", Item::new, new Item.Properties());
    }

    private static MobEffectInstance warmth(int seconds) {
        return new MobEffectInstance(ModEffects.WARMTH, seconds * 20, 0);
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
    }

    private static Item drink(String name, FoodProperties food, MobEffectInstance... effects) {
        return drink(name, food, false, effects);
    }

    /** Every warm drink cures Freezing right away (and keeps your other effects, unlike milk). */
    private static Item drink(String name, FoodProperties food, boolean curesSlowness, MobEffectInstance... effects) {
        Consumable.Builder consumable = Consumables.defaultDrink()
                .onConsume(curesSlowness
                        ? new RemoveStatusEffectsConsumeEffect(HolderSet.direct(MobEffects.FREEZING, MobEffects.SLOWNESS))
                        : new RemoveStatusEffectsConsumeEffect(MobEffects.FREEZING))
                .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects)));
        Item.Properties properties = new Item.Properties().stacksTo(16).usingConvertsTo(MUG);
        if (food != null) {
            properties.food(food, consumable.build());
        } else {
            properties.component(DataComponents.CONSUMABLE, consumable.build());
        }
        return register(name, Item::new, properties);
    }

    private static Map<ArmorType, Integer> defense(int boots, int legs, int chest, int helmet) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.BOOTS, boots);
        map.put(ArmorType.LEGGINGS, legs);
        map.put(ArmorType.CHESTPLATE, chest);
        map.put(ArmorType.HELMET, helmet);
        map.put(ArmorType.BODY, chest);
        return map;
    }

    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, HearthAndWool.id(name));
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HearthAndWool.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ALL.add(item);
        return item;
    }
}
