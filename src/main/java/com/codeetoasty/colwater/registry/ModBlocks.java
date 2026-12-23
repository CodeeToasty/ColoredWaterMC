package com.codeetoasty.colwater.registry;

import com.codeetoasty.colwater.ColoredWater;
import com.codeetoasty.colwater.fluid.MixedLiquidBlock;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static Block get(String name) { return BLOCKS.get(name); }
    public static void register() {
        ModFluids.ALL.forEach((name, fluid) -> {
            var key = ResourceKey.create(Registries.BLOCK, ColoredWater.id(name));
            var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).setId(key);
            if (name.startsWith("glow_")) properties.lightLevel(state -> 15);
            Block block = name.equals("light_blue")
                    ? new MixedLiquidBlock(fluid, properties)
                    : new LiquidBlock(fluid, properties) {};
            BLOCKS.put(name, Registry.register(BuiltInRegistries.BLOCK, key, block));
        });
    }
}
