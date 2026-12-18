package de.crafty.skylife.blockentities.renderer.state.fluid;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.material.Fluid;

public class FluidStorageRenderState extends BlockEntityRenderState {

    public Fluid fluid;
    public int tint;

    public int volume;
    public int capacity;
}
