package de.crafty.skylife.blockentities.machines.integrated;

import de.crafty.lifecompat.fluid.blockentity.AbstractFluidEnergyConsumerBlockEntity;
import de.crafty.lifecompat.util.FluidUnitConverter;
import de.crafty.skylife.block.machines.integrated.SolidFluidMergerBlock;
import de.crafty.skylife.config.FluidConversionConfig;
import de.crafty.skylife.config.SkyLifeConfigs;
import de.crafty.skylife.inventory.SolidFluidMergerMenu;
import de.crafty.skylife.registry.BlockEntityRegistry;
import de.crafty.skylife.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SolidFluidMergerBlockEntity extends AbstractFluidEnergyConsumerBlockEntity implements Container, MenuProvider {

    private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

    private int progress, totalMergingTime;
    private final List<ItemStack> recipeOutputs = new ArrayList<>();

    private boolean isWorking = false;

    //8 Seconds
    private static final int BASE_TOTAL_MERGING_TIME = 20 * 8;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int dataSlot) {
            return switch (dataSlot) {
                case 0 -> SolidFluidMergerBlockEntity.this.getStoredEnergy();
                case 1 -> SolidFluidMergerBlockEntity.this.getEnergyCapacity();
                case 2 -> SolidFluidMergerBlockEntity.this.progress;
                case 3 -> SolidFluidMergerBlockEntity.this.totalMergingTime;
                case 4 -> BuiltInRegistries.FLUID.getId(SolidFluidMergerBlockEntity.this.getFluid());
                case 5 -> SolidFluidMergerBlockEntity.this.getVolume();
                case 6 -> SolidFluidMergerBlockEntity.this.getFluidCapacity();
                case 7 -> SolidFluidMergerBlockEntity.this.isWorking ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int dataSlot, int value) {
            switch (dataSlot) {
                case 0 -> SolidFluidMergerBlockEntity.this.setStoredEnergy(value);
                case 1 -> SolidFluidMergerBlockEntity.this.setEnergyCapacity(value);
                case 2 -> SolidFluidMergerBlockEntity.this.progress = value;
                case 3 -> SolidFluidMergerBlockEntity.this.totalMergingTime = value;
                case 4 -> SolidFluidMergerBlockEntity.this.setFluid(BuiltInRegistries.FLUID.byId(value));
                case 5 -> SolidFluidMergerBlockEntity.this.setVolume(value);
                case 6 -> SolidFluidMergerBlockEntity.this.setFluidCapacity(value);
                case 7 -> SolidFluidMergerBlockEntity.this.isWorking = value > 0;
            }
        }

        @Override
        public int getCount() {
            return 8;
        }
    };

    public SolidFluidMergerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegistry.SOLID_FLUID_MERGER, blockPos, blockState, BlockRegistry.SOLID_FLUID_MERGER.getCapacity(), FluidUnitConverter.buckets(2.0F));

        this.totalMergingTime = BASE_TOTAL_MERGING_TIME;
    }


    @Override
    public boolean isAccepting(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public boolean isConsuming(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return !this.getItem(0).isEmpty()
                && !SkyLifeConfigs.FLUID_CONVERSION.getDropsForItem(this.getItem(0).getItem(), this.getFluid()).isEmpty()
                && this.getVolume() >= FluidUnitConverter.buckets(1.0F);
    }

    @Override
    public int getMaxInput(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return 320;
    }

    @Override
    public int getConsumptionPerTick(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return 240;
    }

    @Override
    public boolean canDrainLiquid(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return false;
    }

    @Override
    public boolean canFillLiquid(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return true;
    }


    @Override
    public int fillWithLiquid(ServerLevel level, BlockPos pos, BlockState state, Fluid liquid, int amount) {
        int filled = super.fillWithLiquid(level, pos, state, liquid, amount);

        if(filled > 0)
            this.recalculateRecipe(level, this.getItem(0).getItem());

        return filled;
    }

    @Override
    public int drainLiquidFrom(ServerLevel level, BlockPos pos, BlockState state, Fluid liquid, int amount) {
        int drained = super.drainLiquidFrom(level, pos, state, liquid, amount);

        if(drained > 0)
            this.recalculateRecipe(level, this.getItem(0).getItem());

        return drained;
    }

    @Override
    protected void performAction(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        ItemStack input = this.getItem(0);

        if (input.isEmpty())
            return;

        if (!this.isWorking)
            this.isWorking = true;

        this.progress++;

        if (this.progress >= this.totalMergingTime) {
            this.progress = 0;

            input.shrink(1);
            if (input.isEmpty() || input.getCount() <= 0)
                this.setItem(0, ItemStack.EMPTY);

            this.handleItemsAfterMerged(serverLevel);
            this.drainLiquidFrom(serverLevel, blockPos, blockState, this.getFluid(), FluidUnitConverter.buckets(1.0F));

        }

        this.setChanged();

    }

    //Returns the stack that fits into the inventory and drops the rest
    private void handleItemsAfterMerged(ServerLevel serverLevel) {
        for (ItemStack stack : this.recipeOutputs) {
            if (stack.isEmpty())
                return;

            ItemStack result = stack.copy();

            for (int i = 1; i < this.getContainerSize(); i++) {
                ItemStack slotItem = this.getItem(i);

                if (slotItem.isEmpty()) {
                    this.setItem(i, result.copy());
                    result.setCount(0);
                    break;
                }

                if (slotItem.is(result.getItem()) && slotItem.getCount() < this.getMaxStackSize(slotItem)) {
                    int prevSlotCount = slotItem.getCount();
                    slotItem.setCount(Math.min(slotItem.getCount() + result.getCount(), this.getMaxStackSize(slotItem)));
                    result.setCount(result.getCount() - (this.getMaxStackSize(slotItem) - prevSlotCount));
                }

            }

            if (result.getCount() > 0)
                Block.popResource(serverLevel, this.getBlockPos().above(), result.copy());
        }

    }


    public boolean isWorking() {
        return this.isWorking;
    }

    public int getProgress(){
        return this.progress;
    }

    public int getTotalMergingTime() {
        return this.totalMergingTime;
    }

    public List<ItemStack> getRecipeOutputs() {
        return this.recipeOutputs;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SolidFluidMergerBlockEntity blockEntity) {
        if (level.isClientSide())
            return;

        if (state.getValue(SolidFluidMergerBlock.ENERGY) && blockEntity.getStoredEnergy() < blockEntity.getConsumptionPerTick((ServerLevel) level, pos, state))
            level.setBlock(pos, state.setValue(SolidFluidMergerBlock.ENERGY, false), Block.UPDATE_CLIENTS);

        if (!state.getValue(SolidFluidMergerBlock.ENERGY) && blockEntity.getStoredEnergy() >= blockEntity.getConsumptionPerTick((ServerLevel) level, pos, state))
            level.setBlock(pos, state.setValue(SolidFluidMergerBlock.ENERGY, true), Block.UPDATE_CLIENTS);

        if (!blockEntity.isConsuming((ServerLevel) level, pos, state) && blockEntity.isWorking) {
            blockEntity.isWorking = false;
            blockEntity.setChanged();
        }

        blockEntity.energyTick((ServerLevel) level, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.putInt("progress", this.progress);
        output.putInt("totalMergingTime", this.totalMergingTime);
        output.putBoolean("working", this.isWorking);

        ValueOutput.TypedOutputList<ItemStack> recipeOutputs = output.list("recipeOutputs", ItemStack.CODEC);
        this.recipeOutputs.forEach(recipeOutputs::add);

        ContainerHelper.saveAllItems(output, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.progress = input.getIntOr("progress", 0);
        this.totalMergingTime = input.getIntOr("totalMergingTime", 0);
        this.isWorking = input.getBooleanOr("working", false);

        this.recipeOutputs.clear();
        ValueInput.TypedInputList<ItemStack> recipeOutputsTag = input.listOrEmpty("recipeOutputs", ItemStack.CODEC);
        recipeOutputsTag.forEach(this.recipeOutputs::add);

        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
    }


    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.items);

    }


    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("Items");
    }

    @Override
    public int getContainerSize() {
        return 2;
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public boolean isEmpty() {
        return this.items.isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return this.items.get(slot);
    }


    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);

        if (!removed.isEmpty()){
            this.setChanged();

            if(this.level != null && this.getItem(slot).isEmpty() && !this.level.isClientSide())
                this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }


        return removed;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack itemStack) {
        ItemStack prevStack = this.items.set(slot, itemStack);
        itemStack.limitSize(this.getMaxStackSize(itemStack));

        if (slot == 0 && (itemStack.isEmpty() || itemStack.getItem() != prevStack.getItem())) {
            this.progress = 0;
            this.isWorking = false;

            if (this.level != null && this.level instanceof ServerLevel serverLevel && !itemStack.isEmpty())
                this.recalculateRecipe(serverLevel, itemStack.getItem());
        }

        this.setChanged();


        if(this.level instanceof ServerLevel serverLevel){
            serverLevel.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
        }
    }


    private void recalculateRecipe(ServerLevel serverLevel, Item input) {
        List<FluidConversionConfig.FluidDrop> possibleDrops = SkyLifeConfigs.FLUID_CONVERSION.getDropsForItem(input, this.getFluid());
        RandomSource random = serverLevel.getRandom();

        List<ItemStack> drops = new ArrayList<>();

        for (FluidConversionConfig.FluidDrop fluidDrop : possibleDrops) {
            if (random.nextFloat() >= fluidDrop.chance())
                continue;

            int amount = fluidDrop.min();
            for (int i = fluidDrop.min(); i <= fluidDrop.max(); i++) {
                if (random.nextFloat() < fluidDrop.bonusChance())
                    amount++;
            }

            drops.add(new ItemStack(fluidDrop.output(), amount));
        }

        this.recipeOutputs.clear();
        this.recipeOutputs.addAll(drops);
        this.setChanged();

    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();

        if(this.level != null && !this.level.isClientSide())
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.skylife.solid_fluid_merger");
    }


    @Override
    public boolean canTakeItem(Container container, int slot, ItemStack itemStack) {
        return slot != 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        return slot != 1;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SolidFluidMergerMenu(containerId, inventory, this, this.dataAccess, ContainerLevelAccess.create(this.getLevel(), this.getBlockPos()));
    }
}
