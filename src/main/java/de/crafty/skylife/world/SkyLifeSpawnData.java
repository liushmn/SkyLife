package de.crafty.skylife.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.crafty.skylife.SkyLife;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class SkyLifeSpawnData extends SavedData {

    public static final Codec<SkyLifeSpawnData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CompoundTag.CODEC.fieldOf("spawns").forGetter(SkyLifeSpawnData::createSpawnTag)

    ).apply(instance, SkyLifeSpawnData::fromNbt));

    public static final SavedDataType<SkyLifeSpawnData> TYPE = new SavedDataType<SkyLifeSpawnData>(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "spawns"), SkyLifeSpawnData::new, CODEC, null
    );

    private HashMap<BlockPos, UUID> spawns = new HashMap<>();

    public static SkyLifeSpawnData fromNbt(CompoundTag tag){
        SkyLifeSpawnData spawnData = new SkyLifeSpawnData();
        spawnData.loadSpawnsFromTag(tag.getCompoundOrEmpty("originalSpawns"));
        return spawnData;
    }


    private CompoundTag createSpawnTag(){
        CompoundTag spawnTag = new CompoundTag();

        //Index saving for sorted Spawns
        int i = 0;
        for(BlockPos blockPos : this.spawns.keySet()){
            String encodedBlockPos = String.format("%s;%s;%s;%s", i, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            UUID uuid = this.spawns.get(blockPos);
            spawnTag.putString(encodedBlockPos, uuid == null ? "" : uuid.toString());
            i++;
        }

        return spawnTag;
    }

    private void loadSpawnsFromTag(CompoundTag tag){

        HashMap<BlockPos, UUID> spawns = new HashMap<>();

        tag.keySet().forEach(encodedBlockPos -> {
            String[] split = encodedBlockPos.split(";");
            BlockPos pos = new BlockPos(Integer.parseInt(split[1]), Integer.parseInt(split[2]), Integer.parseInt(split[3]));
            if(tag.getStringOr(encodedBlockPos, "").isEmpty())
                return;

            UUID uuid = tag.getString(encodedBlockPos).isEmpty() ? null : UUID.fromString(tag.getStringOr(encodedBlockPos, ""));
            spawns.put(pos, uuid);
        });
        this.spawns = spawns;
    }

    public void createOriginalSpawns(List<BlockPos> positions){
        HashMap<BlockPos, UUID> spawns = new HashMap<>();
        positions.forEach(blockPos -> {
            spawns.put(blockPos, null);
        });
        this.spawns = spawns;
        this.setDirty();
    }

    public BlockPos assignNextSpawn(UUID uuid){
        for(BlockPos pos : this.spawns.keySet()){
            if(this.spawns.get(pos) != null)
                continue;

            this.spawns.put(pos, uuid);
            this.setDirty();
            return pos;
        }
        return new BlockPos(0, 200, 0);
    }
}
