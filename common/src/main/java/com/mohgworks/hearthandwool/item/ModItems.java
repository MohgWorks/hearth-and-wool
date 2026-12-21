package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import com.mohgworks.hearthandwool.effect.ModEffects;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    public static final TagKey<Item> REPAIRS_WOOL_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_wool_armor"));
    public static final TagKey<Item> REPAIRS_FUR_ARMOR = TagKey.create(Registries.ITEM, HearthAndWool.id("repairs_fur_armor"));
    public static final TagKey<Item> WARM_DRINKS = TagKey.create(Registries.ITEM, HearthAndWool.id("warm_drinks"));
    public static final TagKey<Item> COZY_CLOTHING = TagKey.create(Registries.ITEM, HearthAndWool.id("cozy_clothing"));

    /** Undyed wool clothes are a warm red. */
    public static final int WOOL_COLOR = 0xDC4C48;

    public static Holder<ArmorMaterial> WOOL;
    public static Holder<ArmorMaterial> FUR;
    public static Holder<ArmorMaterial> SCARF;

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
        // Total armor 5 (leather is 7): a cozy alternative to leather, not an upgrade.
        WOOL = material("wool", defense(1, 1, 2, 1), REPAIRS_WOOL_ARMOR, List.of(
                new ArmorMaterial.Layer(HearthAndWool.id("wool"), "", true),
                new ArmorMaterial.Layer(HearthAndWool.id("wool"), "_overlay", false)));
        FUR = material("fur", defense(1, 1, 2, 1), REPAIRS_FUR_ARMOR, List.of(new ArmorMaterial.Layer(HearthAndWool.id("fur"))));
        SCARF = material("wool_scarf", defense(0, 0, 0, 0), REPAIRS_WOOL_ARMOR, List.of(
                new ArmorMaterial.Layer(HearthAndWool.id("wool_scarf"), "", true)));

        MUG = register("mug", MugItem::new, new Item.Properties());
        MUG_OF_WATER = register("mug_of_water", Item::new, new Item.Properties().stacksTo(16));

        MUG_OF_HOT_WATER = drink("mug_of_hot_water", null, false, warmth(30));
        HOT_COCOA = drink("hot_cocoa", food(4, 0.5F), false, warmth(180));
        SPICED_CIDER = drink("spiced_cider", food(3, 0.4F), false, warmth(120), new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 0));
        PINE_NEEDLE_TEA = drink("pine_needle_tea", food(1, 0.2F), false, warmth(240));
        HONEY_MILK = drink("honey_milk", food(3, 0.5F), true, warmth(120));

        KNIT_BEANIE = armor("knit_beanie", WOOL, ArmorItem.Type.HELMET, true);
        WOOL_SWEATER = armor("wool_sweater", WOOL, ArmorItem.Type.CHESTPLATE, true);
        WOOL_TROUSERS = armor("wool_trousers", WOOL, ArmorItem.Type.LEGGINGS, true);
        FUR_BOOTS = armor("fur_boots", FUR, ArmorItem.Type.BOOTS, false);
        WOOL_SCARF = register("wool_scarf", p -> new ArmorItem(SCARF, ArmorItem.Type.HELMET, p), new Item.Properties().stacksTo(1)
                .component(DataComponents.DYED_COLOR, new DyedItemColor(WOOL_COLOR, true)));
        FUR_LINING = register("fur_lining", Item::new, new Item.Properties());
    }

    private static Item armor(String name, Holder<ArmorMaterial> material, ArmorItem.Type type, boolean dyeable) {
        Item.Properties properties = new Item.Properties().durability(type.getDurability(5));
        if (dyeable) properties.component(DataComponents.DYED_COLOR, new DyedItemColor(WOOL_COLOR, true));
        return register(name, p -> new ArmorItem(material, type, p), properties);
    }

    private static MobEffectInstance warmth(int seconds) {
        return new MobEffectInstance(ModEffects.WARMTH, seconds * 20, 0);
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
    }

    /** Every warm drink thaws you right away (and keeps your other effects, unlike milk). */
    private static Item drink(String name, FoodProperties food, boolean curesSlowness, MobEffectInstance... effects) {
        Item.Properties properties = new Item.Properties().stacksTo(16);
        if (food != null) properties.food(food);
        return register(name, p -> new DrinkItem(p, curesSlowness, List.of(effects)), properties);
    }

    private static Holder<ArmorMaterial> material(String name, Map<ArmorItem.Type, Integer> defense, TagKey<Item> repair,
                                                  List<ArmorMaterial.Layer> layers) {
        return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, HearthAndWool.id(name),
                new ArmorMaterial(defense, 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(repair), layers, 0.0F, 0.0F));
    }

    private static Map<ArmorItem.Type, Integer> defense(int boots, int legs, int chest, int helmet) {
        Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.LEGGINGS, legs);
        map.put(ArmorItem.Type.CHESTPLATE, chest);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.BODY, chest);
        return map;
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Item item = Registry.register(BuiltInRegistries.ITEM, HearthAndWool.id(name), factory.apply(properties));
        ALL.add(item);
        return item;
    }
}
