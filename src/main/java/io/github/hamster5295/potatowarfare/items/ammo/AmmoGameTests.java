package io.github.hamster5295.potatowarfare.items.ammo;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for custom ammo projectile types. */
@GameTestHolder(PotatoWarfareMod.MODID)
@PrefixGameTestTemplate(false)
public final class AmmoGameTests {
  private static final String TEMPLATE = "platform";

  private AmmoGameTests() {}

  @GameTest(template = TEMPLATE, timeoutTicks = 20)
  public static void solidGoldCarrotProjectileTypeMatchesStats(final GameTestHelper helper) {
    final ResourceKey<PotatoCannonProjectileType> key =
        ResourceKey.create(
            CreateRegistries.POTATO_PROJECTILE_TYPE,
            ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "solid_gold_carrot"));
    final PotatoCannonProjectileType type =
        helper
            .getLevel()
            .registryAccess()
            .registryOrThrow(CreateRegistries.POTATO_PROJECTILE_TYPE)
            .getHolder(key)
            .map(Holder.Reference::value)
            .orElse(null);
    helper.assertTrue(type != null, "Solid gold carrot projectile type should be registered");
    helper.assertTrue(type.damage() == 40, "Solid gold carrot damage should be 40");
    helper.assertTrue(type.reloadTicks() == 30, "Solid gold carrot reload should be 30 ticks");
    helper.assertTrue(
        Math.abs(type.velocityMultiplier() - 4.0F) < 1.0E-6F,
        "Solid gold carrot velocity multiplier should be 4");
    helper.assertTrue(
        Math.abs(type.gravityMultiplier()) < 1.0E-6F,
        "Solid gold carrot gravity multiplier should be 0");
    helper.assertTrue(Math.abs(type.drag() - 1.0F) < 1.0E-6F, "Solid gold carrot drag should be 1");
    helper.succeed();
  }
}
