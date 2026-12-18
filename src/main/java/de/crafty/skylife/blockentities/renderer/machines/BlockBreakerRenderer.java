package de.crafty.skylife.blockentities.renderer.machines;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.crafty.lifecompat.energy.blockentity.renderer.SimpleEnergyBlockRenderer;
import de.crafty.skylife.SkyLife;
import de.crafty.skylife.block.machines.integrated.BlockBreakerBlock;
import de.crafty.skylife.blockentities.machines.integrated.BlockBreakerBlockEntity;
import de.crafty.skylife.blockentities.renderer.state.machine.BlockBreakerRenderState;
import de.crafty.skylife.registry.EntityRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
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
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class BlockBreakerRenderer extends SimpleEnergyBlockRenderer<BlockBreakerBlockEntity, BlockBreakerRenderState> {

    //Static implementation for performance efficiency
    public static final Identifier WOOD = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_wood.png");
    public static final Identifier STONE = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_stone.png");
    public static final Identifier COPPER = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_copper.png");
    public static final Identifier IRON = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_iron.png");
    public static final Identifier GOLD = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_gold.png");
    public static final Identifier DIAMOND = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_diamond.png");
    public static final Identifier NETHERITE = Identifier.fromNamespaceAndPath(SkyLife.MODID, "textures/entity/machines/block_breaker/drill_netherite.png");

    private final ModelPart chain;

    public BlockBreakerRenderer(BlockEntityRendererProvider.Context ctx) {
        super(ctx);

        this.chain = ctx.bakeLayer(EntityRegistry.ModelLayers.BLOCK_BREAKER_CHAIN).getChild("main");
    }

    @Override
    public BlockBreakerRenderState createRenderState() {
        return new BlockBreakerRenderState();
    }

    @Override
    public void extractRenderState(BlockBreakerBlockEntity blockEntity, BlockBreakerRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.partialTicks = partialTicks;
        state.facing = blockEntity.getBlockState().getValue(BlockBreakerBlock.FACING);
        state.drillTexture = this.getToolTypeSpecificTexture(blockEntity.getToolType());

        state.storedEnergy = blockEntity.getStoredEnergy();
        state.toolType = blockEntity.getToolType();

        state.gameTime = blockEntity.hasLevel() ? blockEntity.getLevel().getGameTime() : 0L;
        state.destroyProgress = blockEntity.getDestroyProgress();
        state.targetState = blockEntity.hasLevel() ? blockEntity.getLevel().getBlockState(blockEntity.getTargetPos()) : blockEntity.getTargetBlock().defaultBlockState();
        state.targetPos = blockEntity.getTargetPos();
        state.drillState = blockEntity.getBlockState();

    }


    @Override
    public void submit(BlockBreakerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        /*if(!Minecraft.getInstance().player.isCrouching())
            return;
         */

        //TODO remove front side if rendered
        for (Direction direction : Direction.values()) {
            this.submitIOSideCentered(state.drillState, direction, poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }

        float rotation = ((state.gameTime + state.partialTicks) % 180.0F);
        Identifier drill_texture = this.getToolTypeSpecificTexture(state.toolType);
        if (drill_texture == null)
            return;

        poseStack.pushPose();
        this.translateByDirection(state.facing, poseStack);
        poseStack.translate(0.5F, 0.5F, -(1.0F + (0.5F - 1.5F / 16.0F)));
        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        poseStack.pushPose();
        if (state.storedEnergy >= (state.idling ? 10 : state.toolType.getEnergyConsumption()))
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation * 8.0F));

        //TODO check whether sprite is relevant (maybe add crumbling overlay?)
        submitNodeCollector.submitModelPart(this.chain, poseStack, RenderTypes.entitySolid(drill_texture), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        poseStack.popPose();


        if (state.destroyProgress < 0.0F || state.targetState.getBlock() == Blocks.AIR)
            return;

        //TODO check whether correct direction
        Vec3i targetDirection = state.facing.getUnitVec3i();

        poseStack.pushPose();
        poseStack.translate(targetDirection.getX(), targetDirection.getY(), targetDirection.getZ());
        submitNodeCollector.submitBreakingBlockModel(poseStack, Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state.targetState), state.targetState.getSeed(state.targetPos), (int) (state.destroyProgress * 10.0F));
        poseStack.popPose();

    }

    protected void translateByDirection(Direction direction, PoseStack poseStack) {
        if (direction == Direction.EAST) {
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
            poseStack.translate(0.0F, 0.0F, -1.0F);
        }

        if (direction == Direction.SOUTH) {
            poseStack.translate(1.0F, 0.0F, 1.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        }

        if (direction == Direction.WEST) {
            poseStack.translate(0.0F, 0.0F, 1.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        }

        if (direction == Direction.UP) {
            poseStack.translate(0.0F, 1.0F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        }

        if (direction == Direction.DOWN) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.translate(0.0F, -1.0F, 0.0F);
        }

    }


    private Identifier getToolTypeSpecificTexture(BlockBreakerBlockEntity.ToolType toolType) {
        switch (toolType) {
            case WOOD -> {
                return WOOD;
            }
            case STONE -> {
                return STONE;
            }
            case COPPER -> {
                return COPPER;
            }
            case IRON -> {
                return IRON;
            }
            case GOLD -> {
                return GOLD;
            }
            case DIAMOND -> {
                return DIAMOND;
            }
            case NETHERITE -> {
                return NETHERITE;
            }
        }
        return null;
    }

    public static LayerDefinition createChainLayer() {

        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bb_main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 5).addBox(-2.5F, -1.0F, 2.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 9).addBox(-2.5F, -1.0F, -5.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(20, 24).addBox(2.5F, -1.0F, 2.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 27).addBox(-4.5F, -1.0F, 2.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(20, 27).addBox(-4.5F, -1.0F, -4.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(28, 4).addBox(2.5F, -1.0F, -4.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(16, 4).addBox(2.5F, -2.0F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 9).addBox(-4.5F, -2.0F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(12, 19).addBox(2.0F, -3.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 22).addBox(-3.0F, -3.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition drill_layer_05_r1 = bb_main.addOrReplaceChild("drill_layer_05_r1", CubeListBuilder.create().texOffs(12, 17).addBox(-0.5F, -5.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(28, 24).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(10, 24).addBox(2.0F, -3.75F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(22, 19).addBox(-3.0F, -3.75F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(28, 16).addBox(-4.0F, -2.75F, 2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(28, 13).addBox(-4.0F, -2.75F, -4.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(28, 10).addBox(2.0F, -2.75F, -4.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(28, 7).addBox(2.0F, -2.75F, 2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 17).addBox(2.5F, -2.75F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 14).addBox(-4.5F, -2.75F, -2.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 0).addBox(-2.5F, -1.75F, -5.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 13).addBox(-2.5F, -1.75F, 2.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.75F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
