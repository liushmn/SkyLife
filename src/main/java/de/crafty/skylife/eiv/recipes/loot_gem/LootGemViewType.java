package de.crafty.skylife.eiv.recipes.loot_gem;


import de.crafty.eiv.common.api.recipe.IEivRecipeViewType;
import de.crafty.eiv.common.recipe.inventory.RecipeViewMenu;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.registry.ItemRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class LootGemViewType implements IEivRecipeViewType {

    public static final LootGemViewType INSTANCE = new LootGemViewType();

    private static final Identifier GEM_LOCATION = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/gui/view/loot_gem.png");

    @Override
    public Component getDisplayName() {
        return Component.translatable("view.skylife.type.loot_gem");
    }

    @Override
    public int getDisplayWidth() {
        return 162;
    }

    @Override
    public int getDisplayHeight() {
        return 90;
    }

    @Override
    public Identifier getGuiTexture() {
        return GEM_LOCATION;
    }

    @Override
    public int getSlotCount() {
        return 28;
    }

    @Override
    public void placeSlots(RecipeViewMenu.SlotDefinition slotDefinition) {

        //Gem
        slotDefinition.addItemSlot(0, 73, 1);

        //Result Slots
        int i = 1;

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                slotDefinition.addItemSlot(i, 1 + x * 18, 37 + y * 18);
                i++;
            }
        }
    }

    @Override
    public Identifier getId() {
        return Identifier.fromNamespaceAndPath(SkyLife.MODID, "loot_gem");
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(ItemRegistry.NETHER_LOOT_GEM);
    }
}
