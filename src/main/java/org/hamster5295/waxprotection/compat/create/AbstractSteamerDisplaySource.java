package org.hamster5295.waxprotection.compat.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;

/** Shared source lookup and refresh policy for steamer display-link sources. */
abstract class AbstractSteamerDisplaySource extends DisplaySource {
  @Nullable
  protected final HoneycombSteamerBlockEntity controller(final DisplayLinkContext context) {
    final BlockEntity sourceBlockEntity = context.getSourceBlockEntity();
    if (!(sourceBlockEntity instanceof HoneycombSteamerBlockEntity steamer)) {
      return null;
    }
    return steamer.resolveController();
  }

  @Override
  public int getPassiveRefreshTicks() {
    // Refreshes are triggered explicitly when the steamer state changes.
    return Integer.MAX_VALUE;
  }

  @Override
  public boolean shouldPassiveReset() {
    return false;
  }
}
