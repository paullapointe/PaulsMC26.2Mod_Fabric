package net.lapointep.paulsmod.block.entity.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.level.Level;

public class GrillBlockEntityRenderState extends BlockEntityRenderState {
    public Level level;
    public float rotation;

    public final ItemStackRenderState foodItemStackRenderState = new ItemStackRenderState();
    public final ItemStackRenderState potItemStackRenderState = new ItemStackRenderState();
}
