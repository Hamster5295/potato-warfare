package io.github.hamster5295.potatowarfare.api;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A block or block entity that can provide an aiming direction to a bound Potato Turret.
 *
 * <p>The returned vector is a world-space direction. Return {@code null} when this source currently
 * has no usable direction, for example an empty seat.
 */
public interface AimDirectionProvider {
  @Nullable
  Vec3 getAimDirection(Level level, BlockPos pos);
}
