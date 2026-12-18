package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.blockentities.machines.integrated.FluidPumpBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.FluidPumpRenderState;
import de.crafty.skylife.registry.ItemRegistry;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;

public class FluidPumpRenderer extends SimpleEnergyBlockRenderer<FluidPumpBlockEntity, FluidPumpRenderState> {

    public FluidPumpRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);
    }


    @Override
    public FluidPumpRenderState createRenderState() {
        return new FluidPumpRenderState();
    }

    @Override
    public void extractRenderState(FluidPumpBlockEntity blockEntity, FluidPumpRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.pumpState = blockEntity.getBlockState();
        state.fluid = blockEntity.getFluid();

        state.volume = blockEntity.getVolume();
        state.capacity = blockEntity.getFluidCapacity();

        state.tint = state.fluid == Fluids.WATER && Minecraft.getInstance().level != null ? new Color(BiomeColors.getAverageWaterColor(Minecraft.getInstance().level, blockEntity.getBlockPos())).getRGB() : -1;;
    }

    @Override
    public void submit(FluidPumpRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        LocalPlayer player = Minecraft.getInstance().player;

        if (player != null && player.isHolding(ItemRegistry.MACHINE_KEY)) {
            for (Direction side : Direction.values()) {
                this.submitIOSideCentered(state.pumpState, side, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
            }
        }

        if(state.fluid == Fluids.EMPTY)
            return;

        TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(state.fluid);

        float fillStatus = (float) state.volume / (float) state.capacity;

        if (fillStatus < 1.0F)
            RenderUtils.renderTexturedPlane(
                    poseStack,
                    RenderTypes.translucentMovingBlock(),
                    submitNodeCollector,
                    spriteStill,
                    Direction.UP,
                    px(1.0F + 0.01F),
                    px(4.01F + (8.0F - 0.02F) * fillStatus),
                    px(1.0F + 0.01F),
                    px(14.0F - 0.02F),
                    px(14.0F - 0.02F),
                    px(1.0F + 0.01F),
                    px(1.0F + 0.01F),
                    px(14.0F - 0.02F),
                    px(14.0F - 0.02F),
                    state.tint,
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
                px(4.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.SOUTH,
                px(1.0F + 0.01F),
                px(4.0F + 0.01F),
                px(15.0F - 0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.EAST,
                px(15.0F - 0.01F),
                px(4.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords
        );

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.WEST,
                px(1.0F + 0.01F),
                px(4.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(0.01F),
                px(14.0F - 0.02F),
                px((8.0F - 0.02F) * fillStatus),
                state.tint,
                state.lightCoords

        );

    }


    private float px(float amount) {
        return 1.0F / 16.0F * amount;
    }
}
