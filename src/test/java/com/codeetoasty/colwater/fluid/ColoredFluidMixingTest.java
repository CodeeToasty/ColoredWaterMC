package com.codeetoasty.colwater.fluid;

import com.codeetoasty.colwater.registry.ModBlocks;
import com.codeetoasty.colwater.registry.ModFluids;
import net.minecraft.SharedConstants;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ColoredFluidMixingTest {
    private static final BlockPos POS = new BlockPos(0, 64, 0);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ModFluids.register();
        ModBlocks.register();
    }

    private ServerLevel world() {
        ServerLevel level = mock(ServerLevel.class);
        when(level.hasChunkAt(any(BlockPos.class))).thenReturn(true);
        when(level.getFluidState(any(BlockPos.class))).thenReturn(Fluids.EMPTY.defaultFluidState());
        BlockState barrier = mock(BlockState.class);
        when(barrier.getBlock()).thenReturn(Blocks.STONE);
        when(barrier.getFluidState()).thenReturn(Fluids.EMPTY.defaultFluidState());
        when(barrier.getCollisionShape(any(), any(BlockPos.class))).thenReturn(Shapes.block());
        when(level.getBlockState(any(BlockPos.class))).thenReturn(barrier);
        return level;
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 11})
    void meetingCurrentsBecomeLightBlueWithoutChangingTheirLevel(int originalLevel) {
        ServerLevel level = world();
        BlockState green = ModBlocks.get("green").defaultBlockState().setValue(LiquidBlock.LEVEL, originalLevel);
        when(level.getFluidState(POS.west())).thenReturn(ModFluids.ALL.get("green").getSource());
        when(level.getFluidState(POS.east())).thenReturn(ModFluids.ALL.get("yellow").getSource());

        ModFluids.ALL.get("green").tick(level, POS, green, green.getFluidState());

        ArgumentCaptor<BlockState> result = ArgumentCaptor.forClass(BlockState.class);
        verify(level).setBlockAndUpdate(eq(POS), result.capture());
        assertSame(ModBlocks.get("light_blue"), result.getValue().getBlock());
        assertTrue(result.getValue().getValue(MixedLiquidBlock.MIXED));
        assertEquals(originalLevel, result.getValue().getValue(LiquidBlock.LEVEL));
        assertFalse(result.getValue().getFluidState().isSource());
        assertEquals(green.getFluidState().isFalling(), result.getValue().getFluidState().isFalling());
    }

    @Test
    void everyIceVariantRestoresItsOriginalFluidAndGlowingIceEmitsLight() {
        ModFluids.ALL.forEach((name, fluid) -> {
            var ice = (ColoredIceBlock) ModBlocks.getIce(name);
            assertSame(fluid, ice.meltsInto().getFluidState().getType(), name);
            assertEquals(name.startsWith("glow_") ? 15 : 0, ice.defaultBlockState().getLightEmission(), name);
            assertSame(ice, ModBlocks.iceFor(ModBlocks.get(name)), name);
        });
    }

    @Test
    void glowingIceIgnoresItsOwnLightButDetectsExternalLightAndObstructions() {
        ServerLevel level = mock(ServerLevel.class);
        when(level.hasChunkAt(any(BlockPos.class))).thenReturn(true);
        when(level.getBlockState(any(BlockPos.class))).thenReturn(Blocks.AIR.defaultBlockState());
        BlockState ice = ModBlocks.getIce("glow_green").defaultBlockState();
        when(level.getBlockState(POS)).thenReturn(ice);
        int threshold = 11 - ice.getLightDampening();
        assertFalse(ExternalBlockLight.exceeds(level, POS, threshold));
        when(level.getBlockState(POS.east())).thenReturn(Blocks.GLOWSTONE.defaultBlockState());
        assertTrue(ExternalBlockLight.exceeds(level, POS, threshold));
        when(level.getBlockState(any(BlockPos.class))).thenReturn(Blocks.STONE.defaultBlockState());
        when(level.getBlockState(POS)).thenReturn(ice);
        when(level.getBlockState(POS.east().east())).thenReturn(Blocks.GLOWSTONE.defaultBlockState());
        assertFalse(ExternalBlockLight.exceeds(level, POS, threshold));
    }

    @Test
    void mixtureAndFlowLevelSurviveBlockStateSerialization() {
        BlockState mixed = ModBlocks.get("light_blue").defaultBlockState()
                .setValue(LiquidBlock.LEVEL, 11).setValue(MixedLiquidBlock.MIXED, true);
        var saved = BlockState.CODEC.encodeStart(JsonOps.INSTANCE, mixed).getOrThrow();
        BlockState loaded = BlockState.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        assertEquals(mixed, loaded);
    }

    @Test
    void originalSourcesAreNotReplaced() {
        ServerLevel level = world();
        BlockState green = ModBlocks.get("green").defaultBlockState();
        when(level.getFluidState(POS.west())).thenReturn(ModFluids.ALL.get("green").getSource());
        when(level.getFluidState(POS.east())).thenReturn(ModFluids.ALL.get("yellow").getSource());

        ModFluids.ALL.get("green").tick(level, POS, green, green.getFluidState());

        verify(level, never()).setBlockAndUpdate(eq(POS), any(BlockState.class));
    }

    @Test
    void mixtureRemainsWhenBothColorsTouchIt() {
        ServerLevel level = world();
        BlockState mixed = ModBlocks.get("light_blue").defaultBlockState()
                .setValue(LiquidBlock.LEVEL, 2).setValue(MixedLiquidBlock.MIXED, true);
        when(level.getFluidState(POS.west())).thenReturn(ModFluids.ALL.get("green").getSource());
        when(level.getFluidState(POS.east())).thenReturn(ModFluids.ALL.get("yellow").getSource());

        ModFluids.ALL.get("light_blue").tick(level, POS, mixed, mixed.getFluidState());

        verify(level, never()).removeBlock(eq(POS), anyBoolean());
    }

    @Test
    void mixtureDisappearsWhenAColorNoLongerTouchesIt() {
        ServerLevel level = world();
        BlockState mixed = ModBlocks.get("light_blue").defaultBlockState()
                .setValue(LiquidBlock.LEVEL, 2).setValue(MixedLiquidBlock.MIXED, true);
        when(level.getFluidState(POS.west())).thenReturn(ModFluids.ALL.get("green").getSource());

        ModFluids.ALL.get("light_blue").tick(level, POS, mixed, mixed.getFluidState());

        verify(level).removeBlock(POS, false);
    }

    @Test
    void mixtureIsRetainedWhenANeighboringChunkIsUnloaded() {
        ServerLevel level = world();
        BlockState mixed = ModBlocks.get("light_blue").defaultBlockState()
                .setValue(LiquidBlock.LEVEL, 2).setValue(MixedLiquidBlock.MIXED, true);
        when(level.hasChunkAt(POS.east())).thenReturn(false);

        ModFluids.ALL.get("light_blue").tick(level, POS, mixed, mixed.getFluidState());

        verify(level, never()).removeBlock(any(BlockPos.class), anyBoolean());
    }
}
