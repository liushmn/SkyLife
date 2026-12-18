package de.crafty.skylife.blockentities.renderer.state.machine;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class FluidPumpRenderState extends BlockEntityRenderState {

    public BlockState pumpState;
    public Fluid fluid;

    public int volume;
    public int capacity;

    public int tint;

}
