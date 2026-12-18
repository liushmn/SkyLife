package de.crafty.skylife.eiv.recipes.sheeps;


import de.crafty.eiv.common.api.recipe.EivRecipeType;
import de.crafty.eiv.common.api.recipe.IEivServerRecipe;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.entity.ResourceSheepEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class ResourceSheepServerRecipe implements IEivServerRecipe {

    public static final EivRecipeType<ResourceSheepServerRecipe> TYPE = EivRecipeType.register(
            Identifier.fromNamespaceAndPath(SkyLife.MODID, "resource_sheeps"),
            () -> new ResourceSheepServerRecipe(null)
    );

    private ResourceSheepEntity.Type sheepType;

    public ResourceSheepServerRecipe(ResourceSheepEntity.Type sheepType) {
        this.sheepType = sheepType;
    }

    public ResourceSheepEntity.Type getSheepType() {
        return this.sheepType;
    }

    @Override
    public void writeToTag(CompoundTag compoundTag) {
        compoundTag.putString("sheepType", sheepType.name().toLowerCase());
    }

    @Override
    public void loadFromTag(CompoundTag compoundTag) {
        this.sheepType = ResourceSheepEntity.Type.valueOf(compoundTag.getStringOr("sheepType", "coal").toUpperCase());
    }

    @Override
    public EivRecipeType<? extends IEivServerRecipe> getRecipeType() {
        return TYPE;
    }
}
