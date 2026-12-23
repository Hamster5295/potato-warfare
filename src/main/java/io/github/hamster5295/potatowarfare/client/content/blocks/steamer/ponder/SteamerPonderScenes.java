package io.github.hamster5295.potatowarfare.client.content.blocks.steamer.ponder;

import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerBlock;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.multiblock.MultiblockFrontLayout;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.multiblock.SteamerTier;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Ponder storyboards explaining the Honeycomb Steamer's gameplay. */
public final class SteamerPonderScenes {
  private SteamerPonderScenes() {}

  public static void basics(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("honeycomb_steamer_basics", "Honeycomb Steamer");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos steamerPos = util.grid().at(2, 2, 3);
    final BlockPos offBodyPos = util.grid().at(5, 1, 3);
    final Selection platform = util.select().fromTo(1, 1, 2, 3, 1, 4);
    final Selection steamer = util.select().position(steamerPos);
    final Selection offBody = util.select().position(offBodyPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(steamer, Direction.DOWN);
    scene.world().showSection(offBody, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showText(80)
        .text("Honeycomb Steamers protect blocks on a Sable physical body")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().blockSurface(offBodyPos, Direction.UP), Pointing.DOWN, 30)
        .rightClick();
    scene.idle(5);
    scene.overlay().showOutline(PonderPalette.RED, offBody, offBody, 80);
    scene
        .overlay()
        .showText(80)
        .text("A steamer must be placed on a physical body to work")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(offBodyPos));
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 40)
        .rightClick();
    scene.idle(10);
    scene
        .overlay()
        .showText(80)
        .text("Right-click a steamer on a physical body to open its interface")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 50)
        .withItem(new ItemStack(Items.HONEYCOMB));
    scene.idle(30);
    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 50)
        .withItem(new ItemStack(Items.COAL));
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("Insert honeycomb as input and any furnace fuel")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos));
    scene.idle(90);

    scene.world().setBlock(steamerPos, steamerState(Direction.SOUTH, true), false);
    scene
        .overlay()
        .showText(80)
        .text("While burning honeycomb, it builds up protection for its physical body")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text("Fuel alone is not enough; honeycomb is required to build protection")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos));
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text("A standalone steamer provides basic protection; build a multiblock for more")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos));
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void multiblock(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("honeycomb_steamer_multiblock", "Multiblock Steamers");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos origin = util.grid().at(2, 1, 2);
    final Selection medium = util.select().fromTo(2, 1, 2, 3, 2, 3);
    final Selection large = util.select().fromTo(2, 1, 2, 4, 3, 4);
    final Selection added = large.substract(medium);
    final BlockPos controller = util.grid().at(2, 1, 2);

    // The schematic is prebuilt with the large layout. Restore the medium layout before showing it.
    for (final BlockPos pos : medium) {
      scene
          .world()
          .setBlock(
              pos,
              steamerState(MultiblockFrontLayout.facingFor(origin, SteamerTier.MEDIUM, pos), false),
              false);
    }
    scene.idle(1);
    scene.world().showSection(medium, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showText(80)
        .text("A complete 2×2×2 cube forms a Medium Steamer with higher protection capacity")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(controller))
        .attachKeyFrame();
    scene.idle(90);

    final Selection mediumFronts =
        util.select()
            .position(2, 1, 2)
            .add(util.select().position(3, 1, 2))
            .add(util.select().position(2, 1, 3))
            .add(util.select().position(3, 1, 3));
    scene.overlay().showOutline(PonderPalette.INPUT, mediumFronts, mediumFronts, 80);
    scene
        .overlay()
        .showText(80)
        .text("Only the bottom-right block of each side shows the front face")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 1, 3));
    scene.idle(90);

    final Selection controllerSelection = util.select().position(controller);
    scene.overlay().showOutline(PonderPalette.OUTPUT, controllerSelection, controllerSelection, 80);
    scene
        .overlay()
        .showText(80)
        .text(
            "The minimum-corner block becomes the controller; any member opens the shared interface")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(controller));
    scene.idle(90);

    for (final BlockPos pos : medium) {
      scene
          .world()
          .setBlock(
              pos,
              steamerState(MultiblockFrontLayout.facingFor(origin, SteamerTier.LARGE, pos), false),
              false);
    }
    scene.idle(1);
    scene.world().showSection(added, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("Adding the surrounding blocks upgrades it to a 3×3×3 Large Steamer")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 2, 3))
        .attachKeyFrame();
    scene.idle(90);

    final Selection largeFronts =
        util.select()
            .position(3, 2, 2)
            .add(util.select().position(3, 2, 4))
            .add(util.select().position(4, 2, 3))
            .add(util.select().position(2, 2, 3));
    scene.overlay().showOutline(PonderPalette.INPUT, largeFronts, largeFronts, 80);
    scene
        .overlay()
        .showText(80)
        .text("For a 3×3×3, the middle block of each side shows the front face")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 2, 3));
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text("Formation clears stored protection and drops inventories above the structure")
        .placeNearTarget()
        .pointAt(util.vector().topOf(3, 3, 3));
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text("Breaking any member dissolves the structure into standalone steamers")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(controller));
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void protection(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("honeycomb_steamer_protection", "Protection & Automation");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos leftSteamer = util.grid().at(2, 2, 3);
    final BlockPos rightSteamer = util.grid().at(4, 2, 3);
    final BlockPos leftBlock = util.grid().at(1, 2, 3);
    final BlockPos centerBlock = util.grid().at(3, 2, 3);
    final BlockPos rightBlock = util.grid().at(5, 2, 3);
    final BlockPos hopperPos = util.grid().at(2, 3, 3);
    final BlockPos chestPos = util.grid().at(2, 4, 3);
    final BlockPos tntPos = util.grid().at(6, 1, 3);

    final Selection platform = util.select().fromTo(1, 1, 2, 5, 1, 4);
    final Selection steamers =
        util.select().position(leftSteamer).add(util.select().position(rightSteamer));
    final Selection protectedBlocks =
        util.select()
            .position(leftBlock)
            .add(util.select().position(centerBlock))
            .add(util.select().position(rightBlock));
    final Selection automation =
        util.select().position(hopperPos).add(util.select().position(chestPos));

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(protectedBlocks, Direction.DOWN);
    scene.world().showSection(steamers, Direction.DOWN);
    scene.idle(20);
    scene.world().showSection(automation, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showText(80)
        .text("Hoppers, funnels and mechanical arms can insert honeycomb and fuel from any side")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(leftSteamer))
        .attachKeyFrame();
    scene.idle(90);

    scene.world().hideSection(automation, Direction.UP);
    scene.idle(20);

    final Selection tnt = util.select().position(tntPos);
    scene.world().showSection(tnt, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text(
            "When explosions or supported projectiles would destroy blocks, the steamer uses stored protection to save them")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(tntPos))
        .attachKeyFrame();
    scene.idle(90);

    scene.world().setBlock(tntPos, Blocks.AIR.defaultBlockState(), true);
    scene
        .effects()
        .emitParticles(
            util.vector().centerOf(tntPos),
            scene.effects().simpleParticleEmitter(ParticleTypes.EXPLOSION, Vec3.ZERO),
            1,
            1);
    scene
        .effects()
        .emitParticles(
            util.vector().centerOf(tntPos),
            scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, new Vec3(0.1, 0.05, 0.1)),
            2,
            10);
    scene.idle(10);

    scene.overlay().showOutline(PonderPalette.GREEN, protectedBlocks, protectedBlocks, 80);
    scene
        .overlay()
        .showText(80)
        .text("Protected blocks remain intact")
        .colored(PonderPalette.GREEN)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(centerBlock));
    scene.idle(90);

    scene.overlay().showOutline(PonderPalette.OUTPUT, steamers, steamers, 80);
    scene
        .overlay()
        .showText(80)
        .text(
            "Steamers on the same body share the burden; if any lacks protection, protection fails")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(centerBlock));
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text("Comparators and Create Display Links can read the stored protection")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(leftSteamer));
    scene.idle(90);
    scene.markAsFinished();
  }

  private static BlockState steamerState(final Direction facing, final boolean lit) {
    return SteamerContent.BLOCK
        .get()
        .defaultBlockState()
        .setValue(SteamerBlock.FACING, facing)
        .setValue(SteamerBlock.LIT, lit);
  }
}
