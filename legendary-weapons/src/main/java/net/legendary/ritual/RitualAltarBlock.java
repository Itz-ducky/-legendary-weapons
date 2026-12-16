package net.legendary.ritual;

import net.legendary.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RitualAltarBlock extends Block implements BlockEntityProvider {
    public RitualAltarBlock(Settings s) { super(s); }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new RitualAltarBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient() || type != ModBlocks.ALTAR_BE) return null;
        return (w, p, s, be) -> RitualAltarBlockEntity.tick(w, p, s, (RitualAltarBlockEntity) be);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world instanceof ServerWorld sw && world.getBlockEntity(pos) instanceof RitualAltarBlockEntity be) {
            be.interact(sw, player);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (world instanceof ServerWorld sw && world.getBlockEntity(pos) instanceof RitualAltarBlockEntity be) {
            be.cancelAndRefund(sw, pos); // breaking the altar cancels a running ritual and returns the materials
        }
        return super.onBreak(world, pos, state, player);
    }
}
