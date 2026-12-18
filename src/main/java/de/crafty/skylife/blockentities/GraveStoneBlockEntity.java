package de.crafty.skylife.blockentities;

import com.mojang.authlib.GameProfile;
import de.crafty.skylife.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GraveStoneBlockEntity extends BlockEntity {


    private GameProfile gameProfile;
    private List<ItemStack> items = new ArrayList<>();
    private long timestamp;

    public GraveStoneBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.GRAVE_STONE, pos, state);

        this.timestamp = 0;
    }

    public void setPlayerProfile(GameProfile gameProfile){
        this.gameProfile = gameProfile;

        this.setChanged();
    }

    public long getTimestamp(){
        return this.timestamp;
    }

    public void setTimestamp(long timestamp){
        this.timestamp = timestamp;
        this.setChanged();
    }


    public GameProfile getOwner(){
        return this.gameProfile;
    }

    public void setContent(List<ItemStack> content){
        this.items = content;
        this.setChanged();
    }

    public List<ItemStack> getContent(){
        return this.items;
    }


    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        ValueOutput.TypedOutputList<ItemStack> items = output.list("items", ItemStack.CODEC);
        this.items.forEach(items::add);

        if(this.gameProfile == null)
            return;

        output.store("owner", ExtraCodecs.AUTHLIB_GAME_PROFILE, this.gameProfile);

        output.putLong("timestamp", this.timestamp);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.items.clear();

        ValueInput.TypedInputList<ItemStack> items = input.listOrEmpty("items", ItemStack.CODEC);
        items.forEach(this.items::add);

        if(input.contains("owner"))
            this.gameProfile = input.read("owner", ExtraCodecs.AUTHLIB_GAME_PROFILE).orElse(null);

        this.timestamp = input.getLongOr("timestamp", 0);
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
