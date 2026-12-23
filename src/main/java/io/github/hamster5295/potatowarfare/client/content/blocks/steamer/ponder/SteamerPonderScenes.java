package io.github.hamster5295.potatowarfare.client.content.blocks.steamer.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import dev.simulated_team.simulated.index.SimBlocks;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.ponder.SmoothMovementUtils;
import dev.simulated_team.simulated.ponder.instructions.CustomAnimateWorldSectionInstruction;
import dev.simulated_team.simulated.ponder.instructions.OffsetBreakParticlesInstruction;
import dev.simulated_team.simulated.ponder.instructions.PullTheAssemblerKronkInstruction;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerBlock;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.multiblock.MultiblockFrontLayout;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.multiblock.SteamerTier;
import net.createmod.catnip.math.Pointing;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
    final BlockPos assemblerPos = util.grid().at(3, 2, 3);
    final Selection platform = util.select().fromTo(1, 1, 2, 3, 1, 4);
    final Selection steamer = util.select().position(steamerPos);
    final Selection assembly = platform.add(steamer);
    final Selection assembler = util.select().position(assemblerPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(steamer, Direction.DOWN);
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
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 30)
        .rightClick();
    scene.idle(10);
    scene.overlay().showOutline(PonderPalette.RED, steamer, steamer, 80);
    scene
        .overlay()
        .showText(80)
        .text("A steamer not placed on a physical body cannot be used")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos));
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().centerOf(1, 1, 2), Pointing.RIGHT, 20)
        .withItem(SimItems.HONEY_GLUE.asStack())
        .rightClick();
    scene.idle(6);
    emitHoneyGlueDust(scene, new Vec3(1, 1, 2));
    final AABB glueStart = AABB.unitCubeFromLowerCorner(new Vec3(1, 1, 2));
    scene.overlay().chaseBoundingBoxOutline(PonderPalette.OUTPUT, glueStart, glueStart, 30);
    scene.idle(24);
    scene
        .overlay()
        .showControls(util.vector().centerOf(steamerPos), Pointing.RIGHT, 20)
        .withItem(SimItems.HONEY_GLUE.asStack())
        .rightClick();
    scene.idle(6);
    emitHoneyGlueDust(scene, new Vec3(2, 2, 3));
    final AABB gluedArea = new AABB(1, 1, 2, 4, 3, 5);
    scene.overlay().chaseBoundingBoxOutline(PonderPalette.OUTPUT, glueStart, gluedArea, 80);
    scene.idle(60);

    scene.world().showSection(assembler, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showControls(util.vector().centerOf(assemblerPos), Pointing.RIGHT, 20)
        .rightClick();
    scene.idle(5);
    final ElementLink<WorldSectionElement> assemblyLink =
        scene.world().makeSectionIndependent(assembly.add(assembler));
    scene.world().configureCenterOfRotation(assemblyLink, util.vector().centerOf(steamerPos));
    scene.addInstruction(new PullTheAssemblerKronkInstruction(assemblerPos, true, false));
    scene.idle(5);

    scene.addInstruction(
        CustomAnimateWorldSectionInstruction.rotate(
            assemblyLink, new Vec3(0, 0, 18), 25, SmoothMovementUtils.cubicRise()));
    scene.addInstruction(
        CustomAnimateWorldSectionInstruction.move(
            assemblyLink, new Vec3(0, 0.5, 0), 25, SmoothMovementUtils.quadraticRise()));
    scene.idle(25);
    scene.addInstruction(
        CustomAnimateWorldSectionInstruction.rotate(
            assemblyLink, new Vec3(0, 0, -18), 15, SmoothMovementUtils.cubicSmoothing()));
    scene.addInstruction(
        CustomAnimateWorldSectionInstruction.move(
            assemblyLink, new Vec3(0, -0.5, 0), 15, SmoothMovementUtils.quadraticRise()));
    scene.idle(15);

    scene.world().setBlock(assemblerPos, Blocks.AIR.defaultBlockState(), false);
    scene.addInstruction(
        new OffsetBreakParticlesInstruction(
            AABB.unitCubeFromLowerCorner(
                new Vec3(assemblerPos.getX(), assemblerPos.getY(), assemblerPos.getZ())),
            SimBlocks.PHYSICS_ASSEMBLER.getDefaultState()));

    scene.overlay().showOutline(PonderPalette.GREEN, assembly, assembly, 80);
    scene
        .overlay()
        .showText(80)
        .text(
            "Honeycomb Steamers must be placed on a physical body; they only work on a physical body!")
        .colored(PonderPalette.GREEN)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 40)
        .rightClick();
    scene.idle(10);
    scene
        .overlay()
        .showText(80)
        .text("Right-click the steamer to open its interface")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 30)
        .withItem(new ItemStack(Items.HONEYCOMB));
    scene.idle(30);
    scene
        .overlay()
        .showControls(util.vector().blockSurface(steamerPos, Direction.UP), Pointing.DOWN, 30)
        .withItem(new ItemStack(Items.COAL));
    scene.idle(30);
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
        .text("While smelting honeycomb, it builds up protection for its physical body")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(steamerPos))
        .attachKeyFrame();
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void multipleSteamers(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("honeycomb_steamer_multiple_steamers", "Multiple Steamers");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos firstSteamerPos = util.grid().at(2, 2, 3);
    final BlockPos secondSteamerPos = util.grid().at(3, 2, 3);
    final BlockPos tntPos = util.grid().at(3, 2, 2);
    final Selection platform = util.select().fromTo(1, 1, 2, 3, 1, 4);
    final Selection firstSteamer = util.select().position(firstSteamerPos);
    final Selection secondSteamer = util.select().position(secondSteamerPos);
    final Selection steamers = firstSteamer.add(secondSteamer);
    final Selection tnt = util.select().position(tntPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(firstSteamer, Direction.DOWN);
    scene.idle(30);

    scene.world().showSection(secondSteamer, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("Placing multiple separate steamers on a physical body is unwise...")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(secondSteamerPos))
        .attachKeyFrame();
    scene.idle(90);

    scene.overlay().showOutline(PonderPalette.OUTPUT, steamers, steamers, 80);
    scene
        .overlay()
        .showText(80)
        .text("When defending, both steamers are drained")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(firstSteamerPos));
    scene.idle(90);

    scene.world().showSection(tnt, Direction.DOWN);
    scene.idle(20);
    scene.world().setBlock(tntPos, Blocks.AIR.defaultBlockState(), false);
    scene.world().setBlock(secondSteamerPos, Blocks.AIR.defaultBlockState(), false);
    scene.world().setBlock(util.grid().at(3, 1, 2), Blocks.AIR.defaultBlockState(), false);
    scene.world().setBlock(util.grid().at(3, 1, 3), Blocks.AIR.defaultBlockState(), false);
    scene.world().setBlock(util.grid().at(3, 1, 4), Blocks.AIR.defaultBlockState(), false);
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
            util.vector().centerOf(secondSteamerPos),
            scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, new Vec3(0.1, 0.05, 0.1)),
            2,
            10);
    scene.idle(10);

    scene
        .overlay()
        .chaseBoundingBoxOutline(
            PonderPalette.RED, "explosion_gap", new AABB(3, 1, 2, 4, 3, 5), 80);
    scene
        .overlay()
        .showText(80)
        .text("If any one steamer fails to defend, the structure will be destroyed")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 1, 3).add(0, 0.6, 0));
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
        .text("A complete 2×2×2 cube forms a Medium Steamer with stronger protection capability")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(controller))
        .attachKeyFrame();
    scene.idle(90);

    scene.overlay().showOutline(PonderPalette.OUTPUT, medium, medium, 80);
    scene
        .overlay()
        .showText(80)
        .text("Right-click any block to open the steamer interface")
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
        .text("Steamers can be stacked up to 3×3×3")
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 2, 3))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .overlay()
        .showText(80)
        .text(
            "When building a larger steamer, items in the original steamer drop out and its stored protection is lost")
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
    final CreateSceneBuilder createScene = new CreateSceneBuilder(scene);
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos steamerPos = util.grid().at(2, 2, 3);
    final BlockPos leftBlock = util.grid().at(1, 2, 3);
    final BlockPos centerBlock = util.grid().at(3, 2, 3);
    final BlockPos rightBlock = util.grid().at(5, 2, 3);
    final BlockPos tntPos = util.grid().at(6, 1, 3);
    final BlockPos displayBoardControllerPos = util.grid().at(2, 2, 1);
    final BlockPos displayLinkPos = util.grid().at(2, 3, 3);

    final Selection platform = util.select().fromTo(1, 1, 2, 5, 1, 4);
    final Selection steamer = util.select().position(steamerPos);
    final Selection protectedBlocks =
        util.select()
            .position(leftBlock)
            .add(util.select().position(centerBlock))
            .add(util.select().position(rightBlock));
    final Selection displayBoard = util.select().fromTo(2, 2, 1, 4, 2, 1);
    final Selection displayLink = util.select().position(displayLinkPos);

    scene.world().showSection(platform, Direction.UP);
    scene.idle(10);
    scene.world().showSection(protectedBlocks, Direction.DOWN);
    scene.world().showSection(steamer, Direction.DOWN);
    scene.idle(20);

    final Selection tnt = util.select().position(tntPos);
    scene.world().showSection(tnt, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(80)
        .text("When the physical body is about to be destroyed...")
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
        .text("...the steamer will protect its blocks")
        .colored(PonderPalette.GREEN)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(centerBlock));
    scene.idle(90);

    scene.world().showSection(displayBoard, Direction.NORTH);
    scene.idle(20);
    scene.world().showSection(displayLink, Direction.DOWN);
    scene.idle(20);
    createScene.world().flashDisplayLink(displayLinkPos);
    createScene
        .world()
        .setDisplayBoardText(displayBoardControllerPos, 0, Component.literal("300 / 1600"));
    scene
        .overlay()
        .showText(100)
        .text("Comparators and Display Links can show the steamer's status")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(3, 2, 1))
        .attachKeyFrame();
    scene.idle(110);
    scene.markAsFinished();
  }

  private static BlockState steamerState(final Direction facing, final boolean lit) {
    return SteamerContent.BLOCK
        .get()
        .defaultBlockState()
        .setValue(SteamerBlock.FACING, facing)
        .setValue(SteamerBlock.LIT, lit);
  }

  private static void emitHoneyGlueDust(final SceneBuilder scene, final Vec3 pos) {
    final DustParticleOptions particle =
        new DustParticleOptions(new Color(255, 232, 142).asVectorF(), 1.0F);
    scene
        .effects()
        .emitParticles(
            pos, scene.effects().particleEmitterWithinBlockSpace(particle, Vec3.ZERO), 10.0F, 2);
  }
}
