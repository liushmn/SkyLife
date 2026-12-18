package de.crafty.skylife.mixin.client.gui.screens;

import de.crafty.skylife.util.SkyLifeRenderUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class MixinGui {


    @Shadow
    public abstract Font getFont();

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractOverlayMessage", at = @At("HEAD"))
    private void submitEnergyLevel(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci){
        SkyLifeRenderUtils.submitMachineEnergyLevel(graphics, this.getFont(), this.minecraft.player);
    }

}
