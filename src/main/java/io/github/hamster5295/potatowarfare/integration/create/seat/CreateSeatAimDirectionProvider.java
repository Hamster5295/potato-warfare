package io.github.hamster5295.potatowarfare.integration.create.seat;

import com.simibubi.create.AllTags;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Adapts Create seats to the generic aim direction provider contract. */
public final class CreateSeatAimDirectionProvider implements AimDirectionProvider {
  public static final CreateSeatAimDirectionProvider INSTANCE =
      new CreateSeatAimDirectionProvider();

  private CreateSeatAimDirectionProvider() {}

  public static boolean isSeat(final Level level, final BlockPos pos) {
    return level.getBlockState(pos).is(AllTags.AllBlockTags.SEATS.tag);
  }

  @Nullable
  public static ServerPlayer findSeatedPlayer(final Level level, final BlockPos pos) {
    if (!isSeat(level, pos)) {
      return null;
    }
    for (final SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(pos))) {
      for (final Entity passenger : seat.getPassengers()) {
        if (passenger instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()) {
          return player;
        }
      }
    }
    return null;
  }

  @Override
  @Nullable
  public Vec3 getAimDirection(final Level level, final BlockPos pos) {
    final ServerPlayer player = findSeatedPlayer(level, pos);
    return player != null ? player.getLookAngle() : null;
  }
}
