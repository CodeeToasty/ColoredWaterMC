package com.codeetoasty.colwater.mixin;

import com.codeetoasty.colwater.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.SnowAndFreezeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SnowAndFreezeFeature.class)
public abstract class WorldgenFreezeMixin {
    @Redirect(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/WorldGenLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 0))
    private boolean colwater$freezeColored(WorldGenLevel level, BlockPos pos, BlockState state, int flags) {
        var ice = ModBlocks.iceFor(level.getBlockState(pos).getBlock());
        return level.setBlock(pos, ice == null ? state : ice.defaultBlockState(), flags);
    }
}
