package de.crafty.skylife.blockentities.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class MagicalWorkbenchRenderState extends BlockEntityRenderState {

    public float partialTicks;
    public int animationTick;

    public boolean animationStarted;
    public boolean animationFinished;

    public List<ItemStackRenderState> ritualItemStates = new ArrayList<>();
    public ItemStackRenderState artifactState = new ItemStackRenderState();
    public List<BlockPos> ritualBlocks;

}
