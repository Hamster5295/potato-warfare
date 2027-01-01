package io.github.hamster5295.potatowarfare.blocks.turret.server;

import com.mojang.authlib.GameProfile;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import io.github.hamster5295.potatowarfare.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import io.github.hamster5295.potatowarfare.integration.sable.SableGameTestSupport;
import io.github.hamster5295.potatowarfare.seat.SeatAimDirectionProvider;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3d;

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

  @GameTest(template = TEMPLATE, timeoutTicks = 60)
  public static void seatBoundLookDirectionHandlesRotatedSubLevel(final GameTestHelper helper) {
    final ServerLevel level = helper.getLevel();
    final double yawRadians = Math.PI / 2.0;
    final ServerSubLevel subLevel =
        SableGameTestSupport.spawnRotatedSubLevel(
            level, Blocks.STONE.defaultBlockState(), yawRadians);
    final BlockPos seatPos = subLevel.getPlot().getCenterBlock();
    final SableGameTestSupport.SeatedPlayer seated =
        SableGameTestSupport.seatFakePlayer(
            level, "sable-aim-game-test-player", seatPos, 0.0F, 0.0F);
    final FakePlayer player = seated.player();

    helper.assertTrue(
        Sable.HELPER.getContaining(seated.seatEntity()) == subLevel,
        "Seat entity should belong to the spawned sub-level");

    final Vec3 worldLook = SableBodyPose.entityLookWorld(player);
    final Vector3d expected =
        subLevel.logicalPose().orientation().transform(new Vector3d(0.0, 0.0, 1.0), new Vector3d());
    helper.assertTrue(
        Math.abs(expected.x - 1.0) < 1.0E-6,
        "Test setup should rotate local south into world east: " + expected);
    helper.assertTrue(
        worldLook.distanceToSqr(expected.x, expected.y, expected.z) < 1.0E-6,
        "Seated look direction must include the sub-level rotation: worldLook="
            + worldLook
            + " expected="
            + expected
            + " orientation="
            + subLevel.logicalPose().orientation());

    final Vec3 seatLook = SeatAimDirectionProvider.INSTANCE.getAimDirection(level, seatPos);
    helper.assertTrue(seatLook != null, "Seat aim provider should resolve the seated player");
    helper.assertTrue(
        seatLook.distanceToSqr(worldLook) < 1.0E-6,
        "Seat aim provider must return the world-space look direction");

    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            subLevel.logicalPose(),
            AimOrientation.of(Direction.UP),
            AimLimits.fullRotationLimits(0.0F),
            seatLook,
            0.0F);
    helper.assertTrue(
        Math.abs(localAim.horizontal()) < 1.0E-3F,
        "Turret local yaw should match the player's local yaw after removing structure rotation");
    helper.assertTrue(
        Math.abs(localAim.vertical()) < 1.0E-3F,
        "Turret local pitch should match the player's local pitch");

    final BlockPos turretPos = seatPos.offset(2, 0, 0);
    level.setBlock(turretPos, PotatoTurretContent.BLOCK.get().defaultBlockState(), 3);
    final PotatoTurretBlockEntity turret =
        (PotatoTurretBlockEntity) level.getBlockEntity(turretPos);
    helper.assertTrue(turret != null, "Turret block entity should exist in the sub-level");
    helper.assertTrue(
        Sable.HELPER.getContaining(seated.seatEntity()) == subLevel
            && Sable.HELPER.getContaining(level, turret.getBlockPos()) == subLevel,
        "Seat and turret should belong to the spawned sub-level");

    turret.aimAtWorldDirection(level, seatLook);
    assertTurretAim(
        helper, turret, 0.0F, 0.0F, "Direct world aim should remove sub-level rotation");

    turret.aimAtWorldDirection(level, new Vec3(0.0, 0.0, -1.0));
    final PotatoTurretControlState control = new PotatoTurretControlState(turret);
    control.handleUse(player);
    helper.assertValueEqual(control.getPlayerId(), player.getUUID(), "manual control starts");
    assertTurretAim(
        helper,
        turret,
        0.0F,
        0.0F,
        "Manual control should use the seated player's world-space look direction");

    control.setPlayerId(null);
    level.setBlock(turretPos, Blocks.AIR.defaultBlockState(), 3);
    seated.discard();
    SableGameTestSupport.removeSubLevel(level, subLevel);
    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 60)
  public static void placedTurretFacingUsesSubLevelLocalDirection(final GameTestHelper helper) {
    final ServerLevel level = helper.getLevel();
    final ServerSubLevel subLevel =
        SableGameTestSupport.spawnRotatedSubLevel(
            level, Blocks.STONE.defaultBlockState(), Math.PI / 2.0);
    final BlockPos supportPos = subLevel.getPlot().getCenterBlock();
    final BlockPos placePos = supportPos.above();
    final FakePlayer player =
        FakePlayerFactory.get(
            level, new GameProfile(UUID.randomUUID(), "turret-placement-game-test-player"));
    player.moveTo(
        supportPos.getX() + 0.5, supportPos.getY() + 1.0, supportPos.getZ() + 0.5, 0.0F, 0.0F);
    final BlockPlaceContext context =
        new BlockPlaceContext(
            level,
            player,
            InteractionHand.MAIN_HAND,
            ItemStack.EMPTY,
            new BlockHitResult(Vec3.atCenterOf(placePos), Direction.UP, supportPos, false));
    final var placed = PotatoTurretContent.BLOCK.get().getStateForPlacement(context);
    helper.assertTrue(placed != null, "Turret should produce a placement state");
    helper.assertTrue(
        PotatoTurretBlock.getUp(placed) == Direction.UP,
        "Turret up direction should match the clicked face");
    final Direction front = PotatoTurretBlock.getFront(placed);
    helper.assertTrue(
        front == Direction.WEST,
        "Turret front should be local west for a world-south-facing player on a Y+90 sub-level: "
            + front);
    final Vec3 localFront = new Vec3(front.getStepX(), 0.0, front.getStepZ());
    final Vec3 worldFront = subLevel.logicalPose().transformNormal(localFront);
    helper.assertTrue(
        worldFront.dot(new Vec3(0.0, 0.0, 1.0)) > 0.999,
        "Turret world front should match the player's world look direction: " + worldFront);

    player.discard();
    SableGameTestSupport.removeSubLevel(level, subLevel);
    helper.succeed();
  }

  private static void assertTurretAim(
      final GameTestHelper helper,
      final PotatoTurretBlockEntity turret,
      final float expectedHorizontal,
      final float expectedVertical,
      final String message) {
    final var tag = turret.saveWithoutMetadata(helper.getLevel().registryAccess());
    final float horizontal = tag.getFloat("TargetedHorizontalRotation");
    final float vertical = tag.getFloat("TargetedVerticalRotation");
    helper.assertTrue(
        Math.abs(Mth.wrapDegrees(horizontal - expectedHorizontal)) < 1.0E-3F,
        message + " (horizontal=" + horizontal + ")");
    helper.assertTrue(
        Math.abs(Mth.wrapDegrees(vertical - expectedVertical)) < 1.0E-3F,
        message + " (vertical=" + vertical + ")");
  }
}
