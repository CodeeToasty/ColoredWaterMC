package com.codeetoasty.colwater.render;

import com.codeetoasty.colwater.registry.*;
import com.codeetoasty.colwater.particle.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public final class ColoredWaterClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ModFluids.ALL.forEach((name, fluid) -> {
            int color = name.equals("dyable_water") ? 0xffffff : ModColors.COLORS.get(name.startsWith("glow_") ? name.substring(5) : name);
            var still = new Material(Identifier.withDefaultNamespace("block/water_still"), true);
            var flowing = new Material(Identifier.withDefaultNamespace("block/water_flow"), true);
            var overlay = new Material(Identifier.withDefaultNamespace("block/water_overlay"), true);
            FluidRenderingRegistry.register(fluid, new FluidModel.Unbaked(still, flowing, overlay, state -> 0xff000000 | color));
            FluidRenderingRegistry.setBlockTransparency(ModBlocks.get(name), true);
        });
        ModColors.COLORS.forEach((name, color) -> {
            float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
            var registry = ParticleProviderRegistry.getInstance();
            registry.register(ModParticles.get(name, "bubble"), sprites -> new ColBubble.Factory(sprites, r, g, b));
            registry.register(ModParticles.get(name, "splash"), sprites -> new ColSplash.SplashFactory(sprites, r, g, b));
            registry.register(ModParticles.get(name, "suspart"), sprites -> new ColSusp.Factory(sprites, r, g, b));
        });
    }
}
