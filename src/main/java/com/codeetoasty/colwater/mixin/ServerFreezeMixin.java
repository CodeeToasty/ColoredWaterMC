package com.codeetoasty.colwater.mixin;

import com.codeetoasty.colwater.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public abstract class ServerFreezeMixin {
    @Redirect(method = "tickPrecipitation", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0))
    private boolean colwater$freezeColored(ServerLevel level, BlockPos pos, BlockState state) {
        var ice = ModBlocks.iceFor(level.getBlockState(pos).getBlock());
        return level.setBlockAndUpdate(pos, ice == null ? state : ice.defaultBlockState());
    }
}
