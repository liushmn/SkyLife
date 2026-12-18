package de.crafty.skylife.blockentities.renderer.state.machine;

import de.crafty.skylife.blockentities.machines.integrated.BlockBreakerBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

public class BlockBreakerRenderState extends BlockEntityRenderState {

    //Internal fields
    public float partialTicks;
    public Direction facing;
    public Identifier drillTexture;

    //Game fields
    public int storedEnergy;
    public boolean idling;
    public BlockBreakerBlockEntity.ToolType toolType;
    public long gameTime;
    public float destroyProgress;
    public BlockState targetState;
    public BlockPos targetPos;
    public BlockState drillState;

    public BlockBreakerRenderState(){
        this.facing = Direction.NORTH;
    }

}
