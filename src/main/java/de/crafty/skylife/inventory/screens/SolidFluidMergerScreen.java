package de.crafty.skylife.inventory.screens;

import de.crafty.lifecompat.energy.screen.AbstractEnergyContainerScreen;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.inventory.SolidFluidMergerMenu;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class SolidFluidMergerScreen extends AbstractEnergyContainerScreen<SolidFluidMergerMenu> {

    private static final Identifier SF_MERGER_LOCATION = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/gui/container/solid_fluid_merger.png");

    public SolidFluidMergerScreen(SolidFluidMergerMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);

        this.imageHeight = 182;
        this.inventoryLabelY = this.inventoryLabelY + 16;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = this.imageWidth / 2 - font.width(this.title) / 2;
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        this.extractTooltip(graphics, mouseX, mouseY);
    }


    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, SF_MERGER_LOCATION, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        if (this.getMenu().isWorking())
            graphics.blit(RenderPipelines.GUI_TEXTURED, SF_MERGER_LOCATION, x + 20, y + 22, 0, 182, 136, 57, 256, 256);


        float progression = (float) this.getMenu().getProgress() / (float) this.getMenu().getTotalMergingTime();
        if (progression > 0)
            graphics.blit(RenderPipelines.GUI_TEXTURED, SF_MERGER_LOCATION, x + 80, y + 36, 176, 0, 16, Math.round(8 * progression), 256, 256);

        this.renderHorizontalEnergyBar(graphics, x, y, a);
        this.renderLiquid(graphics, x, y, a);
        this.renderLiquidInjection(graphics, x, y, a, progression);
    }


    private void renderLiquid(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        Fluid fluid = this.getMenu().getFluid();

        if (fluid == Fluids.EMPTY)
            return;

        //TODO add water color
        float fluidStatus = (float) this.getMenu().getFluidVolume() / (float) this.getMenu().getFluidCapacity();
        TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(fluid);


        for (int i = 1; i <= 5; i++) {

            int currentSize = (i - 1) * 12;
            int allowedSize = Math.round(fluidStatus * 60);

            int moreAllowed = allowedSize - currentSize;
            int ySize = Math.max(0, Math.min(moreAllowed, 12));

            if (ySize == 0)
                break;

            int yPos = y + 18 + (60 - allowedSize + ((i - 1) * 12));

            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, spriteStill, x + 8, yPos, 12, ySize, 0, 0, 16, ySize * (16.0F / 12.0F));
            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, spriteStill, x + 156, yPos, 12, ySize, 0, 0, 16, ySize * (16.0F / 12.0F));

        }

    }

    private void renderLiquidInjection(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks, float progression) {
        if (progression == 0)
            return;

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        Fluid fluid = this.getMenu().getFluid();
        if (fluid == Fluids.EMPTY)
            return;

        TextureAtlasSprite sprite = SkyLifeRenderUtils.getStillFluidTexture(fluid);

        int totalMergingTime = this.getMenu().getTotalMergingTime();
        float progressedTime = totalMergingTime * progression;

        float partOneTime = totalMergingTime / 3.0F;
        float partTwoTime = totalMergingTime / 3.0F;
        float partThreeTime = totalMergingTime / 3.0F;

        for (int i = 0; i < 4; i++) {

            int allowedWidth = Math.round(Math.min(progressedTime, partOneTime) / partOneTime * 42);
            int currentWidth = i * 12;

            int width = Math.max(0, Math.min(allowedWidth - currentWidth, 12));
            if (width == 0)
                break;

            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 20 + (i * 12), y + 74, width, 4, 0, 0, width * (16.0F / 12.0F), 4 * (16.0F / 12.0F));
            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 114 + 42 - (i * 12) - width, y + 74, width, 4, 16 - width * (16.0F / 12.0F), 0, width * (16.0F / 12.0F), 4 * (16.0F / 12.0F));
        }

        if(progressedTime < partOneTime)
            return;

        for (int i = 0; i < 5; i++) {
            int allowedHeight = Math.round(Math.min(progressedTime - partOneTime, partTwoTime) / partTwoTime * 51);
            int currentHeight = i * 12;

            int height = Math.max(0, Math.min(allowedHeight - currentHeight, 12));
            if(height == 0)
                break;

            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 58, y + 23 + 51 - (i * 12) - height, 4, height, 0, 16 - height * (16.0F / 12.0F), 4 * (16.0F / 12.0F), height * (16.0F / 12.0F));
            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 114, y + 23 + 51 - (i * 12) - height, 4, height, 0, 16 - height * (16.0F / 12.0F), 4 * (16.0F / 12.0F), height * (16.0F / 12.0F));

        }

        if(progressedTime < partOneTime + partTwoTime)
            return;

        for(int i = 0; i < 2; i++){
            int allowedWidth = Math.round(Math.min(progressedTime - partOneTime - partTwoTime, partThreeTime) / partThreeTime * 17);
            int currentWidth = i * 12;

            int width = Math.max(0, Math.min(allowedWidth - currentWidth, 12));
            if(width == 0)
                break;

            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 62 + (i * 12), y + 23, width, 4, 0, 0, width * (16.0F / 12.0F), 4 * (16.0F / 12.0F));
            SkyLifeRenderUtils.renderGuiSprite(guiGraphics, sprite, x + 97 + 17 - (i * 12) - width, y + 23, width, 4, 16 - width * (16.0F / 12.0F), 0, width * (16.0F / 12.0F), 4 * (16.0F / 12.0F));

        }

    }


}
