package io.github.hamster5295.farmingwarfare.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import io.github.hamster5295.farmingwarfare.common.display.CapacityDisplay;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerBlockEntity;
import java.util.List;
import net.minecraft.network.chat.MutableComponent;

/** Create display-link source showing only a bracketed capacity progress bar. */
public final class VolumeBarDisplaySource extends AbstractSteamerDisplaySource {
  @Override
  public List<MutableComponent> provideText(
      final DisplayLinkContext context, final DisplayTargetStats stats) {
    final SteamerBlockEntity controller = this.controller(context);
    if (controller == null) {
      return EMPTY;
    }

    final int innerWidth =
        Math.max(1, Math.min(CapacityDisplay.DISPLAY_LINK_MAX_BAR_WIDTH, stats.maxColumns() - 2));
    return List.of(
        CapacityDisplay.volumeBar(
            controller.getCapacity(), controller.getCapacityLimit(), innerWidth));
  }
}
