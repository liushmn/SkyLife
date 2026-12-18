package de.crafty.skylife.logic;

import de.crafty.skylife.blockentities.GraveStoneBlockEntity;
import de.crafty.skylife.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayList;
import java.util.List;

public class GraveStoneLogic {

    public static void onPlayerDeath(ServerPlayer player){
        if(player.getInventory().isEmpty())
            return;

        ServerLevel level = player.level();
        BlockPos pos = new BlockPos(player.getBlockX(), Math.max(player.getBlockY(), level.getMinY() + 1), player.getBlockZ());

        level.setBlock(pos, BlockRegistry.GRAVE_STONE.defaultBlockState(), 3);
        if(level.getBlockState(pos.below()).isAir() || level.getBlockState(pos.below()).liquid())
            level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 3);

        if(!(level.getBlockEntity(pos) instanceof GraveStoneBlockEntity blockEntity))
            return;


        List<ItemStack> items = new ArrayList<>();
        player.getInventory().getNonEquipmentItems().stream().filter(stack -> !stack.isEmpty()).forEach(items::add);

        Inventory.EQUIPMENT_SLOT_MAPPING.forEach((_, index) -> {
            if(!player.getItemBySlot(index).isEmpty())
                items.add(player.getItemBySlot(index));
        });


        blockEntity.setContent(items);
        blockEntity.setPlayerProfile(player.getGameProfile());
        blockEntity.setTimestamp(level.getGameTime());

        if(!level.getGameRules().get(GameRules.KEEP_INVENTORY))
            player.getInventory().clearContent();

        player.playSound(SoundEvents.SOUL_ESCAPE.value(), 1.0F, 1.0F);
    }

}
