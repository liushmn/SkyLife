package de.crafty.skylife.blockentities.machines.integrated;

import de.crafty.lifecompat.api.energy.provider.AbstractEnergyProvider;
import de.crafty.skylife.block.machines.IUpgradableMachine;
import de.crafty.skylife.block.machines.integrated.SolarPanelBlock;
import de.crafty.skylife.registry.BlockEntityRegistry;
import de.crafty.skylife.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SolarPanelBlockEntity extends AbstractEnergyProvider {

    private boolean upgraded;

    public SolarPanelBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegistry.SOLAR_PANEL, blockPos, blockState, BlockRegistry.SOLAR_PANEL.getCapacity());
    }

    @Override
    public boolean isTransferring(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public boolean isGenerating(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return serverLevel.canSeeSky(blockPos) && serverLevel.isBrightOutside();
    }

    @Override
    public int getMaxOutput(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return 120;
    }

    @Override
    public int getGenerationPerTick(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        return this.isUpgraded() ? 80 : 40;
    }


    public boolean isUpgraded() {
        return this.upgraded;
    }

    public void setUpgraded(boolean upgraded) {
        this.upgraded = upgraded;
        this.setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);


        IUpgradableMachine<AbstractEnergyProvider> machine = (IUpgradableMachine<AbstractEnergyProvider>) state.getBlock();

        Item currentUpgrade = machine.getCurrentUpgrade(state);
        if (currentUpgrade != null)
            Block.popResource(this.getLevel(), pos, new ItemStack(currentUpgrade));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.putBoolean("upgraded", this.upgraded);

    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.upgraded = input.getBooleanOr("upgraded", false);

    }


    public static void tick(Level level, BlockPos blockPos, BlockState blockState, SolarPanelBlockEntity blockEntity) {
        if (level.isClientSide())
            return;

        if(!blockState.getValue(SolarPanelBlock.UPGRADED) && blockEntity.upgraded)
            blockEntity.upgraded = false;

        if(blockState.getValue(SolarPanelBlock.UPGRADED) && !blockEntity.upgraded)
            blockEntity.upgraded = true;

        if (blockState.getValue(SolarPanelBlock.ACTIVE) && !blockEntity.isGenerating((ServerLevel) level, blockPos, blockState))
            level.setBlock(blockPos, blockState.setValue(SolarPanelBlock.ACTIVE, false), SolarPanelBlock.UPDATE_CLIENTS);

        if (!blockState.getValue(SolarPanelBlock.ACTIVE) && blockEntity.isGenerating((ServerLevel) level, blockPos, blockState))
            level.setBlock(blockPos, blockState.setValue(SolarPanelBlock.ACTIVE, true), SolarPanelBlock.UPDATE_CLIENTS);

        blockEntity.energyTick((ServerLevel) level, blockPos, blockState);
    }
}
