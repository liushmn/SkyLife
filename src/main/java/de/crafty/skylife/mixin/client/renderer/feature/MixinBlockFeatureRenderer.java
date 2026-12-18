package de.crafty.skylife.mixin.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import de.crafty.skylife.util.OverlayBlockRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.BlockFeatureRenderer;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BlockFeatureRenderer.class)
public class MixinBlockFeatureRenderer {


    @Shadow
    private static void putBakedQuad(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float x, float y, float z, BakedQuad quad, QuadInstance instance, ChunkSectionLayer layer) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }


    /**
     * Except overlay render states
     * @param instance
     * @return
     */
    @Redirect(method = "renderMovingBlockSubmits", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;getMovingBlockSubmits()Ljava/util/List;"))
    private List<SubmitNodeStorage.MovingBlockSubmit> excludeOverlayBlocks(SubmitNodeCollection instance){
        return instance.getMovingBlockSubmits().stream().filter(movingBlockSubmit -> !(movingBlockSubmit.movingBlockRenderState() instanceof OverlayBlockRenderState)).toList();
    }

    /**
     * Thanks to minecraft
     * Since fabric injects straight into the render method, we need to re-include the vanilla method for our custom render state
     * @param nodeCollection
     * @param bufferSource
     * @param blockStateModelSet
     * @param optionsState
     * @param translucent
     * @param ci
     */
    @Inject(method = "renderMovingBlockSubmits", at = @At("HEAD"))
    private void renderSubmittedOverlayRenderStates(SubmitNodeCollection nodeCollection, MultiBufferSource.BufferSource bufferSource, BlockStateModelSet blockStateModelSet, OptionsRenderState optionsState, boolean translucent, CallbackInfo ci){

        PoseStack poseStack = new PoseStack();
        BlockQuadOutput output = (x, y, z, quad, instance) -> putBakedQuad(poseStack, bufferSource, x, y, z, quad, instance, quad.materialInfo().layer());
        BlockQuadOutput solidOutput = (x, y, z, quad, instance) -> putBakedQuad(poseStack, bufferSource, x, y, z, quad, instance, ChunkSectionLayer.SOLID);
        boolean cutoutLeaves = optionsState.cutoutLeaves;
        ModelBlockRenderer blockRenderer = new ModelBlockRenderer(optionsState.ambientOcclusion, false, Minecraft.getInstance().getBlockColors());

        for (SubmitNodeStorage.MovingBlockSubmit submit : nodeCollection.getMovingBlockSubmits()) {

            if(!(submit.movingBlockRenderState() instanceof OverlayBlockRenderState overlayBlockRenderState))
                continue;

            BlockState blockState = overlayBlockRenderState.blockState;
            BlockStateModel model = blockStateModelSet.get(blockState);
            if (model.hasMaterialFlag(1) == translucent) {
                poseStack.setIdentity();
                poseStack.mulPose(submit.pose());
                BlockQuadOutput blockOutput = ModelBlockRenderer.forceOpaque(cutoutLeaves, blockState) ? solidOutput : output;
                long blockSeed = blockState.getSeed(overlayBlockRenderState.randomSeedPos);
                blockRenderer.tesselateBlock(blockOutput, 0.0F, 0.0F, 0.0F, overlayBlockRenderState, overlayBlockRenderState.blockPos, blockState, model, blockSeed);
            }
        }

    }
}
