package de.crafty.skylife.blockentities.renderer.state.machine;

import de.crafty.skylife.blockentities.machines.integrated.OilProcessorBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class OilProcessorRenderState extends BlockEntityRenderState {

    public BlockState processorState;
    public OilProcessorBlockEntity.Mode processingMode;
    public Fluid fluid;
    public int tint;

    public int volume;
    public int capacity;
}
