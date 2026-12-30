package io.github.hamster5295.potatowarfare.common.tags;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
  /** Items the honeycomb steamer accepts in its input slot. Defaults to vanilla honeycomb. */
  public static final TagKey<Item> SMELTABLE_WAX =
      ItemTags.create(
          ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "smeltable_wax"));

  /** Vanilla seeds and NeoForge common seeds that can be fired as seed ammo. */
  public static final TagKey<Item> SEED_AMMO =
      ItemTags.create(ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "seed_ammo"));

  /** Custom ammo whose projectiles keep their current chunk loaded while in flight. */
  public static final TagKey<Item> LONG_RANGE_AMMO =
      ItemTags.create(
          ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "long_range_ammo"));

  /** Blocks that can carry a player and be bound to a Spyglass Scope. */
  public static final TagKey<Block> SEAT_LIKE =
      BlockTags.create(ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "seat_like"));

  private ModTags() {}
}
