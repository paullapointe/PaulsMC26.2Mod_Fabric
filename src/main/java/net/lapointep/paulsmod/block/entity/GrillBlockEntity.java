package net.lapointep.paulsmod.block.entity;

import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import static net.lapointep.paulsmod.block.entity.BrewerBlockEntity.MAX_COUNTER;
import static net.lapointep.paulsmod.util.PaulsCommon.setFire;


public class GrillBlockEntity extends BlockEntity implements Container {
    public NonNullList<ItemStack> inventory = NonNullList.withSize(2, ItemStack.EMPTY);

    public static final int FOOD_SLOT = 0;
    public static final int POT_SLOT = 1;

    BETicker ticker = new BETicker(MAX_COUNTER);
    int progress = 0;
    int maxProgress = 10;

    public GrillBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.GRILL, worldPosition, blockState);
    }

    @Override
    public int getContainerSize() {
        return this.inventory.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.inventory) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.inventory, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.inventory, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clear();
        setChanged();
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
        if (level instanceof ServerLevel) {
            blockEntity.tick((ServerLevel) level, pos, state);
        }
    }

    public void tick(ServerLevel level, BlockPos pos, BlockState state) {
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
                // Convert the input item to output item
                ItemStack inputItem = inventory.get(FOOD_SLOT).copy();
                int count = inputItem.getCount();
                if (inputItem.has(DataComponents.FOOD)) {
                    ItemStack outputItem = cookFood(inputItem);
                    outputItem.setCount(count);
                    inventory.set(FOOD_SLOT, outputItem);
                    setChanged();
                }
                else if (level.fuelValues().isFuel(inputItem)) {
                    setFire(level, pos.above());
                    inventory.set(FOOD_SLOT, new ItemStack(Items.CHARCOAL));
                    setChanged();
                }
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

        return new ItemStack(Items.CHARCOAL);
    }
}
