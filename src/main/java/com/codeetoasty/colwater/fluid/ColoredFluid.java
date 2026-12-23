package com.codeetoasty.colwater.fluid;

import com.codeetoasty.colwater.registry.ModBlocks;
import com.codeetoasty.colwater.registry.ModFluids;
import com.codeetoasty.colwater.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

/** A water-like fluid whose source blocks never multiply. */
public final class ColoredFluid extends WaterFluid {
    private final String name;
    public ColoredFluid(String name, Fluid.Properties properties) { super(properties); this.name = name; }
    @Override protected boolean canConvertToSource(ServerLevel level) { return false; }
    @Override public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) { return false; }
    @Override protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        var blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }
    @Override public BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.get(name).defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {
        if (blockState.hasProperty(MixedLiquidBlock.MIXED) && blockState.getValue(MixedLiquidBlock.MIXED)) {
            MixingRule.Contact contact = contact(level, pos);
            if (contact == MixingRule.Contact.INACTIVE) {
                level.removeBlock(pos, false);
            } else {
                level.scheduleTick(pos, this, getTickDelay(level));
                if (contact == MixingRule.Contact.ACTIVE) spread(level, pos, blockState, fluidState);
            }
            return;
        }

        if ((name.equals("green") || name.equals("yellow"))
                && blockState.getBlock() instanceof LiquidBlock
                && MixingRule.canReplace(fluidState.isSource(), contact(level, pos))) {
            BlockState mixed = ModBlocks.get("light_blue").defaultBlockState()
                    .setValue(LiquidBlock.LEVEL, blockState.getValue(LiquidBlock.LEVEL))
                    .setValue(MixedLiquidBlock.MIXED, true);
            level.setBlockAndUpdate(pos, mixed);
            level.scheduleTick(pos, mixed.getFluidState().getType(), getTickDelay(level));
            return;
        }

        super.tick(level, pos, blockState, fluidState);
    }

    private static MixingRule.Contact contact(ServerLevel level, BlockPos pos) {
        boolean green = false;
        boolean yellow = false;
        boolean unloadedNeighbor = false;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) {
                unloadedNeighbor = true;
                continue;
            }
            Fluid fluid = level.getFluidState(neighbor).getType();
            green |= fluid == ModFluids.ALL.get("green");
            yellow |= fluid == ModFluids.ALL.get("yellow");
        }
        return MixingRule.contact(green, yellow, unloadedNeighbor);
    }

    @Override public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
        if (name.startsWith("glow_")) {
            BlockPos above = pos.above();
            if (level.getBlockState(above).isAir() && random.nextInt(25) == 0) {
                level.addParticle(ModParticles.get(name.substring(5), "suspart"), pos.getX()+random.nextDouble(), pos.getY()+1.0, pos.getZ()+random.nextDouble(), 0, 0, 0);
            }
        } else {
            super.animateTick(level, pos, state, random);
        }
    }
}
