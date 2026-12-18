package de.crafty.skylife.blockentities;

import de.crafty.skylife.registry.BlockEntityRegistry;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LeafPressBlockEntity extends BlockEntity {


    private ItemStack content = ItemStack.EMPTY;

    public LeafPressBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.LEAF_PRESS, pos, state);
    }


    public ItemStack getContent() {
        return this.content;
    }

    public void setContent(ItemStack content) {
        this.content = content;
        this.setChanged();
    }


    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.store("content", ItemStack.OPTIONAL_CODEC, this.content);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.content =  input.read("content", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }



    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return this.saveCustomOnly(registryLookup);
    }

}
