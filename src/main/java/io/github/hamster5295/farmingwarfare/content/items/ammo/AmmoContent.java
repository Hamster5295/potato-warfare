package io.github.hamster5295.farmingwarfare.content.items.ammo;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration entry point for concrete ammo items. */
public final class AmmoContent {
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(FarmingWarfareMod.MODID);

  public static final DeferredItem<Item> BOOSTED_CARROT =
      ITEMS.register(
          "boosted_carrot",
          () ->
              new ExplosiveFoodItem(
                  new Item.Properties()
                      .stacksTo(16)
                      .food(
                          new FoodProperties.Builder()
                              .nutrition(4)
                              .saturationModifier(0.5F)
                              .build())
                      .component(
                          AmmoComponents.AMMO_BEHAVIOR.get(),
                          new AmmoBehavior(1, 1, true, 64.0, 0.18F)),
                  1.0F));

  public static final DeferredItem<Item> EMBER_POTATO =
      ITEMS.register(
          "ember_potato",
          () ->
              new ExplosiveFoodItem(
                  new Item.Properties()
                      .stacksTo(16)
                      .food(
                          new FoodProperties.Builder()
                              .nutrition(2)
                              .saturationModifier(0.5F)
                              .build()),
                  3.0F));

  private AmmoContent() {}

  public static void register(final IEventBus modEventBus) {
    ITEMS.register(modEventBus);
  }
}
