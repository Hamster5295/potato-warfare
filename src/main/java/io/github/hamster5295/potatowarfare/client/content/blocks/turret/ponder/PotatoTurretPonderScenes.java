package io.github.hamster5295.potatowarfare.client.content.blocks.turret.ponder;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretGeometry;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretOrientation;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoContent;
import java.util.Objects;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Ponder storyboards explaining the Potato Turret's gameplay. */
public final class PotatoTurretPonderScenes {
  private PotatoTurretPonderScenes() {}

  public static void basics(final SceneBuilder scene, final SceneBuildingUtil util) {
    final CreateSceneBuilder createScene = new CreateSceneBuilder(scene);
    scene.title("potato_turret_basics", "Potato Turret");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos sourceSupportPos = util.grid().at(0, 0, -1);
    final BlockPos sourceGearPos = util.grid().at(0, 1, -1);
    final BlockPos shaftStartPos = util.grid().at(0, 1, 0);
    final BlockPos shaftEndPos = util.grid().at(0, 1, 2);
    final BlockPos beltStartPos = util.grid().at(0, 1, 3);
    final BlockPos beltEndPos = util.grid().at(2, 1, 3);
    final BlockPos firstCogPos = util.grid().at(2, 1, 4);
    final BlockPos secondCogPos = util.grid().at(3, 1, 4);
    final BlockPos gearboxPos = util.grid().at(3, 1, 3);
    final BlockPos turretPos = util.grid().at(3, 2, 3);
    final BlockPos funnelPos = util.grid().at(2, 2, 3);
    final BlockPos leverPos = util.grid().at(4, 2, 3);

    final Selection sourceSupport = util.select().position(sourceSupportPos);
    final Selection sourceGear = util.select().position(sourceGearPos);
    final Selection shaft = util.select().fromTo(shaftStartPos, shaftEndPos);
    final Selection belt = util.select().fromTo(beltStartPos, beltEndPos);
    final Selection firstCog = util.select().position(firstCogPos);
    final Selection cogwheels = firstCog.add(util.select().position(secondCogPos));
    final Selection gearbox = util.select().position(gearboxPos);
    final Selection driveTrain =
        sourceSupport.add(sourceGear).add(shaft).add(belt).add(cogwheels).add(gearbox);
    final Selection platform = util.select().fromTo(0, 1, 2, 5, 1, 4).substract(driveTrain);
    final Selection turret = util.select().position(turretPos);
    final Selection funnel = util.select().position(funnelPos);
    final Selection lever = util.select().position(leverPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(driveTrain, Direction.UP);
    scene.idle(20);
    scene.world().showSection(turret, Direction.DOWN);
    scene.idle(20);

    createScene.world().setKineticSpeed(sourceGear.add(shaft).add(belt).add(firstCog), -32);
    createScene.world().setKineticSpeed(util.select().position(secondCogPos), 32);
    createScene.world().setKineticSpeed(gearbox, -32);
    createScene.world().setKineticSpeed(turret, 32);

    createScene.effects().rotationSpeedIndicator(sourceGearPos);
    scene
        .overlay()
        .showText(80)
        .text("Potato Turrets need rotational power to work")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(turretPos))
        .attachKeyFrame();
    scene.idle(90);

    final ItemStack ammo = new ItemStack(AmmoContent.HOT_ROLL.get());
    scene.world().showSection(funnel, Direction.DOWN);
    scene.idle(15);
    scene
        .overlay()
        .showText(145)
        .text("Feed ammo into the turret with an andesite funnel and belt")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(funnelPos))
        .attachKeyFrame();
    scene.idle(10);
    for (int i = 0; i < 3; i++) {
      createScene.world().createItemOnBelt(beltStartPos, Direction.WEST, ammo);
      scene.idle(31);
      createScene.world().removeItemsFromBelt(beltEndPos);
      createScene.world().flapFunnel(funnelPos, false);
      scene.idle(5);
    }
    scene.idle(20);

