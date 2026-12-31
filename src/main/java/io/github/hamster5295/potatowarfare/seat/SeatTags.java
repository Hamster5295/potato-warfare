package io.github.hamster5295.potatowarfare.seat;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Block tags used by the seat-like abstraction. */
public final class SeatTags {
  /** Blocks that can carry a player and be bound to a Spyglass Scope. */
  public static final TagKey<Block> SEAT_LIKE =
      BlockTags.create(ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "seat_like"));

  private SeatTags() {}
}
