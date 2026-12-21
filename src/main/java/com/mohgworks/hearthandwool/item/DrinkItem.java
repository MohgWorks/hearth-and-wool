package com.mohgworks.hearthandwool.item;

import com.mohgworks.hearthandwool.HearthAndWool;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A warm drink in a mug. Drinking it thaws you right away (the freeze meter drops to zero),
 * gives its effects and hands the empty mug back. Honey milk also cures Slowness.
 */
public class DrinkItem extends Item {
    private final List<MobEffectInstance> effects;
    private final boolean curesSlowness;

    public DrinkItem(final Item.Properties properties, final boolean curesSlowness, final List<MobEffectInstance> effects) {
        super(properties);
        this.effects = effects;
        this.curesSlowness = curesSlowness;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public UseAnim getUseAnimation(final ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(final ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity entity) {
        boolean wasFreezing = entity.getTicksFrozen() > 0;
        Player player = entity instanceof Player p ? p : null;
        boolean creative = player != null && player.getAbilities().instabuild;
        ItemStack rest = stack;
        if (stack.isEdible()) {
            rest = super.finishUsingItem(stack, level, entity); // eats: hunger, saturation, shrinks the stack
        } else {
            if (player != null) player.awardStat(Stats.ITEM_USED.get(this));
            if (!creative) stack.shrink(1);
        }
        if (!level.isClientSide()) {
            entity.setTicksFrozen(0);
            if (this.curesSlowness) entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            for (MobEffectInstance effect : this.effects) {
                entity.addEffect(new MobEffectInstance(effect));
            }
            if (wasFreezing && entity instanceof ServerPlayer serverPlayer) {
                Advancement toasty = serverPlayer.server.getAdvancements().getAdvancement(HearthAndWool.id("toasty"));
                if (toasty != null) serverPlayer.getAdvancements().award(toasty, "toasty");
            }
        }
        if (creative) return rest;
        ItemStack mug = new ItemStack(ModItems.MUG);
        if (rest.isEmpty()) return mug;
        if (player != null && !player.getInventory().add(mug)) player.drop(mug, false);
        return rest;
    }
}
