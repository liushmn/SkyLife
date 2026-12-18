package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.blockentities.machines.integrated.SolidFluidMergerBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.SolidFluidMergerRenderState;
import de.crafty.skylife.registry.ItemRegistry;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;

@Environment(EnvType.CLIENT)
public class SolidFluidMergerRenderer extends SimpleEnergyBlockRenderer<SolidFluidMergerBlockEntity, SolidFluidMergerRenderState> {

    private ItemModelResolver itemModelResolver;

    public SolidFluidMergerRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);

        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public SolidFluidMergerRenderState createRenderState() {
        return new SolidFluidMergerRenderState();
    }

    @Override
    public void extractRenderState(SolidFluidMergerBlockEntity blockEntity, SolidFluidMergerRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.mergerState = blockEntity.getBlockState();
        state.working = blockEntity.isWorking();
        state.fluid = blockEntity.getFluid();
        state.volume = blockEntity.getVolume();
        state.capacity = blockEntity.getFluidCapacity();

        state.progress = blockEntity.getProgress();
        state.totalMergingTime = blockEntity.getTotalMergingTime();

        state.tint = blockEntity.getFluid() == Fluids.WATER && Minecraft.getInstance().level != null ? new Color(BiomeColors.getAverageWaterColor(Minecraft.getInstance().level, blockEntity.getBlockPos())).getRGB() : -1;

        state.ingredient = blockEntity.getItem(0);

        this.itemModelResolver.updateForTopItem(state.ingredientItemState, blockEntity.getItem(0), ItemDisplayContext.GROUND, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());

        this.itemModelResolver.updateForTopItem(state.outputItemState, blockEntity.getItem(1), ItemDisplayContext.GROUND, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong() + 1);

    }

    @Override
    public void submit(SolidFluidMergerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        LocalPlayer player = Minecraft.getInstance().player;

        if (player != null && player.isHolding(ItemRegistry.MACHINE_KEY)) {
            for (Direction side : Direction.values()) {
                this.submitIOSideCentered(state.mergerState, side, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
            }
        }


        this.renderFluidTank(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
        this.renderItems(state, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
        this.renderFluidAnim(state, poseStack, submitNodeCollector, state.lightCoords);
    }

    private void renderFluidAnim(SolidFluidMergerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light) {


        if (!state.working)
            return;

        Fluid fluid = state.fluid;
        if (fluid == Fluids.EMPTY)
            return;

        //TODO check whether still texture is correct
        TextureAtlasSprite sprite = SkyLifeRenderUtils.getStillFluidTexture(fluid);

        float progression = state.progress / (float) state.totalMergingTime;
        float fluidHeight = px(1.0F + 1.5F * progression);

        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.UP,
                px(1.0F),
                fluidHeight,
                px(1.0F),
                px(14.0F),
                px(14.0F),
                px(1.0F),
                px(1.0F),
                px(14.0F),
                px(14.0F),
                state.tint,
                light
        );

        //Jets

        float jetHeight = px(8.0F) - (fluidHeight - px(1.0F));

        poseStack.pushPose();
        this.renderJetStream(poseStack, submitNodeCollector, sprite, state.tint, light, fluidHeight, jetHeight);
        poseStack.translate(px(10.0F), 0.0F, 0.0F);
        this.renderJetStream(poseStack, submitNodeCollector, sprite, state.tint, light, fluidHeight, jetHeight);
        poseStack.translate(0.0F, 0.0F, px(10.0F));
        this.renderJetStream(poseStack, submitNodeCollector, sprite, state.tint, light, fluidHeight, jetHeight);
        poseStack.translate(px(-10.0F), 0.0F, 0.0F);
        this.renderJetStream(poseStack, submitNodeCollector, sprite, state.tint, light, fluidHeight, jetHeight);
        poseStack.popPose();
    }

    private void renderJetStream(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, int color, int light, float lowerY, float jetHeight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(px(-3.0F), 0.0F, px(1.25F));
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.NORTH,
                px(2.0F),
                lowerY,
                px(2.0F),
                px(2.0F),
                jetHeight,
                px(0.0F),
                0.0F,
                px(4.0F),
                jetHeight * 2,
                color,
                light
        );
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(px(-1.0F), 0.0F, px(1.25F));
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.EAST,
                px(2.0F),
                lowerY,
                px(2.0F),
                px(2.0F),
                jetHeight,
                px(0.0F),
                0.0F,
                px(4.0F),
                jetHeight * 2,
                color,
                light
        );
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(px(-3.0F), 0.0F, px(1.25F));
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.WEST,
                px(2.0F),
                lowerY,
                px(2.0F),
                px(2.0F),
                jetHeight,
                px(0.0F),
                0.0F,
                px(4.0F),
                jetHeight * 2,
                color,
                light
        );
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
        poseStack.translate(px(-3.0F), 0.0F, px(3.25F));
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                sprite,
                Direction.SOUTH,
                px(2.0F),
                lowerY,
                px(2.0F),
                px(2.0F),
                jetHeight,
                px(0.0F),
                0.0F,
                px(4.0F),
                jetHeight * 2,
                color,
                light
        );
        poseStack.popPose();
    }

    private void renderItems(SolidFluidMergerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {
        boolean bothEmpty = state.ingredientItemState.isEmpty() && state.outputItemState.isEmpty();
        boolean bothPresent = !state.ingredientItemState.isEmpty() && !state.outputItemState.isEmpty();

        if (bothEmpty)
            return;


        if (!bothPresent) {
            poseStack.pushPose();

            poseStack.translate(0.5F, px(2.0F), 0.5F + px(1.5F));
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90));

            state.ingredientItemState.submit(poseStack, submitNodeCollector, light, overlay, 0);
            state.outputItemState.submit(poseStack, submitNodeCollector, light, overlay, 0);

            poseStack.popPose();
            return;
        }

        poseStack.pushPose();

        poseStack.translate(0.5F - px(1.0F), px(2.0F), 0.5F + px(1.5F) - px(2.0F));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));
        poseStack.mulPose(Axis.ZP.rotationDegrees(45));

        state.ingredientItemState.submit(poseStack, submitNodeCollector, light, overlay, 0);

        poseStack.popPose();


        poseStack.pushPose();
        poseStack.translate(0.5F + px(0.5F), px(2.0F), 0.5F + px(1.5F));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));
        poseStack.mulPose(Axis.ZN.rotationDegrees(45));
        state.outputItemState.submit(poseStack, submitNodeCollector, light, overlay, 0);
        poseStack.popPose();
}

