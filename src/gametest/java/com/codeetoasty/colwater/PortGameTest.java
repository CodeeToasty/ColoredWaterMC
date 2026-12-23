package com.codeetoasty.colwater;

import com.codeetoasty.colwater.registry.ModBlocks;
import com.codeetoasty.colwater.registry.ModFluids;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;

public final class PortGameTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext context) {
        try (var singleplayer = context.worldBuilder().create()) {
            var server = singleplayer.getServer();
            server.runOnServer(game -> {
                var level = game.overworld();
                var player = game.getPlayerList().getPlayers().getFirst();
                BlockPos p = player.blockPosition();
                level.setBlock(p, ModBlocks.get("red").defaultBlockState(), 3);
                level.setBlock(p.above(), ModBlocks.get("red").defaultBlockState(), 3);
                if (!level.getFluidState(p).is(FluidTags.WATER)) throw new AssertionError("red is not in water tag");
                if (!level.getFluidState(p).is(FluidTags.SWIMMABLE)) throw new AssertionError("red is not swimmable");
                if (!level.getFluidState(p).isSource()) throw new AssertionError("red is not a source");
                if (ModBlocks.get("glow_red").defaultBlockState().getLightEmission() != 15) throw new AssertionError("glowing red does not emit light");
                if (ModFluids.ALL.size() != 29) throw new AssertionError("incorrect fluid count");
            });
            context.waitTicks(10);
            server.runOnServer(game -> {
                var player = game.getPlayerList().getPlayers().getFirst();
                if (!player.isInWater()) throw new AssertionError("player is not considered in water");
                if (!player.isUnderWater()) throw new AssertionError("player is not considered underwater");
            });
            context.waitTicks(10);
            System.out.println("COLWATER_GAME_TEST_OK");
        }
    }
}
