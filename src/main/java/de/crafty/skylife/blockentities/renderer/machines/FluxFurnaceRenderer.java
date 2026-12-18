package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.blockentities.machines.integrated.FluxFurnaceBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.FluxFurnaceRenderState;
import de.crafty.skylife.registry.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FluxFurnaceRenderer extends SimpleEnergyBlockRenderer<FluxFurnaceBlockEntity, FluxFurnaceRenderState> {


    public FluxFurnaceRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Override
    public FluxFurnaceRenderState createRenderState() {
        return new FluxFurnaceRenderState();
    }

    @Override
    public void extractRenderState(FluxFurnaceBlockEntity blockEntity, FluxFurnaceRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.furnaceState = blockEntity.getBlockState();
    }

    @Override
    public void submit(FluxFurnaceRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        LocalPlayer player = Minecraft.getInstance().player;

        if (player != null && player.isHolding(ItemRegistry.MACHINE_KEY)) {
            for (Direction side : Direction.values()) {
                this.submitIOSideCentered(state.furnaceState, side, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
            }
        }
    }

}
