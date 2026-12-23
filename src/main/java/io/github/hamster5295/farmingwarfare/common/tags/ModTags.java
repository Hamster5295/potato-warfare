package io.github.hamster5295.farmingwarfare.common.tags;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
  /** Items the honeycomb steamer accepts in its input slot. Defaults to vanilla honeycomb. */
  public static final TagKey<Item> SMELTABLE_WAX =
      ItemTags.create(
          ResourceLocation.fromNamespaceAndPath(FarmingWarfareMod.MODID, "smeltable_wax"));

  /** Vanilla seeds and NeoForge common seeds that can be fired as seed ammo. */
  public static final TagKey<Item> SEED_AMMO =
      ItemTags.create(ResourceLocation.fromNamespaceAndPath(FarmingWarfareMod.MODID, "seed_ammo"));

  private ModTags() {}
}
