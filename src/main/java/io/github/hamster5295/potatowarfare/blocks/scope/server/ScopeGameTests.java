package io.github.hamster5295.potatowarfare.blocks.scope.server;

import com.mojang.authlib.GameProfile;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Server-side smoke tests for scope control sessions and redstone edges. */
@GameTestHolder(PotatoWarfareMod.MODID)
@PrefixGameTestTemplate(false)
public final class ScopeGameTests {
  private static final String TEMPLATE = "platform";

  private ScopeGameTests() {}

  @GameTest(template = TEMPLATE, timeoutTicks = 60)
  public static void scopeControlStartsAndStops(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(2, 1, 2);
    helper.setBlock(pos, ScopeContent.BLOCK.get());
    final ScopeBlockEntity scope = helper.getBlockEntity(pos);
    final FakePlayer player = createTestPlayer(helper);

    scope.toggleControl(player);
    helper.assertTrue(scope.isControlledBy(player.getUUID()), "Scope should be controlled");
    helper.assertTrue(ScopeControlManager.isControlling(player), "Manager should track control");

    scope.toggleControl(player);
    helper.assertFalse(scope.isControlledBy(player.getUUID()), "Scope should release control");
    helper.assertFalse(ScopeControlManager.isControlling(player), "Manager should clear control");
    player.discard();
    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 60)
  public static void scopeShiftExitsControl(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(2, 1, 2);
    helper.setBlock(pos, ScopeContent.BLOCK.get());
    final ScopeBlockEntity scope = helper.getBlockEntity(pos);
    final FakePlayer player = createTestPlayer(helper);

    scope.toggleControl(player);
    helper.assertTrue(scope.isControlledBy(player.getUUID()), "Scope should be controlled");
    player.setShiftKeyDown(true);
    helper.runAfterDelay(
        2,
        () -> {
          helper.assertFalse(scope.isControlledBy(player.getUUID()), "Shift should exit scope");
          helper.assertFalse(
              ScopeControlManager.isControlling(player), "Manager should clear on shift exit");
          player.setShiftKeyDown(false);
          ScopeSneakGuard.clear(player);
          player.discard();
          helper.succeed();
        });
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void scopeRedstoneEdgeIsRisingOnly(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(2, 1, 2);
    final BlockPos powerPos = new BlockPos(3, 1, 2);
    helper.setBlock(pos, ScopeContent.BLOCK.get());
    final ScopeBlockEntity scope = helper.getBlockEntity(pos);
    final ScopeActivationRules rules = new ScopeActivationRules(scope);

    helper.setBlock(powerPos, Blocks.REDSTONE_BLOCK);
    helper.assertFalse(rules.tickRedstone(helper.getLevel()), "First tick only initializes state");
    helper.assertFalse(rules.tickRedstone(helper.getLevel()), "Steady power is not a rising edge");

    helper.setBlock(powerPos, Blocks.AIR);
    helper.assertFalse(rules.tickRedstone(helper.getLevel()), "Falling edge is not a rising edge");

    helper.setBlock(powerPos, Blocks.REDSTONE_BLOCK);
    helper.assertTrue(rules.tickRedstone(helper.getLevel()), "Unpowered to powered is rising edge");
    helper.assertFalse(rules.tickRedstone(helper.getLevel()), "Rising edge fires once");
    helper.succeed();
  }

  private static FakePlayer createTestPlayer(final GameTestHelper helper) {
    final ServerLevel level = helper.getLevel();
    final FakePlayer player =
        FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "scope-game-test-player"));
    final Vec3 center = helper.absoluteVec(new Vec3(2.5, 1.5, 2.5));
    player.moveTo(center.x, center.y, center.z, 0.0F, 0.0F);
    return player;
  }
}
