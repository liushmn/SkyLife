package de.crafty.skylife.blockentities.renderer;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.blockentities.GraveStoneBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.GraveStoneRenderState;
import de.crafty.skylife.util.RenderUtils;
import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class GraveStoneRenderer implements BlockEntityRenderer<GraveStoneBlockEntity, GraveStoneRenderState> {


    private final Font font;
    private Supplier<PlayerSkin> texturesSupplier;

    public GraveStoneRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.font();
    }


    @Override
    public GraveStoneRenderState createRenderState() {
        return new GraveStoneRenderState();
    }

    @Override
    public void extractRenderState(GraveStoneBlockEntity blockEntity, GraveStoneRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.owner = blockEntity.getOwner();
    }

    @Override
    public void submit(GraveStoneRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.owner == null)
            return;

        if (this.texturesSupplier == null)
            this.texturesSupplier = Minecraft.getInstance().getSkinManager().createLookup(state.owner, !Minecraft.getInstance().isLocalPlayer(state.owner.id()));


        Font textRenderer = Minecraft.getInstance().font;
        GameProfile gameProfile = state.owner;

        FormattedCharSequence playerName = Component.nullToEmpty(gameProfile.name()).getVisualOrderText();


        //TODO check colors working
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.9D, 0.835D);
        poseStack.mulPose(new Quaternionf().rotateY(Mth.PI));
        poseStack.scale(0.0085F, -0.0085F, 0.0085F);
        submitNodeCollector.submitText(poseStack, -textRenderer.width(playerName) / 2.0F, 0.0F, playerName, false, Font.DisplayMode.NORMAL, state.lightCoords, -1, 0, 0);
        poseStack.popPose();


        //matrices.push();
        //matrices.translate(0.5D, 0.775D, 0.835D);
        //matrices.multiply(new Quaternionf().rotateY(MathHelper.PI));
        //matrices.scale(0.065F, -0.065F, 0.065F);
        float x1 = 0.0F;
        float x2 = 1.0F;
        float y1 = 0.0F;
        float y2 = 1.0F;

        float u1 = 1 / 64.0F * 8;
        float u2 = 1 / 64.0F * 16;
        float v1 = 1 / 64.0F * 8;
        float v2 = 1 / 64.0F * 16;

        float z = 0.0F;
        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        float alpha = 1.0F;

        poseStack.pushPose();
        poseStack.translate(0.75D, 0.775D, 0.84D);
        poseStack.mulPose(new Quaternionf().rotateY(Mth.PI));
        poseStack.scale(0.5F, -0.5F, 1.0F);

        //TODO check working
        //Trick 17 (Use of TextRenderLayer to get correct vertex Consumer)


        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.text(this.texturesSupplier.get().body().texturePath()), (pose, buffer) -> {
            buffer.addVertex(pose, x1, y1, z).setUv(u1, v1).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x1, y2, z).setUv(u1, v2).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x2, y2, z).setUv(u2, v2).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x2, y1, z).setUv(u2, v1).setColor(red, green, blue, alpha).setLight(state.lightCoords);
        });

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.text(this.texturesSupplier.get().body().texturePath()), (pose, buffer) -> {
            buffer.addVertex(pose, x1, y1, z + 0.001F).setUv(u1 + 1 / 64.0F * 32, v1).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x1, y2, z + 0.001F).setUv(u1 + 1 / 64.0F * 32, v2).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x2, y2, z + 0.001F).setUv(u2 + 1 / 64.0F * 32, v2).setColor(red, green, blue, alpha).setLight(state.lightCoords);
            buffer.addVertex(pose, x2, y1, z + 0.001F).setUv(u2 + 1 / 64.0F * 32, v1).setColor(red, green, blue, alpha).setLight(state.lightCoords);
        });


        poseStack.popPose();
        //matrices.pop();
    }

}
