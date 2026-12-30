package io.github.hamster5295.potatowarfare.common.creative;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeContent;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoContent;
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
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PotatoWarfareMod.MODID);

  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
      TABS.register(
          "main",
          () ->
              CreativeModeTab.builder()
                  .title(Component.translatable("itemGroup.create_aeronautics_potato_warfare"))
                  .icon(() -> new ItemStack(AmmoContent.EMBER_POTATO.get()))
                  .displayItems(
                      (parameters, output) -> {
                        output.accept(SteamerContent.ITEM.get());
                        output.accept(PotatoTurretContent.ITEM.get());
                        output.accept(ScopeContent.ITEM.get());
                        output.accept(AmmoContent.BOOSTED_CARROT.get());
                        output.accept(AmmoContent.EMBER_POTATO.get());
                        output.accept(AmmoContent.HOT_ROLL.get());
                      })
                  .build());

  private ModCreativeTabs() {}

  public static void register(final IEventBus modEventBus) {
    TABS.register(modEventBus);
  }
}
