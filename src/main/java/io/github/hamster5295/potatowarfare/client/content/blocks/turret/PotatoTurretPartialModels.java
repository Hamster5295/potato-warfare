package io.github.hamster5295.potatowarfare.client.content.blocks.turret;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;

/** Client-only partial models used by the Potato Turret renderer. */
public final class PotatoTurretPartialModels {
  public static final PartialModel COG =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "block/potato_turret/cog"));
  public static final PartialModel CANNON =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              PotatoWarfareMod.MODID, "block/potato_turret/cannon"));
  public static final PartialModel CANNON_BARREL =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              "aeronautics", "block/mounted_potato_cannon/partials/barrel"));
  public static final PartialModel CANNON_BELLOW =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              "aeronautics", "block/mounted_potato_cannon/partials/bellow"));
  public static final PartialModel CANNON_COG =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              "aeronautics", "block/mounted_potato_cannon/partials/cog"));
  public static final PartialModel SHAFT =
      PartialModel.of(
          ResourceLocation.fromNamespaceAndPath(
              PotatoWarfareMod.MODID, "block/potato_turret/shaft"));

  private PotatoTurretPartialModels() {}

  public static void init() {
    // Triggers static initialization before the client resource reload finishes.
  }
}
