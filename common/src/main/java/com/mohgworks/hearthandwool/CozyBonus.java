package com.mohgworks.hearthandwool;

import com.mohgworks.hearthandwool.item.ModItems;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Set bonus "Cozy": with 3 or more wool pieces on and a lit campfire within 4 blocks,
 * natural health regeneration runs twice as fast (see FoodDataMixin).
 */
public final class CozyBonus {
    public static final int RADIUS = 4;
    public static final int PIECES = 3;
    private static final Map<ServerPlayer, Boolean> CACHE = new WeakHashMap<>();

    private CozyBonus() {}

    public static boolean isCozy(ServerPlayer player) {
        if (player.tickCount % 20 == 0 || !CACHE.containsKey(player)) {
            CACHE.put(player, compute(player));
        }
        return CACHE.get(player);
    }

    public static int woolPieces(ServerPlayer player) {
        int pieces = 0;
        for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
            if (player.getItemBySlot(slot).is(ModItems.COZY_CLOTHING)) pieces++;
        }
        return pieces;
    }

    private static boolean compute(ServerPlayer player) {
        if (woolPieces(player) < PIECES) return false;
        Level level = player.level();
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.CAMPFIRES) && state.getValueOrElse(CampfireBlock.LIT, false)) {
                return true;
            }
        }
        return false;
    }
}
