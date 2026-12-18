package de.crafty.skylife.blockentities.renderer.fluid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.crafty.lifecompat.api.fluid.logistic.pipe.AbstractFluidPipeBlockEntity;
import de.crafty.lifecompat.api.fluid.logistic.pipe.BaseFluidPipeBlock;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.blockentities.renderer.state.fluid.FluidPipeRenderState;
import de.crafty.skylife.registry.EntityRegistry;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;
import java.util.List;

public class FluidPipeRenderer<T extends AbstractFluidPipeBlockEntity> implements BlockEntityRenderer<T, FluidPipeRenderState> {

    private static final Identifier ARROWS = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/fluid/fluid_pipe_io_widgets.png");

    protected final ModelPart downArrowModel, upArrowModel, io_model;

    public FluidPipeRenderer(BlockEntityRendererProvider.Context context) {

        this.downArrowModel = context.bakeLayer(EntityRegistry.ModelLayers.FLUID_PIPE_DOWN_ARROW).getChild("main");
        this.upArrowModel = context.bakeLayer(EntityRegistry.ModelLayers.FLUID_PIPE_UP_ARROW).getChild("main");
        this.io_model = context.bakeLayer(EntityRegistry.ModelLayers.FLUID_PIPE_INOUT).getChild("main");

    }

    @Override
    public FluidPipeRenderState createRenderState() {
        return new FluidPipeRenderState();
    }

