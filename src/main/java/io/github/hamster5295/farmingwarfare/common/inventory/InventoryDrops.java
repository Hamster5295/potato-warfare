package io.github.hamster5295.farmingwarfare.common.inventory;

import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

/** Shared item dropping for inventories. */
public final class InventoryDrops {
  private InventoryDrops() {}

  /**
   * Drops every stack from the given inventory. When {@code clear} is true the source slots are
   * emptied, as required when an old structure is converted into a new one.
   */
  public static void dropInventory(
      final Level level,
      final IItemHandler inventory,
      final double x,
      final double y,
      final double z,
      final boolean clear) {
    for (int slot = 0; slot < inventory.getSlots(); slot++) {
      final ItemStack stack = inventory.getStackInSlot(slot);
      if (!stack.isEmpty()) {
        Containers.dropItemStack(level, x, y, z, stack.copy());
        if (clear) {
          inventory.extractItem(slot, stack.getCount(), false);
        }
      }
    }
  }
}
