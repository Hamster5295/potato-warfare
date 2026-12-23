package io.github.hamster5295.farmingwarfare.common.creative;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Dedicated creative tab for this mod's blocks and ammo items. */
public final class ModCreativeTabs {
  private static final DeferredRegister<CreativeModeTab> TABS =
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FarmingWarfareMod.MODID);

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
      TABS.register(
          "main",
          () ->
              CreativeModeTab.builder()
                  .title(Component.translatable("itemGroup.create_aeronautics_farming_warfare"))
                  .icon(() -> new ItemStack(SteamerContent.ITEM.get()))
                  .displayItems(
                      (parameters, output) -> {
                        output.accept(SteamerContent.ITEM.get());
                        output.accept(AmmoContent.BOOSTED_CARROT.get());
                        output.accept(AmmoContent.EMBER_POTATO.get());
                      })
                  .build());

  private ModCreativeTabs() {}

  public static void register(final IEventBus modEventBus) {
    TABS.register(modEventBus);
  }
}
