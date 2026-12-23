package com.codeetoasty.colwater;

import com.codeetoasty.colwater.fluid.MixedLiquidBlock;
import com.codeetoasty.colwater.registry.ModBlocks;
import com.codeetoasty.colwater.registry.ModFluids;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;

/** Exercises the fluid ticks in a real singleplayer world. */
public final class MixingGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var singleplayer = context.worldBuilder().create()) {
            var server = singleplayer.getServer();
            BlockPos origin = server.computeOnServer(game ->
                    game.getPlayerList().getPlayers().getFirst().blockPosition().offset(10, 4, 0));

            server.runOnServer(game -> {
                var level = game.overworld();
                // A one-block-wide, closed channel makes both currents meet.
                for (int x = -3; x <= 3; x++) {
                    for (int z = -1; z <= 1; z++) {
                        level.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState());
                        level.setBlockAndUpdate(origin.offset(x, 0, z),
                                (z != 0 || Math.abs(x) == 3) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
                        level.setBlockAndUpdate(origin.offset(x, 1, z), Blocks.AIR.defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(origin.offset(-2, 0, 0), ModBlocks.get("green").defaultBlockState());
                level.setBlockAndUpdate(origin.offset(2, 0, 0), ModBlocks.get("yellow").defaultBlockState());
            });

            context.waitTicks(100);
            BlockPos mixed = server.computeOnServer(game -> {
                var level = game.overworld();
                if (!level.getFluidState(origin.offset(-2, 0, 0)).isSource()
                        || !level.getFluidState(origin.offset(2, 0, 0)).isSource()) {
                    throw new AssertionError("Mixing replaced an original source");
                }
                for (int x = -1; x <= 1; x++) {
                    BlockPos pos = origin.offset(x, 0, 0);
                    var state = level.getBlockState(pos);
                    if (state.hasProperty(MixedLiquidBlock.MIXED) && state.getValue(MixedLiquidBlock.MIXED)) {
                        if (state.getFluidState().getType() != ModFluids.ALL.get("light_blue")) {
                            throw new AssertionError("The result is not light-blue water");
                        }
                        int expectedLevel = 2 - Math.abs(x);
                        if (state.getValue(LiquidBlock.LEVEL) != expectedLevel) {
                            throw new AssertionError("The mixture did not preserve the flow level");
                        }
                        return pos;
                    }
                }
                throw new AssertionError("Green and yellow did not mix");
            });

            context.waitTicks(30);
            server.runOnServer(game -> {
                var state = game.overworld().getBlockState(mixed);
                if (!state.hasProperty(MixedLiquidBlock.MIXED) || !state.getValue(MixedLiquidBlock.MIXED)) {
                    throw new AssertionError("The mixture did not persist while both colors touched it");
                }
                game.overworld().removeBlock(origin.offset(2, 0, 0), false);
            });

            context.waitTicks(100);
            server.runOnServer(game -> {
                var level = game.overworld();
                var state = level.getBlockState(mixed);
                if (state.hasProperty(MixedLiquidBlock.MIXED) && state.getValue(MixedLiquidBlock.MIXED)) {
                    throw new AssertionError("The mixture remained after the yellow flow disappeared");
                }
                if (!level.getFluidState(origin.offset(-2, 0, 0)).isSource()) {
                    throw new AssertionError("Removing yellow also removed the green source");
                }
            });
        }
    }
}
