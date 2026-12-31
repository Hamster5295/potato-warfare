package io.github.hamster5295.potatowarfare.datagen;

import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeContent;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerContent;
import io.github.hamster5295.potatowarfare.blocks.turret.server.PotatoTurretContent;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

/** Generates self-drop loot tables for all mod blocks. */
final class ModBlockLootProvider extends BlockLootSubProvider {
  ModBlockLootProvider(final HolderLookup.Provider registries) {
    super(Set.of(), FeatureFlags.DEFAULT_FLAGS, registries);
  }

  @Override
  protected void generate() {
    this.dropSelf(SteamerContent.BLOCK.get());
    this.dropSelf(PotatoTurretContent.BLOCK.get());
    this.dropSelf(ScopeContent.BLOCK.get());
  }

  @Override
  protected Iterable<Block> getKnownBlocks() {
    return List.of(
        SteamerContent.BLOCK.get(), PotatoTurretContent.BLOCK.get(), ScopeContent.BLOCK.get());
  }
}
