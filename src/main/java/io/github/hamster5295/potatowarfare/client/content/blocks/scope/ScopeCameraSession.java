package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

/** Mutable client-side state for the local player's Spyglass Scope session. */
final class ScopeCameraSession {
  private static final int CANDIDATE_TIMEOUT_TICKS = 40;

  @Nullable BlockPos candidatePos;
  long candidateExpireGameTime;
  @Nullable BlockPos activePos;
  float aimHorizontal;
  float aimVertical;
  double zoom = ScopeZoom.MIN_ZOOM;
  boolean remoteControl;
  int activationGraceTicks;

  void markUse(final ClientLevel level, final BlockPos pos) {
    this.candidatePos = pos.immutable();
    this.candidateExpireGameTime = level.getGameTime() + CANDIDATE_TIMEOUT_TICKS;
  }

  void beginLocal(final BlockPos pos) {
    this.activePos = pos;
    this.candidatePos = null;
    this.remoteControl = false;
    this.activationGraceTicks = 0;
    this.zoom = ScopeZoom.MIN_ZOOM;
  }

  void beginRemote(
      final BlockPos pos,
      final boolean remote,
      final float targetHorizontal,
      final float targetVertical) {
    this.candidatePos = null;
    this.activePos = pos.immutable();
    this.remoteControl = remote;
    this.activationGraceTicks = 20;
    this.zoom = ScopeZoom.MIN_ZOOM;
    this.aimHorizontal = targetHorizontal;
    this.aimVertical = targetVertical;
  }

  void exitOnInput() {
    this.activePos = null;
    this.candidatePos = null;
    this.remoteControl = false;
    this.activationGraceTicks = 0;
    this.zoom = ScopeZoom.MIN_ZOOM;
  }

  void loseActive() {
    this.activePos = null;
    this.remoteControl = false;
    this.zoom = ScopeZoom.MIN_ZOOM;
  }

  void clear() {
    this.candidatePos = null;
    this.activePos = null;
    this.remoteControl = false;
    this.activationGraceTicks = 0;
    this.zoom = ScopeZoom.MIN_ZOOM;
  }

  boolean isCandidateExpired(final ClientLevel level) {
    return level.getGameTime() > this.candidateExpireGameTime;
  }
}
