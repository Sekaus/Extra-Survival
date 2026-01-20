package net.mcreator.extrasurvival.block.entity;

import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.extrasurvival.init.ExtraSurvivalModBlockEntities;
import net.mcreator.extrasurvival.init.ExtraSurvivalModItems;
import net.mcreator.extrasurvival.CustomDisplayUtils;

import javax.annotation.Nullable;
import java.util.stream.IntStream;
import java.util.ArrayList;

public class BaitBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
	public final ArrayList<Entity> displayedItems = new ArrayList<>();
	
	private NonNullList<ItemStack> stacks = NonNullList.<ItemStack>withSize(1, ItemStack.EMPTY);
	private final LazyOptional<? extends IItemHandler>[] handlers = SidedInvWrapper.create(this, Direction.values());

	public BaitBlockEntity(BlockPos position, BlockState state) {
		super(ExtraSurvivalModBlockEntities.BAIT.get(), position, state);
	}

	public void removeAlldisplayedItems() {
        if (displayedItems.isEmpty()) return;

        for (Entity display : displayedItems) {
            if (display != null && !display.isRemoved()) {
                display.remove(Entity.RemovalReason.DISCARDED);
            }
        }
        displayedItems.clear();
    }

    public void displayAllItems(ServerLevel level, BlockPos pos, BlockState state, ArrayList<ItemStack> stacks) {
        if (level == null) return;

        double baseX = pos.getX() + 0.5;
        double baseY = pos.getY() + 1.0;
        double baseZ = pos.getZ() + 0.5;

        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING)
                : Direction.SOUTH;

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);

            // ensure list is big enough
            while (displayedItems.size() <= i) displayedItems.add(null);

            // cleanup old
            Entity old = displayedItems.get(i);
            if (old != null) old.discard();

            if (!stack.isEmpty()) {
                double offset = (i * 0.085) - 0.34;
                double dx = 0, dz = 0;
                float rotY = 0;

                switch (facing) {
                    case NORTH -> { dx = -offset; dz = 0; rotY = -90; }
                    case SOUTH -> { dx = offset;  dz = 0; rotY = 90; }
                    case WEST  -> { dx = 0;    dz = offset; rotY = 180; }
                    case EAST  -> { dx = 0;    dz = -offset; rotY = 0; }
                }

                Entity e = CustomDisplayUtils.spawnItemDisplay(
                    level,
                    baseX + dx,
                    baseY,
                    baseZ + dz,
                    stack.getItem(),
                    0, rotY, 0,
                    0.5f,
                    true
                );

                displayedItems.set(i, e);
            } else {
                displayedItems.set(i, null);
            }
        }
    }

	@Override
	public void load(CompoundTag compound) {
		super.load(compound);
		if (!this.tryLoadLootTable(compound))
			this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.stacks);
	}

	@Override
	public void saveAdditional(CompoundTag compound) {
		super.saveAdditional(compound);
		if (!this.trySaveLootTable(compound)) {
			ContainerHelper.saveAllItems(compound, this.stacks);
		}
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveWithFullMetadata();
	}

	@Override
	public int getContainerSize() {
		return stacks.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack itemstack : this.stacks)
			if (!itemstack.isEmpty())
				return false;
		return true;
	}

	@Override
	public Component getDefaultName() {
		return Component.literal("bait");
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return ChestMenu.threeRows(id, inventory);
	}

	@Override
	public Component getDisplayName() {
		return Component.literal("Bait");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.stacks;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> stacks) {
		this.stacks = stacks;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return true;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return IntStream.range(0, this.getContainerSize()).toArray();
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemstack, @Nullable Direction direction) {
		return this.canPlaceItem(index, itemstack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemstack, Direction direction) {
		return true;
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
		if (!this.remove && facing != null && capability == ForgeCapabilities.ITEM_HANDLER)
			return handlers[facing.ordinal()].cast();
		return super.getCapability(capability, facing);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		for (LazyOptional<? extends IItemHandler> handler : handlers)
			handler.invalidate();
	}

	public boolean containsBait() {
        // check through the stacks directly
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty() && stack.is(ExtraSurvivalModItems.BAIT.get())) {
                return true;
            }
        }
        return false;
    }
}