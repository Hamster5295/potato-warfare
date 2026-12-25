package io.github.hamster5295.potatowarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Resolves whether a seat block belongs to the main level or a Sable sub-level. */
public final class SableSeatSpace {
  private SableSeatSpace() {}

  @Nullable
  public static UUID containingSubLevelId(final Level level, final BlockPos pos) {
    final SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
    return subLevel != null ? subLevel.getUniqueId() : null;
  }

  public static boolean matches(
      final Level level, final BlockPos pos, @Nullable final UUID subLevelId) {
    final SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
    if (subLevelId == null) {
      return subLevel == null;
    }
    return subLevel != null && !subLevel.isRemoved() && subLevelId.equals(subLevel.getUniqueId());
  }
}
