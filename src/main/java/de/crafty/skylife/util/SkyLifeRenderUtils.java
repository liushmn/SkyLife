package de.crafty.skylife.util;

import de.crafty.lifecompat.api.energy.IEnergyHolder;
import de.crafty.lifecompat.component.LCDataComponents;
import de.crafty.lifecompat.energy.component.StoredEnergy;
import de.crafty.lifecompat.util.EnergyUnitConverter;
import de.crafty.skylife.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.*;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public class SkyLifeRenderUtils {

    public static TextureAtlasSprite getStillFluidTexture(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        return model.stillMaterial().sprite();
    }

    public static TextureAtlasSprite getFlowingFluidTexture(Fluid fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
        return model.flowingMaterial().sprite();
    }

    private static void renderExactSprite(GuiGraphicsExtractor guiGraphics, TextureAtlasSprite sprite, int x, int y, int width, int height, float u0, float v0, float u1, float v1) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(sprite.atlasLocation());

        guiGraphics.guiRenderState.addGuiElement(
                new BlitRenderState(
                        RenderPipelines.GUI_TEXTURED,
                        TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler()),
                        new Matrix3x2f(guiGraphics.pose()),
                        x,
                        y,
                        x + width,
                        y + height,
                        u0,
                        u1,
                        v0,
                        v1,
                        -1,
                        guiGraphics.scissorStack.peek()
                )
        );
    }

    public static void renderGuiSprite(GuiGraphicsExtractor guiGraphics, TextureAtlasSprite sprite, int x, int y, int width, int height, float u0, float v0, float uWidth, float vWidth) {

        float u1 = sprite.getU((u0 + uWidth) / sprite.contents().width());
        float v1 = sprite.getV((v0 + vWidth) / sprite.contents().width());


        u0 = sprite.getU(u0 / sprite.contents().width());
        v0 = sprite.getV(v0 / sprite.contents().height());


        guiGraphics.pose().pushMatrix();
        SkyLifeRenderUtils.renderExactSprite(guiGraphics, sprite, x, y, width, height, u0, v0, u1, v1);
        guiGraphics.pose().popMatrix();
    }

    public static void submitOverlayBlock(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, OverlayBlockRenderState renderState) {
        submitNodeCollector.submitMovingBlock(poseStack, renderState);
    }

    public static OverlayBlockRenderState createOverlayBlockRenderState(BlockEntity blockEntity, BlockState state, float overlayProgress) {
        if (!(blockEntity.getLevel() instanceof ClientLevel level))
            return new OverlayBlockRenderState();

        OverlayBlockRenderState renderState = new OverlayBlockRenderState();
        renderState.blockState = state;
        renderState.blockPos = blockEntity.getBlockPos();
        renderState.randomSeedPos = blockEntity.getBlockPos();
        renderState.biome = level.getBiome(blockEntity.getBlockPos());
        renderState.cardinalLighting = level.cardinalLighting();
        renderState.lightEngine = level.getLightEngine();
        renderState.overlayProgress = overlayProgress;

        return renderState;
    }


    public static void submitMachineEnergyLevel(GuiGraphicsExtractor guiGraphicsExtractor, Font font, @Nullable LocalPlayer localPlayer) {
        if (localPlayer == null || !localPlayer.isCrouching())
            return;

        boolean holdsMachineKey = localPlayer.getItemInHand(InteractionHand.MAIN_HAND).is(ItemRegistry.MACHINE_KEY) || localPlayer.getItemInHand(InteractionHand.OFF_HAND).is(ItemRegistry.MACHINE_KEY);
        if (!holdsMachineKey)
            return;

        if (Minecraft.getInstance().hitResult == null || !(Minecraft.getInstance().hitResult instanceof BlockHitResult blockHitResult))
            return;


        BlockEntity entity = localPlayer.level().getBlockEntity(blockHitResult.getBlockPos());
        if (entity == null)
            return;

        DataComponentMap map = entity.collectComponents();

        if (map.has(LCDataComponents.STORED_ENERGY)) {
            StoredEnergy storedEnergy = map.get(LCDataComponents.STORED_ENERGY);

            //TODO implement energy coloring
            ChatFormatting energyColor = ChatFormatting.RED;
            float filledPercentage = (float) storedEnergy.energy() / (float) storedEnergy.capacity();
            if (filledPercentage >= 0.2F) {
                energyColor = ChatFormatting.YELLOW;
            }

            if (filledPercentage >= 0.8F) {
                energyColor = ChatFormatting.GREEN;
            }

            Component energyString = Component.translatable("energy.lifecompat.stored." + storedEnergy.type().name().toLowerCase()).append(": ").append(Component.literal(EnergyUnitConverter.formatRaw(storedEnergy.energy())).withStyle(energyColor)).append("/").withStyle(ChatFormatting.GRAY).append(Component.literal(EnergyUnitConverter.format(storedEnergy.capacity())).withStyle(ChatFormatting.GRAY));
            int width = font.width(energyString);


            guiGraphicsExtractor.pose().pushMatrix();
            guiGraphicsExtractor.pose().translate(guiGraphicsExtractor.guiWidth() / 2, guiGraphicsExtractor.guiHeight() - 68);
            guiGraphicsExtractor.textWithBackdrop(font, energyString, -width / 2, -12, width, -1);
            guiGraphicsExtractor.pose().popMatrix();
        }

    }

}
