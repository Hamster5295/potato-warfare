package io.github.hamster5295.potatowarfare.items.ammo.server;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Shared random fire placement helper for explosive ammo and food. */
public final class IgnitionHelper {
  private IgnitionHelper() {}

  public static void igniteRandom(
      final ServerLevel level, final BlockPos center, final int radius, final float chance) {
    if (radius <= 0 || chance <= 0.0F) {
      return;
    }
    final int radiusSq = radius * radius;
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dy = -radius; dy <= radius; dy++) {
        for (int dz = -radius; dz <= radius; dz++) {
          if (dx * dx + dy * dy + dz * dz > radiusSq) {
            continue;
          }
          final BlockPos candidate = center.offset(dx, dy, dz);
          final BlockState current = level.getBlockState(candidate);
          if (!current.isAir() && !current.canBeReplaced()) {
            continue;
          }
          if (!BaseFireBlock.canBePlacedAt(level, candidate, Direction.UP)) {
            continue;
          }
          if (level.random.nextFloat() > chance) {
            continue;
          }
          level.setBlockAndUpdate(candidate, BaseFireBlock.getState(level, candidate));
        }
      }
    }
  }
}
