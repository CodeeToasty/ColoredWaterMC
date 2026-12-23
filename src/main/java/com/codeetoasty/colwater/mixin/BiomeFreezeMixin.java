package com.codeetoasty.colwater.mixin;

import com.codeetoasty.colwater.fluid.ColoredFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Biome.class)
public abstract class BiomeFreezeMixin {
    @Redirect(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSourceOfType(Lnet/minecraft/world/level/material/Fluid;)Z"))
    private boolean colwater$canFreeze(FluidState state, Fluid fluid) {
        return state.isSourceOfType(fluid) || (state.getType() instanceof ColoredFluid && state.isSource());
    }
    @Redirect(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getBrightness(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I"))
    private int colwater$freezeLight(LevelReader level, LightLayer layer, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.getFluidState().getType() instanceof ColoredFluid && state.getLightEmission() > 0) return 0;
        return level.getBrightness(layer, pos);
    }
}
