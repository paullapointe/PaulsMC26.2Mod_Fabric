package net.lapointep.paulsmod.block.custom;

import com.mojang.serialization.MapCodec;
import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

import static net.lapointep.paulsmod.block.ModBlocks.*;

public class Tree extends Block {
    public static final MapCodec<Tree> CODEC = simpleCodec(Tree::new);
    public static final Property<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final Property<Integer> HEIGHT = IntegerProperty.create("height", 0, 32);
    public static final Property<Integer> SPREAD = IntegerProperty.create("spread", 0, 15);
    public static final Property<Integer> TYPE = IntegerProperty.create("type", 0, TreeType.values().length - 1);
    public static final Property<Integer> PART = IntegerProperty.create("part", 0, TreePart.values().length - 1);

    public static final int MAX_HEIGHT = 32;
    public static final int MAX_SPREAD = 15;
    public static final int BRANCH_HEIGHT = 8;
    public static enum TreeType {
        GOLD,
        SILVER,
        GODS,
        CURSED
    }

    public static enum TreePart {
        TRUNK,
        LARGE_BRANCH,
        LARGE_BRANCH_FORK,
        MEDIUM_BRANCH,
        MEDIUM_BRANCH_FORK,
        SMALL_BRANCH,
        LEAVES
    }

    @Override
    public MapCodec<? extends Tree> codec() {
        return CODEC;
    }

    public Tree(Properties properties) {
        super(properties);
    }

