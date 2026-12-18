package de.crafty.skylife.eiv.recipes.oil_processing;


import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class OilProcessingServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<OilProcessingServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "oil_processing"),
            () -> new OilProcessingServerRecipe(0, ItemStack.EMPTY, ItemStack.EMPTY, 0)
    );

    private int liquidAmount;
    private ItemStack processingItem;
    private ItemStack result;
    private int processingTime;

    public OilProcessingServerRecipe(int liquidAmount, ItemStack processingItem, ItemStack result, int processingTime) {
        this.liquidAmount = liquidAmount;
        this.processingItem = processingItem;
        this.result = result;
        this.processingTime = processingTime;
    }

    public int getLiquidAmount() {
        return this.liquidAmount;
    }

    public int getProcessingTime() {
        return this.processingTime;
    }

    public ItemStack getProcessingItem() {
        return this.processingItem;
    }

    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.putInt("liquidAmount", this.liquidAmount);
        compoundTag.putInt("processingTime", this.processingTime);

        compoundTag.put("processingItem", EivTagUtil.encodeItemStackOnServer(this.processingItem));
        compoundTag.put("result", EivTagUtil.encodeItemStackOnServer(this.result));
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.liquidAmount = compoundTag.getIntOr("liquidAmount", 0);
        this.processingTime = compoundTag.getIntOr("processingTime", 0);

        this.processingItem = EivTagUtil.decodeItemStackOnClient(compoundTag.getCompoundOrEmpty("processingItem"));
        this.result = EivTagUtil.decodeItemStackOnClient(compoundTag.getCompoundOrEmpty("result"));

    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
