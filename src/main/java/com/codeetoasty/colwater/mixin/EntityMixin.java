package com.codeetoasty.colwater.mixin;

import com.codeetoasty.colwater.ColoredWater;
import com.codeetoasty.colwater.fluid.ColoredFluid;
import com.codeetoasty.colwater.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    private static final TagKey<Fluid> COLWATER = TagKey.create(Registries.FLUID, ColoredWater.id("colored_water"));
    @Shadow @Final protected EntityFluidInteraction fluidInteraction;
    @Shadow protected abstract void doWaterSplashEffect();
    @Inject(method="isInWater", at=@At("RETURN"), cancellable=true)
    private void colwater$isInWater(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && fluidInteraction.isInFluid(COLWATER)) cir.setReturnValue(true);
    }
    @Inject(method="isUnderWater", at=@At("RETURN"), cancellable=true)
    private void colwater$isUnderWater(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && fluidInteraction.isEyeInFluid(COLWATER)) cir.setReturnValue(true);
    }
    @Inject(method="onEnterFluid", at=@At("TAIL"))
    private void colwater$onEnterFluid(Holder<Fluid> fluid, CallbackInfo ci) {
        if (fluid.value() instanceof ColoredFluid) doWaterSplashEffect();
    }
    @ModifyArg(method="doWaterSplashEffect", at=@At(value="INVOKE", target="Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"), index=0)
    private ParticleOptions colwater$particle(ParticleOptions particle) {
        Entity entity = (Entity)(Object)this;
        BlockPos pos = fluidInteraction.getFluidPos(FluidTags.WATER);
        if (pos == null) return particle;
        Fluid fluid = entity.level().getFluidState(pos).getType();
        if (!(fluid instanceof ColoredFluid)) return particle;
        String name = BuiltInRegistries.FLUID.getKey(fluid).getPath();
        if (name.startsWith("glow_")) name = name.substring(5);
        String kind = particle == ParticleTypes.BUBBLE ? "bubble" : particle == ParticleTypes.SPLASH ? "splash" : null;
        if (kind == null || name.equals("dyable_water")) return particle;
        return ModParticles.get(name, kind);
    }
}
