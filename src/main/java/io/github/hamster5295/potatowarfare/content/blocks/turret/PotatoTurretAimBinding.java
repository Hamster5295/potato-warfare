package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionResolver;
import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Stores and resolves the aim direction source bound to a turret. */
final class PotatoTurretAimBinding {
  private final PotatoTurretBlockEntity turret;
  @Nullable private SableBlockBinding binding;
  private boolean normalizationChecked;

  PotatoTurretAimBinding(final PotatoTurretBlockEntity turret) {
    this.turret = turret;
  }

  void normalizeIfNeeded(final ServerLevel level) {
    if (this.normalizationChecked) {
      return;
    }
    this.normalizationChecked = true;
    if (this.binding == null || this.binding.isRelative()) {
      return;
    }
    final SableBlockBinding normalized =
        this.binding.normalizedFor(level, this.turret.getBlockPos());
    if (!normalized.equals(this.binding)) {
      this.binding = normalized;
      this.turret.sync();
    }
  }

  boolean aimAtBoundDirectionSource(final ServerLevel serverLevel) {
    if (this.binding == null) {
      return false;
    }
    final BlockPos targetPos =
        this.binding.resolveTargetPos(serverLevel, this.turret.getBlockPos());
    if (targetPos == null) {
      return false;
    }
    final AimDirectionProvider provider = AimDirectionResolver.findProvider(serverLevel, targetPos);
    if (provider == null) {
      return false;
    }
    final Vec3 worldDirection = provider.getAimDirection(serverLevel, targetPos);
    if (worldDirection == null || worldDirection.lengthSqr() <= 1.0E-6) {
      return false;
    }
    this.turret.aimAtWorldDirection(serverLevel, worldDirection);
    return true;
  }

  void write(final CompoundTag tag) {
    if (this.binding != null) {
      this.binding.writeTo(tag, "AimBinding", "SeatBinding");
    }
  }

  void read(final CompoundTag tag) {
    this.binding = SableBlockBinding.readFrom(tag, "AimBinding", "SeatBinding");
    this.normalizationChecked = this.binding == null || this.binding.isRelative();
  }
}
