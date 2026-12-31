package io.github.hamster5295.potatowarfare.blocks.steamer.server;

import io.github.hamster5295.potatowarfare.blocks.steamer.CapacityRules;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;

/**
 * Mutable steamer process state and tick logic, independent of block entities, levels and config
 * storage. Callers supply the current {@link Settings} and an overflow handler for fuel remainders.
 */
public final class SteamerMachine {
  public record Settings(int smeltTime, int pointsPerHoneycomb, int capacityLimit) {}

  public record TickResult(
      boolean changed, boolean litChanged, boolean capacityChanged, boolean cooking) {}

  private final SteamerInventory inventory;
  private int capacity;
  private int burnTime;
  private int burnDuration;
  private int cookTime;

  public SteamerMachine(final SteamerInventory inventory) {
    this.inventory = inventory;
  }

  public int getStoredCapacity() {
    return this.capacity;
  }

  public int getCapacity(final int capacityLimit) {
    return CapacityRules.clampCapacity(this.capacity, capacityLimit);
  }

  public void setCapacity(final int newCapacity, final int capacityLimit) {
    this.capacity = CapacityRules.clampCapacity(newCapacity, capacityLimit);
  }

  public void setStoredCapacity(final int capacity) {
    this.capacity = Math.max(0, capacity);
  }

  public int getBurnTime() {
    return this.burnTime;
  }

  public void setBurnTime(final int burnTime) {
    this.burnTime = Math.max(0, burnTime);
  }

  public int getBurnDuration() {
    return this.burnDuration;
  }

  public void setBurnDuration(final int burnDuration) {
    this.burnDuration = Math.max(0, burnDuration);
  }

  public int getCookTime() {
    return this.cookTime;
  }

  public void setCookTime(final int cookTime) {
    this.cookTime = Math.max(0, cookTime);
  }

  public boolean isLit() {
    return this.burnTime > 0;
  }

  public void load(
      final int capacity, final int burnTime, final int burnDuration, final int cookTime) {
    this.capacity = Math.max(0, capacity);
    this.burnTime = Math.max(0, burnTime);
    this.burnDuration = Math.max(0, burnDuration);
    this.cookTime = Math.max(0, cookTime);
  }

  public void reset() {
    this.capacity = 0;
    this.burnTime = 0;
    this.burnDuration = 0;
    this.cookTime = 0;
  }

  public TickResult tick(final Settings settings, final Consumer<ItemStack> overflowHandler) {
    final boolean wasLit = this.isLit();
    boolean changed = false;
    boolean capacityChanged = false;

    if (this.burnTime > 0) {
      this.burnTime--;
      changed = true;
    }

    if (this.burnTime == 0 && this.canCook(settings)) {
      final int duration =
          SteamerInventory.getBurnDuration(
              this.inventory.getStackInSlot(SteamerInventory.FUEL_SLOT));
      if (duration > 0) {
        this.burnTime = duration;
        this.burnDuration = duration;
        this.consumeFuel(overflowHandler);
        changed = true;
      }
    }

    if (this.burnTime > 0 && this.canCook(settings)) {
      this.cookTime++;
      if (this.cookTime >= settings.smeltTime()) {
        this.cookTime = 0;
        capacityChanged = this.finishCooking(settings);
        changed = true;
      }
    } else if (this.cookTime > 0) {
      // Like a furnace, unfinished progress cools down while there is no fuel or no valid input.
      this.cookTime = Math.max(0, this.cookTime - 2);
      changed = true;
    }

    return new TickResult(
        changed,
        wasLit != this.isLit(),
        capacityChanged,
        this.burnTime > 0 && this.canCook(settings));
  }

  private boolean canCook(final Settings settings) {
    final ItemStack input = this.inventory.getStackInSlot(SteamerInventory.INPUT_SLOT);
    return !input.isEmpty()
        && SteamerInventory.isWax(input)
        && this.getCapacity(settings.capacityLimit()) < settings.capacityLimit();
  }

  private boolean finishCooking(final Settings settings) {
    if (!this.canCook(settings)) {
      return false;
    }

    this.inventory.getStackInSlot(SteamerInventory.INPUT_SLOT).shrink(1);
    this.setCapacity(
        CapacityRules.addCapacity(
            this.getCapacity(settings.capacityLimit()),
            settings.pointsPerHoneycomb(),
            settings.capacityLimit()),
        settings.capacityLimit());
    return true;
  }

  private void consumeFuel(final Consumer<ItemStack> overflowHandler) {
    final ItemStack fuel = this.inventory.getStackInSlot(SteamerInventory.FUEL_SLOT);
    final ItemStack remainder = fuel.getCraftingRemainingItem();
    fuel.shrink(1);

    if (fuel.isEmpty()) {
      this.inventory.setStackInSlot(SteamerInventory.FUEL_SLOT, remainder);
    } else if (!remainder.isEmpty()) {
      if (ItemStack.isSameItemSameComponents(fuel, remainder)
          && fuel.getCount() < fuel.getMaxStackSize()) {
        fuel.grow(1);
      } else {
        overflowHandler.accept(remainder);
      }
    }
  }
}
