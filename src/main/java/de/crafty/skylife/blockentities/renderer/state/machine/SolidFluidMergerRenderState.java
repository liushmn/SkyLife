package de.crafty.skylife.blockentities.renderer.state.machine;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class SolidFluidMergerRenderState extends BlockEntityRenderState {

    public BlockState mergerState;
    public boolean working;
    public Fluid fluid;
    public float volume;
    public float capacity;
    public float progress;
    public int totalMergingTime;

    public int tint;

    public ItemStack ingredient;

    public ItemStackRenderState ingredientItemState = new ItemStackRenderState();
    public ItemStackRenderState outputItemState = new ItemStackRenderState();
}
