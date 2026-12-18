package de.crafty.skylife.inventory.screens;

import de.crafty.lifecompat.energy.screen.AbstractEnergyContainerScreen;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.inventory.BlockBreakerMenu;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class BlockBreakerScreen extends AbstractEnergyContainerScreen<BlockBreakerMenu> {

    private static final Identifier BLOCK_BREAKER_LOCATION = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/gui/container/block_breaker.png");

    private int toolAnimTick = 0;


    public BlockBreakerScreen(BlockBreakerMenu abstractContainerMenu, Inventory inventory, Component component) {
        super(abstractContainerMenu, inventory, component);

        //TODO maybe different approach than access widening?
        this.imageHeight = 182;
        this.inventoryLabelY = this.inventoryLabelY + 16;
    }


    @Override
    protected void init() {
        super.init();
        this.titleLabelX = this.imageWidth / 2 - font.width(this.title) / 2;
    }

    @Override
    protected void containerTick() {
        super.containerTick();

        this.toolAnimTick++;

        if (this.toolAnimTick >= 100)
            this.toolAnimTick = 0;

    }


    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        this.extractTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BLOCK_BREAKER_LOCATION, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        if (!this.getMenu().getSlot(0).hasItem())
            graphics.blit(RenderPipelines.GUI_TEXTURED, BLOCK_BREAKER_LOCATION, x + 80, y + 18, 176, (this.toolAnimTick / 20) * 16, 16, 16, 256, 256);


        this.renderHorizontalEnergyBar(graphics, x, y, a);
    }

}
