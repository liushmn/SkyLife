package de.crafty.skylife.eiv;

import de.crafty.eiv.common.api.IExtendedItemViewIntegration;
import de.crafty.eiv.common.api.recipe.ItemView;
import de.crafty.eiv.common.recipe.ItemViewRecipes;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.block.LeafPressBlock;
import de.crafty.skylife.config.HammerConfig;
import de.crafty.skylife.config.SkyLifeConfigs;
import de.crafty.skylife.eiv.recipes.fluid_conversion.FluidConversionServerRecipe;
import de.crafty.skylife.eiv.recipes.fluid_conversion.FluidConversionViewRecipe;
import de.crafty.skylife.eiv.recipes.hammering.HammeringServerRecipe;
import de.crafty.skylife.eiv.recipes.hammering.HammeringViewRecipe;
import de.crafty.skylife.eiv.recipes.item_melting.ItemMeltingServerRecipe;
import de.crafty.skylife.eiv.recipes.item_melting.ItemMeltingViewRecipe;
import de.crafty.skylife.eiv.recipes.leafpress.LeafPressServerRecipe;
import de.crafty.skylife.eiv.recipes.leafpress.LeafPressViewRecipe;
import de.crafty.skylife.eiv.recipes.loot_gem.LootGemServerRecipe;
import de.crafty.skylife.eiv.recipes.loot_gem.LootGemViewRecipe;
import de.crafty.skylife.eiv.recipes.melting.BlockMeltingServerRecipe;
import de.crafty.skylife.eiv.recipes.melting.BlockMeltingViewRecipe;
import de.crafty.skylife.eiv.recipes.oil_processing.OilProcessingServerRecipe;
import de.crafty.skylife.eiv.recipes.oil_processing.OilProcessingViewRecipe;
import de.crafty.skylife.eiv.recipes.sheeps.ResourceSheepServerRecipe;
import de.crafty.skylife.eiv.recipes.sheeps.ResourceSheepViewRecipe;
import de.crafty.skylife.eiv.recipes.transformation.BlockTransformationServerRecipe;
import de.crafty.skylife.eiv.recipes.transformation.BlockTransformationViewRecipe;
import de.crafty.skylife.entity.ResourceSheepEntity;
import de.crafty.skylife.item.LootGemItem;
import de.crafty.skylife.registry.BlockRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class EivIntegration implements IExtendedItemViewIntegration {


    public static final Identifier SKYLIFE_VIEW_ICONS = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/gui/skylife_view_icons.png");

    @Override
    public void onIntegrationInitialize() {

        ItemView.addRecipeProvider(list -> {

            HashMap<List<HammerConfig.HammerDrop>, List<Block>> groups = new HashMap<>();

            SkyLifeConfigs.HAMMER.getDrops().forEach((block, hammerDrops) -> {
                if (groups.containsKey(hammerDrops)) {
                    groups.get(hammerDrops).add(block);
                    return;
                }
                ArrayList<Block> group = new ArrayList<>();
                group.add(block);
                groups.put(hammerDrops, group);
            });

            groups.forEach((hammerDrops, blocks) -> {
                list.add(new HammeringServerRecipe(blocks, hammerDrops));
            });

        });

        ItemView.addRecipeProvider(list -> {

            SkyLifeConfigs.FLUID_CONVERSION.getConversions().forEach((input, fluidDrops) -> {
                list.add(new FluidConversionServerRecipe(input, fluidDrops));
            });

        });

        ItemView.addRecipeProvider(list -> {
            list.add(new LeafPressServerRecipe(LeafPressBlock.VALID_LEAVES, 0.25f, new ItemStack(BlockRegistry.DRIED_LEAVES)));
        });

        ItemView.addRecipeProvider(list -> {

            SkyLifeConfigs.BLOCK_MELTING.getMeltables().forEach((meltable, meltingRecipe) -> {
                meltingRecipe.heatSources().forEach(heatSource -> {
                    list.add(new BlockMeltingServerRecipe(meltable, meltingRecipe.meltingResult(), heatSource));
                });
            });

        });

        ItemView.addRecipeProvider(list -> {

            SkyLifeConfigs.ITEM_MELTING.getMeltingResults().forEach((meltable, meltingResult) -> {
                list.add(new ItemMeltingServerRecipe(meltable, meltingResult));
            });

        });

        ItemView.addRecipeProvider(list -> {

            list.add(new OilProcessingServerRecipe(
                    SkyLifeConfigs.OIL_PROCESSING.getNoPI_requiredLiquid(),
                    ItemStack.EMPTY,
                    new ItemStack(SkyLifeConfigs.OIL_PROCESSING.getNoPI_result(), SkyLifeConfigs.OIL_PROCESSING.getNoPI_count()),
                    SkyLifeConfigs.OIL_PROCESSING.getNoPI_processingTime()
            ));

            SkyLifeConfigs.OIL_PROCESSING.getProcessingRecipes().forEach((item, processingRecipe) -> {
                list.add(new OilProcessingServerRecipe(processingRecipe.liquidAmount(), new ItemStack(item), new ItemStack(processingRecipe.output(), processingRecipe.outputCount()), processingRecipe.processingTime()));
            });

        });

        ItemView.addRecipeProvider(list -> {
            for (ResourceSheepEntity.Type type : ResourceSheepEntity.Type.values()) {
                list.add(new ResourceSheepServerRecipe(type));
            }
        });

        ItemView.addRecipeProvider(list -> {

            SkyLifeConfigs.BLOCK_TRANSFORMATION.getTransformations().forEach((converter, blockTransformations) -> {
                blockTransformations.forEach(blockTransformation -> {
                    list.add(new BlockTransformationServerRecipe(blockTransformation.block(), blockTransformation.representable().isEmpty() ? new ItemStack(converter) : blockTransformation.representable().get().create(), blockTransformation.result().getBlock()));
                });
            });

        });

        ItemView.addRecipeProvider(list -> {

            SkyLifeConfigs.LOOT_GEM.getGems().forEach((item, lootContent) -> {
                list.add(new LootGemServerRecipe(item, lootContent));
            });

        });


        ItemView.registerRecipeWrapper(HammeringServerRecipe.TYPE, iEivServerModRecipe -> {
            HammeringServerRecipe recipe = (HammeringServerRecipe) iEivServerModRecipe;
            return List.of(new HammeringViewRecipe(recipe.getBlocks(), recipe.getHammerDrops()));
        });

        ItemView.registerRecipeWrapper(FluidConversionServerRecipe.TYPE, iEivServerModRecipe -> {
            FluidConversionServerRecipe recipe = (FluidConversionServerRecipe) iEivServerModRecipe;
            List<FluidConversionViewRecipe> viewRecipes = new ArrayList<>();

            HashMap<Fluid, List<ItemStack>> items = new HashMap<>();

            recipe.getDrops().forEach(lavaDrop -> {
                for (int i = lavaDrop.min(); i <= lavaDrop.max(); i++) {
                    List<ItemStack> itemDrops = items.getOrDefault(lavaDrop.requiredFluid(), new ArrayList<>());
                    itemDrops.add(new ItemStack(lavaDrop.output(), i));
                    items.put(lavaDrop.requiredFluid(), itemDrops);
                }
            });

            items.forEach((fluid, itemStacks) -> {
                viewRecipes.add(new FluidConversionViewRecipe(recipe.getIngredient(), fluid, itemStacks));
            });

            return viewRecipes;
        });

        ItemView.registerRecipeWrapper(LeafPressServerRecipe.TYPE, iEivServerModRecipe -> {
            LeafPressServerRecipe recipe = (LeafPressServerRecipe) iEivServerModRecipe;

            return List.of(new LeafPressViewRecipe(recipe.getInputs(), recipe.getAmount(), recipe.getOutput()));
        });

        ItemView.registerRecipeWrapper(BlockMeltingServerRecipe.TYPE, iEivServerModRecipe -> {
            BlockMeltingServerRecipe recipe = (BlockMeltingServerRecipe) iEivServerModRecipe;
            return List.of(new BlockMeltingViewRecipe(recipe.getMeltable(), recipe.getLiquid(), recipe.getHeatSource()));
        });

        ItemView.registerRecipeWrapper(ItemMeltingServerRecipe.TYPE, iEivServerModRecipe -> {
            ItemMeltingServerRecipe recipe = (ItemMeltingServerRecipe) iEivServerModRecipe;
            return List.of(new ItemMeltingViewRecipe(recipe.getMeltable(), recipe.getMeltingResult()));
        });

        ItemView.registerRecipeWrapper(OilProcessingServerRecipe.TYPE, iEivServerModRecipe -> {
            OilProcessingServerRecipe recipe = (OilProcessingServerRecipe) iEivServerModRecipe;

            return List.of(new OilProcessingViewRecipe(recipe.getLiquidAmount(), recipe.getProcessingItem(), recipe.getResult(), recipe.getProcessingTime()));

        });

        ItemView.registerRecipeWrapper(ResourceSheepServerRecipe.TYPE, iEivServerModRecipe -> {
            ResourceSheepServerRecipe recipe = (ResourceSheepServerRecipe) iEivServerModRecipe;
            return List.of(new ResourceSheepViewRecipe(recipe.getSheepType()));
        });

        ItemView.registerRecipeWrapper(BlockTransformationServerRecipe.TYPE, iEivServerModRecipe -> {
            BlockTransformationServerRecipe recipe = (BlockTransformationServerRecipe) iEivServerModRecipe;

            return List.of(new BlockTransformationViewRecipe(recipe.getBase(), recipe.getConverter(), recipe.getResult()));

        });

        ItemView.registerRecipeWrapper(LootGemServerRecipe.TYPE, iEivServerModRecipe -> {
            LootGemServerRecipe recipe = (LootGemServerRecipe) iEivServerModRecipe;
            List<LootGemViewRecipe> viewRecipes = new ArrayList<>();

            List<LootGemItem.LootEntry> entries = new ArrayList<>(recipe.getLoot().lootEntries());

            while (!entries.isEmpty()) {
                List<LootGemItem.LootEntry> list = new ArrayList<>();
                for(int i = 0; i < Math.min(entries.size(), 27); i++){
                    list.add(entries.get(i));
                }

                entries.removeAll(list);
                viewRecipes.add(new LootGemViewRecipe(recipe.getGem(), new LootGemItem.LootContent(list, recipe.getLoot().entityChances())));
            }

            return viewRecipes;
        });
    }
}
