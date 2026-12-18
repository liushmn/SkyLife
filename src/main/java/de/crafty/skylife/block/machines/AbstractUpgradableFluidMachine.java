package de.crafty.skylife.block.machines;

import de.crafty.lifecompat.energy.block.BaseEnergyBlock;
import de.crafty.lifecompat.fluid.block.BaseFluidEnergyBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class AbstractUpgradableFluidMachine<S extends BlockEntity> extends BaseFluidEnergyBlock implements IUpgradableMachine<S> {


    protected AbstractUpgradableFluidMachine(Properties properties, Type energyBlockType, int capacity) {
        super(properties, energyBlockType, capacity);
    }


    @Override
    protected @NotNull InteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        InteractionResult result = super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        if (result.consumesAction())
            return result;

        Class<S> beClass = this.getMachineBE();
        if (this.canApplyUpgrade(level, blockState, blockPos, itemStack) && beClass.isInstance(level.getBlockEntity(blockPos))) {

            this.onUpgrade(level, blockState, blockPos, itemStack, beClass.cast(level.getBlockEntity(blockPos)));
            itemStack.shrink(1);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    public abstract Property<? extends Comparable<?>> getUpgradeProperty();

}
