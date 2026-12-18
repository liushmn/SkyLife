package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.blockentities.machines.integrated.BlockMelterBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.BlockMelterRenderState;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;

@Environment(EnvType.CLIENT)
public class BlockMelterRenderer extends SimpleEnergyBlockRenderer<BlockMelterBlockEntity, BlockMelterRenderState> {


    private final ItemModelResolver itemModelResolver;

    public BlockMelterRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);

        this.itemModelResolver = ctx.itemModelResolver();
    }


    @Override
    public BlockMelterRenderState createRenderState() {
        return new BlockMelterRenderState();
    }

    @Override
    public void extractRenderState(BlockMelterBlockEntity blockEntity, BlockMelterRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        int red = 255;
        int green = Math.round((255 - state.meltingProgress * 150));
        int blue = Math.round((255 - state.meltingProgress * 150));
        int tint = new Color(red, green, blue).getRGB();

        state.melterState = blockEntity.getBlockState();
        state.meltingProgress = blockEntity.getMeltingProgress();
        state.meltingBlockRenderState = SkyLifeRenderUtils.createOverlayBlockRenderState(blockEntity, blockEntity.getMeltingBlock().defaultBlockState(), blockEntity.getMeltingProgress());
        state.meltingBlock = blockEntity.getMeltingBlock();



        //state.meltingItemState.firstLayer().tintLayers().set(0, tint);
        this.itemModelResolver.updateForTopItem(state.meltingItemState, blockEntity.getMeltingStack(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());

        state.meltingStack = blockEntity.getMeltingStack();
        state.fluid = blockEntity.getFluid();
        state.volume = blockEntity.getVolume();
        state.capacity = blockEntity.getFluidCapacity();

        state.tint = blockEntity.getFluid() == Fluids.WATER && Minecraft.getInstance().level != null ? new Color(BiomeColors.getAverageWaterColor(Minecraft.getInstance().level, blockEntity.getBlockPos())).getRGB() : -1;

    }

    @Override
    public void submit(BlockMelterRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.submitIOSideCentered(state.melterState, Direction.DOWN, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        //Block Rendering

        if (state.meltingBlock != Blocks.AIR) {

            poseStack.pushPose();
            poseStack.translate(px(5.5F), px(15.0F), px(5.5F));
            poseStack.scale(px(5.0F), px(5.0F), px(5.0F));
            SkyLifeRenderUtils.submitOverlayBlock(submitNodeCollector, poseStack, state.meltingBlockRenderState);
            poseStack.popPose();
        } else if (!state.meltingStack.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5F, px(15.5F), 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.scale(px(7.0F), px(7.0F), px(7.0F));
            //TODO check carefully
            state.meltingItemState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

            poseStack.popPose();
    }


        //Fluid rendering ---------

        if (state.fluid == Fluids.EMPTY)
            return;

        TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(state.fluid);

        float fillStatus = (float) state.volume / (float) state.capacity;

        //Top
        if (fillStatus < 1.0F)
            RenderUtils.renderTexturedPlane(
                    poseStack,
                    RenderTypes.translucentMovingBlock(),
                    submitNodeCollector,
                    spriteStill,
                    Direction.UP,
                    px(1.0F + 0.01F),
                    px(1.01F + (10.0F - 0.02F) * fillStatus),
                    px(1.0F + 0.01F),
                    px(14.0F - 0.02F),
                    px(14.0F - 0.02F),
                    px(1.0F + 0.01F),
                    px(1.0F + 0.01F),
                    px(14.0F - 0.02F),
                    px(14.0F - 0.02F),
                    -1,
                    state.lightCoords
            );

        //Sides
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.NORTH,
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                -1,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.SOUTH,
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(15.0F - 0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                -1,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.EAST,
                px(15.0F - 0.01F),
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                -1,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.WEST,
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((10.0F - 0.02F) * fillStatus),
                -1,
                state.lightCoords
        );
    }

    private float px(float amount) {
        return 1.0F / 16.0F * amount;
    }


}
