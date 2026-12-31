package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import io.github.hamster5295.potatowarfare.common.seat.SeatLikeResolver;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Stores a scope's seat binding and evaluates its redstone activation edges. */
final class ScopeActivationRules {
  private final ScopeBlockEntity scope;
  @Nullable private SableBlockBinding seatBinding;
  private boolean seatBindingNormalizationChecked;
  private boolean lastRedstonePowered;
  private boolean redstoneStateInitialized;

  ScopeActivationRules(final ScopeBlockEntity scope) {
    this.scope = scope;
  }

  void normalizeIfNeeded(final ServerLevel level) {
    if (this.seatBindingNormalizationChecked) {
      return;
    }
    this.seatBindingNormalizationChecked = true;
    if (this.seatBinding == null || this.seatBinding.isRelative()) {
      return;
    }
    final SableBlockBinding normalized =
        this.seatBinding.normalizedFor(level, this.scope.getBlockPos());
    if (!normalized.equals(this.seatBinding)) {
      this.seatBinding = normalized;
      this.scope.sync();
    }
  }

  /** Updates the redstone state and returns whether this tick is a rising edge. */
  boolean tickRedstone(final ServerLevel level) {
    final boolean powered = level.hasNeighborSignal(this.scope.getBlockPos());
    if (!this.redstoneStateInitialized) {
      this.redstoneStateInitialized = true;
      this.lastRedstonePowered = powered;
      return false;
    }
    if (powered && !this.lastRedstonePowered) {
      this.lastRedstonePowered = true;
      return true;
    }
    this.lastRedstonePowered = powered;
    return false;
  }

  @Nullable
  ServerPlayer findSeatedPlayer(final ServerLevel level) {
    if (this.seatBinding == null) {
      return null;
    }
    final BlockPos seatPos = this.seatBinding.resolveTargetPos(level, this.scope.getBlockPos());
    if (seatPos == null) {
      return null;
    }
    final Player seated = SeatLikeResolver.findSeatedPlayer(level, seatPos);
    return seated instanceof ServerPlayer player ? player : null;
  }

  void write(final CompoundTag tag) {
    if (this.seatBinding != null) {
      this.seatBinding.writeTo(tag, ScopeBlockEntity.SEAT_BINDING_TAG, null);
    }
    tag.putBoolean("RedstoneInitialized", this.redstoneStateInitialized);
    tag.putBoolean("LastRedstonePowered", this.lastRedstonePowered);
  }

  void read(final CompoundTag tag) {
    this.seatBinding = SableBlockBinding.readFrom(tag, ScopeBlockEntity.SEAT_BINDING_TAG, null);
    this.seatBindingNormalizationChecked =
        this.seatBinding == null || this.seatBinding.isRelative();
    this.redstoneStateInitialized = tag.getBoolean("RedstoneInitialized");
    this.lastRedstonePowered = tag.getBoolean("LastRedstonePowered");
  }
}
