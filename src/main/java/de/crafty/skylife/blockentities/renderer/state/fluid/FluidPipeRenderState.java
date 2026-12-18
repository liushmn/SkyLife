package de.crafty.skylife.blockentities.renderer.state.fluid;

import de.crafty.lifecompat.api.fluid.logistic.pipe.AbstractFluidPipeBlockEntity;
import de.crafty.lifecompat.api.fluid.logistic.pipe.BaseFluidPipeBlock;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;

public class FluidPipeRenderState extends BlockEntityRenderState {

    public BaseFluidPipeBlock.ConnectionState upState;
    public BaseFluidPipeBlock.ConnectionState downState;
    public BaseFluidPipeBlock.ConnectionState northState;
    public BaseFluidPipeBlock.ConnectionState eastState;
    public BaseFluidPipeBlock.ConnectionState southState;
    public BaseFluidPipeBlock.ConnectionState westState;

    public Fluid bufferedFluid;

    public HashMap<Direction, AbstractFluidPipeBlockEntity.TransferMode> transferModes = new HashMap<>();

    public int tint;

}
