package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * Persistent multiblock membership of a steamer block entity. All offsets are relative to the
 * owning block entity so Sable assembly and other translations keep links valid.
 */
public final class SteamerStructureState {
  private SteamerTier tier = SteamerTier.SMALL;
  @Nullable private BlockPos controllerOffset;
  private final List<BlockPos> memberOffsets = new ArrayList<>();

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

  public boolean containsMemberOffset(final BlockPos offset) {
    return this.memberOffsets.contains(offset);
  }

  /** Absolute positions of all members, including the controller itself. */
  public List<BlockPos> getMemberPositions(final BlockPos worldPosition) {
    if (this.memberOffsets.isEmpty()) {
      return List.of(worldPosition);
    }
    final List<BlockPos> positions = new ArrayList<>(this.memberOffsets.size());
    for (final BlockPos offset : this.memberOffsets) {
      positions.add(worldPosition.offset(offset));
    }
    return positions;
  }

  /** Positions that should be synchronized for this steamer (all members for a controller). */
  public List<BlockPos> getStructurePositions(final BlockPos worldPosition) {
    if (this.isController()) {
      return this.getMemberPositions(worldPosition);
    }
    return List.of(worldPosition);
  }

  public void becomeController(
      final BlockPos worldPosition, final SteamerTier newTier, final List<BlockPos> allMembers) {
    this.tier = newTier;
    this.controllerOffset = null;
    this.memberOffsets.clear();
    for (final BlockPos memberPos : allMembers) {
      this.memberOffsets.add(memberPos.subtract(worldPosition));
    }
  }

  public void becomeMember(
      final BlockPos worldPosition, final SteamerTier newTier, final BlockPos controllerPosition) {
    this.tier = newTier;
    this.controllerOffset = controllerPosition.subtract(worldPosition).immutable();
    this.memberOffsets.clear();
  }

  public void resetToStandalone() {
    this.tier = SteamerTier.SMALL;
    this.controllerOffset = null;
    this.memberOffsets.clear();
  }

  public void save(final CompoundTag tag) {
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

  public void load(final CompoundTag tag) {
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
