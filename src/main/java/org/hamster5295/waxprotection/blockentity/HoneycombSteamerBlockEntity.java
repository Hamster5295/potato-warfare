package org.hamster5295.waxprotection.blockentity;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.ModTags;
import org.hamster5295.waxprotection.block.HoneycombSteamerBlock;
import org.hamster5295.waxprotection.config.WaxProtectionConfig;
import org.hamster5295.waxprotection.core.protection.ProtectionParticipant;
import org.hamster5295.waxprotection.core.rules.CapacityRules;
import org.hamster5295.waxprotection.menu.HoneycombSteamerMenu;
import org.hamster5295.waxprotection.multiblock.SteamerTier;

public class HoneycombSteamerBlockEntity extends BlockEntity
    implements MenuProvider, WorldlyContainer, ProtectionParticipant {
  public static final int INPUT_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int SLOT_COUNT = 2;

  public static final int DATA_CAPACITY = 0;
  public static final int DATA_BURN_TIME = 1;
  public static final int DATA_BURN_DURATION = 2;
  public static final int DATA_COOK_TIME = 3;
  public static final int DATA_COOK_DURATION = 4;
  public static final int DATA_CAPACITY_MAX = 5;
  public static final int DATA_COUNT = 6;

  private final SteamerItemHandler inventory = new SteamerItemHandler();
  private final ContainerData containerData =
      new ContainerData() {
        @Override
        public int get(final int index) {
          return switch (index) {
            case DATA_CAPACITY -> HoneycombSteamerBlockEntity.this.getCapacity();
            case DATA_BURN_TIME -> HoneycombSteamerBlockEntity.this.burnTime;
            case DATA_BURN_DURATION -> HoneycombSteamerBlockEntity.this.burnDuration;
            case DATA_COOK_TIME -> HoneycombSteamerBlockEntity.this.cookTime;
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
            case DATA_CAPACITY -> HoneycombSteamerBlockEntity.this.capacity = Math.max(0, value);
            case DATA_BURN_TIME -> HoneycombSteamerBlockEntity.this.burnTime = Math.max(0, value);
            case DATA_BURN_DURATION ->
                HoneycombSteamerBlockEntity.this.burnDuration = Math.max(0, value);
            case DATA_COOK_TIME -> HoneycombSteamerBlockEntity.this.cookTime = Math.max(0, value);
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

  private int capacity;
  private int burnTime;
  private int burnDuration;
  private int cookTime;

  // Client-side values received through the menu data slots.
  private int clientSyncedCookDuration = 200;
  private int clientSyncedCapacityMax = 1600;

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

    final boolean wasLit = steamer.isLit();
    boolean changed = false;

    if (steamer.burnTime > 0) {
      steamer.burnTime--;
      changed = true;
    }

    if (steamer.burnTime == 0 && steamer.canCook()) {
      final ItemStack fuel = steamer.inventory.getStackInSlot(FUEL_SLOT);
      final int duration = getBurnDuration(fuel);
      if (duration > 0) {
        steamer.burnTime = duration;
        steamer.burnDuration = duration;
        steamer.consumeFuel(fuel);
        changed = true;
      }
    }

    final int smeltTime = WaxProtectionConfig.smeltTime();
    if (steamer.burnTime > 0 && steamer.canCook()) {
      steamer.cookTime++;
      if (steamer.cookTime >= smeltTime) {
        steamer.cookTime = 0;
        steamer.finishCooking();
        changed = true;
      }
    } else if (steamer.cookTime > 0) {
      // Like a furnace, unfinished progress cools down while there is no fuel or no valid input.
      steamer.cookTime = Math.max(0, steamer.cookTime - 2);
      changed = true;
    }

    final boolean lit = steamer.isLit();
    if (wasLit != lit) {
      updateLitState(level, steamer, lit);
      changed = true;
    }

    if (changed) {
      steamer.setChanged();
    }
  }

  private static void updateLitState(
      final Level level, final HoneycombSteamerBlockEntity steamer, final boolean lit) {
    for (final BlockPos pos : steamer.getStructurePositions()) {
      final BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof HoneycombSteamerBlock
          && state.getValue(HoneycombSteamerBlock.LIT) != lit) {
        level.setBlock(pos, state.setValue(HoneycombSteamerBlock.LIT, lit), 3);
      }
    }
  }

  private boolean canCook() {
    final ItemStack input = this.inventory.getStackInSlot(INPUT_SLOT);
    return !input.isEmpty()
        && input.is(ModTags.SMELTABLE_WAX)
        && this.getCapacity() < this.getCapacityLimit();
  }

  private void finishCooking() {
    if (!this.canCook()) {
      return;
    }

    final ItemStack input = this.inventory.getStackInSlot(INPUT_SLOT);
    input.shrink(1);
    this.setCapacity(
        CapacityRules.addCapacity(
            this.getCapacity(), WaxProtectionConfig.pointsPerHoneycomb(), this.getCapacityLimit()));
  }

  private void consumeFuel(final ItemStack fuel) {
    final ItemStack remainder = fuel.getCraftingRemainingItem();
    fuel.shrink(1);

    if (fuel.isEmpty()) {
      this.inventory.setStackInSlot(FUEL_SLOT, remainder);
    } else if (!remainder.isEmpty()) {
      if (ItemStack.isSameItemSameComponents(fuel, remainder)
          && fuel.getCount() < fuel.getMaxStackSize()) {
        fuel.grow(1);
      } else if (this.level != null) {
        Containers.dropItemStack(
            this.level,
            this.worldPosition.getX() + 0.5,
            this.worldPosition.getY() + 1.0,
            this.worldPosition.getZ() + 0.5,
            remainder);
      }
    }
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
    return !stack.isEmpty() && stack.is(ModTags.SMELTABLE_WAX);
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
    this.capacity = 0;
    this.burnTime = 0;
    this.burnDuration = 0;
    this.cookTime = 0;
  }

  // ---------------------------------------------------------------------
  // Capacity and points
  // ---------------------------------------------------------------------

  public int getCapacityLimit() {
    if (this.level != null && !this.level.isClientSide) {
      final HoneycombSteamerBlockEntity controller = this.resolveController();
      final SteamerTier effectiveTier = controller != null ? controller.tier : SteamerTier.SMALL;
      return WaxProtectionConfig.capacityFor(effectiveTier);
    }
    return this.clientSyncedCapacityMax;
  }

  @Override
  public int getCapacity() {
    if (this.level != null && !this.level.isClientSide) {
      return Math.max(0, Math.min(this.getCapacityLimit(), this.capacity));
    }
    return Math.max(0, this.capacity);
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

    final int clamped = Math.max(0, Math.min(this.getCapacityLimit(), newCapacity));
    if (this.capacity == clamped) {
      return;
    }
    this.capacity = clamped;
    this.setChanged();
    this.updateComparatorSignals();
  }

  private void updateComparatorSignals() {
    if (this.level == null || this.level.isClientSide) {
      return;
    }
    for (final BlockPos pos : this.getStructurePositions()) {
      if (this.level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity) {
        this.level.updateNeighbourForOutputSignal(
            pos, CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER.get());
      }
    }
  }

  public boolean isLit() {
    return this.burnTime > 0;
  }

  public int getBurnTime() {
    return this.burnTime;
  }

  public int getBurnDuration() {
    return this.burnDuration;
  }

  public int getCookTime() {
    return this.cookTime;
  }

  public ContainerData getContainerData() {
    return this.containerData;
  }

  /**
   * Inventory used by menus and capabilities. For a multiblock member this is the controller's
   * inventory.
   */
  public SteamerItemHandler getInventory() {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    return owner.inventory;
  }

  /**
   * This block entity's own inventory, used when a block is removed. Members have an empty own
   * inventory after formation; only the controller owns shared items.
   */
  public SteamerItemHandler getOwnInventory() {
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
    return owner == this ? new int[] {INPUT_SLOT, FUEL_SLOT} : owner.getSlotsForFace(side);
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
    return owner == this ? SLOT_COUNT : owner.getContainerSize();
  }

  @Override
  public boolean isEmpty() {
    final HoneycombSteamerBlockEntity owner = this.containerOwner();
    if (owner != this) {
      return owner.isEmpty();
    }
    return this.inventory.getStackInSlot(INPUT_SLOT).isEmpty()
        && this.inventory.getStackInSlot(FUEL_SLOT).isEmpty();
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
    if (slot < 0 || slot >= SLOT_COUNT) {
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
    this.inventory.setStackInSlot(INPUT_SLOT, ItemStack.EMPTY);
    this.inventory.setStackInSlot(FUEL_SLOT, ItemStack.EMPTY);
  }

  // ---------------------------------------------------------------------
  // Persistence
  // ---------------------------------------------------------------------

  @Override
  protected void saveAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putInt("Capacity", this.capacity);
    tag.putInt("BurnTime", this.burnTime);
    tag.putInt("BurnDuration", this.burnDuration);
    tag.putInt("CookTime", this.cookTime);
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
    this.capacity = Math.max(0, tag.getInt("Capacity"));
    this.burnTime = Math.max(0, tag.getInt("BurnTime"));
    this.burnDuration = Math.max(0, tag.getInt("BurnDuration"));
    this.cookTime = Math.max(0, tag.getInt("CookTime"));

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

  /**
   * Inventory exposed both to the menu and to NeoForge item handler capabilities (Create funnels,
   * mechanical arms, hoppers, etc.).
   */
  public final class SteamerItemHandler extends ItemStackHandler {
    private SteamerItemHandler() {
      super(SLOT_COUNT);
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
      HoneycombSteamerBlockEntity.this.setChanged();
    }
  }
}
