package com.xkingdark.kingsveinminer.items;

import com.xkingdark.kingsveinminer.Main;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

public class Enchantments {
    public static final ResourceKey<Enchantment> VEIN_MINER = keyOf("vein_miner");
    public static final ResourceKey<Enchantment> TREE_CAPITATOR = keyOf("tree_capitator");

    private static ResourceKey<Enchantment> keyOf(String id) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(Main.MOD_ID, id));
    }

    public static boolean hasEnchantment(Level level, ItemStack itemStack, ResourceKey<Enchantment> key) {
        Registry<Enchantment> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder.Reference<Enchantment> enchantment = registry.getOrThrow(key);

        return itemStack.getEnchantments().getLevel(enchantment) > 0;
    }
}
