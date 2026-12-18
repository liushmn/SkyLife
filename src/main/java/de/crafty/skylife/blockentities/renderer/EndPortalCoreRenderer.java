package de.crafty.skylife.blockentities.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.skylife.blockentities.EndPortalCoreBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.EndPortalCoreRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class EndPortalCoreRenderer implements BlockEntityRenderer<EndPortalCoreBlockEntity, EndPortalCoreRenderState> {


    private final ItemModelResolver itemModelResolver;

    public EndPortalCoreRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public EndPortalCoreRenderState createRenderState() {
        return new EndPortalCoreRenderState();
    }

    @Override
    public void extractRenderState(EndPortalCoreBlockEntity blockEntity, EndPortalCoreRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.partialTicks = partialTicks;

        state.animationStarted = blockEntity.hasAnimationStarted();
        state.animationFinished = blockEntity.hasAnimationFinished();
        state.animationTick = blockEntity.getAnimationTick();
        state.positioningAnimationTime = blockEntity.getPositioningAnimationTime();
        state.positioningAnimationSpeed = blockEntity.getPositioningAnimationSpeed();
        state.circleAnimationTime = blockEntity.getCircleAnimationTime();
        state.circleAnimationSpeed = blockEntity.getCircleAnimationSpeed();
        state.transformationAnimationTime = blockEntity.getTransformationAnimationTime();
        state.transformationAnimationSpeed = blockEntity.getTransformationAnimationSpeed();

        for (int i = 0; i < state.eyeStackStates.length; i++) {
            this.itemModelResolver.updateForTopItem(state.eyeStackStates[i], new ItemStack(Items.ENDER_EYE), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + i);
        }

        state.portalFrameLocations = blockEntity.getPortalFrameLocations(blockEntity.getBlockPos());
    }

    @Override
    public void submit(EndPortalCoreRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.animationStarted || state.animationFinished)
            return;

        float currentTick = state.animationTick + state.partialTicks;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);

        Vec3[] sourceLocations = this.getEyeSourceLocations(state.blockPos);

        if (currentTick <= state.positioningAnimationTime) {
            this.renderPositioningAnimation(state.eyeStackStates, sourceLocations, state.blockPos, state.positioningAnimationSpeed, currentTick, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, currentTick);
            poseStack.popPose();
            return;
        }

        if (currentTick <= state.positioningAnimationTime + state.circleAnimationTime) {
            this.renderCircleAnimation(state.eyeStackStates, sourceLocations, state.blockPos, state.circleAnimationSpeed, (float) (currentTick - state.positioningAnimationTime), poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, currentTick);
            poseStack.popPose();
            return;
        }


        if (currentTick <= state.positioningAnimationTime + state.circleAnimationTime + state.transformationAnimationTime) {
            this.renderTransformationAnimation(state.eyeStackStates, sourceLocations, state.portalFrameLocations, state.blockPos, state.transformationAnimationSpeed, (float) (currentTick - (state.positioningAnimationTime + state.circleAnimationTime)), poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, currentTick);
            poseStack.popPose();
            return;
        }

        poseStack.popPose();
    }

    private Vec3[] getEyeSourceLocations(BlockPos pos) {

        Vec3[] positions = new Vec3[12];

        double posX = pos.getX() + 0.5D;
        double posY = pos.getY() + 1.25D;
        double posZ = pos.getZ() + 0.5D;

        for (int i = 0; i < 12; i++) {

            double angle = Math.toRadians(360.0D / 12 * i);

            double xOff = Math.cos(angle) * 0.75F;
            double zOff = Math.sin(angle) * 0.75F;

            positions[i] = new Vec3(posX + xOff, posY, posZ + zOff);
        }

        return positions;
    }

    //TODO check working
    private void renderPositioningAnimation(ItemStackRenderState[] eyeStackStates, Vec3[] eyeSourceLocations, BlockPos pos, double speed, float animationTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay, float currentTick) {
        Vec3 posVec = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);

        for (int i = 0; i < eyeSourceLocations.length; i++) {
            Vec3 vec = eyeSourceLocations[i];
            Vec3 pointingVec = vec.subtract(posVec);
            Vec3 positionVec = pointingVec.multiply(animationTick * speed, animationTick * speed, animationTick * speed);

            poseStack.pushPose();
            poseStack.translate(positionVec.x(), positionVec.y(), positionVec.z());
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.75F);
            eyeStackStates[i].submit(poseStack, submitNodeCollector, light, overlay, 0);
            poseStack.popPose();
            poseStack.popPose();

        }
    }

    private void renderCircleAnimation(ItemStackRenderState[] eyeStackStates, Vec3[] eyeSourceLocations, BlockPos pos, double rotationSpeed, float animationTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay, float currentTick) {
        Vec3 posVec = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D);

        for (int i = 0; i < eyeSourceLocations.length; i++) {
            Vec3 eyePosVec = eyeSourceLocations[i];
            Vec3 vec = eyePosVec.subtract(posVec);
            vec = vec.yRot((float) Math.toRadians(animationTick * rotationSpeed));
            poseStack.pushPose();
            poseStack.translate(vec.x, 0.75D, vec.z);
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.75F);
            eyeStackStates[i].submit(poseStack, submitNodeCollector, light, overlay, 0);
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    private void renderTransformationAnimation(ItemStackRenderState[] eyeStackStates, Vec3[] eyeSourceLocations, Vec3[] portalFrames, BlockPos pos, double speed, float animationTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay,  float currentTick) {

        for (int i = 0; i < 12; i++) {

            Vec3 portalFrameVec = portalFrames[i];
            Vec3 eyePosVec = eyeSourceLocations[i];

            Vec3 pointingVec = portalFrameVec.add(0.0D, 0.75D, 0.0D).subtract(eyePosVec);
            Vec3 sourcePointingVec = eyePosVec.subtract(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);

            double y = Math.sin(Math.toRadians(Math.min(180, 180.0D * speed * animationTick))) * 1.5D;
            Vec3 posVec = sourcePointingVec.add(pointingVec.multiply(animationTick * speed, 0.0D, animationTick * speed));


            poseStack.pushPose();
            poseStack.translate(posVec.x, 0.75D + y, posVec.z);
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.75F);
            eyeStackStates[i].submit(poseStack, submitNodeCollector, light, overlay, 0);
            poseStack.popPose();
            poseStack.popPose();
        }
    }


}
