package de.crafty.skylife;

import de.crafty.lifecompat.api.fluid.BucketCompatibility;
import de.crafty.lifecompat.api.event.EventManager;
import de.crafty.lifecompat.api.fluid.FluidCompatibility;
import de.crafty.lifecompat.events.BaseEvents;
import de.crafty.skylife.advancements.SkyLifeCriteriaTriggers;
import de.crafty.skylife.command.SkyLifeCommand;
import de.crafty.skylife.config.SkyLifeConfigs;
import de.crafty.skylife.events.listener.*;
import de.crafty.skylife.registry.*;
import de.crafty.skylife.network.SkyLifeNetworkManager;
import de.crafty.skylife.network.SkyLifeNetworkServer;
import de.crafty.skylife.structure.resource_island.ResourceIslandStructure;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkyLife implements ModInitializer {

    public static int ISLAND_COUNT = 1;

    public static final String MODID = "skylife";
    public static final Logger LOGGER = LoggerFactory.getLogger("Skylife");

    public static final Identifier JEI_RECIPE_GUI = Identifier.fromNamespaceAndPath(MODID, "textures/gui/skylife_gui.png");

    private static SkyLife instance;

    @Override
    public void onInitialize() {
        instance = this;
        LOGGER.info("Hello Minecraft!");

        LOGGER.info("Registering items...");
        ItemRegistry.load();
        LOGGER.info("Registering blocks...");
        BlockRegistry.load();
        LOGGER.info("Registering chunk generators...");
        ChunkGenRegistry.perform();
        LOGGER.info("Registering item groups...");
        ItemGroupRegistry.perform();
        LOGGER.info("Registering blockentities...");
        BlockEntityRegistry.perform();
        LOGGER.info("Registering entities...");
        EntityRegistry.perform();
        LOGGER.info("Registering data components...");
        DataComponentTypeRegistry.perform();
        LOGGER.info("Registering fluids...");
        FluidRegistry.perform();
        LOGGER.info("Registering menus...");
        InventoryRegistry.perform();
        LOGGER.info("Registering structures...");
        StructureRegistry.perform();
        StructureRegistry.Pieces.perform();

        for (ResourceIslandStructure.ResourceType type : ResourceIslandStructure.ResourceType.values()) {
            LOGGER.info("Known Resource Island Type: {}", type.name().toLowerCase());
        }

        SkyLifeCriteriaTriggers.perform();
        ItemGroupRegistry.registerModItems();

        //TODO Fix crash with addBucketToGroup called twice
        BucketCompatibility.addBucketsToGroup(Identifier.withDefaultNamespace("iron"), ItemRegistry.MOLTEN_OBSIDIAN_BUCKET, ItemRegistry.OIL_BUCKET);

        BucketCompatibility.registerBucketGroup(
                Identifier.fromNamespaceAndPath(MODID, "wood"),
                ItemRegistry.WOODEN_BUCKET,
                ItemRegistry.WOODEN_WATER_BUCKET,
                ItemRegistry.WOODEN_POWDER_SNOW_BUCKET
        );

        FluidCompatibility.addCauldronSupport(FluidRegistry.MOLTEN_OBSIDIAN, BlockRegistry.MOLTEN_OBSIDIAN_CAULDRON, SoundEvents.BUCKET_FILL_LAVA, SoundEvents.BUCKET_EMPTY_LAVA);
        FluidCompatibility.addCauldronSupport(FluidRegistry.OIL, BlockRegistry.OIL_CAULDRON, SoundEvents.BUCKET_FILL_LAVA, SoundEvents.BUCKET_EMPTY_LAVA);

        this.loadConfigs();

        SkyLifeNetworkManager.registerPackets();
        SkyLifeNetworkServer.registerServerReceivers();

        EventManager.registerListener(BaseEvents.PLAYER_ENTER_LEVEL, new PlayerEnterLevelListener());
        EventManager.registerListener(BaseEvents.PLAYER_TOGGLE_SNEAK, new PlayerSneakListener());
        EventManager.registerListener(BaseEvents.PLAYER_MOVE, new PlayerMoveListener());
        EventManager.registerListener(BaseEvents.PLAYER_DEATH, new PlayerDeathListener());

        EventManager.registerListener(BaseEvents.BLOCK_CHANGE, new BlockChangeListener());
        EventManager.registerListener(BaseEvents.BLOCK_INTERACT, new BlockInteractListener());
        EventManager.registerListener(BaseEvents.BLOCK_BREAK, new BlockBreakListener());

        EventManager.registerListener(BaseEvents.WORLD_STARTUP, new WorldStartUpListener());

        EventManager.registerListener(BaseEvents.ITEM_TICK, new ItemTickListener());

        EventManager.registerListener(BaseEvents.BLOCK_ENTITY_LOAD, new BlockEntityLoadListener());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SkyLifeCommand.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            LOGGER.error("States: {}", Block.BLOCK_STATE_REGISTRY.size());
        });
    }

    public void loadConfigs(){
        LOGGER.info("Loading configs...");
        SkyLifeConfigs.HAMMER.load();
        SkyLifeConfigs.BLOCK_TRANSFORMATION.load();
        SkyLifeConfigs.SAPLING_GROWTH_CONFIG.load();
        SkyLifeConfigs.BLOCK_MELTING.load();
        SkyLifeConfigs.ITEM_MELTING.load();
        SkyLifeConfigs.LEAF_DROP.load();
        SkyLifeConfigs.FLUID_CONVERSION.load();
        SkyLifeConfigs.OIL_PROCESSING.load();
        SkyLifeConfigs.LOOT_GEM.load();
    }

    public static SkyLife getInstance() {
        return instance;
    }

}
