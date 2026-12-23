package org.hamster5295.waxprotection.integration.aeronautics;

import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.resources.ResourceLocation;

/** Places mod content into Create: Aeronautics' creative-tab section. */
public final class AeronauticsCreativeTabIntegration {
  private AeronauticsCreativeTabIntegration() {}

  public static void addCreativeTabItem(final ResourceLocation itemId) {
    Aeronautics.getRegistrate().addExtraItem(itemId);
  }

  public static void addCreativeTabItems(final ResourceLocation... itemIds) {
    for (final ResourceLocation itemId : itemIds) {
      addCreativeTabItem(itemId);
    }
  }
}
