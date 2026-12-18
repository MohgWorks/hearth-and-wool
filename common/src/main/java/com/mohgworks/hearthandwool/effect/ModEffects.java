package com.mohgworks.hearthandwool.effect;

import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

public final class ModEffects {
    public static Holder<MobEffect> WARMTH;

    private ModEffects() {}

    public static void register() {
        WARMTH = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, HearthAndWool.id("warmth"), new WarmthEffect());
    }

    public static boolean isWarm(LivingEntity entity) {
        return WARMTH != null && entity.hasEffect(WARMTH);
    }
}
