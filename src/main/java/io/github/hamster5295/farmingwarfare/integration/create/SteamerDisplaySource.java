package io.github.hamster5295.farmingwarfare.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import io.github.hamster5295.farmingwarfare.common.display.CapacityDisplay;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerBlockEntity;
import java.util.List;
import net.minecraft.network.chat.MutableComponent;

/** Create display-link source showing steamer capacity as a colored progress bar and value. */
public final class SteamerDisplaySource extends AbstractSteamerDisplaySource {
  private static final int MIN_BAR_WIDTH = 4;

  @Override
  public List<MutableComponent> provideText(
      final DisplayLinkContext context, final DisplayTargetStats stats) {
    final SteamerBlockEntity controller = this.controller(context);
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
}
