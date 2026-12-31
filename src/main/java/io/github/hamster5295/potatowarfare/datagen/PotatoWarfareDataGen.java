package io.github.hamster5295.potatowarfare.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/** Registers the mod's server and client data providers. */
public final class PotatoWarfareDataGen {
  private PotatoWarfareDataGen() {}

  public static void gatherData(final GatherDataEvent event) {
    final DataGenerator generator = event.getGenerator();
    final PackOutput output = generator.getPackOutput();
    final CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
    final ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

    generator.addProvider(
        event.includeServer(),
        new LootTableProvider(
            output,
            Set.of(),
            List.of(
                new LootTableProvider.SubProviderEntry(
                    ModBlockLootProvider::new, LootContextParamSets.BLOCK)),
            lookupProvider));
    generator.addProvider(event.includeServer(), new ModRecipeProvider(output));

    final ModBlockTagsProvider blockTags =
        new ModBlockTagsProvider(output, lookupProvider, existingFileHelper);
    generator.addProvider(event.includeServer(), blockTags);
    generator.addProvider(
        event.includeServer(),
        new ModItemTagsProvider(
            output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));

    generator.addProvider(event.includeClient(), new EnglishLanguageProvider(output));
    generator.addProvider(event.includeClient(), new ChineseLanguageProvider(output));
  }
}
