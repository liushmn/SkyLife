package de.crafty.skylife.eiv.recipes.leafpress;

import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class LeafPressServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<LeafPressServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "leaf_press"),
            () -> new LeafPressServerRecipe(List.of(), 0, ItemStack.EMPTY)
    );

    private List<Block> inputs;
    private float amount;
    private ItemStack output;

    public LeafPressServerRecipe(List<Block> inputs, float amount, ItemStack output) {
        this.inputs = inputs;
        this.amount = amount;
        this.output = output;
    }


    public List<Block> getInputs() {
        return this.inputs;
    }

    public float getAmount() {
        return this.amount;
    }

    public ItemStack getOutput() {
        return this.output;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.put("inputs", EivTagUtil.createBlockList(this.inputs));
        compoundTag.putFloat("amount", this.amount);
        compoundTag.put("output", EivTagUtil.encodeItemStackOnServer(this.output));
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.inputs = EivTagUtil.reconstructBlockList(compoundTag, "inputs");
        this.amount = compoundTag.getFloatOr("amount", 0.0F);
        this.output = EivTagUtil.decodeItemStackOnClient(compoundTag.getCompoundOrEmpty("output"));
    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
