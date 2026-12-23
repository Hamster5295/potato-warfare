package org.hamster5295.waxprotection.common.tags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;

public final class ModTags {
  /** Items the honeycomb steamer accepts in its input slot. Defaults to vanilla honeycomb. */
  public static final TagKey<Item> SMELTABLE_WAX =
      ItemTags.create(
          ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "smeltable_wax"));

  /** Vanilla seeds and NeoForge common seeds that can be fired as seed ammo. */
  public static final TagKey<Item> SEED_AMMO =
      ItemTags.create(ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "seed_ammo"));

  private ModTags() {}
}
