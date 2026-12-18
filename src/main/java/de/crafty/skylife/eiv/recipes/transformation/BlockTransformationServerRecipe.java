package de.crafty.skylife.eiv.recipes.transformation;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class BlockTransformationServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<BlockTransformationServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "block_transformation"),
            () -> new BlockTransformationServerRecipe(null, ItemStack.EMPTY, null)
    );

    private Block base;
    private ItemStack converter;
    private Block result;

    public BlockTransformationServerRecipe(Block base, ItemStack converter, Block result) {
        this.base = base;
        this.converter = converter;
        this.result = result;
    }

    public Block getBase() {
        return this.base;
    }

    public ItemStack getConverter() {
        return this.converter;
    }

    public Block getResult() {
        return this.result;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.putString("base", EivTagUtil.blockToString(this.base));
        compoundTag.put("converter", EivTagUtil.encodeItemStackOnServer(this.converter));
        compoundTag.putString("result", EivTagUtil.blockToString(this.result));

    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.base = EivTagUtil.blockFromString(compoundTag.getStringOr("base", ""));
        this.converter = EivTagUtil.decodeItemStackOnClient(compoundTag.getCompoundOrEmpty("converter"));
        this.result = EivTagUtil.blockFromString(compoundTag.getStringOr("result", ""));

    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
