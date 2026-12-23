package com.codeetoasty.colwater.registry;

import com.codeetoasty.colwater.ColoredWater;
import com.codeetoasty.colwater.fluid.ColoredFluid;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;

public final class ModFluids {
    public static final Map<String, ColoredFluid> ALL = new LinkedHashMap<>();
    public static void register() {
        create("dyable_water");
        for (String color : ModColors.COLORS.keySet().stream().sorted().toList()) { create(color); create("glow_" + color); }
    }
    private static void create(String name) {
        var bucket = ResourceKey.create(Registries.ITEM, ColoredWater.id(name + "_bucket"));
        var props = Fluid.Properties.of().bucketItem(bucket).soundEvent(SoundEvents.BUCKET_FILL)
                .dripParticle(ParticleTypes.DRIPPING_WATER).explosionResistance(100.0F).drag(0.8F)
                .fogType(FogType.WATER).useCameraPositionForFogDetection().fallDistanceMultiplier(0.0F)
                .dripstoneTransferProbability(0.17578125).pathfindable();
        ALL.put(name, Registry.register(BuiltInRegistries.FLUID, ColoredWater.id(name), new ColoredFluid(name, props)));
    }
}
