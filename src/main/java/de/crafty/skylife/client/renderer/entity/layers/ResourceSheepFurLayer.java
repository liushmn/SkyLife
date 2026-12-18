package de.crafty.skylife.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import de.crafty.skylife.client.model.entity.ResourceSheepEntityModel;
import de.crafty.skylife.client.renderer.entity.state.ResourceSheepRenderState;
import de.crafty.skylife.registry.EntityRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;

@Environment(EnvType.CLIENT)
public class ResourceSheepFurLayer extends RenderLayer<ResourceSheepRenderState, ResourceSheepEntityModel> {
    private final EntityModel<ResourceSheepRenderState> adultModel;
    private final EntityModel<ResourceSheepRenderState> babyModel;

    public ResourceSheepFurLayer(RenderLayerParent<ResourceSheepRenderState, ResourceSheepEntityModel> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
        this.adultModel = new ResourceSheepEntityModel(entityModelSet.bakeLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP_FUR));
        this.babyModel = new ResourceSheepEntityModel(entityModelSet.bakeLayer(EntityRegistry.ModelLayers.RESOURCE_SHEEP_BABY_FUR));
    }



    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ResourceSheepRenderState state, float yRot, float xRot) {
        if (!state.isSheared) {
            EntityModel<ResourceSheepRenderState> entityModel = state.isBaby ? this.babyModel : this.adultModel;

            if (state.isInvisible) {
                if (state.appearsGlowing()) {
                    submitNodeCollector.submitModel(
                            entityModel,
                            state,
                            poseStack,
                            RenderTypes.outline(state.resourceType.getFurTexture()),
                            lightCoords,
                            LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                            -16777216,
                            null,
                            state.outlineColor,
                            null
                    );
                    //entityModel.setupAnim(state);
                }
            } else {
                coloredCutoutModelCopyLayerRender(entityModel, state.resourceType.getFurTexture(), poseStack, submitNodeCollector, lightCoords, state, -1, state.isBaby ? 1 : 0);
            }

        }
    }
}
