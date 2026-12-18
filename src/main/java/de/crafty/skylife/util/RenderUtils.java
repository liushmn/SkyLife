package de.crafty.skylife.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import org.joml.Matrix4f;

public class RenderUtils {


    /*
    * Thanks to enderio for having solved this in their code :D
    * */
    public static void renderTexturedPlane(PoseStack poseStack, RenderType renderType, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite texture, Direction facing, float x, float y, float z, float width, float height, float u, float v, float texWidth, float texHeight, int color, int light) {

        float u0 = u * texture.contents().width() / 16.0F;
        float v0 = v * texture.contents().height() / 16.0F;

        float u1 = u0 + texWidth * texture.contents().width() / 16.0F;
        float v1 = v0 + texHeight * texture.contents().height() / 16.0F;

        Vec3i normal = facing.getUnitVec3i();
        float xNormal = normal.getX();
        float yNormal = normal.getY();
        float zNormal = normal.getZ();

        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            //TextureAtlasSprite texture = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(sprite.atlasLocation()).getSprite(sprite.contents().name());

            if(facing == Direction.UP) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y, z + height).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z + height).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
            }

            if(facing == Direction.DOWN) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z + height).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y, z + height).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
            }


            if(facing == Direction.NORTH) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y + height, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y + height, z).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
            }

            if(facing == Direction.SOUTH) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y, z).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x + width, y + height, z).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y + height, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);

            }

            if(facing == Direction.WEST) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y, z + width).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x , y + height, z + width).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y + height, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
            }

            if(facing == Direction.EAST) {
                buffer.addVertex(pose, x, y, z).setColor(color).setUv(texture.getU(u1), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y + height, z).setColor(color).setUv(texture.getU(u1), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x , y + height, z + width).setColor(color).setUv(texture.getU(u0), texture.getV(v0)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
                buffer.addVertex(pose, x, y, z + width).setColor(color).setUv(texture.getU(u0), texture.getV(v1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(xNormal, yNormal, zNormal);
            }
        });



    }

}
