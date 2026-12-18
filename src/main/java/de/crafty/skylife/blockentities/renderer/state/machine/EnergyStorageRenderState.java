package de.crafty.skylife.blockentities.renderer.state.machine;

import de.crafty.skylife.block.machines.SkyLifeEnergyStorageBlock;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.state.BlockState;

public class EnergyStorageRenderState extends BlockEntityRenderState {

    public SkyLifeEnergyStorageBlock.Tier tier;
    public BlockState storageState;
    public int storedEnergy;
    public long gameTime;

}
