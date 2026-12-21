package org.hamster5295.waxprotection.compat.create;

import java.util.List;
import net.minecraft.network.chat.Component;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;
import org.hamster5295.waxprotection.machine.CapacityDisplay;

/** Create goggle tooltip integration. */
public final class CreateGogglesCompat {
  private CreateGogglesCompat() {}

  public static boolean addCapacityTooltip(
      final List<Component> tooltip, final HoneycombSteamerBlockEntity steamer) {
    final HoneycombSteamerBlockEntity controller = steamer.resolveController();
    if (controller == null) {
      return false;
    }
    tooltip.add(
        CapacityDisplay.line(
            controller.getCapacity(),
            controller.getCapacityLimit(),
            CapacityDisplay.TOOLTIP_BAR_WIDTH));
    return true;
  }
}