    public Tree(TreeType type, TreePart part, Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HEIGHT, 0)
                .setValue(SPREAD, 0)
                .setValue(TYPE, type.ordinal())
                .setValue(PART, part.ordinal())
        );
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !player.isCreative()) {
            ItemStack stack = player.getMainHandItem();
            if (stack.isDamageableItem() && !isLeafBlock(state)) {
                stack.hurtAndBreak(stack.getMaxDamage(), player, EquipmentSlot.MAINHAND);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
        builder.add(HEIGHT);
        builder.add(SPREAD);
        builder.add(TYPE);
        builder.add(PART);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) { return; }
        PaulsMod.LOGGER.info("Tree {}", state.getValue(TYPE));
        this.grow(level, pos, state, 0);
    }

    public static void grow(Level level, BlockPos pos, BlockState state, int safety) {

        if (safety > MAX_HEIGHT - 1) {
            return;
        }

        int height = state.getValue(HEIGHT);
        int part = state.getValue(PART);
        int spread = state.getValue(SPREAD);
        int type = state.getValue(TYPE);
        TreeType treeType = TreeType.values()[type];
        Direction facingDirection = state.getValue(FACING);
        if (height == 0) {
            PaulsMod.LOGGER.info("Tree {} {}",treeType, type);
        }

        if (height > MAX_HEIGHT - 1) {
            PaulsMod.LOGGER.info("Max height {} reached, stopping tree growth at {}", height, pos);
            return;
        }

        if (spread > MAX_SPREAD - 1) {
            PaulsMod.LOGGER.info("Max spread {} reached, stopping tree growth at {}", spread, pos);
            return;
        }

        // Grow UP
        if (spread == 0) {
            BlockPos above = pos.above();
            BlockState stateToPlace = null;
            if (part == TreePart.TRUNK.ordinal()) {
                if (height > BRANCH_HEIGHT) {
                    if (level.getRandom().nextFloat() < 0.65) {
                        stateToPlace = getTreeBlockState(treeType, TreePart.LARGE_BRANCH_FORK);
                    } else {
                        stateToPlace = getTreeBlockState(treeType, TreePart.TRUNK);
                    }
                } else {
                    stateToPlace = getTreeBlockState(treeType, TreePart.TRUNK);
                }
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.TRUNK);
            }

            stateToPlace = stateToPlace.setValue(HEIGHT, height + 1);
            stateToPlace = stateToPlace.setValue(SPREAD, spread);
            stateToPlace = stateToPlace.setValue(FACING, facingDirection);

            //PaulsMod.LOGGER.info("Growing tree at " + pos + " with height " + height + " and part " + part);
            level.setBlock(above, stateToPlace, 3);

            // Now recursively grow the tree
            grow(level, above, stateToPlace, safety + 1);
        }

        // Branch
        if (height < BRANCH_HEIGHT) {
            return;
        }

        BlockState stateToPlace = null;
        BlockPos outPos = pos.relative(facingDirection);

        if (spread > getCanopyRadius(height, 1.5)) {
            stateToPlace = getTreeBlockState(treeType, TreePart.LEAVES);
        }
        else if (part == TreePart.LARGE_BRANCH_FORK.ordinal()) {
            stateToPlace = getTreeBlockState(treeType, TreePart.LARGE_BRANCH);
        }
        else if (part == TreePart.LARGE_BRANCH.ordinal()) {
            float chance = level.getRandom().nextFloat();
            if (chance < lowChance(spread)) {
                stateToPlace =  getTreeBlockState(treeType, TreePart.LARGE_BRANCH_FORK);
            }
            else if (chance < mediumChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH_FORK);
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH);
            }
        }
        else if ((part == TreePart.MEDIUM_BRANCH_FORK.ordinal()) || (part == TreePart.MEDIUM_BRANCH.ordinal())) {
            float chance = level.getRandom().nextFloat();
            if (chance < highChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH);
            }
            else if (chance < mediumChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH_FORK);
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.LEAVES);
            }
        }

        if (stateToPlace == null) {
            return;
        }

        // Set the state of the new block


        if (!isLeafBlock(stateToPlace)) {
            stateToPlace = stateToPlace.setValue(HEIGHT, height);
            stateToPlace = stateToPlace.setValue(SPREAD, spread + 1);
            stateToPlace = stateToPlace.setValue(FACING, facingDirection);
        }

        // Place the block
        level.setBlock(outPos, stateToPlace, 3);

        // Recursively grow the tree
        if (!isLeafBlock(stateToPlace)) {
            grow(level, outPos, stateToPlace, safety + 1);
        }

        //PaulsMod.LOGGER.info("Spreading tree pos{} part:{} h:{} s:{}", outPos, part, height, spread + 1);

        // Also branch right for forks
        Direction facingDirection2 = facingDirection.getClockWise();
        BlockPos outPos2 = pos.relative(facingDirection2);
        if (level.getRandom().nextFloat() < lowChance(spread)) {
            if (part == TreePart.LARGE_BRANCH_FORK.ordinal() || part == TreePart.MEDIUM_BRANCH_FORK.ordinal()) {
                growBranch(level, outPos2, treeType, part, facingDirection2, height, spread, safety);
            }
        }
        else {
            BlockState leafState = getTreeBlockState(treeType, TreePart.LEAVES);
            level.setBlock(outPos2, leafState, 3);
        }

        facingDirection2 = facingDirection.getCounterClockWise();
        outPos2 = pos.relative(facingDirection2);
        if (level.getRandom().nextFloat() < lowChance(spread)) {
            if (part == TreePart.LARGE_BRANCH_FORK.ordinal() || part == TreePart.MEDIUM_BRANCH_FORK.ordinal()) {
                growBranch(level, outPos2, treeType, part, facingDirection2, height, spread, safety);
            }
        }
        else {
            BlockState leafState = getTreeBlockState(treeType, TreePart.LEAVES);
            level.setBlock(outPos2, leafState, 3);
        }
    }

    public static void growBranch(Level level, BlockPos outPos, TreeType treeType, int part, Direction facingDirection, int height, int spread, int safety) {
        BlockState stateToPlace = null;

        if (part == TreePart.LARGE_BRANCH_FORK.ordinal()) {
            stateToPlace = getTreeBlockState(treeType, TreePart.LARGE_BRANCH);
        }
        else if (part == TreePart.LARGE_BRANCH.ordinal()) {
            float chance = level.getRandom().nextFloat();
            if (chance < lowChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.LARGE_BRANCH_FORK);
            }
            else if (chance < mediumChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH_FORK);
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH);
            }
        }
        else if (part == TreePart.MEDIUM_BRANCH.ordinal()) {
            float chance = level.getRandom().nextFloat();
            if (chance < mediumChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH_FORK);
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH);
            }
        }
        else if (part == TreePart.MEDIUM_BRANCH_FORK.ordinal()) {
            float chance = level.getRandom().nextFloat();
            if (chance < mediumChance(spread)) {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH_FORK);
            }
            else {
                stateToPlace = getTreeBlockState(treeType, TreePart.MEDIUM_BRANCH);
            }
        }

        if (stateToPlace == null) {
            return;
        }

        // Set the state of the new block
        stateToPlace = stateToPlace.setValue(HEIGHT, height);
        stateToPlace = stateToPlace.setValue(SPREAD, spread + 1);
        stateToPlace = stateToPlace.setValue(FACING, facingDirection);

        // Place the block
        level.setBlock(outPos, stateToPlace, 3);
        //PaulsMod.LOGGER.info("Branching tree pos{} part:{} h:{} s:{}", outPos, part, height, spread + 1);

        grow(level, outPos, stateToPlace, safety + 1);
    }

    static float highChance(int spread) {
        return (float) (MAX_SPREAD - spread) / (float) MAX_SPREAD * 0.85f;
    }

    static float mediumChance(int spread) {
        return (float) (MAX_SPREAD - spread) / (float) MAX_SPREAD * 0.5f;
    }

    static float lowChance(int spread) {
        return (float) (MAX_SPREAD - spread) / (float) MAX_SPREAD * 0.25f;
    }

    public static int getCanopyRadius(int currentHeight, double shapeFactor) {
        // Prevent out-of-bounds or negative values
        if (currentHeight <= 0 || currentHeight >= MAX_HEIGHT) {
            return 0;
        }

        // Normalize height between 0.0 and 1.0
        double t = (double) currentHeight / MAX_HEIGHT;

        // Sine distribution peaks in the middle and drops to 0 at ends
        return (int)(MAX_SPREAD * Math.pow(Math.sin(t * Math.PI), shapeFactor));
    }

    public static boolean isLeafBlock(BlockState state) {
        return (state.getBlock() == ModBlocks.GLEAVES) ||
                (state.getBlock() == ModBlocks.SLEAVES) ||
                (state.getBlock() == ModBlocks.RLEAVES) ||
                (state.getBlock() == ModBlocks.CLEAVES) ||
                (state.getValue(PART) == TreePart.LEAVES.ordinal());
    }

    public static BlockState getTreeBlockState(TreeType type, TreePart part) {
        if (type == TreeType.GOLD) {
            if (part == TreePart.TRUNK) {
                return GTREE1.defaultBlockState();
            }
            else if (part == TreePart.LARGE_BRANCH) {
                return GTREE2.defaultBlockState();
            }
            else if (part == TreePart.LARGE_BRANCH_FORK) {
                return GTREE2_5.defaultBlockState();
            }
            else if (part == TreePart.MEDIUM_BRANCH) {
                return GTREE3.defaultBlockState();
            }
            else if (part == TreePart.MEDIUM_BRANCH_FORK) {
                return GTREE3_5.defaultBlockState();
            }
            else if (part == TreePart.LEAVES) {
                return GLEAVES.defaultBlockState();
            }
        }
        else if (type == TreeType.SILVER) {
            if (part == TreePart.TRUNK) {
                return STREE1.defaultBlockState().setValue(TYPE, TreeType.SILVER.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH) {
                return STREE2.defaultBlockState().setValue(TYPE, TreeType.SILVER.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH_FORK) {
                return STREE2_5.defaultBlockState().setValue(TYPE, TreeType.SILVER.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH) {
                return STREE3.defaultBlockState().setValue(TYPE, TreeType.SILVER.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH_FORK) {
                return STREE3_5.defaultBlockState().setValue(TYPE, TreeType.SILVER.ordinal());
            }
            else if (part == TreePart.LEAVES) {
                return SLEAVES.defaultBlockState();
            }
        }
        else if (type == TreeType.GODS) {
            if (part == TreePart.TRUNK) {
                return RTREE1.defaultBlockState().setValue(TYPE, TreeType.GODS.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH) {
                return RTREE2.defaultBlockState().setValue(TYPE, TreeType.GODS.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH_FORK) {
                return RTREE2_5.defaultBlockState().setValue(TYPE, TreeType.GODS.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH) {
                return RTREE3.defaultBlockState().setValue(TYPE, TreeType.GODS.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH_FORK) {
                return RTREE3_5.defaultBlockState().setValue(TYPE, TreeType.GODS.ordinal());
            }
            else if (part == TreePart.LEAVES) {
                return RLEAVES.defaultBlockState();
            }
        }
        else if (type == TreeType.CURSED) {
            if (part == TreePart.TRUNK) {
                return CTREE1.defaultBlockState().setValue(TYPE, TreeType.CURSED.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH) {
                return CTREE2.defaultBlockState().setValue(TYPE, TreeType.CURSED.ordinal());
            }
            else if (part == TreePart.LARGE_BRANCH_FORK) {
                return CTREE2_5.defaultBlockState().setValue(TYPE, TreeType.CURSED.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH) {
                return CTREE3.defaultBlockState().setValue(TYPE, TreeType.CURSED.ordinal());
            }
            else if (part == TreePart.MEDIUM_BRANCH_FORK) {
                return CTREE3_5.defaultBlockState().setValue(TYPE, TreeType.CURSED.ordinal());
            }
            else if (part == TreePart.LEAVES) {
                return CLEAVES.defaultBlockState();
            }
        }

        return null;
    }
}