private void renderFluidTank(SolidFluidMergerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, int overlay) {
    if (state.fluid == Fluids.EMPTY)
        return;

    TextureAtlasSprite spriteStill = SkyLifeRenderUtils.getStillFluidTexture(state.fluid);

    float fillStatus = state.volume / state.capacity;

    if (fillStatus < 1.0F)
        RenderUtils.renderTexturedPlane(
                poseStack,
                RenderTypes.translucentMovingBlock(),
                submitNodeCollector,
                spriteStill,
                Direction.UP,
                px(1.0F + 0.01F),
                px(11.01F + (4.0F - 0.02F) * fillStatus),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px(14.0F - 0.02F),
                px(1.0F + 0.01F),
                px(1.0F + 0.01F),
                px(14.0F - 0.02F),
                px(14.0F - 0.02F),
                state.tint,
                light
        );


    //Sides
    RenderUtils.renderTexturedPlane(
            poseStack,
            RenderTypes.translucentMovingBlock(),
            submitNodeCollector,
            spriteStill,
            Direction.NORTH,
            px(1.0F + 0.01F),
            px(11.0F + 0.01F),
            px(1.0F + 0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            px(1.0F + 0.01F),
            px(0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            state.tint,
            light
    );

    RenderUtils.renderTexturedPlane(
            poseStack,
            RenderTypes.translucentMovingBlock(),
            submitNodeCollector,
            spriteStill,
            Direction.SOUTH,
            px(1.0F + 0.01F),
            px(11.0F + 0.01F),
            px(15.0F - 0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            px(1.0F + 0.01F),
            px(0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            state.tint,
            light
    );

    RenderUtils.renderTexturedPlane(
            poseStack,
            RenderTypes.translucentMovingBlock(),
            submitNodeCollector,
            spriteStill,
            Direction.EAST,
            px(15.0F - 0.01F),
            px(11.0F + 0.01F),
            px(1.0F + 0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            px(1.0F + 0.01F),
            px(0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            state.tint,
            light
    );

    RenderUtils.renderTexturedPlane(
            poseStack,
            RenderTypes.translucentMovingBlock(),
            submitNodeCollector,
            spriteStill,
            Direction.WEST,
            px(1.0F + 0.01F),
            px(11.0F + 0.01F),
            px(1.0F + 0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            px(1.0F + 0.01F),
            px(0.01F),
            px(14.0F - 0.02F),
            px((4.0F - 0.02F) * fillStatus),
            state.tint,
            light
    );
}

private float px(float amount) {
    return 1.0F / 16.0F * amount;
}
}
