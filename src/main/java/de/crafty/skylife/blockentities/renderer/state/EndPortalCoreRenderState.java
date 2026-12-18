package de.crafty.skylife.blockentities.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;

public class EndPortalCoreRenderState extends BlockEntityRenderState {

    //Internal fields
    public float partialTicks;


    //Game fields
    public boolean animationStarted;
    public boolean animationFinished;
    public int animationTick;
    public double positioningAnimationTime;
    public double positioningAnimationSpeed;
    public double circleAnimationTime;
    public double circleAnimationSpeed;
    public double transformationAnimationTime;
    public double transformationAnimationSpeed;

    public Vec3[] portalFrameLocations = new Vec3[12];

    public ItemStackRenderState[] eyeStackStates = new ItemStackRenderState[12];

    public EndPortalCoreRenderState(){
        for(int i = 0; i < eyeStackStates.length; i++){
            eyeStackStates[i] = new ItemStackRenderState();
        }
    }
}
