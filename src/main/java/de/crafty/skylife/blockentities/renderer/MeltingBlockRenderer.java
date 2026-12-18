package de.crafty.skylife.blockentities.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.skylife.blockentities.MeltingBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.MeltingBlockRenderState;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class MeltingBlockRenderer implements BlockEntityRenderer<MeltingBlockEntity, MeltingBlockRenderState> {

    public MeltingBlockRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public MeltingBlockRenderState createRenderState() {
        return new MeltingBlockRenderState();
    }

    //TODO cleanup redundant code (probably the whole for loop replacement in BlockFeatureRenderer?)
    @Override
    public void extractRenderState(MeltingBlockEntity blockEntity, MeltingBlockRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.meltingBlockRenderState = SkyLifeRenderUtils.createOverlayBlockRenderState(blockEntity, blockEntity.getMeltingBlock().defaultBlockState(), blockEntity.getProgress());
    }

    @Override
    public void submit(MeltingBlockRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        SkyLifeRenderUtils.submitOverlayBlock(submitNodeCollector, poseStack, state.meltingBlockRenderState);
    }

}
