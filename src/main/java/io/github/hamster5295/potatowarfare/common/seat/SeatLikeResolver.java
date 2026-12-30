package io.github.hamster5295.potatowarfare.common.seat;

import io.github.hamster5295.potatowarfare.common.tags.ModTags;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Resolves seats and modded rideable blocks that can carry a player. */
public final class SeatLikeResolver {
  private SeatLikeResolver() {}

  public static boolean isSeatLike(final Level level, final BlockPos pos) {
    if (level.getBlockState(pos).is(ModTags.SEAT_LIKE)) {
      return true;
    }
    return findSeatedPlayer(level, pos) != null;
  }

  @Nullable
  public static Player findSeatedPlayer(final Level level, final BlockPos pos) {
    for (final Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos))) {
      if (!entity.isVehicle()) {
        continue;
      }
      final Player passenger = findPlayerPassenger(entity);
      if (passenger != null) {
        return passenger;
      }
    }
    return null;
  }

  @Nullable
  private static Player findPlayerPassenger(final Entity vehicle) {
    final List<Entity> passengers = vehicle.getPassengers();
    for (final Entity passenger : passengers) {
      if (passenger instanceof Player player && player.isAlive() && !player.isSpectator()) {
        return player;
      }
      final Player nested = findPlayerPassenger(passenger);
      if (nested != null) {
        return nested;
      }
    }
    return null;
  }
}
