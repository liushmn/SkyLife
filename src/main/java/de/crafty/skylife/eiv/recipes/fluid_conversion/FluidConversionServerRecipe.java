package de.crafty.skylife.eiv.recipes.fluid_conversion;


import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.eiv.common.recipe.util.EivTagUtil;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.config.FluidConversionConfig;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;


import java.util.List;

public class FluidConversionServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<FluidConversionServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "fluid_conversion"),
            () -> new FluidConversionServerRecipe(null, List.of())
    );

    private Item ingredient;
    private List<FluidConversionConfig.FluidDrop> drops;

    public FluidConversionServerRecipe(Item ingredient, List<FluidConversionConfig.FluidDrop> fluidDrops) {
        this.ingredient = ingredient;
        this.drops = fluidDrops;
    }

    public Item getIngredient() {
        return this.ingredient;
    }

    public List<FluidConversionConfig.FluidDrop> getDrops() {
        return this.drops;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {

        compoundTag.putString("ingredient", EivTagUtil.itemToString(this.ingredient));

        compoundTag.put("drops", EivTagUtil.writeList(this.drops, (fluidDrop, tag) -> {
            tag.putString("requiredFluid", EivTagUtil.fluidToString(fluidDrop.requiredFluid()));
            tag.putString("output", EivTagUtil.itemToString(fluidDrop.output()));
            tag.putFloat("chance", fluidDrop.chance());
            tag.putInt("min", fluidDrop.min());
            tag.putInt("max", fluidDrop.max());
            tag.putFloat("bonusChance", fluidDrop.bonusChance());
            tag.putBoolean("dropSeperate", fluidDrop.dropSeperate());
            return tag;
        }));

    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {

        this.ingredient = EivTagUtil.itemFromString(compoundTag.getStringOr("ingredient", ""));

        this.drops = EivTagUtil.readList(compoundTag, "drops", tag -> {
            return new FluidConversionConfig.FluidDrop(
                    EivTagUtil.fluidFromString(tag.getStringOr("requiredFluid", "")),
                    EivTagUtil.itemFromString(tag.getStringOr("output", "")),
                    tag.getFloatOr("chance", 0.0F),
                    tag.getIntOr("min", 0),
                    tag.getIntOr("max", 0),
                    tag.getFloatOr("bonusChance", 0.0F),
                    tag.getBooleanOr("dropSeperate", false)
            );
        });

    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
