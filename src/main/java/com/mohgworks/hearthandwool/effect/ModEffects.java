package com.mohgworks.hearthandwool.effect;

import com.mohgworks.hearthandwool.HearthAndWool;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.RegisterEvent;

public final class ModEffects {
    public static MobEffect WARMTH;

    private ModEffects() {}

    public static void register(RegisterEvent.RegisterHelper<MobEffect> helper) {
        WARMTH = new WarmthEffect();
        helper.register(HearthAndWool.id("warmth"), WARMTH);
    }

    public static boolean isWarm(LivingEntity entity) {
        return WARMTH != null && entity.hasEffect(WARMTH);
    }
}
