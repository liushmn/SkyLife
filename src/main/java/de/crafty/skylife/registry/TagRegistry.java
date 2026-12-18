package de.crafty.skylife.registry;

import de.crafty.skylife.SkyLife;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class TagRegistry {

    public static final TagKey<Block> MINEABLE_WITH_HAMMER = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(SkyLife.MODID, "mineable_with_hammer"));


    public static final TagKey<Item> HAMMERS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "hammers"));
    public static final TagKey<Item> RESSOURCE_WHEAT = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "ressource_wheat"));
    public static final TagKey<Item> NETHER_WHEAT = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "nether_wheat"));
    public static final TagKey<Item> BRIQUETTES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "briquettes"));

    public static final TagKey<Item> WOODEN_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "wooden_tools"));
    public static final TagKey<Item> STONE_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "stone_tools"));
    public static final TagKey<Item> COPPER_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "copper_tools"));
    public static final TagKey<Item> IRON_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "iron_tools"));
    public static final TagKey<Item> GOLD_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "golden_tools"));
    public static final TagKey<Item> DIAMOND_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "diamond_tools"));
    public static final TagKey<Item> NETHERITE_TOOLS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SkyLife.MODID, "netherite_tools"));


    public static final TagKey<ConfiguredFeature<?, ?>> SKYBLOCK_FEATURES = TagKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(SkyLife.MODID, "skyblock_features"));
    public static final TagKey<StructureSet> SKYBLOCK_STRUCTURES = TagKey.create(Registries.STRUCTURE_SET, Identifier.fromNamespaceAndPath(SkyLife.MODID, "skyblock_structure_sets"));


    public static final TagKey<Biome> HAS_OAK_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_oak_island_spawn"));
    public static final TagKey<Biome> HAS_BIRCH_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_birch_island_spawn"));
    public static final TagKey<Biome> HAS_SPRUCE_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_spruce_island_spawn"));
    public static final TagKey<Biome> HAS_DARK_OAK_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_dark_oak_island_spawn"));
    public static final TagKey<Biome> HAS_JUNGLE_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_jungle_island_spawn"));
    public static final TagKey<Biome> HAS_ACACIA_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_acacia_island_spawn"));
    public static final TagKey<Biome> HAS_MANGROVE_ISLAND_SPAWN = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(SkyLife.MODID, "has_mangrove_island_spawn"));


}
