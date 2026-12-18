package de.crafty.skylife.blockentities.machines.integrated;

import de.crafty.lifecompat.fluid.blockentity.AbstractFluidEnergyConsumerBlockEntity;
import de.crafty.lifecompat.util.FluidUnitConverter;
import de.crafty.skylife.block.machines.IUpgradableMachine;
import de.crafty.skylife.block.machines.integrated.BlockMelterBlock;
import de.crafty.skylife.blockentities.MeltingBlockEntity;
import de.crafty.skylife.config.BlockMeltingConfig;
import de.crafty.skylife.config.ItemMeltingConfig;
import de.crafty.skylife.config.SkyLifeConfigs;
import de.crafty.skylife.network.SkyLifeNetworkServer;
import de.crafty.skylife.network.payload.SkyLifeClientEventPayload;
import de.crafty.skylife.registry.BlockEntityRegistry;
import de.crafty.skylife.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;

public class BlockMelterBlockEntity extends AbstractFluidEnergyConsumerBlockEntity implements ContainerSingleItem.BlockContainerSingleItem {

    private ItemStack meltingStack;
    private int meltingProgress, totalMeltingTime;
    private boolean upgraded;

    public BlockMelterBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegistry.BLOCK_MELTER, blockPos, blockState, BlockRegistry.BLOCK_MELTER.getCapacity(), FluidUnitConverter.buckets(4.0F));

        this.meltingStack = ItemStack.EMPTY;
        this.upgraded = false;
    }


    @Override
    public boolean canDrainLiquid(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public boolean canFillLiquid(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return false;
    }

    @Override
    public boolean isAccepting(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public boolean isConsuming(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return this.canBeMolten(this.getMeltingBlock()) || this.canBeMolten(this.getMeltingStack().getItem());
    }

    @Override
    public int getMaxInput(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return 240;
    }

    @Override
    public int getConsumptionPerTick(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return this.isUpgraded() ? 100 : 50;
    }


    @Override
    protected void performAction(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        if (this.getMeltingBlock() == Blocks.AIR && this.meltingStack == ItemStack.EMPTY)
            return;

        this.meltingProgress++;

        if (this.meltingProgress == this.totalMeltingTime) {
            if(this.canBeMolten(this.getMeltingBlock()))
                this.fillWithLiquid(serverLevel, blockPos, blockState, SkyLifeConfigs.BLOCK_MELTING.getMeltingResultForBlock(this.getMeltingBlock()), FluidUnitConverter.buckets(1.0F));
            else if(this.canBeMolten(this.meltingStack.getItem())){
                ItemMeltingConfig.MeltingResult result = SkyLifeConfigs.ITEM_MELTING.getMeltingResult(this.meltingStack.getItem());
                this.fillWithLiquid(serverLevel, blockPos, blockState, result.fluid(), result.amount());
            }

            this.setMeltingStack(ItemStack.EMPTY);
            SkyLifeNetworkServer.sendUpdate(SkyLifeClientEventPayload.ClientEventType.BM_MELTING_FINISHED, blockPos, level);
        }

    }

    public boolean isUpgraded() {
        return this.upgraded;
    }

    public void setUpgraded(boolean upgraded) {
        this.upgraded = upgraded;
        this.setChanged();
    }

    public float getMeltingProgress() {
        return this.totalMeltingTime > 0 ? (float) this.meltingProgress / (float) this.totalMeltingTime : 0.0F;
    }

    public ItemStack getMeltingStack() {
        return this.meltingStack;
    }


    public boolean canBeMolten(Block block) {
        if (block == Blocks.AIR)
            return false;

        return SkyLifeConfigs.BLOCK_MELTING.getMeltingResultForBlock(block) != Fluids.EMPTY;
    }

    public boolean canBeMolten(Item item) {
        if (item == Items.AIR)
            return false;

        return SkyLifeConfigs.ITEM_MELTING.getMeltingResults().containsKey(item);
    }

    public Block getMeltingBlock() {
        return this.meltingStack.getItem() instanceof BlockItem blockItem ? blockItem.getBlock() : Blocks.AIR;
    }

    public void updateRecipe() {

        if (this.canBeMolten(this.getMeltingBlock())) {
            float highestEfficiency = 1.0F;
            for (BlockMeltingConfig.HeatSource heatSource : SkyLifeConfigs.BLOCK_MELTING.getMeltables().get(this.getMeltingBlock()).heatSources()) {
                if (heatSource.heatEfficiency() > highestEfficiency)
                    highestEfficiency = heatSource.heatEfficiency();
            }

            this.totalMeltingTime = (int) (MeltingBlockEntity.BASE_MELTING_TIME / highestEfficiency / (this.isUpgraded() ? 2.0F : 1.0F));
            this.meltingProgress = 0;
            this.setChanged();
            return;
        }

        if (this.canBeMolten(this.meltingStack.getItem())) {
            ItemMeltingConfig.MeltingResult result = SkyLifeConfigs.ITEM_MELTING.getMeltingResult(this.meltingStack.getItem());
            this.totalMeltingTime = (int) (result.meltingTime() / (this.isUpgraded() ? 2.0F : 1.0F));
            this.meltingProgress = 0;
            this.setChanged();
            return;
        }

        this.meltingProgress = 0;
        this.totalMeltingTime = 0;
        this.setChanged();
    }

    public void setMeltingStack(ItemStack stack) {
        this.meltingStack = stack;

        this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        this.updateRecipe();
    }


    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        IUpgradableMachine<BlockMelterBlockEntity> machine = (IUpgradableMachine<BlockMelterBlockEntity>) state.getBlock();

        if (!this.getMeltingStack().isEmpty())
            Block.popResource(this.getLevel(), pos, this.getMeltingStack().copy());

        Item currentUpgrade = machine.getCurrentUpgrade(state);
        if (currentUpgrade != null)
            Block.popResource(this.getLevel(), pos, new ItemStack(currentUpgrade));

        super.preRemoveSideEffects(pos, state);
    }


    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.store("meltingStack", ItemStack.OPTIONAL_CODEC, this.meltingStack);


        output.putInt("meltingProgress", this.meltingProgress);
        output.putInt("totalMeltingTime", this.totalMeltingTime);
        output.putBoolean("upgraded", this.upgraded);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.meltingStack = input.read("meltingStack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

        this.meltingProgress = input.getIntOr("meltingProgress", 0);
        this.totalMeltingTime = input.getIntOr("totalMeltingTime", 0);
        this.upgraded = input.getBooleanOr("upgraded", false);
    }


    public static void tick(Level level, BlockPos pos, BlockState state, BlockMelterBlockEntity blockEntity) {
        if (level.isClientSide())
            return;

        if(!state.getValue(BlockMelterBlock.UPGRADED) && blockEntity.upgraded)
            blockEntity.upgraded = false;

        if(state.getValue(BlockMelterBlock.UPGRADED) && !blockEntity.upgraded)
            blockEntity.upgraded = true;


        if (blockEntity.getStoredEnergy() < blockEntity.getConsumptionPerTick((ServerLevel) level, pos, state) && blockEntity.meltingProgress > 0) {
            blockEntity.meltingProgress--;
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
            if (blockEntity.meltingProgress == 0)
                SkyLifeNetworkServer.sendUpdate(SkyLifeClientEventPayload.ClientEventType.BM_EXSTINGUISH, pos, level);

            blockEntity.setChanged();
        }

        if (!blockEntity.meltingStack.isEmpty() && !(blockEntity.canBeMolten(blockEntity.getMeltingBlock()) || blockEntity.canBeMolten(blockEntity.getMeltingStack().getItem()))) {
            ItemStack prevStack = blockEntity.meltingStack.copy();

            blockEntity.setMeltingStack(ItemStack.EMPTY);
            Block.popResource(level, pos.above(), prevStack);
        }

        if (state.getValue(BlockMelterBlock.ENERGY) && blockEntity.getStoredEnergy() < blockEntity.getConsumptionPerTick((ServerLevel) level, pos, state))
            level.setBlock(pos, state.setValue(BlockMelterBlock.ENERGY, false), Block.UPDATE_CLIENTS);

        if (!state.getValue(BlockMelterBlock.ENERGY) && blockEntity.getStoredEnergy() >= blockEntity.getConsumptionPerTick((ServerLevel) level, pos, state))
            level.setBlock(pos, state.setValue(BlockMelterBlock.ENERGY, true), Block.UPDATE_CLIENTS);

        blockEntity.energyTick((ServerLevel) level, pos, state);
    }


    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);

        this.meltingStack = components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();

    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);

        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(this.meltingStack)));
    }

    @Override
    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override
    public @NotNull ItemStack getTheItem() {
        return this.meltingStack;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }


    @Override
    public void setTheItem(ItemStack itemStack) {
        this.setMeltingStack(itemStack);
        if (!this.level.isClientSide())
            SkyLifeNetworkServer.sendUpdate(SkyLifeClientEventPayload.ClientEventType.BM_PLACE_ITEM, this.getBlockPos(), this.level);
    }

    @Override
    public boolean canPlaceItem(int i, ItemStack itemStack) {
        return this.meltingStack.isEmpty() && this.getVolume() < this.getFluidCapacity();
    }

    @Override
    public boolean canTakeItem(Container container, int i, ItemStack itemStack) {
        return false;
    }
}
