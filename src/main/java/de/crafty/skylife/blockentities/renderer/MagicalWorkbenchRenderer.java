package de.crafty.skylife.blockentities.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.skylife.blockentities.MagicalWorkbenchBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.MagicalWorkbenchRenderState;
import de.crafty.skylife.registry.ItemRegistry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class MagicalWorkbenchRenderer implements BlockEntityRenderer<MagicalWorkbenchBlockEntity, MagicalWorkbenchRenderState> {


    private final ItemModelResolver itemModelResolver;


    public MagicalWorkbenchRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public @NonNull MagicalWorkbenchRenderState createRenderState() {
        return new MagicalWorkbenchRenderState();
    }

    //TODO add particles
    @Override
    public void extractRenderState(MagicalWorkbenchBlockEntity blockEntity, MagicalWorkbenchRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.animationStarted = blockEntity.hasAnimationStarted();
        state.animationFinished = blockEntity.hasAnimationFinished();

        state.partialTicks = partialTicks;
        state.animationTick = blockEntity.getAnimationTick();

        state.ritualBlocks = blockEntity.getRitualBlocks();

        for(int i = 0; i < blockEntity.getRitualBlocks().size(); i++){
            state.ritualItemStates.add(new ItemStackRenderState());
        }

        if(blockEntity.getRitualItems() == null)
            return;


        for (int i = 0; i < blockEntity.getRitualItems().length; i++) {
            ItemStackRenderState itemState = state.ritualItemStates.get(i);
            ItemStack ritualItem = blockEntity.getRitualItems()[i];

            this.itemModelResolver.updateForTopItem(itemState, ritualItem, ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + i);
        }

        this.itemModelResolver.updateForTopItem(state.artifactState, new ItemStack(ItemRegistry.DRAGON_ARTIFACT), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() - 1);
    }

    @Override
    public void submit(MagicalWorkbenchRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.animationStarted || state.animationFinished)
            return;


        float currentTick = state.animationTick + state.partialTicks;

        poseStack.pushPose();

        double morphAnimationSpeed = 0.005D;
        double morphAnimationTime = 1 / morphAnimationSpeed;

        if (currentTick <= morphAnimationTime) {
            this.renderMorphAnimation(state, morphAnimationSpeed, currentTick, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            return;
        }

        double transformationAnimationSpeed = 0.005D;
        double transformationAnimationTime = 1 / transformationAnimationSpeed;

        if (currentTick <= morphAnimationTime + transformationAnimationTime) {
            this.renderTransformationAnimation(state, 0.1F * Math.pow(morphAnimationTime, 2), transformationAnimationSpeed, (float) (currentTick - morphAnimationTime), poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            return;
        }


        poseStack.popPose();
    }

    private void renderMorphAnimation(MagicalWorkbenchRenderState state, double speed, float animationTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        Vec3 srcPosVecInt = new Vec3(state.blockPos.getX(), state.blockPos.getY(), state.blockPos.getZ());


        for (int i = 0; i < state.ritualBlocks.size(); i++) {
            BlockPos p = state.ritualBlocks.get(i);

            Vec3 posVec = new Vec3(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D);
            Vec3 pointingVec = posVec.subtract(srcPosVecInt);

            Vec3 moveVec = new Vec3(0.0D, 2.5D, 0.0D);

            poseStack.pushPose();
            poseStack.translate(pointingVec.x(), pointingVec.y() + moveVec.multiply(0.0D, speed * animationTick, 0.0D).y(), pointingVec.z());
            poseStack.pushPose();

            float scale = (float) (2.0F - (1.5F * speed * animationTick));

            poseStack.scale(scale, scale, scale);
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians((0.1F * Math.pow(animationTick, 2)))));
            state.ritualItemStates.get(i).submit(poseStack, submitNodeCollector, light, overlay, 0);
            poseStack.popPose();
            poseStack.popPose();
            poseStack.popPose();

        }

    }

    private void renderTransformationAnimation(MagicalWorkbenchRenderState state, double rotationSpeed, double speed, float animationTick, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {

        Vec3 srcPosVecInt = new Vec3(state.blockPos.getX(), state.blockPos.getY(), state.blockPos.getZ());

        for(int i = 0; i < state.ritualBlocks.size(); i++){

            BlockPos p = state.ritualBlocks.get(i);

            Vec3 posVec = new Vec3(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D);
            Vec3 pointingVec = posVec.subtract(srcPosVecInt).add(0.0D, 2.5D, 0.0D);

            Vec3 moveVec = new Vec3(state.blockPos.getX() + 0.5D, state.blockPos.getY() + 0.5D + 5.0D, state.blockPos.getZ() + 0.5D).subtract(posVec.add(0.0D, 2.5D, 0.0D)).multiply(new Vec3(speed * animationTick, speed * animationTick, speed * animationTick));

            poseStack.pushPose();
            poseStack.translate(pointingVec.x(), pointingVec.y(), pointingVec.z());
            poseStack.pushPose();
            poseStack.translate(moveVec.x(), moveVec.y(), moveVec.z());
            poseStack.pushPose();
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(rotationSpeed * animationTick)));
            state.ritualItemStates.get(i).submit(poseStack, submitNodeCollector, light, overlay, 0);
            poseStack.popPose();
            poseStack.popPose();
            poseStack.popPose();
            poseStack.popPose();

        }


        Vec3 moveVec = new Vec3(state.blockPos.getX() + 0.5D, state.blockPos.getY() + 5.5D, state.blockPos.getZ() + 0.5D).subtract(srcPosVecInt.add(0.5D, 0.5D, 0.5D)).multiply(new Vec3(speed * animationTick, speed * animationTick, speed * animationTick));

        poseStack.pushPose();
        poseStack.translate(0.5D + moveVec.x(), 0.5D + moveVec.y(), 0.5D + moveVec.z());
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(0.4F * Math.pow(animationTick, 2))));
        state.artifactState.submit(poseStack, submitNodeCollector, light, overlay, 0);
        poseStack.popPose();
        poseStack.popPose();
        poseStack.popPose();

    }
}
