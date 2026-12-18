package de.crafty.skylife;

import de.crafty.skylife.blockentities.renderer.*;
import de.crafty.skylife.blockentities.renderer.fluid.FluidPipeRenderer;
import de.crafty.skylife.blockentities.renderer.fluid.FluidStorageRenderer;
import de.crafty.skylife.blockentities.renderer.machines.*;
import de.crafty.skylife.client.model.entity.ResourceSheepEntityFurModel;
import de.crafty.skylife.client.model.entity.ResourceSheepEntityModel;
import de.crafty.skylife.client.renderer.entity.ResourceSheepRenderer;
import de.crafty.skylife.inventory.screens.BlockBreakerScreen;
import de.crafty.skylife.inventory.screens.FluxFurnaceScreen;
import de.crafty.skylife.inventory.screens.OilProcessorScreen;
import de.crafty.skylife.inventory.screens.SolidFluidMergerScreen;
import de.crafty.skylife.item.conditional.MobFilled;
import de.crafty.skylife.registry.*;
import de.crafty.skylife.network.SkyLifeNetworkClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import java.util.List;

public class SkyLifeClient implements ClientModInitializer {


    private static SkyLifeClient instance;

    @Override
    public void onInitializeClient() {
        instance = this;

        //TODO maybe add cool overlays?
        FluidRenderingRegistry.register(FluidRegistry.MOLTEN_OBSIDIAN, FluidRegistry.MOLTEN_OBSIDIAN_FLOWING, new FluidModel.Unbaked(
                new Material(Identifier.fromNamespaceAndPath(SkyLife.MODID, "block/molten_obsidian_still")),
                new Material(Identifier.fromNamespaceAndPath(SkyLife.MODID, "block/molten_obsidian_flow")),
                null,
                null
        ));

        FluidRenderingRegistry.register(FluidRegistry.OIL, FluidRegistry.OIL_FLOWING, new FluidModel.Unbaked(
                new Material(Identifier.fromNamespaceAndPath(SkyLife.MODID, "block/oil_still")),
                new Material(Identifier.fromNamespaceAndPath(SkyLife.MODID, "block/oil_flow")),
                null,
                null
        ));

        ConditionalItemModelProperties.ID_MAPPER.put(Identifier.fromNamespaceAndPath(SkyLife.MODID, "mob_filled"), MobFilled.MAP_CODEC);

        //Correct water tinting
        BlockColorRegistry.register(List.of(BlockTintSources.constant(-1), BlockTintSources.water()), BlockRegistry.LEAF_PRESS);


        //Entities
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP, ResourceSheepEntityModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP_FUR, ResourceSheepEntityFurModel::createFurLayer);

        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP_BABY, ResourceSheepEntityModel::createBabyBodyLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP_BABY_FUR, ResourceSheepEntityFurModel::createBabyFurLayer);


        //BlockEntities
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.ENERGY_STORAGE_CORE, EnergyStorageRenderer::createCoreLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.BLOCK_BREAKER_CHAIN, BlockBreakerRenderer::createChainLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.OIL_PROCESSOR_BURNING_INDICATOR, OilProcessorRenderer::createBurningLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.OIL_PROCESSOR_PROCESSING_INDICATOR, OilProcessorRenderer::createProcessingLayer);

        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.FLUID_PIPE_DOWN_ARROW, FluidPipeRenderer::createDownArrowLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.FLUID_PIPE_UP_ARROW, FluidPipeRenderer::createUpArrowLayer);
        ModelLayerRegistry.registerModelLayer(EntityRegistry.ModelLayers.FLUID_PIPE_INOUT, FluidPipeRenderer::createIOLayer);


        this.registerBlockEntityRenderers();
        this.registerEntityRenderers();

        SkyLifeNetworkClient.registerClientReceivers();

        MenuScreens.register(InventoryRegistry.BLOCK_BREAKER, BlockBreakerScreen::new);
        MenuScreens.register(InventoryRegistry.FLUX_FURNACE, FluxFurnaceScreen::new);
        MenuScreens.register(InventoryRegistry.SOLID_FLUID_MERGER, SolidFluidMergerScreen::new);
        MenuScreens.register(InventoryRegistry.OIL_PROCESSOR, OilProcessorScreen::new);

    }

    private void registerBlockEntityRenderers(){
        BlockEntityRenderers.register(BlockEntityRegistry.LEAF_PRESS, LeafPressRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.GRAVE_STONE, GraveStoneRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.END_PORTAL_CORE, EndPortalCoreRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.MAGICAL_WORKBENCH, MagicalWorkbenchRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.MELTING_BLOCK, MeltingBlockRenderer::new);

        BlockEntityRenderers.register(BlockEntityRegistry.LC_VP_STORAGE, EnergyStorageRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.MC_VP_STORAGE, EnergyStorageRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.HC_VP_STORAGE, EnergyStorageRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.BRIQUETTE_GENERATOR, BriquetteGeneratorRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.SOLAR_PANEL, SolarPanelRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.BLOCK_BREAKER, BlockBreakerRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.FLUX_FURNACE, FluxFurnaceRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.BLOCK_MELTER, BlockMelterRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.FLUID_PUMP, FluidPumpRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.SOLID_FLUID_MERGER, SolidFluidMergerRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.OIL_PROCESSOR, OilProcessorRenderer::new);

        BlockEntityRenderers.register(BlockEntityRegistry.BASIC_FLUID_STORAGE, FluidStorageRenderer::new);
        BlockEntityRenderers.register(BlockEntityRegistry.BASIC_FLUID_PIPE, FluidPipeRenderer::new);


    }

    private void registerEntityRenderers(){
        EntityRendererRegistry.register(EntityRegistry.COAL_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.IRON_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.COPPER_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.GOLD_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.LAPIS_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.REDSTONE_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.DIAMOND_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.EMERALD_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.QUARTZ_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.NETHERITE_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.GLOWSTONE_SHEEP, ResourceSheepRenderer::new);

        EntityRendererRegistry.register(EntityRegistry.NETHERRACK_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.COBBLESTONE_SHEEP, ResourceSheepRenderer::new);
        EntityRendererRegistry.register(EntityRegistry.DIRT_SHEEP, ResourceSheepRenderer::new);

        EntityRendererRegistry.register(EntityRegistry.OIL_SHEEP, ResourceSheepRenderer::new);

    }


    public static SkyLifeClient getInstance() {
        return instance;
    }

    public void setCurrentIslandCount(int currentIslandCount) {
        SkyLife.ISLAND_COUNT = currentIslandCount;
    }
}
