package io.github.hamster5295.potatowarfare.integration.create.seat;

import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.common.seat.SeatLikeResolver;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Adapts seats and seat-like blocks to the generic aim direction provider contract. */
public final class CreateSeatAimDirectionProvider implements AimDirectionProvider {
  public static final CreateSeatAimDirectionProvider INSTANCE =
      new CreateSeatAimDirectionProvider();

  private CreateSeatAimDirectionProvider() {}

  public static boolean isSeat(final Level level, final BlockPos pos) {
    return SeatLikeResolver.isSeatLike(level, pos);
  }

  @Nullable
  public static Player findSeatedPlayer(final Level level, final BlockPos pos) {
    return SeatLikeResolver.findSeatedPlayer(level, pos);
  }

  @Override
  @Nullable
  public Vec3 getAimDirection(final Level level, final BlockPos pos) {
    final Player player = findSeatedPlayer(level, pos);
    return player != null ? player.getLookAngle() : null;
  }
}
