package io.github.hamster5295.potatowarfare.content.items.ammo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Custom firing behavior attached to an ammo item stack. Create's projectile type data controls
 * velocity, gravity, split and hit actions; this component controls burst firing and tracking.
 */
public record AmmoBehavior(
    int burstCount,
    int burstInterval,
    boolean tracking,
    double trackingRange,
    float trackingTurnRate,
    double accelerationPower) {
  public static final AmmoBehavior DEFAULT = new AmmoBehavior(1, 1, false, 64.0, 0.15F, 0.1);

  public static final Codec<AmmoBehavior> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT
                          .optionalFieldOf("burst_count", 1)
                          .forGetter(AmmoBehavior::burstCount),
                      Codec.INT
                          .optionalFieldOf("burst_interval", 1)
                          .forGetter(AmmoBehavior::burstInterval),
                      Codec.BOOL
                          .optionalFieldOf("tracking", false)
                          .forGetter(AmmoBehavior::tracking),
                      Codec.DOUBLE
                          .optionalFieldOf("tracking_range", 64.0)
                          .forGetter(AmmoBehavior::trackingRange),
                      Codec.FLOAT
                          .optionalFieldOf("tracking_turn_rate", 0.15F)
                          .forGetter(AmmoBehavior::trackingTurnRate),
                      Codec.DOUBLE
                          .optionalFieldOf("acceleration_power", 0.1)
                          .forGetter(AmmoBehavior::accelerationPower))
                  .apply(instance, AmmoBehavior::new));

  public AmmoBehavior {
    burstCount = Math.max(1, burstCount);
    burstInterval = Math.max(1, burstInterval);
    trackingRange = Math.max(1.0, trackingRange);
    trackingTurnRate = Math.max(0.0F, Math.min(1.0F, trackingTurnRate));
    accelerationPower = Math.max(0.0, accelerationPower);
  }

  public boolean hasBurst() {
    return this.burstCount > 1;
  }

  /** Whether this ammo needs the mod's custom firing pipeline instead of vanilla Create firing. */
  public boolean requiresCustomHandling() {
    return this.hasBurst() || this.tracking();
  }
}
