package io.github.hamster5295.potatowarfare.blocks.steamer.server;

import io.github.hamster5295.potatowarfare.blocks.steamer.SteamerTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The steamer's two-slot inventory and the item rules for each slot. */
public final class SteamerInventory extends ItemStackHandler {
  public static final int INPUT_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int SLOT_COUNT = 2;

  private final Runnable onChanged;

  public SteamerInventory(final Runnable onChanged) {
    super(SLOT_COUNT);
    this.onChanged = onChanged;
  }

  @Override
  public boolean isItemValid(final int slot, final ItemStack stack) {
    return switch (slot) {
      case INPUT_SLOT -> isWax(stack);
      case FUEL_SLOT -> isFuel(stack);
      default -> false;
    };
  }

  @Override
  protected void onContentsChanged(final int slot) {
    this.onChanged.run();
  }

  public static boolean isFuel(final ItemStack stack) {
    return getBurnDuration(stack) > 0;
  }

  public static int getBurnDuration(final ItemStack stack) {
    if (stack.isEmpty()) {
      return 0;
    }
    return stack.getBurnTime(RecipeType.SMELTING);
  }

  public static boolean isWax(final ItemStack stack) {
    return !stack.isEmpty() && stack.is(SteamerTags.SMELTABLE_WAX);
  }
}
