package net.lapointep.paulsmod.block.entity;

import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.jspecify.annotations.Nullable;

import static net.lapointep.paulsmod.block.entity.BrewerBlockEntity.MAX_COUNTER;


public class GrillBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {
    public NonNullList<ItemStack> inventory = NonNullList.withSize(1, ItemStack.EMPTY);

    public static final int FOOD_SLOT = 0;
    public static final int POT_SLOT = 1;

    BETicker ticker = new BETicker(MAX_COUNTER);
    int progress = 0;
    int maxProgress = 5;

    public GrillBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.GRILL, worldPosition, blockState);
    }

    @Override
    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override
    public ItemStack getTheItem() {
        return inventory.getFirst();
    }

    @Override
    public void setTheItem(ItemStack itemStack) {
        inventory.set(0, itemStack.copyWithCount(1));
        setChanged();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerSingleItem.BlockContainerSingleItem.super.removeItem(slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public void clearContent() {
        inventory.set(0, ItemStack.EMPTY);
    }

    public void drops() {
        Containers.dropContents(this.level, this.worldPosition, this.inventory);
    }

    /* SAVING DATA */
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.inventory.clear();
        ContainerHelper.loadAllItems(input, this.inventory);
    }


    /* BLOCK ENTITY SYNC METHODS */
    @Override
    public void setChanged() {
        super.setChanged();
        if(level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }


    public static void tick(Level level, BlockPos pos, BlockState state, GrillBlockEntity blockEntity) {
        if (level == null || level.isClientSide()) return;
        blockEntity.tick(level, pos, state);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (ticker.notReadyToRun()) {
            return;
        }

        if (inventory.get(FOOD_SLOT).isEmpty()) {
            return;
        }

        PaulsMod.LOGGER.info("Grill Ticking {}", pos);
        if (checkIfBlockBelowIsFire(level, pos)) {
            progress++;
            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (progress >= maxProgress) {
                progress = 0;
                // Convert the inpput item to output item
                ItemStack inputItem = inventory.get(FOOD_SLOT).copy();
                int count = inputItem.getCount();
                ItemStack outputItem = cookFood(inputItem);
                outputItem.setCount(count);
                inventory.set(FOOD_SLOT, outputItem);
                setChanged();

            }
        }
    }


    boolean checkIfBlockBelowIsFire(Level level, BlockPos pos) {
        BlockPos posBelow = pos.below();
        BlockState blockStateBelow = level.getBlockState(posBelow);
        if (blockStateBelow == Blocks.FIRE.defaultBlockState()) {
            return true;
        }
        else if (blockStateBelow == Blocks.CAMPFIRE.defaultBlockState()) {
            return true;
        }
        else if (blockStateBelow == Blocks.SOUL_CAMPFIRE.defaultBlockState()) {
            return true;
        }
        else if (blockStateBelow == Blocks.LAVA.defaultBlockState()) {
            return true;
        }
        else if (blockStateBelow == Blocks.LAVA_CAULDRON.defaultBlockState()) {
            return true;
        }
        else if (blockStateBelow == Blocks.MAGMA_BLOCK.defaultBlockState()) {
            return true;
        }
        return false;
    }

    static ItemStack cookFood(ItemStack input) {
        if (input.isEmpty()) {
            return ItemStack.EMPTY;
        }
        PaulsMod.LOGGER.info("Cooking {}", input.getItem());

        // Usual meats
        if (input.getItem() == Items.BEEF) {
            return new ItemStack(Items.COOKED_BEEF);
        }
        else if (input.getItem() == Items.PORKCHOP) {
            return new ItemStack(Items.COOKED_PORKCHOP);
        }
        else if (input.getItem() == Items.CHICKEN) {
            return new ItemStack(Items.COOKED_CHICKEN);
        }
        else if (input.getItem() == Items.MUTTON) {
            return new ItemStack(Items.COOKED_MUTTON);
        }
        else if (input.getItem() == Items.RABBIT) {
            return new ItemStack(Items.COOKED_RABBIT);
        }
        else if (input.getItem() == Items.COD) {
            return new ItemStack(Items.COOKED_COD);
        }
        else if (input.getItem() == Items.SALMON) {
            return new ItemStack(Items.COOKED_SALMON);
        }
        else if (input.getItem() == Items.EGG) {
            return new ItemStack(ModItems.SCAMBLED_EGGS);
        }
        else if (input.getItem() == Items.ROTTEN_FLESH) {
            return new ItemStack(Items.LEATHER);
        }

        return ItemStack.EMPTY;
    }
}
