package de.crafty.skylife.mixin.client.renderer.block;

import com.mojang.blaze3d.vertex.QuadInstance;
import de.crafty.skylife.util.OverlayBlockRenderState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(ModelBlockRenderer.class)
public abstract class MixinModelBlockRenderer {

    @Shadow
    @Final
    private QuadInstance quadInstance;

    /**
     * TODO generalize for all colors
     */
    @Inject(method = "putQuadWithTint", at = @At("HEAD"))
    private void applyOverlayRenderState(BlockQuadOutput output, float x, float y, float z, BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad, CallbackInfo ci) {
        if (level instanceof OverlayBlockRenderState overlayBlockRenderState) {
            for (int i = 0; i < 4; i++) {
                int color = this.quadInstance.getColor(i);

                int red = ARGB.red(color);
                int green = ARGB.green(color);
                int blue = ARGB.blue(color);

                red = red + Math.round((255.0F - red) * overlayBlockRenderState.overlayProgress);
                this.quadInstance.setColor(i, ARGB.color(red, green, blue));
            }
            this.quadInstance.multiplyColor(ARGB.color(255, 255 - Math.round(overlayBlockRenderState.overlayProgress * 150), 255 - Math.round(overlayBlockRenderState.overlayProgress * 150)));


        }
    }

}
