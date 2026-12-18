package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.block.machines.SkyLifeEnergyStorageBlock;
import de.crafty.skylife.blockentities.machines.SkyLifeEnergyStorageBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.EnergyStorageRenderState;
import de.crafty.skylife.registry.EntityRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.awt.*;

public class EnergyStorageRenderer extends SimpleEnergyBlockRenderer<SkyLifeEnergyStorageBlockEntity, EnergyStorageRenderState> {

    public static final Identifier LOW_CORE_TEXTURE = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/energy_storage/energy_core_low.png");
    public static final Identifier MEDIUM_CORE_TEXTURE = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/energy_storage/energy_core_medium.png");
    public static final Identifier HIGH_CORE_TEXTURE = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/energy_storage/energy_core_high.png");

    private final ModelPart coreModel;

    public EnergyStorageRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);

        this.coreModel = ctx.bakeLayer(EntityRegistry.ModelLayers.ENERGY_STORAGE_CORE).getChild("main");
    }

    @Override
    public EnergyStorageRenderState createRenderState() {
        return new EnergyStorageRenderState();
    }

    @Override
    public void extractRenderState(SkyLifeEnergyStorageBlockEntity blockEntity, EnergyStorageRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.tier = blockEntity.getTier();
        state.storageState = blockEntity.getBlockState();
        state.storedEnergy = blockEntity.getStoredEnergy();
        state.gameTime = blockEntity.hasLevel() ? blockEntity.getLevel().getGameTime() : 0L;
    }

    public void submit(EnergyStorageRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        if (this.getStorageSpecificTexture(state) == null)
            return;

        if(!(state.storageState.getBlock() instanceof SkyLifeEnergyStorageBlock))
            return;

        for(Direction side : Direction.values()){
            this.submitIOSideCentered(state.storageState, side, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }

        if (state.storedEnergy == 0)
            return;

        //TODO check removed depth mask relevance
        float filled = state.storedEnergy / ((float) state.tier.getCapacity());
        float transparency = 0.25F + (0.75F * filled);
        Color color = new Color(1.0F, 1.0F, 1.0F, transparency);
        poseStack.pushPose();
        poseStack.translate(0.5F, -0.625F, 0.5F);
        poseStack.rotateAround(Axis.YP.rotationDegrees(state.gameTime % 360), 0.0F, 1.0F, 0.0F);
        submitNodeCollector.submitModelPart(this.coreModel, poseStack, RenderTypes.entityTranslucent(this.getStorageSpecificTexture(state)), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();

        Direction direction = state.storageState.getValue(SkyLifeEnergyStorageBlock.FACING);

        Font font = Minecraft.getInstance().font;
        Component progress = Component.literal((int) (filled * 100) + "%");
        poseStack.pushPose();
        this.translateByDirection(direction, poseStack);
        poseStack.translate(0.5F, 0.625F, -0.000125F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.scale(0.015625F * 0.65F, -0.015625F * 0.65F, 0.015625F * 0.65F);
        //TODO check correct rendering
        submitNodeCollector.submitText(poseStack, -font.width(progress) / 2.0F + 0.5F, -font.lineHeight / 2.0F, progress.getVisualOrderText(), false, Font.DisplayMode.NORMAL, state.lightCoords, -1, 0, 0);
        poseStack.popPose();
    }


    private Identifier getStorageSpecificTexture(EnergyStorageRenderState state) {
        return switch (state.tier) {
            case LOW -> LOW_CORE_TEXTURE;
            case MEDIUM -> MEDIUM_CORE_TEXTURE;
            case HIGH -> HIGH_CORE_TEXTURE;
        };
    }

    public static LayerDefinition createCoreLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -12.0F, -3.0F, 6.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

}
