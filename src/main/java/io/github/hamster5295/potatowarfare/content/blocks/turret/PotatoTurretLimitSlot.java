package io.github.hamster5295.potatowarfare.content.blocks.turret;

/** One of the four independently configurable turret aiming-limit white boxes. */
enum PotatoTurretLimitSlot {
  PITCH_FRONT(0.0F, 60, true),
  PITCH_BACK(180.0F, 60, false),
  YAW_LEFT(90.0F, 180, false),
  YAW_RIGHT(-90.0F, 180, false);

  private final float relativeYaw;
  private final int maxValue;
  private final boolean pitchFront;

  PotatoTurretLimitSlot(final float relativeYaw, final int maxValue, final boolean pitchFront) {
    this.relativeYaw = relativeYaw;
    this.maxValue = maxValue;
    this.pitchFront = pitchFront;
  }

  float relativeYaw() {
    return this.relativeYaw;
  }

  int maxValue() {
    return this.maxValue;
  }

  boolean isPitch() {
    return this == PITCH_FRONT || this == PITCH_BACK;
  }

  String labelKey() {
    return switch (this) {
      case PITCH_FRONT -> "create_aeronautics_potato_warfare.turret.limit.max_depression";
      case PITCH_BACK -> "create_aeronautics_potato_warfare.turret.limit.max_elevation";
      case YAW_LEFT -> "create_aeronautics_potato_warfare.turret.limit.max_left_yaw";
      case YAW_RIGHT -> "create_aeronautics_potato_warfare.turret.limit.max_right_yaw";
    };
  }
}
