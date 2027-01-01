package io.github.hamster5295.potatowarfare.datagen;

import io.github.hamster5295.potatowarfare.blocks.steamer.SteamerTags;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoContent;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoTags;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Generates item tags used by ammo and steamer recipes. */
final class ModItemTagsProvider extends ItemTagsProvider {
  private static final TagKey<Item> COMMON_SEEDS =
      TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "seeds"));

  ModItemTagsProvider(
      final PackOutput output,
      final CompletableFuture<HolderLookup.Provider> lookupProvider,
      final CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
      @Nullable final ExistingFileHelper existingFileHelper) {
    super(output, lookupProvider, blockTags, PotatoWarfareMod.MODID, existingFileHelper);
  }

  @Override
  protected void addTags(final HolderLookup.Provider provider) {
    this.tag(AmmoTags.LONG_RANGE_AMMO)
        .add(
            AmmoContent.BOOSTED_CARROT.get(),
            AmmoContent.EMBER_POTATO.get(),
            AmmoContent.HOT_ROLL.get(),
            AmmoContent.SOLID_GOLD_CARROT.get());
    final var seedAmmo = this.tag(AmmoTags.SEED_AMMO);
    seedAmmo.addOptionalTag(COMMON_SEEDS.location());
    seedAmmo.add(
        Items.WHEAT_SEEDS,
        Items.BEETROOT_SEEDS,
        Items.MELON_SEEDS,
        Items.PUMPKIN_SEEDS,
        Items.TORCHFLOWER_SEEDS,
        Items.PITCHER_POD);
    this.tag(SteamerTags.SMELTABLE_WAX).add(Items.HONEYCOMB);
  }
}
