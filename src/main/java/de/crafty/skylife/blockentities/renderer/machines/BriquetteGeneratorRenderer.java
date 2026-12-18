package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.block.machines.SkyLifeEnergyStorageBlock;
import de.crafty.skylife.blockentities.machines.integrated.BriquetteGeneratorBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.BriquetteGeneratorRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class BriquetteGeneratorRenderer extends SimpleEnergyBlockRenderer<BriquetteGeneratorBlockEntity, BriquetteGeneratorRenderState> {


    public BriquetteGeneratorRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Override
    public BriquetteGeneratorRenderState createRenderState() {
        return new BriquetteGeneratorRenderState();
    }

    @Override
    public void extractRenderState(BriquetteGeneratorBlockEntity blockEntity, BriquetteGeneratorRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.generatorState = blockEntity.getBlockState();
    }

    @Override
    public void submit(BriquetteGeneratorRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.submitIOSideCentered(state.generatorState, Direction.UP, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);

    }

}