    scene.world().showSection(lever, Direction.DOWN);
    scene.idle(15);
    scene
        .overlay()
        .showControls(util.vector().blockSurface(leverPos, Direction.UP), Pointing.DOWN, 30)
        .rightClick();
    scene.idle(5);
    scene.effects().indicateRedstone(leverPos);
    scene.world().toggleRedstonePower(lever);
    scene
        .overlay()
        .showText(90)
        .text("Apply a redstone signal and the turret fires automatically")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(leverPos))
        .attachKeyFrame();
    scene.idle(10);

    final PotatoTurretOrientation orientation = PotatoTurretOrientation.of(Direction.UP);
    final float initialYaw = 180.0F;
    final Vec3 muzzle =
        util.vector()
            .centerOf(turretPos)
            .add(orientation.localToWorld(PotatoTurretGeometry.mountOffsetFromCenter()))
            .add(orientation.localToWorld(PotatoTurretGeometry.muzzleOffset(initialYaw, 0.0F)));
    final Vec3 aim = orientation.localToWorld(PotatoTurretGeometry.aimVector(initialYaw, 0.0F));
    for (int i = 0; i < 3; i++) {
      fireTurret(scene, util, turretPos, muzzle, aim, ammo);
      scene.idle(25);
    }
    scene
        .overlay()
        .showText(80)
        .text("As long as it has ammo and power, it keeps firing")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(turretPos))
        .attachKeyFrame();
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void manualAiming(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("potato_turret_manual_aiming", "Manual Aiming");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos turretPos = util.grid().at(3, 2, 3);
    final Selection platform = util.select().fromTo(1, 1, 2, 5, 1, 4);
    final Selection turret = util.select().position(turretPos);
    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(turret, Direction.DOWN);
    scene.idle(20);

    final Vec3 base = util.vector().centerOf(turretPos).add(0.0, -0.25, 0.0);
    scene.overlay().showControls(base, Pointing.RIGHT, 35).rightClick();
    scene.idle(5);
    scene
        .overlay()
        .showText(80)
        .text("Right-click the turret base with an empty hand to take control")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(base)
        .attachKeyFrame();
    scene.idle(90);

    scene
        .world()
        .modifyBlockEntity(
            turretPos,
            PotatoTurretBlockEntity.class,
            turretBlockEntity -> turretBlockEntity.setPonderAimActive(true));
    scene
        .overlay()
        .showText(100)
        .text("The turret follows the direction you are looking")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(turretPos).add(0.0, 0.5, 0.0))
        .attachKeyFrame();
    scene.idle(10);
    scene.addInstruction(new TurretAimInstruction(turretPos, 140.0F, -25.0F, 35));
    scene.idle(45);
    scene.addInstruction(new TurretAimInstruction(turretPos, -140.0F, -8.0F, 30));
    scene.idle(45);

    scene.overlay().showControls(base, Pointing.RIGHT, 30).rightClick();
    scene.idle(5);
    scene
        .world()
        .modifyBlockEntity(
            turretPos,
            PotatoTurretBlockEntity.class,
            turretBlockEntity -> turretBlockEntity.setPonderAimActive(false));
    scene
        .overlay()
        .showText(80)
        .text("Right-click again to stop controlling it")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(base)
        .attachKeyFrame();
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void seatBinding(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("potato_turret_seat_binding", "Seat Binding");
    scene.configureBasePlate(0, 0, 9);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos seatPos = util.grid().at(4, 2, 4);
    final BlockPos firstTurretPos = util.grid().at(2, 2, 4);
    final BlockPos secondTurretPos = util.grid().at(6, 2, 4);
    final Selection platform = util.select().fromTo(2, 1, 3, 6, 1, 5);
    final Selection seat = util.select().position(seatPos);
    final Selection firstTurret = util.select().position(firstTurretPos);
    final Selection secondTurret = util.select().position(secondTurretPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(seat, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showControls(util.vector().topOf(seatPos), Pointing.DOWN, 35)
        .withItem(boundTurretStack())
        .rightClick();
    scene.idle(5);
    scene
        .overlay()
        .showText(90)
        .text("Right-click a seat while holding a Potato Turret to bind it to that seat")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(seatPos))
        .attachKeyFrame();
    scene.idle(100);

    scene.world().showSection(firstTurret, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("A bound turret remembers that seat")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(firstTurretPos))
        .attachKeyFrame();
    scene.idle(90);

    scene.world().showSection(secondTurret, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("Multiple turrets can be bound to the same seat")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(seatPos))
        .attachKeyFrame();
    scene.idle(90);

    scene.special().movePointOfInterest(util.vector().centerOf(seatPos).add(0.0, 1.0, 0.0));
    scene.overlay().showOutline(PonderPalette.GREEN, "turret_seat_control", seat, 90);
    scene
        .overlay()
        .showText(90)
        .text("When a player sits on the seat, bound turrets automatically follow their view")
        .colored(PonderPalette.GREEN)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(seatPos))
        .attachKeyFrame();
    scene.overlay().showControls(util.vector().topOf(seatPos), Pointing.DOWN, 30).rightClick();
    scene.idle(5);
    scene
        .world()
        .modifyBlockEntity(
            firstTurretPos,
            PotatoTurretBlockEntity.class,
            turret -> turret.setPonderAimActive(true));
    scene
        .world()
        .modifyBlockEntity(
            secondTurretPos,
            PotatoTurretBlockEntity.class,
            turret -> turret.setPonderAimActive(true));
    scene.idle(80);

    scene
        .overlay()
        .showText(90)
        .text("Every turret bound to that seat turns together")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(seatPos).add(0.0, 0.5, 0.0))
        .attachKeyFrame();
    scene.idle(5);
    scene.addInstruction(new TurretAimInstruction(firstTurretPos, 140.0F, -22.0F, 35));
    scene.addInstruction(new TurretAimInstruction(secondTurretPos, 140.0F, -22.0F, 35));
    scene.idle(40);
    scene.addInstruction(new TurretAimInstruction(firstTurretPos, -140.0F, 8.0F, 30));
    scene.addInstruction(new TurretAimInstruction(secondTurretPos, -140.0F, 8.0F, 30));
    scene.idle(45);
    scene.markAsFinished();
  }

  private static ItemStack boundTurretStack() {
    final ItemStack stack = new ItemStack(PotatoTurretContent.ITEM.get());
    stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    return stack;
  }

  private static void fireTurret(
      final SceneBuilder scene,
      final SceneBuildingUtil util,
      final BlockPos turretPos,
      final Vec3 muzzle,
      final Vec3 aim,
      final ItemStack ammo) {
    scene
        .world()
        .modifyBlockEntityNBT(
            util.select().position(turretPos),
            PotatoTurretBlockEntity.class,
            tag -> tag.putInt("FiringAnimationTicks", 0));
    scene
        .effects()
        .emitParticles(
            muzzle,
            scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, aim.scale(0.08)),
            8.0F,
            2);
    scene
        .effects()
        .emitParticles(
            muzzle,
            scene.effects().simpleParticleEmitter(ParticleTypes.FLAME, aim.scale(0.05)),
            4.0F,
            1);
    scene
        .effects()
        .emitParticles(
            muzzle,
            scene.effects().simpleParticleEmitter(ParticleTypes.POOF, aim.scale(0.06)),
            4.0F,
            1);
    scene
        .world()
        .createEntity(
            level -> {
              final PotatoProjectileEntity projectile =
                  Objects.requireNonNull(AllEntityTypes.POTATO_PROJECTILE.create(level));
              projectile.setItem(ammo.copy());
              projectile.setPos(muzzle.x, muzzle.y, muzzle.z);
              projectile.xo = muzzle.x;
              projectile.yo = muzzle.y;
              projectile.zo = muzzle.z;
              projectile.setDeltaMovement(aim.scale(0.3));
              projectile.accelerationPower = 0.005;
              projectile.noPhysics = true;
              return projectile;
            });
  }
}
