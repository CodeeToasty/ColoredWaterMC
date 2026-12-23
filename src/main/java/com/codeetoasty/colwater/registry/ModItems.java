package com.codeetoasty.colwater.registry;

import com.codeetoasty.colwater.ColoredWater;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ModItems {
    private static final Map<String, Item> BUCKETS = new LinkedHashMap<>();
    public static void register() {
        ModFluids.ALL.forEach((name, fluid) -> {
            var key = ResourceKey.create(Registries.ITEM, ColoredWater.id(name + "_bucket"));
            var properties = new Item.Properties().setId(key).craftRemainder(Items.BUCKET).stacksTo(1);
            BUCKETS.put(name, Registry.register(BuiltInRegistries.ITEM, key, new BucketItem(fluid, properties)));
        });
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ColoredWater.id("colwater"),
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.colwater"))
                .icon(() -> new ItemStack(BUCKETS.get("dyable_water")))
                .displayItems((parameters, output) -> BUCKETS.values().forEach(output::accept)).build());
    }
}
