package de.crafty.skylife.eiv.recipes.item_melting;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.config.ItemMeltingConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

public class ItemMeltingServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<ItemMeltingServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "item_melting"),
            () -> new ItemMeltingServerRecipe(null, null)
    );

    private Item meltable;
    private ItemMeltingConfig.MeltingResult meltingResult;

    public ItemMeltingServerRecipe(Item meltable, ItemMeltingConfig.MeltingResult meltingResult){
        this.meltable = meltable;
        this.meltingResult = meltingResult;
    }

    public Item getMeltable() {
        return this.meltable;
    }

    public ItemMeltingConfig.MeltingResult getMeltingResult() {
        return this.meltingResult;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.putString("meltable", EivTagUtil.itemToString(this.meltable));

        CompoundTag resultTag = new CompoundTag();
        resultTag.putString("fluid", EivTagUtil.fluidToString(this.meltingResult.fluid()));
        resultTag.putInt("amount", this.meltingResult.amount());
        resultTag.putInt("meltingTime", this.meltingResult.meltingTime());
        compoundTag.put("result", resultTag);
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.meltable = EivTagUtil.itemFromString(compoundTag.getStringOr("meltable", ""));

        CompoundTag resultTag = compoundTag.getCompoundOrEmpty("result");
        Fluid fluid = EivTagUtil.fluidFromString(resultTag.getStringOr("fluid", ""));
        int amount = resultTag.getIntOr("amount", 0);
        int meltingTime = resultTag.getIntOr("meltingTime", 0);
        this.meltingResult = new ItemMeltingConfig.MeltingResult(fluid, amount, meltingTime);

    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
