package io.github.hamster5295.potatowarfare.blocks.turret.server;

import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Tracks the player manually aiming a turret and validates their control session. */
final class PotatoTurretControlState {
  private static final double CONTROL_RANGE_SQR = 9.0;

  private final PotatoTurretBlockEntity turret;
  @Nullable private UUID controllingPlayerId;

  PotatoTurretControlState(final PotatoTurretBlockEntity turret) {
    this.turret = turret;
  }

  void handleUse(final ServerPlayer player) {
    if (this.controllingPlayerId != null && this.controllingPlayerId.equals(player.getUUID())) {
      this.stop(true);
      return;
    }
    if (this.controllingPlayerId != null && this.resolveControllingPlayer() != null) {
      return;
    }
    if (player.distanceToSqr(this.controlCenter()) > CONTROL_RANGE_SQR) {
      player.displayClientMessage(
          Component.translatable("message.create_aeronautics_potato_warfare.turret.too_far_away"),
          true);
      return;
    }
    this.controllingPlayerId = player.getUUID();
    this.turret.setAimActive(true);
    if (this.turret.getLevel() instanceof ServerLevel serverLevel) {
      this.turret.aimAtWorldDirection(serverLevel, SableBodyPose.entityLookWorld(player));
    } else {
      this.turret.aimAtPlayer(player);
    }
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.turret.controlling",
            this.turret.getBlockState().getBlock().getName()),
        true);
    this.turret.sync();
  }

  boolean update(final ServerLevel serverLevel) {
    if (this.controllingPlayerId == null) {
      return false;
    }
    final ServerPlayer player = this.resolveControllingPlayer();
    if (player == null
        || player.isRemoved()
        || !player.isAlive()
        || player.isSpectator()
        || player.isCrouching()
        || player.distanceToSqr(this.controlCenter()) > CONTROL_RANGE_SQR) {
      this.stop(player != null);
      return false;
    }
    this.turret.aimAtWorldDirection(serverLevel, SableBodyPose.entityLookWorld(player));
    return true;
  }

  private void stop(final boolean notify) {
    final UUID previous = this.controllingPlayerId;
    this.controllingPlayerId = null;
    if (notify && previous != null && this.turret.getLevel() instanceof ServerLevel serverLevel) {
      final ServerPlayer player = this.resolvePlayer(serverLevel, previous);
      if (player != null) {
        player.displayClientMessage(
            Component.translatable(
                "message.create_aeronautics_potato_warfare.turret.stopped_controlling",
                this.turret.getBlockState().getBlock().getName()),
            true);
      }
    }
    this.turret.setChanged();
  }

  @Nullable
  ServerPlayer resolveControllingPlayer() {
    if (this.controllingPlayerId == null
        || !(this.turret.getLevel() instanceof ServerLevel serverLevel)) {
      return null;
    }
    return this.resolvePlayer(serverLevel, this.controllingPlayerId);
  }

  @Nullable
  private ServerPlayer resolvePlayer(final ServerLevel level, final UUID playerId) {
    return level.getServer().getPlayerList().getPlayer(playerId);
  }

  @Nullable
  UUID getPlayerId() {
    return this.controllingPlayerId;
  }

  void setPlayerId(@Nullable final UUID playerId) {
    this.controllingPlayerId = playerId;
  }

  private Vec3 controlCenter() {
    return Vec3.atCenterOf(this.turret.getBlockPos());
  }
}
