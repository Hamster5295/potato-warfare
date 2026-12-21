package org.hamster5295.waxprotection.compat.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import java.util.List;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;
import org.hamster5295.waxprotection.machine.CapacityDisplay;

/** Create display-link source showing steamer capacity as a colored progress bar and value. */
public final class SteamerDisplaySource extends DisplaySource {
  private static final int MIN_BAR_WIDTH = 4;

  @Override
  public List<MutableComponent> provideText(
      final DisplayLinkContext context, final DisplayTargetStats stats) {
    final BlockEntity sourceBlockEntity = context.getSourceBlockEntity();
    if (!(sourceBlockEntity instanceof HoneycombSteamerBlockEntity steamer)) {
      return EMPTY;
    }

    final HoneycombSteamerBlockEntity controller = steamer.resolveController();
    if (controller == null) {
      return EMPTY;
    }

    final int current = controller.getCapacity();
    final int limit = controller.getCapacityLimit();
    final int numericLength =
        Integer.toString(current).length() + 3 + Integer.toString(limit).length();
    // Brackets, one separating space and the numeric value must fit the target's column count.
    final int availableForBar = stats.maxColumns() - numericLength - 3;
    final int barWidth =
        availableForBar >= MIN_BAR_WIDTH
            ? Math.min(CapacityDisplay.DISPLAY_LINK_MAX_BAR_WIDTH, availableForBar)
            : 0;
    return List.of(CapacityDisplay.line(current, limit, barWidth));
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
