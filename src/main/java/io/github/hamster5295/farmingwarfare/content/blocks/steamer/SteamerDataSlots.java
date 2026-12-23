package io.github.hamster5295.farmingwarfare.content.blocks.steamer;

import io.github.hamster5295.farmingwarfare.config.SteamerConfig;
import net.minecraft.world.inventory.ContainerData;

/** Menu data slots exposed by a steamer block entity. */
public final class SteamerDataSlots implements ContainerData {
  public static final int DATA_CAPACITY = 0;
  public static final int DATA_BURN_TIME = 1;
  public static final int DATA_BURN_DURATION = 2;
  public static final int DATA_COOK_TIME = 3;
  public static final int DATA_COOK_DURATION = 4;
  public static final int DATA_CAPACITY_MAX = 5;
  public static final int DATA_COUNT = 6;

  private final SteamerBlockEntity owner;
  // Client-side values received through the menu data slots.
  private int clientSyncedCookDuration = 200;
  private int clientSyncedCapacityMax = 1600;

  public SteamerDataSlots(final SteamerBlockEntity owner) {
    this.owner = owner;
  }

  @Override
  public int get(final int index) {
    return switch (index) {
      case DATA_CAPACITY -> this.owner.getCapacity();
      case DATA_BURN_TIME -> this.owner.machine().getBurnTime();
      case DATA_BURN_DURATION -> this.owner.machine().getBurnDuration();
      case DATA_COOK_TIME -> this.owner.machine().getCookTime();
      case DATA_COOK_DURATION ->
          this.owner.getLevel() != null && !this.owner.getLevel().isClientSide
              ? SteamerConfig.smeltTime()
              : this.clientSyncedCookDuration;
      case DATA_CAPACITY_MAX -> this.owner.getCapacityLimit();
      default -> 0;
    };
  }

  @Override
  public void set(final int index, final int value) {
    switch (index) {
      case DATA_CAPACITY -> this.owner.machine().setStoredCapacity(value);
      case DATA_BURN_TIME -> this.owner.machine().setBurnTime(value);
      case DATA_BURN_DURATION -> this.owner.machine().setBurnDuration(value);
      case DATA_COOK_TIME -> this.owner.machine().setCookTime(value);
      case DATA_COOK_DURATION -> this.clientSyncedCookDuration = Math.max(1, value);
      case DATA_CAPACITY_MAX -> this.clientSyncedCapacityMax = Math.max(1, value);
      default -> {}
    }
  }

  @Override
  public int getCount() {
    return DATA_COUNT;
  }

  public int clientCapacityMax() {
    return this.clientSyncedCapacityMax;
  }

  public void setClientCapacityMax(final int capacityMax) {
    this.clientSyncedCapacityMax = Math.max(1, capacityMax);
  }
}
