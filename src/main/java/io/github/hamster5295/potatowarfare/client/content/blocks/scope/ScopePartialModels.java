package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;

/** Client-only partial model for the rotating spyglass. */
public final class ScopePartialModels {
  public static final PartialModel BASE =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              PotatoWarfareMod.MODID, "block/spyglass_scope/base"));
  public static final PartialModel SPYGLASS =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              PotatoWarfareMod.MODID, "block/spyglass_scope/spyglass"));

  private ScopePartialModels() {}

  public static void init() {
    // Triggers static initialization before the client resource reload finishes.
  }
}
