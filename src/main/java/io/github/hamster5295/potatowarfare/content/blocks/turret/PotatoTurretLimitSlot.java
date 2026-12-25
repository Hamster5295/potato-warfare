package io.github.hamster5295.potatowarfare.content.blocks.turret;

/** White-box slot for one of the two mirrored turret limit controls. */
enum PotatoTurretLimitSlot {
  PITCH_FRONT(LimitGroup.PITCH, 0.0F),
  PITCH_BACK(LimitGroup.PITCH, 180.0F),
  YAW_LEFT(LimitGroup.YAW, 90.0F),
  YAW_RIGHT(LimitGroup.YAW, -90.0F);

  enum LimitGroup {
    PITCH,
    YAW
  }

  private final LimitGroup group;
  private final float relativeYaw;

  PotatoTurretLimitSlot(final LimitGroup group, final float relativeYaw) {
    this.group = group;
    this.relativeYaw = relativeYaw;
  }

  LimitGroup group() {
    return this.group;
  }

  float relativeYaw() {
    return this.relativeYaw;
  }
}
