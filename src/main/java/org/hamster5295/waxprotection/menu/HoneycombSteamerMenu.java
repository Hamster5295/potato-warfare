package org.hamster5295.waxprotection.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;

public class HoneycombSteamerMenu extends AbstractContainerMenu {
  public static final int MACHINE_SLOT_COUNT = 2;

  private static final int PLAYER_INVENTORY_START = MACHINE_SLOT_COUNT;
  private static final int PLAYER_HOTBAR_END = PLAYER_INVENTORY_START + 36;

  private final BlockPos pos;
  private final ContainerLevelAccess access;
  private final ContainerData data;
  private final IItemHandler inventory;

  public HoneycombSteamerMenu(
      final int containerId, final Inventory playerInventory, final BlockPos pos) {
    super(CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_MENU.get(), containerId);
    this.pos = pos;
    this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);

    final BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(pos);
    if (blockEntity instanceof HoneycombSteamerBlockEntity steamer) {
      this.data = steamer.getContainerData();
      this.inventory = steamer.getInventory();
    } else {
      // The client can open the menu a moment before the block entity is available.
      this.data = new SimpleContainerData(HoneycombSteamerBlockEntity.DATA_COUNT);
      this.inventory = new ItemStackHandler(HoneycombSteamerBlockEntity.SLOT_COUNT);
    }

    this.addSlot(
        new SlotItemHandler(this.inventory, HoneycombSteamerBlockEntity.INPUT_SLOT, 56, 17));
    this.addSlot(
        new SlotItemHandler(this.inventory, HoneycombSteamerBlockEntity.FUEL_SLOT, 56, 53));

    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 9; column++) {
        this.addSlot(
            new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
      }
    }
    for (int column = 0; column < 9; column++) {
      this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
    }

    this.addDataSlots(this.data);
  }

  public BlockPos getPos() {
    return this.pos;
  }

  public int getCapacity() {
    return this.data.get(HoneycombSteamerBlockEntity.DATA_CAPACITY);
  }

  public int getBurnTime() {
    return this.data.get(HoneycombSteamerBlockEntity.DATA_BURN_TIME);
  }

  public int getBurnDuration() {
    return this.data.get(HoneycombSteamerBlockEntity.DATA_BURN_DURATION);
  }

  public int getCookTime() {
    return this.data.get(HoneycombSteamerBlockEntity.DATA_COOK_TIME);
  }

  public int getCookDuration() {
    return Math.max(1, this.data.get(HoneycombSteamerBlockEntity.DATA_COOK_DURATION));
  }

  public int getCapacityMax() {
    return Math.max(1, this.data.get(HoneycombSteamerBlockEntity.DATA_CAPACITY_MAX));
  }

  public boolean isLit() {
    return this.getBurnTime() > 0;
  }

  public int getBurnProgressHeight(final int height) {
    if (height <= 0 || !this.isLit()) {
      return 0;
    }
    final int duration = this.getBurnDuration();
    if (duration <= 0) {
      return 0;
    }
    return Math.max(1, Math.min(height, this.getBurnTime() * height / duration));
  }

  public int getCookProgressWidth(final int width) {
    if (width <= 0) {
      return 0;
    }
    return Math.max(0, Math.min(width, this.getCookTime() * width / this.getCookDuration()));
  }

  public int getCapacityFillHeight(final int height) {
    if (height <= 0) {
      return 0;
    }
    return Math.max(0, Math.min(height, this.getCapacity() * height / this.getCapacityMax()));
  }

  @Override
  public boolean stillValid(final Player player) {
    return stillValid(this.access, player, CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER.get());
  }

  @Override
  public ItemStack quickMoveStack(final Player player, final int index) {
    final Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }

    final ItemStack stack = slot.getItem();
    final ItemStack original = stack.copy();

    if (index < MACHINE_SLOT_COUNT) {
      if (!this.moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_HOTBAR_END, true)) {
        return ItemStack.EMPTY;
      }
    } else if (HoneycombSteamerBlockEntity.isWax(stack)) {
      if (!this.moveItemStackTo(
          stack,
          HoneycombSteamerBlockEntity.INPUT_SLOT,
          HoneycombSteamerBlockEntity.INPUT_SLOT + 1,
          false)) {
        return ItemStack.EMPTY;
      }
    } else if (HoneycombSteamerBlockEntity.isFuel(stack)) {
      if (!this.moveItemStackTo(
          stack,
          HoneycombSteamerBlockEntity.FUEL_SLOT,
          HoneycombSteamerBlockEntity.FUEL_SLOT + 1,
          false)) {
        return ItemStack.EMPTY;
      }
    } else {
      return ItemStack.EMPTY;
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }

    if (stack.getCount() == original.getCount()) {
      return ItemStack.EMPTY;
    }
    slot.onTake(player, stack);
    return original;
  }
}
