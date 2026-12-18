package de.crafty.skylife.eiv.recipes.hammering;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.config.HammerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class HammeringServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<HammeringServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "hammering"),
            () -> new HammeringServerRecipe(List.of(), List.of())
    );

    private List<Block> blocks;
    private List<HammerConfig.HammerDrop> hammerDrops;

    public HammeringServerRecipe(List<Block> blocks, List<HammerConfig.HammerDrop> hammerDrops) {
        this.blocks = blocks;
        this.hammerDrops = hammerDrops;
    }

    public List<Block> getBlocks() {
        return this.blocks;
    }

    public List<HammerConfig.HammerDrop> getHammerDrops() {
        return this.hammerDrops;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        ListTag blocks = EivTagUtil.createBlockList(this.blocks);
        compoundTag.put("blocks", blocks);

        ListTag hammerDrops = EivTagUtil.writeList(this.hammerDrops, (hammerDrop, tag) -> {
            tag.putString("item", EivTagUtil.itemToString(hammerDrop.item()));
            tag.putInt("min", hammerDrop.min());
            tag.putInt("max", hammerDrop.max());
            tag.putFloat("chance", hammerDrop.chance());
            tag.putFloat("bonusChance", hammerDrop.bonusChance());
            return tag;
        });
        compoundTag.put("hammerDrops", hammerDrops);
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.blocks = EivTagUtil.reconstructBlockList(compoundTag, "blocks");

        this.hammerDrops = EivTagUtil.readList(compoundTag, "hammerDrops", tag -> new HammerConfig.HammerDrop(
                EivTagUtil.itemFromString(tag.getStringOr("item", "")),
                tag.getFloatOr("chance", 0.0F),
                tag.getIntOr("min", 0),
                tag.getIntOr("max", 0),
                tag.getFloatOr("bonusChance", 0.0F)
        ));

    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
