package de.crafty.skylife.eiv.recipes.item_melting;


import de.crafty.eiv.common.api.recipe.IEivRecipeViewType;
import de.crafty.eiv.common.api.recipe.IEivViewRecipe;

import de.crafty.eiv.common.extra.FluidStack;
import de.crafty.eiv.common.recipe.inventory.RecipeViewMenu;
import de.crafty.eiv.common.recipe.inventory.RecipeViewScreen;
import de.crafty.eiv.common.recipe.inventory.SlotContent;
import de.crafty.eiv.common.recipe.rendering.AnimationTicker;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.config.ItemMeltingConfig;
import de.crafty.skylife.eiv.EivIntegration;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.List;

public class ItemMeltingViewRecipe implements IEivViewRecipe {

    private final SlotContent meltable, result;
    private final ItemMeltingConfig.MeltingResult meltingResult;

    private final AnimationTicker meltingAnimationTicker;

    public ItemMeltingViewRecipe(Item meltable, ItemMeltingConfig.MeltingResult result) {
        this.meltable = SlotContent.of(meltable);
        this.result = SlotContent.of(new FluidStack(result.fluid(), result.amount()));

        this.meltingResult = result;

        this.meltingAnimationTicker = AnimationTicker.create(Identifier.fromNamespaceAndPath(SkyLife.MODID, "item_melting_ticker"), 75);
    }

    @Override
    public IEivRecipeViewType getViewType() {
        return ItemMeltingViewType.INSTANCE;
    }

    @Override
    public void bindSlots(RecipeViewMenu.SlotFillContext slotFillContext) {

        slotFillContext.bindSlot(0, this.meltable);
        slotFillContext.bindSlot(1, this.result);

    }

    @Override
    public List<SlotContent> getIngredients() {
        return List.of(this.meltable);
    }

    @Override
    public List<SlotContent> getResults() {
        return List.of(this.result);
    }

    @Override
    public List<AnimationTicker> getAnimationTickers() {
        return List.of(this.meltingAnimationTicker);
    }

    @Override
    public void renderRecipe(RecipeViewScreen screen, RecipePosition recipePosition, GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, float partialTicks) {
        int litProgress = Math.round(this.meltingAnimationTicker.getProgress() * 11.0F);

        guiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, EivIntegration.SKYLIFE_VIEW_ICONS, 1, 19 + (11 - litProgress), 0.0F, 26 + (float)(11 - litProgress), 14, litProgress, 128, 128);    }


}
