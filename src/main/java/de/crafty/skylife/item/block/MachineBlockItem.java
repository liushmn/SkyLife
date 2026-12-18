package de.crafty.skylife.item.block;

import de.crafty.skylife.block.machines.AbstractUpgradableFluidMachine;
import de.crafty.skylife.block.machines.AbstractUpgradableMachine;
import de.crafty.skylife.block.machines.IUpgradableMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class MachineBlockItem extends BlockItem {


    public MachineBlockItem(Block block, Properties properties) {
        super(block, properties);
    }


    //TODO find modern solution
    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {


        BlockItemStateProperties stateProps = itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);


        Comparable<?> prop = null;
        if(this.getBlock() instanceof AbstractUpgradableMachine<?> machineBlock)
            prop = stateProps.get(machineBlock.getUpgradeProperty());
        if(this.getBlock() instanceof AbstractUpgradableFluidMachine<?> fluidMachineBlock)
            prop = stateProps.get(fluidMachineBlock.getUpgradeProperty());


        if(prop == null)
            return;

        builder.accept(
                Component.translatable("skylife.machine.upgrade").append(": ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(prop.toString()).withStyle(ChatFormatting.BLUE))
        );

    }
}
