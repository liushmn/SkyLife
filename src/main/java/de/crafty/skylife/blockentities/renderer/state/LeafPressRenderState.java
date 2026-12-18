package de.crafty.skylife.blockentities.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;

public class LeafPressRenderState extends BlockEntityRenderState {

    public float leafScale;
    public ItemStackRenderState contentState = new ItemStackRenderState();
    public ItemStack content;

}
