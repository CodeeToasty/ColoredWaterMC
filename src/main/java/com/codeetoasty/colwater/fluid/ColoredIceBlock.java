package com.codeetoasty.colwater.fluid;

import com.codeetoasty.colwater.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class ColoredIceBlock extends IceBlock {
    private final String fluidName;
    public ColoredIceBlock(String fluidName, BlockBehaviour.Properties properties) {
        super(properties);
        this.fluidName = fluidName;
    }
    @Override public BlockState meltsInto() { return ModBlocks.get(fluidName).defaultBlockState(); }
    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!fluidName.startsWith("glow_")) {
            super.randomTick(state, level, pos, random);
        } else if (ExternalBlockLight.exceeds(level, pos, 11 - state.getLightDampening())) {
            melt(state, level, pos);
        }
    }
}
