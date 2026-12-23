package com.codeetoasty.colwater;
import com.codeetoasty.colwater.registry.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
public class ColoredWater implements ModInitializer {
    public static final String MOD_ID = "colwater";
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(MOD_ID, path); }
    @Override public void onInitialize() {
        ModParticles.register();
        ModFluids.register();
        ModBlocks.register();
        ModItems.register();
    }
}
