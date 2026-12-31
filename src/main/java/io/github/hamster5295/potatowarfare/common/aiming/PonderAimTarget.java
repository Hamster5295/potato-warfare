package io.github.hamster5295.potatowarfare.common.aiming;

/** Common aiming surface used by Ponder animation instructions. */
public interface PonderAimTarget {
  float getRenderHorizontal(float partialTicks);

  float getRenderVertical(float partialTicks);

  void setPonderAimTarget(float horizontal, float vertical);

  void setPonderAimActive(boolean active);
}
