package com.codeetoasty.colwater.registry;
import com.codeetoasty.colwater.ColoredWater;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
public final class ModParticles {
    private static final Map<String, SimpleParticleType> PARTICLES = new HashMap<>();
    public static SimpleParticleType get(String color, String type) { return PARTICLES.get(color + "_" + type); }
    public static void register() {
        for (String color : ModColors.COLORS.keySet().stream().sorted().toList()) for (String type : new String[]{"splash", "bubble", "suspart"}) {
            String name = color + "_" + type;
            PARTICLES.put(name, Registry.register(BuiltInRegistries.PARTICLE_TYPE, ColoredWater.id(name), FabricParticleTypes.simple(true)));
        }
    }
}
