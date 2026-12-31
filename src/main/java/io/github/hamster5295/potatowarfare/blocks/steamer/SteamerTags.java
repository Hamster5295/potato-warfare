package io.github.hamster5295.potatowarfare.blocks.steamer;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Item tags accepted by the honeycomb steamer. */
public final class SteamerTags {
  /** Items the honeycomb steamer accepts in its input slot. Defaults to vanilla honeycomb. */
  public static final TagKey<Item> SMELTABLE_WAX =
      ItemTags.create(
          ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "smeltable_wax"));

  private SteamerTags() {}
}
