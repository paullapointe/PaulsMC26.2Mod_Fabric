package net.lapointep.paulsmod.block.entity;

import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.block.BlockWithCyclableState;
import net.lapointep.paulsmod.block.custom.HearthBlock;
import net.lapointep.paulsmod.util.Destination;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import javax.swing.plaf.basic.BasicInternalFrameTitlePane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static net.lapointep.paulsmod.block.custom.HearthBlock.MAX_STATE;
import static net.lapointep.paulsmod.util.PaulsCommon.trackPlayers;

public class HearthBlockEntity extends BlockEntity implements BlockWithCyclableState {
    private String placerName = "";
    private Destination destination = null;
    final int MAX_COUNTER = 20*2;
    final BETicker ticker = new BETicker(MAX_COUNTER);
    public static final int RANGE = 10;
    HashMap<ServerPlayer, GameType> playersInRange = new HashMap<>();
    AABB range;

    public HearthBlockEntity(BlockPos pos, BlockState state) {

        super(ModBlockEntities.HEARTH, pos, state);
        range = new AABB(pos).inflate(RANGE);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HearthBlockEntity blockEntity) {
        // Tick logic here

        if (level.isClientSide()) {
            return;
        }

        if (level instanceof ServerLevel) {
            blockEntity.tick((ServerLevel) level, pos, state);
        }
    }

    public void tick(ServerLevel serverLevel, BlockPos pos, BlockState state) {
        if (ticker.notReadyToRun()) { return; }

        //PaulsMod.LOGGER.info("Hearth Ticking {} {}", pos, state.getValue(HearthBlock.STATE));
        cycleState(serverLevel, pos, state);
        String hello = "You have entered the realm of "+placerName+". Be respectful.";
        String goodbye = "You have left the realm of "+placerName+".";

        boolean ownerIsHome = !trackPlayers(serverLevel, playersInRange, range, true, placerName, hello, goodbye);

        if (state.getValue(HearthBlock.POWERED) != ownerIsHome) {
            serverLevel.setBlock(pos, state.setValue(HearthBlock.POWERED, ownerIsHome), 3);
        }

        List<Mob> hostileEntities = serverLevel.getEntitiesOfClass(Mob.class, range, entity -> entity instanceof Enemy && entity.isAlive());
        for (Mob entity : hostileEntities) {
            if (destination != null) {
                // disarm the entity
                entity.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                destination.teleport(entity);
            }
            else {
                entity.kill(serverLevel);
            }
        }
    }

    public void cycleState(Level level, BlockPos pos, BlockState state) {
        int currentState = state.getValue(HearthBlock.STATE);
        int newState = (currentState + 1) % (MAX_STATE);
        level.setBlock(pos, state.setValue(HearthBlock.STATE, newState), 3);
    }

    public void setPlacerName(String name) {
        this.placerName = name;
        this.setChanged();
    }

    public String getPlacerName() {
        return placerName;
    }

    public void setDestination(Destination destination) {
        this.destination = destination;
        this.setChanged();
    }

    public Destination getDestination() {
        return destination;
    }


    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("placerName", placerName);
        if (destination != null) {
            output.putInt("destX", destination.getPos().getX());
            output.putInt("destY", destination.getPos().getY());
            output.putInt("destZ", destination.getPos().getZ());
            output.putString("destDim", destination.getDimension().identifier().toString());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.placerName = input.getStringOr("placerName", "");
        int x = input.getIntOr("destX", Integer.MIN_VALUE);
        if (x != Integer.MIN_VALUE) {
            int y = input.getIntOr("destY", 0);
            int z = input.getIntOr("destZ", 0);
            String dim = input.getStringOr("destDim", "minecraft:overworld");
            this.destination = new Destination(new BlockPos(x, y, z), ResourceKey.create(Registries.DIMENSION, Identifier.parse(dim)));
        }
    }
}
