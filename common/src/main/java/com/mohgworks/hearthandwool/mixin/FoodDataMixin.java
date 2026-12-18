package com.mohgworks.hearthandwool.mixin;

import com.mohgworks.hearthandwool.CozyBonus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cozy set bonus: the regen timer counts twice per tick, so natural regen is twice as fast. */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow private int foodLevel;
    @Shadow private int tickTimer;

    @Inject(method = "tick", at = @At("HEAD"))
    private void hearthandwool$cozyRegen(ServerPlayer player, CallbackInfo ci) {
        if (this.foodLevel >= 18 && player.canHealNaturally()
                && player.level().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION)
                && CozyBonus.isCozy(player)) {
            this.tickTimer++;
        }
    }
}
