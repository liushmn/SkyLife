package de.crafty.skylife.blockentities.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.skylife.block.LeafPressBlock;
import de.crafty.skylife.blockentities.LeafPressBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.LeafPressRenderState;
import de.crafty.skylife.registry.BlockRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class LeafPressRenderer implements BlockEntityRenderer<LeafPressBlockEntity, LeafPressRenderState> {

    private final ItemModelResolver itemModelResolver;

    public LeafPressRenderer(BlockEntityRendererProvider.Context ctx){
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public LeafPressRenderState createRenderState() {
        return new LeafPressRenderState();
    }

    @Override
    public void extractRenderState(LeafPressBlockEntity blockEntity, LeafPressRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        BlockState blockState = blockEntity.getBlockState();

        state.content = blockEntity.getContent();
        this.itemModelResolver.updateForTopItem(state.contentState, state.content, ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());

        state.leafScale = switch (blockState.getValue(LeafPressBlock.PROGRESS)) {
            case 2 -> 0.9F;
            case 3 -> 0.8F;
            case 4 -> 0.7F;
            case 5 -> 0.5F;
            case 6 -> 0.3F;
            default -> 1.0F;
        };

        if(blockState.getValue(LeafPressBlock.PROGRESS) == 0 && blockEntity.getContent().is(BlockRegistry.DRIED_LEAVES.asItem()))
            state.leafScale = 0.4F;
    }

    @Override
    public void submit(LeafPressRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if(state.content == ItemStack.EMPTY)
            return;


        poseStack.pushPose();
        poseStack.scale(1.25F, 1.25F * state.leafScale, 1.25F);
        poseStack.translate(0.5F / 1.25F, 0.4F / 1.25F, 0.5F / 1.25F);
        state.contentState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

}