    @Override
    public void extractRenderState(T blockEntity, FluidPipeRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.downState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.DOWN) : BaseFluidPipeBlock.ConnectionState.NONE;
        state.upState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.UP) : BaseFluidPipeBlock.ConnectionState.NONE;

        state.northState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.NORTH) : BaseFluidPipeBlock.ConnectionState.NONE;
        state.eastState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.EAST) : BaseFluidPipeBlock.ConnectionState.NONE;
        state.southState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.SOUTH) : BaseFluidPipeBlock.ConnectionState.NONE;
        state.westState = blockEntity.hasLevel() ? BaseFluidPipeBlock.getConnectionStateForNeighbor(blockEntity.getLevel(), blockEntity.getBlockPos(), Direction.WEST) : BaseFluidPipeBlock.ConnectionState.NONE;

        state.bufferedFluid = blockEntity.getBufferedFluid();


        for(Direction dir : Direction.values()){
            state.transferModes.put(dir, blockEntity.getTransferMode(dir));
        }

        state.tint = blockEntity.getBufferedFluid() == Fluids.WATER && Minecraft.getInstance().level != null ? new Color(BiomeColors.getAverageWaterColor(Minecraft.getInstance().level, blockEntity.getBlockPos())).getRGB() : -1;
    }

    @Override
    public void submit(FluidPipeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {


        //TransferMode rendering ---------
        if (state.upState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsUp(this.getModelForTransferMode(state.transferModes.get(Direction.UP), false), poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.downState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsDown(this.getModelForTransferMode(state.transferModes.get(Direction.DOWN), true), poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.eastState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsEast(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.westState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsWest(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.northState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsNorth(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.southState == BaseFluidPipeBlock.ConnectionState.ATTACHED)
            this.renderIOIconsSouth(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

        if (state.bufferedFluid == Fluids.EMPTY)
            return;


        TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(state.bufferedFluid);
        //Fluid Rendering ---------
        this.renderCoreFluid(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.downState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidDown(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.upState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidUp(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.northState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidNorth(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.southState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidSouth(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.eastState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidEast(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);

        if (state.westState != BaseFluidPipeBlock.ConnectionState.NONE)
            this.renderFluidWest(poseStack, submitNodeCollector, spriteStill, state.tint, state.lightCoords);
    }

    private void renderIOIconsUp(ModelPart model, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        if (model == null)
            return;

        for (Direction side : List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.translate(px(6.0F), px(15.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }

    private void renderIOIconsDown(ModelPart model, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        if (model == null)
            return;


        for (Direction side : List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.translate(px(6.0F), px(0.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }

    private void renderIOIconsEast(FluidPipeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        ModelPart model = this.getModelForTransferMode(state.transferModes.get(Direction.EAST), false);
        ModelPart modelReversed = this.getModelForTransferMode(state.transferModes.get(Direction.EAST), true);


        if (state.transferModes.get(Direction.EAST) == AbstractFluidPipeBlockEntity.TransferMode.NONE)
            return;

        for (Direction side : List.of(Direction.SOUTH)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(-1.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();

        }

        for (Direction side : List.of(Direction.NORTH, Direction.DOWN, Direction.UP)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(-16.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }

    private void renderIOIconsWest(FluidPipeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        ModelPart model = this.getModelForTransferMode(state.transferModes.get(Direction.WEST), false);
        ModelPart modelReversed = this.getModelForTransferMode(state.transferModes.get(Direction.WEST), true);

        AbstractFluidPipeBlockEntity.TransferMode transferMode = state.transferModes.get(Direction.WEST);

        if (transferMode == AbstractFluidPipeBlockEntity.TransferMode.NONE)
            return;



        for (Direction side : List.of(Direction.NORTH, Direction.DOWN, Direction.UP)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(-1.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();

        }

        for (Direction side : List.of(Direction.SOUTH)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            poseStack.translate(px(6.0F), px(-16.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }

    private void renderIOIconsNorth(FluidPipeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        ModelPart model = this.getModelForTransferMode(state.transferModes.get(Direction.NORTH), false);
        ModelPart modelReversed = this.getModelForTransferMode(state.transferModes.get(Direction.NORTH), true);


        if (state.transferModes.get(Direction.NORTH) == AbstractFluidPipeBlockEntity.TransferMode.NONE)
            return;


        for (Direction side : List.of(Direction.WEST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90));
            poseStack.translate(px(6.0F), px(-16.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();

        }

        for (Direction side : List.of(Direction.EAST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(-1.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }

        for (Direction side : List.of(Direction.UP)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            //poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(0.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }

        for (Direction side : List.of(Direction.DOWN)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            //poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(15.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }

    private void renderIOIconsSouth(FluidPipeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        ModelPart model = this.getModelForTransferMode(state.transferModes.get(Direction.SOUTH), false);
        ModelPart modelReversed = this.getModelForTransferMode(state.transferModes.get(Direction.SOUTH), true);


        if (state.transferModes.get(Direction.SOUTH) == AbstractFluidPipeBlockEntity.TransferMode.NONE)
            return;


        for (Direction side : List.of(Direction.WEST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90));
            poseStack.translate(px(6.0F), px(-1.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();

        }

        for (Direction side : List.of(Direction.EAST)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(-16.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }

        for (Direction side : List.of(Direction.UP)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            //poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(15.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(model, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }

        for (Direction side : List.of(Direction.DOWN)) {
            poseStack.pushPose();
            this.translateByDirection(side, poseStack);
            //poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0.0F, 0.0F, 1.0F);
            poseStack.translate(px(6.0F), px(0.0F), px(4.0F - 0.001F));
            poseStack.scale(1.0F / 3.0F, 1.0F / 3.0F, 1.0F);
            submitNodeCollector.submitModelPart(modelReversed, poseStack, RenderTypes.entityCutout(ARROWS), light, overlay, null);
            poseStack.popPose();
        }
    }


    protected void translateByDirection(Direction direction, PoseStack poseStack) {
        if (direction == Direction.EAST) {
            poseStack.mulPose(Axis.YP.rotationDegrees(270));
            poseStack.translate(0.0F, 0.0F, -1.0F);
        }
        if (direction == Direction.SOUTH) {
            poseStack.translate(1.0F, 0.0F, 1.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180));
        }
        if (direction == Direction.WEST) {
            poseStack.translate(0.0F, 0.0F, 1.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(90));
        }
        if (direction == Direction.UP) {
            poseStack.translate(0.0F, 1.0F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
        }
        if (direction == Direction.DOWN) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90));
            poseStack.translate(0.0F, -1.0F, 0.0F);
        }
    }

    private ModelPart getModelForTransferMode(AbstractFluidPipeBlockEntity.TransferMode mode, boolean reversed) {
        return switch (mode) {
            case EXTRACTING ->
                    reversed ? this.downArrowModel : this.upArrowModel;
            case INSERTING ->
                    reversed ? this.upArrowModel : this.downArrowModel;
            case INOUT -> this.io_model;

            default -> null;
        };
    }

    private void renderCoreFluid(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {
        //Top
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(6.0F),
                px(10.5F),
                px(6.0F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );

        //Down
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.DOWN,
                px(6.0F),
                px(5.5F),
                px(6.0F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );

        //North
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(6.0F),
                px(6.0F),
                px(5.5F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(10.5F),
                px(6.0F),
                px(6.0F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );

        //South
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(6.0F),
                px(6.0F),
                px(10.5F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );

        //West
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(5.5F),
                px(6.0F),
                px(6.0F),
                px(4.0F),
                px(4.0F),
                0.1F,
                0.1F,
                0.8F,
                0.8F,
                color,
                light
        );
    }

    private void renderFluidUp(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {

        //North
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(7.0F),
                px(11.0F),
                px(5.5F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(10.5F),
                px(11.0F),
                px(7.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //South
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(7.0F),
                px(11.0F),
                px(10.5F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(5.5F),
                px(11.0F),
                px(7.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );
    }

    private void renderFluidDown(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {

        //North
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(7.0F),
                px(0.0F),
                px(5.5F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(10.5F),
                px(0.0F),
                px(7.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //South
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(7.0F),
                px(0.0F),
                px(10.5F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(5.5F),
                px(0.0F),
                px(7.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

    }

    private void renderFluidNorth(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {


        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(10.5F),
                px(7.0F),
                px(0.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //West
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(5.5F),
                px(7.0F),
                px(0.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //Top
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(7.0F),
                px(10.5F),
                px(0.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //Down
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.DOWN,
                px(7.0F),
                px(5.5F),
                px(0.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

    }

    private void renderFluidSouth(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {

        //East
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(10.5F),
                px(7.0F),
                px(11.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //West
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(5.5F),
                px(7.0F),
                px(11.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //Top
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(7.0F),
                px(10.5F),
                px(11.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

        //Down
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.DOWN,
                px(7.0F),
                px(5.5F),
                px(11.0F),
                px(2.0F),
                px(5.0F),
                0.3F,
                0.0F,
                0.4F,
                1.0F,
                color,
                light
        );

    }

    private void renderFluidEast(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {

        //Up
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(11.0F),
                px(10.5F),
                px(7.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //Down
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.DOWN,
                px(11.0F),
                px(5.5F),
                px(7.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //North
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(11.0F),
                px(7F),
                px(5.5F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //South
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(11.0F),
                px(7F),
                px(10.5F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

    }

    private void renderFluidWest(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light) {

        //Up
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(0.0F),
                px(10.5F),
                px(7.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //Down
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.DOWN,
                px(0.0F),
                px(5.5F),
                px(7.0F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //North
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(0.0F),
                px(7F),
                px(5.5F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

        //South
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(0.0F),
                px(7F),
                px(10.5F),
                px(5.0F),
                px(2.0F),
                0.0F,
                0.3F,
                1.0F,
                0.4F,
                color,
                light
        );

    }

    private float px(float amount) {
        return 1.0F / 16.0F * amount;
    }

    public static LayerDefinition createUpArrowLayer() {
        return withDefinedUV(2, 0);
    }

    public static LayerDefinition createDownArrowLayer() {
        return withDefinedUV(2, 8);
    }

    public static LayerDefinition createIOLayer() {
        return withDefinedUV(2, 4);
    }

    private static LayerDefinition withDefinedUV(int u, int v) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("main", CubeListBuilder.create().texOffs(u, v).addBox(0.0F, 0.0F, 0.0F, 12.0F, 3.0F, 0.1F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }
}
