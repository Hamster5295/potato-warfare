package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.api.PotatoWarfareCapabilities;
import io.github.hamster5295.potatowarfare.integration.create.seat.CreateSeatAimDirectionProvider;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Discovers aim direction sources through the capability API and built-in seat adapter. */
public final class AimDirectionResolver {
  private AimDirectionResolver() {}

  @Nullable
  public static AimDirectionProvider findProvider(final Level level, final BlockPos pos) {
    final AimDirectionProvider capability =
        level.getCapability(PotatoWarfareCapabilities.AIM_DIRECTION, pos, null);
    if (capability != null) {
      return capability;
    }
    if (CreateSeatAimDirectionProvider.isSeat(level, pos)) {
      return CreateSeatAimDirectionProvider.INSTANCE;
    }
    return null;
  }

  public static boolean isBindable(final Level level, final BlockPos pos) {
    return findProvider(level, pos) != null;
  }
}
