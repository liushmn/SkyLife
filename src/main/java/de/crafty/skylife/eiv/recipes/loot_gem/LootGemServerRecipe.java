package de.crafty.skylife.eiv.recipes.loot_gem;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.item.LootGemItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class LootGemServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<LootGemServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "loot_gem"),
            () -> new LootGemServerRecipe(null, null)
    );


    private Item gem;
    private LootGemItem.LootContent loot;

    public LootGemServerRecipe(Item gem, LootGemItem.LootContent loot) {
        this.gem = gem;
        this.loot = loot;
    }

    public Item getGem() {
        return this.gem;
    }

    public LootGemItem.LootContent getLoot() {
        return this.loot;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.putString("gem", EivTagUtil.itemToString(this.gem));

        ListTag contentTag = EivTagUtil.writeList(this.loot.lootEntries(), (lootEntry, encoded) -> {
            encoded.put("stack", ItemStack.CODEC.encode(lootEntry.loot().create(), NbtOps.INSTANCE, new CompoundTag()).getOrThrow());
            encoded.putInt("weight", lootEntry.weight());
            encoded.putInt("min", lootEntry.min());
            encoded.putInt("max", lootEntry.max());

            return encoded;
        });

        compoundTag.put("content", contentTag);

        CompoundTag entityChanceTag = new CompoundTag();
        this.loot.entityChances().forEach((entityType, aFloat) -> {
            entityChanceTag.putFloat(EntityType.getKey(entityType).toString(), aFloat);
        });

        compoundTag.put("entityChances", entityChanceTag);
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.gem = EivTagUtil.itemFromString(compoundTag.getStringOr("gem", ""));

        List<LootGemItem.LootEntry> lootEntries = EivTagUtil.readList(compoundTag, "content", encoded -> {
            ItemStack lootStack = ItemStack.CODEC.decode(NbtOps.INSTANCE, encoded.getCompoundOrEmpty("stack")).getOrThrow().getFirst();
            int weight = encoded.getIntOr("weight", 0);
            int min = encoded.getIntOr("min", 0);
            int max = encoded.getIntOr("max", 0);

            return new LootGemItem.LootEntry(ItemStackTemplate.fromNonEmptyStack(lootStack), weight, min, max);
        });

        HashMap<EntityType<?>, Float> entityChances = new LinkedHashMap<>();
        CompoundTag entityChanceTag = compoundTag.getCompoundOrEmpty("entityChances");

        entityChanceTag.keySet().forEach(entityTypeId -> {
            EntityType<?> entityType = EntityType.byString(entityTypeId).orElseThrow();

            float chance = entityChanceTag.getFloatOr(entityTypeId, 0.0F);
            entityChances.put(entityType, chance);
        });

        this.loot = new LootGemItem.LootContent(lootEntries, entityChances);
    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
