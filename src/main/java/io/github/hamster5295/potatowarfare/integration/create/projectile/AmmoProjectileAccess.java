package io.github.hamster5295.potatowarfare.integration.create.projectile;

/** Internal bridge used by the burst spawner to configure Create's protected projectile fields. */
public interface AmmoProjectileAccess {
  void pw$setRecoveryChance(float chance);

  int pw$getLongRangeAge();

  void pw$setLongRangeAge(int age);
}
