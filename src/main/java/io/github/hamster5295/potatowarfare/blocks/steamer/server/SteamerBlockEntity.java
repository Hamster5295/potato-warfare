package io.github.hamster5295.potatowarfare.blocks.steamer.server;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import io.github.hamster5295.potatowarfare.blocks.steamer.CapacityDisplay;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.menu.SteamerMenu;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.SteamerSmokeEmitter;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.SteamerStructureState;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.SteamerStructureSync;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.SteamerTier;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipant;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event.ProtectionStateChangedEvent;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SteamerBlockEntity extends BlockEntity
    implements MenuProvider, WorldlyContainer, ProtectionParticipant, IHaveGoggleInformation {
  private final SteamerInventory inventory = new SteamerInventory(this::setChanged);
  private final SteamerMachine machine = new SteamerMachine(this.inventory);
  private final SteamerDataSlots dataSlots = new SteamerDataSlots(this);
  private final SteamerStructureState structure = new SteamerStructureState();
  private int lastSyncedCapacityLimit = -1;

  public SteamerBlockEntity(final BlockPos pos, final BlockState state) {
    super(SteamerContent.BLOCK_ENTITY.get(), pos, state);
  }

  public static void serverTick(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      final SteamerBlockEntity steamer) {
    if (steamer.isMember()) {
      return;
    }

    final int currentLimit = steamer.getCapacityLimit();
    if (steamer.lastSyncedCapacityLimit != currentLimit) {
      steamer.lastSyncedCapacityLimit = currentLimit;
      steamer.onCapacityChanged();
    }

    final SteamerMachine.Settings settings = SteamerSettings.forTier(steamer.getTier());
    final SteamerMachine.TickResult result =
        steamer.machine.tick(
            settings,
            remainder -> {
              if (steamer.level != null) {
                Containers.dropItemStack(
                    steamer.level,
                    steamer.worldPosition.getX() + 0.5,
                    steamer.worldPosition.getY() + 1.0,
                    steamer.worldPosition.getZ() + 0.5,
                    remainder);
              }
            });

    if (result.litChanged()) {
      SteamerStructureSync.setLit(level, steamer.getStructurePositions(), steamer.machine.isLit());
    }
    if (result.capacityChanged()) {
      steamer.onCapacityChanged();
    }
    if (result.changed()) {
      steamer.setChanged();
    }
    if (steamer.machine.isLit() && level instanceof ServerLevel serverLevel) {
      SteamerSmokeEmitter.emit(
          serverLevel,
          steamer.getStructurePositions(),
          steamer.worldPosition,
          steamer.getTier(),
          result.cooking());
    }
  }

  // ---------------------------------------------------------------------
  // Multiblock structure
  // ---------------------------------------------------------------------

  public SteamerTier getTier() {
    return this.structure.getTier();
  }

  public boolean isMember() {
    return this.structure.isMember();
  }

  public boolean isController() {
    return this.structure.isController();
  }

  public boolean isStandalone() {
    return this.structure.isStandalone();
  }

  @Nullable
  public BlockPos getControllerOffset() {
    return this.structure.getControllerOffset();
  }

  /**
   * @return absolute positions of all members, including the controller itself.
   */
  public List<BlockPos> getMemberPositions() {
    return this.structure.getMemberPositions(this.worldPosition);
  }

  /**
   * @return the controller of this steamer, or {@code null} if this is a member whose controller is
   *     missing.
   */
  @Nullable
  public SteamerBlockEntity resolveController() {
    if (!this.structure.isMember()) {
      return this;
    }
    if (this.level == null) {
      return null;
    }
    final BlockPos controllerPos = this.worldPosition.offset(this.structure.getControllerOffset());
    final BlockEntity blockEntity = this.level.getBlockEntity(controllerPos);
    if (blockEntity instanceof SteamerBlockEntity controller
        && controller.isController()
        && controller.structure.containsMemberOffset(
            this.worldPosition.subtract(controller.worldPosition))) {
      return controller;
    }
    return null;
  }

  public List<BlockPos> getStructurePositions() {
    return this.structure.getStructurePositions(this.worldPosition);
  }

  public void becomeController(final SteamerTier newTier, final List<BlockPos> allMembers) {
    this.structure.becomeController(this.worldPosition, newTier, allMembers);
    this.resetMachineState();
    this.setChanged();
  }

  public void becomeMember(final SteamerTier newTier, final BlockPos controllerPosition) {
    this.structure.becomeMember(this.worldPosition, newTier, controllerPosition);
    this.resetMachineState();
    this.setChanged();
  }

  public void resetToStandalone() {
    this.structure.resetToStandalone();
    this.resetMachineState();
    this.setChanged();
  }

  private void resetMachineState() {
    this.machine.reset();
  }

  // ---------------------------------------------------------------------
  // Capacity and points
  // ---------------------------------------------------------------------

  public int getCapacityLimit() {
    if (this.level != null && !this.level.isClientSide) {
      final SteamerBlockEntity controller = this.resolveController();
      final SteamerTier effectiveTier =
          controller != null ? controller.getTier() : SteamerTier.SMALL;
      return SteamerSettings.capacityFor(effectiveTier);
    }
    final SteamerBlockEntity controller = this.resolveController();
    if (controller != null && controller != this) {
      return controller.getCapacityLimit();
    }
    return this.dataSlots.clientCapacityMax();
  }

  @Override
  public int getCapacity() {
    if (this.level != null && !this.level.isClientSide) {
      final SteamerBlockEntity controller = this.resolveController();
      if (controller != null && controller != this) {
        return controller.getCapacity();
      }
      return this.machine.getCapacity(this.getCapacityLimit());
    }
    return this.machine.getStoredCapacity();
  }

  @Override
  public void setCapacity(final int newCapacity) {
    if (this.isMember()) {
      final SteamerBlockEntity controller = this.resolveController();
      if (controller != null && controller != this) {
        controller.setCapacity(newCapacity);
      }
      return;
    }

    final int limit = this.getCapacityLimit();
    final int oldEffective = this.machine.getCapacity(limit);
    this.machine.setCapacity(newCapacity, limit);
    if (oldEffective == this.machine.getCapacity(limit)) {
      return;
    }
    this.onCapacityChanged();
  }

  private void onCapacityChanged() {
    this.setChanged();
    this.updateComparatorSignals();
    this.syncToClient();
    if (this.level != null) {
      ProtectionStateChangedEvent.post(this.level, this.getStructurePositions());
    }
  }

  private void updateComparatorSignals() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    SteamerStructureSync.updateComparators(this.level, this.getStructurePositions());
  }

  public boolean isLit() {
    return this.machine.isLit();
  }

  public int getBurnTime() {
    return this.machine.getBurnTime();
  }

  public int getBurnDuration() {
    return this.machine.getBurnDuration();
  }

  public int getCookTime() {
    return this.machine.getCookTime();
  }

  public SteamerDataSlots getContainerData() {
    return this.dataSlots;
  }

  SteamerMachine machine() {
    return this.machine;
  }

  /**
   * Inventory used by menus and capabilities. For a multiblock member this is the controller's
   * inventory.
   */
  public SteamerInventory getInventory() {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner.inventory;
  }

  /**
   * This block entity's own inventory, used when a block is removed. Members have an empty own
   * inventory after formation; only the controller owns shared items.
   */
  public SteamerInventory getOwnInventory() {
    return this.inventory;
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.create_aeronautics_potato_warfare.honeycomb_steamer");
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(
      final int containerId, final Inventory inventory, final Player player) {
    return new SteamerMenu(containerId, inventory, this.worldPosition);
  }

  // ---------------------------------------------------------------------
  // Container / WorldlyContainer (delegates to the controller for members)
  // ---------------------------------------------------------------------

  private SteamerBlockEntity containerOwner() {
    final SteamerBlockEntity controller = this.resolveController();
    return controller != null ? controller : this;
  }

  @Override
  public int[] getSlotsForFace(final Direction side) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? new int[] {SteamerInventory.INPUT_SLOT, SteamerInventory.FUEL_SLOT}
        : owner.getSlotsForFace(side);
  }

  @Override
  public boolean canPlaceItemThroughFace(
      final int slot, final ItemStack stack, @Nullable final Direction side) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? this.canPlaceItem(slot, stack)
        : owner.canPlaceItemThroughFace(slot, stack, side);
  }

  @Override
  public boolean canTakeItemThroughFace(
      final int slot, final ItemStack stack, final Direction side) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this || owner.canTakeItemThroughFace(slot, stack, side);
  }

  @Override
  public int getContainerSize() {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this ? SteamerInventory.SLOT_COUNT : owner.getContainerSize();
  }

  @Override
  public boolean isEmpty() {
    final SteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      return owner.isEmpty();
    }
    return this.inventory.getStackInSlot(SteamerInventory.INPUT_SLOT).isEmpty()
        && this.inventory.getStackInSlot(SteamerInventory.FUEL_SLOT).isEmpty();
  }

  @Override
  public ItemStack getItem(final int slot) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this ? this.inventory.getStackInSlot(slot) : owner.getItem(slot);
  }

  @Override
  public ItemStack removeItem(final int slot, final int amount) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? this.inventory.extractItem(slot, amount, false)
        : owner.removeItem(slot, amount);
  }

  @Override
  public ItemStack removeItemNoUpdate(final int slot) {
    final SteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      return owner.removeItemNoUpdate(slot);
    }
    if (slot < 0 || slot >= SteamerInventory.SLOT_COUNT) {
      return ItemStack.EMPTY;
    }
    final ItemStack stack = this.inventory.getStackInSlot(slot);
    this.inventory.setStackInSlot(slot, ItemStack.EMPTY);
    return stack;
  }

  @Override
  public void setItem(final int slot, final ItemStack stack) {
    final SteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      owner.setItem(slot, stack);
      return;
    }
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean canPlaceItem(final int slot, final ItemStack stack) {
    final SteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? this.inventory.isItemValid(slot, stack)
        : owner.canPlaceItem(slot, stack);
  }

  @Override
  public boolean stillValid(final Player player) {
    return this.level != null
        && player.distanceToSqr(
                this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 0.5,
                this.worldPosition.getZ() + 0.5)
            <= 64.0;
  }

  @Override
  public void clearContent() {
    // Only clear this block's own inventory. A member owns no shared items, and tools such
    // as /setblock call Clearable.tryClear on the removed block; delegating this to the
    // controller would wipe the shared inventory when a member block is removed.
    this.inventory.setStackInSlot(SteamerInventory.INPUT_SLOT, ItemStack.EMPTY);
    this.inventory.setStackInSlot(SteamerInventory.FUEL_SLOT, ItemStack.EMPTY);
  }

  // ---------------------------------------------------------------------
  // Persistence
  // ---------------------------------------------------------------------

  public void syncToClient() {
    if (this.level != null) {
      SteamerStructureSync.syncToClient(this.level, this.worldPosition);
    }
  }

  @Nullable
  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
    final CompoundTag tag = this.saveWithoutMetadata(registries);
    if (this.level != null && !this.level.isClientSide) {
      tag.putInt("Capacity", this.getCapacity());
      tag.putInt("CapacityLimit", this.getCapacityLimit());
    }
    return tag;
  }

  @Override
  public boolean addToGoggleTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
    final SteamerBlockEntity controller = this.resolveController();
    if (controller == null) {
      return false;
    }
    tooltip.add(
        CapacityDisplay.goggleLine(controller.getCapacity(), controller.getCapacityLimit()));
    return true;
  }

  @Override
  protected void saveAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putInt("Capacity", this.machine.getStoredCapacity());
    tag.putInt("BurnTime", this.machine.getBurnTime());
    tag.putInt("BurnDuration", this.machine.getBurnDuration());
    tag.putInt("CookTime", this.machine.getCookTime());
    this.structure.save(tag);
  }

  @Override
  protected void loadAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    if (tag.contains("Inventory")) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    this.machine.load(
        tag.getInt("Capacity"),
        tag.getInt("BurnTime"),
        tag.getInt("BurnDuration"),
        tag.getInt("CookTime"));
    if (tag.contains("CapacityLimit")) {
      this.dataSlots.setClientCapacityMax(tag.getInt("CapacityLimit"));
    }
    this.structure.load(tag);
  }
}
