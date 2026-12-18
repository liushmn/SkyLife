package de.crafty.skylife.blockentities.renderer.state.machine;

import de.crafty.skylife.util.OverlayBlockRenderState;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class BlockMelterRenderState extends BlockEntityRenderState {

    public BlockState melterState;
    public float meltingProgress;
    public OverlayBlockRenderState meltingBlockRenderState;
    public Block meltingBlock;

    public ItemStackRenderState meltingItemState = new ItemStackRenderState();
    public ItemStack meltingStack;
    public Fluid fluid;

    public int volume;
    public int capacity;
    public int tint;
}
