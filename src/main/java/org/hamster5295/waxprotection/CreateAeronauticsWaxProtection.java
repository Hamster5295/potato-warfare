package org.hamster5295.waxprotection;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.api.WaxProtectionApi;
import org.hamster5295.waxprotection.block.HoneycombSteamerBlock;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;
import org.hamster5295.waxprotection.compat.CompatLoader;
import org.hamster5295.waxprotection.compat.sable.SableTargetResolver;
import org.hamster5295.waxprotection.config.WaxProtectionConfig;
import org.hamster5295.waxprotection.core.protection.ProtectionService;
import org.hamster5295.waxprotection.event.ExplosionProtectionHandler;
import org.hamster5295.waxprotection.menu.HoneycombSteamerMenu;
import org.slf4j.Logger;

@Mod(CreateAeronauticsWaxProtection.MODID)
public class CreateAeronauticsWaxProtection {
  public static final String MODID = "create_aeronautics_wax_protection";
  public static final Logger LOGGER = LogUtils.getLogger();

  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
  public static final DeferredRegister<MenuType<?>> MENUS =
      DeferredRegister.create(Registries.MENU, MODID);

  public static final DeferredBlock<HoneycombSteamerBlock> HONEYCOMB_STEAMER =
      BLOCKS.register(
          "honeycomb_steamer",
          () -> new HoneycombSteamerBlock(HoneycombSteamerBlock.createProperties()));

  public static final DeferredItem<BlockItem> HONEYCOMB_STEAMER_ITEM =
      ITEMS.registerSimpleBlockItem("honeycomb_steamer", HONEYCOMB_STEAMER);

  public static final DeferredHolder<
          BlockEntityType<?>, BlockEntityType<HoneycombSteamerBlockEntity>>
      HONEYCOMB_STEAMER_BE =
          BLOCK_ENTITIES.register(
              "honeycomb_steamer",
              () ->
                  BlockEntityType.Builder.of(
                          HoneycombSteamerBlockEntity::new, HONEYCOMB_STEAMER.get())
                      .build(null));

  public static final DeferredHolder<MenuType<?>, MenuType<HoneycombSteamerMenu>>
      HONEYCOMB_STEAMER_MENU =
          MENUS.register(
              "honeycomb_steamer",
              () ->
                  IMenuTypeExtension.create(
                      (containerId, inventory, data) ->
                          new HoneycombSteamerMenu(containerId, inventory, data.readBlockPos())));

  public CreateAeronauticsWaxProtection(
      final IEventBus modEventBus, final ModContainer modContainer) {
    WaxProtectionConfig.register(modContainer);
    final ProtectionService protectionService =
        new ProtectionService(
            SableTargetResolver.INSTANCE, WaxProtectionConfig::protectionCostPerBlock);
    WaxProtectionApi.install(protectionService);
    final ExplosionProtectionHandler explosionHandler =
        new ExplosionProtectionHandler(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, explosionHandler::onExplosionDetonate);
    CompatLoader.registerOptional(modEventBus, modContainer, protectionService);

    BLOCKS.register(modEventBus);
    ITEMS.register(modEventBus);
    BLOCK_ENTITIES.register(modEventBus);
    MENUS.register(modEventBus);
    ModParticles.PARTICLES.register(modEventBus);

    modEventBus.addListener(CreateAeronauticsWaxProtection::registerCapabilities);
    modEventBus.addListener(CreateAeronauticsWaxProtection::addCreative);
  }

  private static void registerCapabilities(final RegisterCapabilitiesEvent event) {
    // Exposes the input and fuel slots to hoppers, Create funnels, mechanical arms, etc.
    event.registerBlockEntity(
        Capabilities.ItemHandler.BLOCK,
        HONEYCOMB_STEAMER_BE.get(),
        (steamer, side) -> steamer.getInventory());
  }

  private static void addCreative(final BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
      event.accept(HONEYCOMB_STEAMER_ITEM);
    }
  }
}
