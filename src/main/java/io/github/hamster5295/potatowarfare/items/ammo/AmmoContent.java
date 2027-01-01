package io.github.hamster5295.potatowarfare.items.ammo;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration entry point for concrete ammo items. */
public final class AmmoContent {
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(PotatoWarfareMod.MODID);

  public static final DeferredItem<Item> BOOSTED_CARROT =
      ITEMS.register(
          "boosted_carrot",
          () ->
              new ExplosiveFoodItem(
                  new Item.Properties()
                      .stacksTo(64)
                      .food(
                          new FoodProperties.Builder()
                              .nutrition(4)
                              .saturationModifier(0.5F)
                              .build())
                      .component(
                          AmmoComponents.AMMO_BEHAVIOR.get(),
                          new AmmoBehavior(1, 1, true, 64.0, 0.72F, 0.2)),
                  4.0F));

  public static final DeferredItem<Item> EMBER_POTATO =
      ITEMS.register(
          "ember_potato",
          () ->
              new ExplosiveFoodItem(
                  new Item.Properties()
                      .stacksTo(64)
                      .food(
                          new FoodProperties.Builder()
                              .nutrition(2)
                              .saturationModifier(0.5F)
                              .build()),
                  6.0F));

  public static final DeferredItem<Item> HOT_ROLL =
      ITEMS.register(
          "hot_roll",
          () ->
              new ExplosiveFoodItem(
                  new Item.Properties()
                      .stacksTo(64)
                      .food(
                          new FoodProperties.Builder()
                              .nutrition(6)
                              .saturationModifier(0.8F)
                              .build()),
                  2.0F,
                  2,
                  0.5F,
                  true));

  public static final DeferredItem<Item> SOLID_GOLD_CARROT =
      ITEMS.register("solid_gold_carrot", () -> new Item(new Item.Properties().stacksTo(64)));

  private AmmoContent() {}

  public static void register(final IEventBus modEventBus) {
    ITEMS.register(modEventBus);
  }
}
