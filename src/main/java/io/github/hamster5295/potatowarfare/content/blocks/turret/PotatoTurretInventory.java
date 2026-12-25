package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Single-slot 16-round ammo storage for the Potato Turret. */
public final class PotatoTurretInventory extends ItemStackHandler {
  public static final int AMMO_SLOT = 0;
  public static final int CAPACITY = 16;

  private final PotatoTurretBlockEntity turret;

  public PotatoTurretInventory(final PotatoTurretBlockEntity turret) {
    super(1);
    this.turret = turret;
  }

  @Override
  public int getSlotLimit(final int slot) {
    return CAPACITY;
  }

  @Override
  public boolean isItemValid(final int slot, final ItemStack stack) {
    return isAmmo(this.turret.getLevel(), stack);
  }

  @Override
  protected void onContentsChanged(final int slot) {
    this.turret.onInventoryChanged();
  }

  public static boolean isAmmo(@Nullable final Level level, final ItemStack stack) {
    return level != null
        && !stack.isEmpty()
        && PotatoCannonProjectileType.getTypeForItem(level.registryAccess(), stack.getItem())
            .isPresent();
  }

  public ItemStack getAmmoStack() {
    return this.getStackInSlot(AMMO_SLOT);
  }

  public boolean hasAmmo() {
    return !this.getAmmoStack().isEmpty();
  }

  public void clearAmmo() {
    this.setStackInSlot(AMMO_SLOT, ItemStack.EMPTY);
  }
}
