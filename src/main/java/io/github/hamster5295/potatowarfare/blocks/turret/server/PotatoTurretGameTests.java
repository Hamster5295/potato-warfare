package io.github.hamster5295.potatowarfare.blocks.turret.server;

import com.mojang.authlib.GameProfile;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Server-side smoke tests for turret firing and manual control. */
@GameTestHolder(PotatoWarfareMod.MODID)
@PrefixGameTestTemplate(false)
public final class PotatoTurretGameTests {
  private static final String TEMPLATE = "platform";

  private PotatoTurretGameTests() {}

  @GameTest(template = TEMPLATE, timeoutTicks = 80)
  public static void turretConsumesAmmoAndFires(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(2, 1, 2);
    helper.setBlock(pos, PotatoTurretContent.BLOCK.get());
    final PotatoTurretBlockEntity turret = helper.getBlockEntity(pos);
    turret.initializeAimFromBlockState(helper.getBlockState(pos));

    // GameTest structures do not assemble a Create kinetic network, so provide a stable source.
    turret.updateSpeed = false;
    turret.source = helper.absolutePos(pos);
    turret.network = 1L;
    turret.setSpeed(64.0F);

    final ItemStack remainder =
        turret
            .getInventory()
            .insertItem(PotatoTurretInventory.AMMO_SLOT, new ItemStack(Items.POTATO, 1), false);
    helper.assertTrue(remainder.isEmpty(), "Turret should accept vanilla potato ammo");
    helper.assertTrue(turret.getInventory().hasAmmo(), "Turret should hold the loaded ammo");

    helper.setBlock(new BlockPos(3, 1, 2), Blocks.REDSTONE_BLOCK);
    helper.succeedWhen(
        () -> {
          helper.assertFalse(
              turret.getInventory().hasAmmo(),
              "Turret should consume ammo when powered and spinning");
        });
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void turretManualControlToggles(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(2, 1, 2);
    helper.setBlock(pos, PotatoTurretContent.BLOCK.get());
    final PotatoTurretBlockEntity turret = helper.getBlockEntity(pos);
    final ServerLevel level = helper.getLevel();
    final FakePlayer player =
        FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "turret-game-test-player"));
    final Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
    player.moveTo(center.x, center.y, center.z, 0.0F, 0.0F);
    final PotatoTurretControlState control = new PotatoTurretControlState(turret);

    control.handleUse(player);
    helper.assertValueEqual(control.getPlayerId(), player.getUUID(), "control started");
    control.handleUse(player);
    helper.assertTrue(control.getPlayerId() == null, "control stopped");
    helper.succeed();
  }
}
