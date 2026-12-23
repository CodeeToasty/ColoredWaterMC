package com.codeetoasty.colwater.fluid;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FlowingFluid;

/** Marks temporary mixtures without introducing a different block or fluid. */
public final class MixedLiquidBlock extends LiquidBlock {
    public static final BooleanProperty MIXED = BooleanProperty.create("mixed");

    public MixedLiquidBlock(FlowingFluid fluid, BlockBehaviour.Properties properties) {
        super(fluid, properties);
        registerDefaultState(defaultBlockState().setValue(MIXED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MIXED);
    }
}
