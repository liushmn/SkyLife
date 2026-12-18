package de.crafty.skylife.blockentities.renderer.fluid;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.lifecompat.fluid.blockentity.AbstractFluidContainerBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.fluid.FluidStorageRenderState;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;

@Environment(EnvType.CLIENT)
public class FluidStorageRenderer<T extends AbstractFluidContainerBlockEntity> implements BlockEntityRenderer<T, FluidStorageRenderState> {


    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("minecraft", "block/water_still");

    public FluidStorageRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public FluidStorageRenderState createRenderState() {
        return new FluidStorageRenderState();
    }

    @Override
    public void extractRenderState(T blockEntity, FluidStorageRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.fluid = blockEntity.getFluid();
        state.tint = blockEntity.getFluid() == Fluids.WATER && Minecraft.getInstance().level != null ? new Color(BiomeColors.getAverageWaterColor(Minecraft.getInstance().level, blockEntity.getBlockPos())).getRGB() : -1;

        state.volume = blockEntity.getVolume();
        state.capacity = blockEntity.getFluidCapacity();
    }

    @Override
    public void submit(FluidStorageRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        if (state.fluid == Fluids.EMPTY)
            return;

        TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(state.fluid);


        float fillStatus = (float) state.volume / (float) state.capacity;

        poseStack.pushPose();

        //Top
        if (fillStatus < 1.0F) {
            RenderUtils.renderTexturedPlane(
                    poseStack,
                    RenderTypes.translucentMovingBlock(),
                    submitNodeCollector,
                    spriteStill,
                    Direction.UP,
                    px(2.01F),
                    px(1.01F) + px(14.0F - 0.02F) * fillStatus,
                    px(2.01F),
                    px(12.0F - 0.02F),
                    px(12.0F - 0.02F),
                    px(1.0F + 0.01F),
                    px(1.0F + 0.01F),
                    px(12.0F - 0.02F),
                    px(12.0F - 0.02F),
                    state.tint,
                    state.lightCoords);

        }

        //Sides
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.NORTH,
                px(2.0F + 0.01F),
                px(1.0F + 0.01F),
                px(2.0F + 0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords);


        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.EAST,
                px(14.0F - 0.01F),
                px(1.01F),
                px(2.0F + 0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords);

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.SOUTH,
                px(2.0F + 0.01F),
                px(1.01F),
                px(14.0F - 0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords);

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.WEST,
                px(2.0F + 0.01F),
                px(1.01F),
                px(2.0F + 0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(12.0F - 0.02F),
                px((14.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords);

        poseStack.popPose();

    }



    private float px(float amount) {
        return 1.0F / 16.0F * amount;
    }
}
