package org.hamster5295.waxprotection.blockentity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.ModParticles;
import org.hamster5295.waxprotection.compat.create.CreateGogglesCompat;
import org.hamster5295.waxprotection.config.WaxProtectionConfig;
import org.hamster5295.waxprotection.core.protection.ProtectionParticipant;
import org.hamster5295.waxprotection.event.SteamerStateChangedEvent;
import org.hamster5295.waxprotection.machine.SteamerInventory;
import org.hamster5295.waxprotection.machine.SteamerMachine;
import org.hamster5295.waxprotection.machine.SteamerSettings;
import org.hamster5295.waxprotection.menu.HoneycombSteamerMenu;
import org.hamster5295.waxprotection.multiblock.SteamerStructureSync;
import org.hamster5295.waxprotection.multiblock.SteamerTier;

public class HoneycombSteamerBlockEntity extends BlockEntity
    implements MenuProvider, WorldlyContainer, ProtectionParticipant, IHaveGoggleInformation {
  public static final int DATA_CAPACITY = 0;
  public static final int DATA_BURN_TIME = 1;
  public static final int DATA_BURN_DURATION = 2;
  public static final int DATA_COOK_TIME = 3;
  public static final int DATA_COOK_DURATION = 4;
  public static final int DATA_CAPACITY_MAX = 5;
  public static final int DATA_COUNT = 6;

  private final SteamerInventory inventory = new SteamerInventory(this::setChanged);
  private final SteamerMachine machine = new SteamerMachine(this.inventory);
  private final ContainerData containerData =
      new ContainerData() {
        @Override
        public int get(final int index) {
          return switch (index) {
            case DATA_CAPACITY -> HoneycombSteamerBlockEntity.this.getCapacity();
            case DATA_BURN_TIME -> HoneycombSteamerBlockEntity.this.machine.getBurnTime();
            case DATA_BURN_DURATION -> HoneycombSteamerBlockEntity.this.machine.getBurnDuration();
            case DATA_COOK_TIME -> HoneycombSteamerBlockEntity.this.machine.getCookTime();
            case DATA_COOK_DURATION ->
                HoneycombSteamerBlockEntity.this.level != null
                        && !HoneycombSteamerBlockEntity.this.level.isClientSide
                    ? WaxProtectionConfig.smeltTime()
                    : HoneycombSteamerBlockEntity.this.clientSyncedCookDuration;
            case DATA_CAPACITY_MAX -> HoneycombSteamerBlockEntity.this.getCapacityLimit();
            default -> 0;
          };
        }

        @Override
        public void set(final int index, final int value) {
          switch (index) {
            case DATA_CAPACITY -> HoneycombSteamerBlockEntity.this.machine.setStoredCapacity(value);
            case DATA_BURN_TIME -> HoneycombSteamerBlockEntity.this.machine.setBurnTime(value);
            case DATA_BURN_DURATION ->
                HoneycombSteamerBlockEntity.this.machine.setBurnDuration(value);
            case DATA_COOK_TIME -> HoneycombSteamerBlockEntity.this.machine.setCookTime(value);
            case DATA_COOK_DURATION ->
                HoneycombSteamerBlockEntity.this.clientSyncedCookDuration = Math.max(1, value);
            case DATA_CAPACITY_MAX ->
                HoneycombSteamerBlockEntity.this.clientSyncedCapacityMax = Math.max(1, value);
            default -> {}
          }
        }

        @Override
        public int getCount() {
          return DATA_COUNT;
        }
      };

  // Client-side values received through the menu data slots.
  private int clientSyncedCookDuration = 200;
  private int clientSyncedCapacityMax = 1600;
  private int lastSyncedCapacityLimit = -1;

  private SteamerTier tier = SteamerTier.SMALL;
  // Offsets are relative to this block, so Sable assembly and other translations keep links valid.
  @Nullable private BlockPos controllerOffset;
  private final List<BlockPos> memberOffsets = new ArrayList<>();

  public HoneycombSteamerBlockEntity(final BlockPos pos, final BlockState state) {
    super(CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_BE.get(), pos, state);
  }

  public static void serverTick(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      final HoneycombSteamerBlockEntity steamer) {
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
      steamer.emitSmoke(serverLevel, result.cooking());
    }
  }

  private void emitSmoke(final ServerLevel level, final boolean cooking) {
    if ((level.getGameTime() + this.worldPosition.hashCode()) % 4L != 0L) {
      return;
    }

    final int edge = this.tier.edgeLength();
    final double spread = Math.max(0.0, edge - 0.6);
    final double x =
        this.worldPosition.getX() + edge / 2.0 + (level.random.nextDouble() - 0.5) * spread;
    final double y = this.worldPosition.getY() + edge + 0.1;
    final double z =
        this.worldPosition.getZ() + edge / 2.0 + (level.random.nextDouble() - 0.5) * spread;
    final double vx = (level.random.nextDouble() - 0.5) * 0.012;
    final double vy = 0.035 + level.random.nextDouble() * 0.015;
    final double vz = (level.random.nextDouble() - 0.5) * 0.012;
    final ParticleOptions particle = cooking ? ModParticles.HONEY_SMOKE.get() : ParticleTypes.SMOKE;
    level.sendParticles(particle, x, y, z, 0, vx, vy, vz, 1.0);
  }

  // ---------------------------------------------------------------------
  // Multiblock structure
  // ---------------------------------------------------------------------

  public SteamerTier getTier() {
    return this.tier;
  }

  public boolean isMember() {
    return this.controllerOffset != null;
  }

  public boolean isController() {
    return this.controllerOffset == null
        && this.tier != SteamerTier.SMALL
        && !this.memberOffsets.isEmpty();
  }

  public boolean isStandalone() {
    return this.controllerOffset == null && this.tier == SteamerTier.SMALL;
  }

  @Nullable
  public BlockPos getControllerOffset() {
    return this.controllerOffset;
  }

  /**
   * @return absolute positions of all members, including the controller itself.
   */
  public List<BlockPos> getMemberPositions() {
    if (this.memberOffsets.isEmpty()) {
      return List.of(this.worldPosition);
    }
    final List<BlockPos> positions = new ArrayList<>(this.memberOffsets.size());
    for (final BlockPos offset : this.memberOffsets) {
      positions.add(this.worldPosition.offset(offset));
    }
    return positions;
  }

  /**
   * @return the controller of this steamer, or {@code null} if this is a member whose controller is
   *     missing.
   */
  @Nullable
  public HoneycombSteamerBlockEntity resolveController() {
    if (this.controllerOffset == null) {
      return this;
    }
    if (this.level == null) {
      return null;
    }
    final BlockPos controllerPos = this.worldPosition.offset(this.controllerOffset);
    final BlockEntity blockEntity = this.level.getBlockEntity(controllerPos);
    if (blockEntity instanceof HoneycombSteamerBlockEntity controller
        && controller.isController()
        && controller.memberOffsets.contains(
            this.worldPosition.subtract(controller.worldPosition))) {
      return controller;
    }
    return null;
  }

  public List<BlockPos> getStructurePositions() {
    if (this.isController()) {
      return this.getMemberPositions();
    }
    return List.of(this.worldPosition);
  }

  public void becomeController(final SteamerTier newTier, final List<BlockPos> allMembers) {
    this.tier = newTier;
    this.controllerOffset = null;
    this.memberOffsets.clear();
    for (final BlockPos memberPos : allMembers) {
      this.memberOffsets.add(memberPos.subtract(this.worldPosition));
    }
    this.resetMachineState();
    this.setChanged();
  }

  public void becomeMember(final SteamerTier newTier, final BlockPos controllerPosition) {
    this.tier = newTier;
    this.controllerOffset = controllerPosition.subtract(this.worldPosition).immutable();
    this.memberOffsets.clear();
    this.resetMachineState();
    this.setChanged();
  }

  public void resetToStandalone() {
    this.tier = SteamerTier.SMALL;
    this.controllerOffset = null;
    this.memberOffsets.clear();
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
      final HoneycombSteamerBlockEntity controller = this.resolveController();
      final SteamerTier effectiveTier = controller != null ? controller.tier : SteamerTier.SMALL;
      return SteamerSettings.capacityFor(effectiveTier);
    }
    final HoneycombSteamerBlockEntity controller = this.resolveController();
    if (controller != null && controller != this) {
      return controller.getCapacityLimit();
    }
    return this.clientSyncedCapacityMax;
  }

  @Override
  public int getCapacity() {
    if (this.level != null && !this.level.isClientSide) {
      return this.machine.getCapacity(this.getCapacityLimit());
    }
    return this.machine.getStoredCapacity();
  }

  @Override
  public void setCapacity(final int newCapacity) {
    if (this.isMember()) {
      final HoneycombSteamerBlockEntity controller = this.resolveController();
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
      SteamerStateChangedEvent.post(this.level, this.getStructurePositions());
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

  public ContainerData getContainerData() {
    return this.containerData;
  }

  /**
   * Inventory used by menus and capabilities. For a multiblock member this is the controller's
   * inventory.
   */
  public SteamerInventory getInventory() {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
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
    return Component.translatable("block.create_aeronautics_wax_protection.honeycomb_steamer");
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(
      final int containerId, final Inventory inventory, final Player player) {
    return new HoneycombSteamerMenu(containerId, inventory, this.worldPosition);
  }

  // ---------------------------------------------------------------------
  // Container / WorldlyContainer (delegates to the controller for members)
  // ---------------------------------------------------------------------

  private HoneycombSteamerBlockEntity containerOwner() {
    final HoneycombSteamerBlockEntity controller = this.resolveController();
    return controller != null ? controller : this;
  }

  @Override
  public int[] getSlotsForFace(final Direction side) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? new int[] {SteamerInventory.INPUT_SLOT, SteamerInventory.FUEL_SLOT}
        : owner.getSlotsForFace(side);
  }

  @Override
  public boolean canPlaceItemThroughFace(
      final int slot, final ItemStack stack, @Nullable final Direction side) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? this.canPlaceItem(slot, stack)
        : owner.canPlaceItemThroughFace(slot, stack, side);
  }

  @Override
  public boolean canTakeItemThroughFace(
      final int slot, final ItemStack stack, final Direction side) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this || owner.canTakeItemThroughFace(slot, stack, side);
  }

  @Override
  public int getContainerSize() {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this ? SteamerInventory.SLOT_COUNT : owner.getContainerSize();
  }

  @Override
  public boolean isEmpty() {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      return owner.isEmpty();
    }
    return this.inventory.getStackInSlot(SteamerInventory.INPUT_SLOT).isEmpty()
        && this.inventory.getStackInSlot(SteamerInventory.FUEL_SLOT).isEmpty();
  }

  @Override
  public ItemStack getItem(final int slot) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this ? this.inventory.getStackInSlot(slot) : owner.getItem(slot);
  }

  @Override
  public ItemStack removeItem(final int slot, final int amount) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner == this
        ? this.inventory.extractItem(slot, amount, false)
        : owner.removeItem(slot, amount);
  }

  @Override
  public ItemStack removeItemNoUpdate(final int slot) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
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
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      owner.setItem(slot, stack);
      return;
    }
    this.inventory.setStackInSlot(slot, stack);
  }

  @Override
  public boolean canPlaceItem(final int slot, final ItemStack stack) {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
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
    if (this.level != null && !this.level.isClientSide) {
      final BlockState state = this.getBlockState();
      this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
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
    return CreateGogglesCompat.addCapacityTooltip(tooltip, this);
  }

  @Override
  protected void saveAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putInt("Capacity", this.machine.getStoredCapacity());
    tag.putInt("BurnTime", this.machine.getBurnTime());
    tag.putInt("BurnDuration", this.machine.getBurnDuration());
    tag.putInt("CookTime", this.machine.getCookTime());
    tag.putInt("Tier", this.tier.ordinal());
    if (this.controllerOffset != null) {
      tag.putLong("ControllerOffset", this.controllerOffset.asLong());
    }
    if (!this.memberOffsets.isEmpty()) {
      final long[] offsets = new long[this.memberOffsets.size()];
      for (int i = 0; i < this.memberOffsets.size(); i++) {
        offsets[i] = this.memberOffsets.get(i).asLong();
      }
      tag.putLongArray("MemberOffsets", offsets);
    }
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
      this.clientSyncedCapacityMax = Math.max(1, tag.getInt("CapacityLimit"));
    }

    this.tier = SteamerTier.byOrdinal(tag.getInt("Tier"));
    this.controllerOffset =
        tag.contains("ControllerOffset") ? BlockPos.of(tag.getLong("ControllerOffset")) : null;
    this.memberOffsets.clear();
    for (final long packed : tag.getLongArray("MemberOffsets")) {
      this.memberOffsets.add(BlockPos.of(packed));
    }
    if (this.controllerOffset == null && this.tier == SteamerTier.SMALL) {
      this.memberOffsets.clear();
    }
  }
}
