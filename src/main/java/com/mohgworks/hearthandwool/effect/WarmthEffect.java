package com.mohgworks.hearthandwool.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Warmth: while active you can't freeze (see LivingEntityMixin) and the freeze meter thaws
 * three times as fast. Vanilla already thaws 2 ticks per tick when you can't freeze; we add 4 more.
 */
public class WarmthEffect extends MobEffect {
    public static final int EXTRA_THAW_PER_TICK = 4;

    public WarmthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF08A3C);
    }

    @Override
    public void applyEffectTick(final LivingEntity mob, final int amplification) {
        if (mob.level().isClientSide()) return;
        int frozen = mob.getTicksFrozen();
        if (frozen > 0) {
            mob.setTicksFrozen(Math.max(0, frozen - EXTRA_THAW_PER_TICK));
        }
    }

    @Override
    public boolean isDurationEffectTick(final int duration, final int amplification) {
        return true;
    }
}
