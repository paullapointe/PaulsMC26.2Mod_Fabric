package net.lapointep.paulsmod.block.custom;

import com.mojang.serialization.MapCodec;
import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.item.ModItems;
import net.lapointep.paulsmod.block.entity.AltarBlockEntity;
import net.lapointep.paulsmod.block.entity.ClockBlockEntity;
import net.lapointep.paulsmod.block.entity.ModBlockEntities;
import net.lapointep.paulsmod.block.entity.GrillBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class GrillBlock extends BaseEntityBlock {

    public static final int MAX_STATE = 2;
    public static final MapCodec<GrillBlock> CODEC = simpleCodec(GrillBlock::new);
    public static final IntegerProperty STATE = IntegerProperty.create("state", 0, MAX_STATE);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public GrillBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STATE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof GrillBlockEntity grillBlockEntity) {
                ItemStack stackInHand = player.getItemInHand(InteractionHand.MAIN_HAND);

                if (stackInHand.isEmpty()) {
                    // Taking items priority: FOOD_SLOT then POT_SLOT
                    ItemStack foodStack = grillBlockEntity.getItem(GrillBlockEntity.FOOD_SLOT);
                    ItemStack potStack = grillBlockEntity.getItem(GrillBlockEntity.POT_SLOT);

                    if (!foodStack.isEmpty()) {
                        PaulsMod.LOGGER.info("Taking item from FOOD_SLOT");
                        player.setItemInHand(InteractionHand.MAIN_HAND, grillBlockEntity.removeItem(GrillBlockEntity.FOOD_SLOT, 1));
                        return InteractionResult.SUCCESS;
                    } else if (!potStack.isEmpty()) {
                        PaulsMod.LOGGER.info("Taking item from POT_SLOT");
                        player.setItemInHand(InteractionHand.MAIN_HAND, grillBlockEntity.removeItem(GrillBlockEntity.POT_SLOT, 1));
                        return InteractionResult.SUCCESS;
                    }
                } else {
                    // Handle placement
                    // Handle POT_SLOT for POT or PAN
                    if (stackInHand.is(ModItems.POT) || stackInHand.is(ModItems.PAN)) {
                        ItemStack stackInPotSlot = grillBlockEntity.getItem(GrillBlockEntity.POT_SLOT);
                        if (stackInPotSlot.isEmpty()) {
                            PaulsMod.LOGGER.info("Placing pot/pan in grill");
                            grillBlockEntity.setItem(GrillBlockEntity.POT_SLOT, stackInHand.split(1));
                            return InteractionResult.SUCCESS;
                        }
                        else {
                            PaulsMod.LOGGER.info("Can't place pot/pan in grill");
                            return InteractionResult.FAIL;
                        }
                    }

                    // Handle FOOD_SLOT
                    ItemStack stackInGrill = grillBlockEntity.getItem(GrillBlockEntity.FOOD_SLOT);
                    if (stackInGrill.isEmpty()) {
                        // Place item
                        PaulsMod.LOGGER.info("Placing item in grill");
                        grillBlockEntity.setItem(GrillBlockEntity.FOOD_SLOT, stackInHand.split(1));
                        return InteractionResult.SUCCESS;
                    } else {
                        // If hand is not empty and food slot is not empty, we could either swap or just take food to inventory.
                        // The previous logic allowed taking food even if hand was not empty.
                        // "If the player interacts with the grill without an item in their hand" - the new requirement
                        // is specific to empty hand.
                        // Let's keep the "take to inventory" if hand is not empty for FOOD_SLOT as it was before,
                        // but maybe it's cleaner to just follow the prompt exactly.
                        // Actually, previous logic:
                        // } else if (!stackInGrill.isEmpty()) {
                        //     // Take item
                        //     if (stackInHand.isEmpty()) { ... } else {
                        //         ItemStack removedItem = grillBlockEntity.removeItem(GrillBlockEntity.FOOD_SLOT, 1);
                        //         if (!player.getInventory().add(removedItem)) { player.drop(removedItem, false); }
                        //     }
                        // }
                        // I will preserve this for FOOD_SLOT.

                        PaulsMod.LOGGER.info("Taking item from FOOD_SLOT to inventory");
                        ItemStack removedItem = grillBlockEntity.removeItem(GrillBlockEntity.FOOD_SLOT, 1);
                        if (!player.getInventory().add(removedItem)) {
                            player.drop(removedItem, false);
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof GrillBlockEntity grillBlockEntity) {
                Containers.dropContents(level, pos, grillBlockEntity);
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.GRILL, GrillBlockEntity::tick);
    }

}
