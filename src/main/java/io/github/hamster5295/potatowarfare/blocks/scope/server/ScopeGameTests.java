package io.github.hamster5295.potatowarfare.blocks.scope.server;

import com.mojang.authlib.GameProfile;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.integration.sable.SableGameTestSupport;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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

  @GameTest(template = TEMPLATE, timeoutTicks = 60)
  public static void scopeControlUsesRotatedSubLevelLook(final GameTestHelper helper) {
    final ServerLevel level = helper.getLevel();
    final ServerSubLevel subLevel =
        SableGameTestSupport.spawnRotatedSubLevel(
            level, Blocks.STONE.defaultBlockState(), Math.PI / 2.0);
    final BlockPos seatPos = subLevel.getPlot().getCenterBlock();
    final BlockPos scopePos = seatPos.offset(2, 0, 0);
    level.setBlock(scopePos, ScopeContent.BLOCK.get().defaultBlockState(), 3);
    final ScopeBlockEntity scope = (ScopeBlockEntity) level.getBlockEntity(scopePos);
    helper.assertTrue(scope != null, "Scope block entity should exist in the sub-level");

    final SableGameTestSupport.SeatedPlayer seated =
        SableGameTestSupport.seatFakePlayer(
            level, "scope-sable-game-test-player", seatPos, 0.0F, 12.0F);
    scope.toggleControl(seated.player());
    helper.assertTrue(
        scope.isControlledBy(seated.player().getUUID()), "Scope should be controlled");

    final float horizontal = scope.getTargetedHorizontal();
    final float vertical = scope.getTargetedVertical();
    helper.assertTrue(
        Math.abs(Mth.wrapDegrees(horizontal)) < 1.0E-3F,
        "Scope control should remove the sub-level rotation from the seat look (horizontal="
            + horizontal
            + ")");
    helper.assertTrue(
        Math.abs(Mth.wrapDegrees(vertical - 12.0F)) < 1.0E-3F,
        "Scope control should preserve the player's local pitch (vertical=" + vertical + ")");

    scope.stopControlling(level, false);
    level.setBlock(scopePos, Blocks.AIR.defaultBlockState(), 3);
    seated.discard();
    SableGameTestSupport.removeSubLevel(level, subLevel);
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
