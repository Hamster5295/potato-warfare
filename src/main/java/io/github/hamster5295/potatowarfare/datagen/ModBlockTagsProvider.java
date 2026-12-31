package io.github.hamster5295.potatowarfare.datagen;

import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerContent;
import io.github.hamster5295.potatowarfare.blocks.turret.server.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.seat.SeatTags;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Generates block tags owned by the mod and its required vanilla tags. */
final class ModBlockTagsProvider extends BlockTagsProvider {
  private static final TagKey<Block> CREATE_SEATS =
      TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("create", "seats"));

  ModBlockTagsProvider(
      final PackOutput output,
      final CompletableFuture<HolderLookup.Provider> lookupProvider,
      @Nullable final ExistingFileHelper existingFileHelper) {
    super(output, lookupProvider, PotatoWarfareMod.MODID, existingFileHelper);
  }

  @Override
  protected void addTags(final HolderLookup.Provider provider) {
    this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .add(SteamerContent.BLOCK.get(), PotatoTurretContent.BLOCK.get());
    this.tag(SeatTags.SEAT_LIKE).addOptionalTag(CREATE_SEATS.location());
  }
}
