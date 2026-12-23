package io.github.hamster5295.farmingwarfare.integration.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Shared source lookup and refresh policy for steamer display-link sources. */
abstract class AbstractSteamerDisplaySource extends DisplaySource {
  @Nullable
  protected final SteamerBlockEntity controller(final DisplayLinkContext context) {
    final BlockEntity sourceBlockEntity = context.getSourceBlockEntity();
    if (!(sourceBlockEntity instanceof SteamerBlockEntity steamer)) {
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
