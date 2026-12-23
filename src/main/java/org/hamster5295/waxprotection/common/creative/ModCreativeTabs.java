package org.hamster5295.waxprotection.common.creative;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;
import org.hamster5295.waxprotection.content.blocks.steamer.SteamerContent;
import org.hamster5295.waxprotection.content.items.ammo.AmmoContent;

/** Dedicated creative tab for this mod's blocks and ammo items. */
public final class ModCreativeTabs {
  private static final DeferredRegister<CreativeModeTab> TABS =
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WaxProtectionMod.MODID);

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
      TABS.register(
          "main",
          () ->
              CreativeModeTab.builder()
                  .title(Component.translatable("itemGroup.create_aeronautics_wax_protection"))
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
