package de.crafty.skylife.mixin.client.gui.screens;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinTitleScreen extends Screen {

    protected MixinTitleScreen(Component component) {
        super(component);
    }


    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderSkyLife(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci){

        graphics.text(this.font, "SkyLife for MC " + SharedConstants.getCurrentVersion().name(), 2, 3, -1);
    }
}
