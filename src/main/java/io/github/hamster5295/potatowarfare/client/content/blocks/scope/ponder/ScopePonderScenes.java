package io.github.hamster5295.potatowarfare.client.content.blocks.scope.ponder;

import io.github.hamster5295.potatowarfare.client.content.blocks.turret.ponder.TurretAimInstruction;
import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockItem;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Ponder storyboards explaining the Spyglass Scope's gameplay. */
public final class ScopePonderScenes {
  private ScopePonderScenes() {}

  public static void basics(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("spyglass_scope_basics", "Spyglass Scope");
    scene.configureBasePlate(0, 0, 7);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos scopePos = util.grid().at(3, 1, 3);
    final Selection scope = util.select().position(scopePos);
    scene.world().showSection(scope, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showControls(util.vector().centerOf(scopePos).add(0.0, 0.2, 0.0), Pointing.RIGHT, 35)
        .rightClick();
    scene.idle(5);
    scene
        .overlay()
        .showText(90)
        .text("Right-click the scope with an empty hand to look through it")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.25, 0.0))
        .attachKeyFrame();
    scene.idle(100);

    scene
        .world()
        .modifyBlockEntity(
            scopePos,
            ScopeBlockEntity.class,
            scopeBlockEntity -> scopeBlockEntity.setPonderAimActive(true));
    scene
        .overlay()
        .showText(100)
        .text("Move your view to rotate the scope freely")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.35, 0.0))
        .attachKeyFrame();
    scene.idle(10);
    scene.addInstruction(new ScopeAimInstruction(scopePos, 140.0F, -35.0F, 35));
    scene.idle(45);
    scene.addInstruction(new ScopeAimInstruction(scopePos, -140.0F, 25.0F, 35));
    scene.idle(45);
    scene
        .world()
        .modifyBlockEntity(
            scopePos,
            ScopeBlockEntity.class,
            scopeBlockEntity -> scopeBlockEntity.setPonderAimActive(false));

    scene
        .overlay()
        .showControls(util.vector().centerOf(scopePos).add(0.0, 0.2, 0.0), Pointing.RIGHT, 30)
        .whileSneaking();
    scene
        .overlay()
        .showText(80)
        .text("Press Shift to leave the scope")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.25, 0.0))
        .attachKeyFrame();
    scene.idle(90);
    scene.markAsFinished();
  }

  public static void turretBinding(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("spyglass_scope_turret_binding", "Binding a Potato Turret");
    scene.configureBasePlate(0, 0, 9);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos scopePos = util.grid().at(4, 1, 4);
    final BlockPos turretPos = util.grid().at(2, 1, 4);
    final Selection scope = util.select().position(scopePos);
    final Selection turret = util.select().position(turretPos);
    scene.world().showSection(scope, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showControls(util.vector().centerOf(scopePos).add(0.0, 0.2, 0.0), Pointing.RIGHT, 35)
        .withItem(boundTurretStack())
        .rightClick();
    scene.idle(5);
    scene
        .overlay()
        .showText(100)
        .text("Right-click the scope while holding a Potato Turret to bind the turret")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.25, 0.0))
        .attachKeyFrame();
    scene.idle(110);

    scene.world().showSection(turret, Direction.DOWN);
    scene.idle(20);
    scene
        .overlay()
        .showText(90)
        .text("A bound turret follows the scope's current aim")
        .colored(PonderPalette.OUTPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(turretPos))
        .attachKeyFrame();
    scene.idle(90);

    scene
        .world()
        .modifyBlockEntity(
            scopePos,
            ScopeBlockEntity.class,
            scopeBlockEntity -> scopeBlockEntity.setPonderAimActive(true));
    scene.addInstruction(new ScopeAimInstruction(scopePos, 130.0F, -20.0F, 35));
    scene.addInstruction(new TurretAimInstruction(turretPos, 130.0F, -20.0F, 35));
    scene.idle(45);
    scene.addInstruction(new ScopeAimInstruction(scopePos, -130.0F, 10.0F, 30));
    scene.addInstruction(new TurretAimInstruction(turretPos, -130.0F, 10.0F, 30));
    scene.idle(40);
    scene
        .world()
        .modifyBlockEntity(
            scopePos,
            ScopeBlockEntity.class,
            scopeBlockEntity -> scopeBlockEntity.setPonderAimActive(false));
    scene.markAsFinished();
  }

  public static void redstoneControl(final SceneBuilder scene, final SceneBuildingUtil util) {
    scene.title("spyglass_scope_redstone_control", "Redstone Control");
    scene.configureBasePlate(0, 0, 9);
    scene.showBasePlate();
    scene.idle(10);

    final BlockPos seatPos = util.grid().at(4, 1, 4);
    final BlockPos scopePos = util.grid().at(4, 1, 6);
    final BlockPos leverPos = util.grid().at(6, 1, 6);
    final Selection seat = util.select().position(seatPos);
    final Selection scope = util.select().position(scopePos);
    final Selection lever = util.select().position(leverPos);
    scene.world().showSection(seat, Direction.DOWN);
    scene.world().showSection(scope, Direction.DOWN);
    scene.world().showSection(lever, Direction.DOWN);
    scene.idle(20);

    scene
        .overlay()
        .showText(90)
        .text("Bind the scope to a seat so it can be controlled by redstone")
        .colored(PonderPalette.INPUT)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(seatPos).add(0.0, 0.3, 0.0))
        .attachKeyFrame();
    scene.idle(100);

    scene.overlay().showControls(util.vector().topOf(leverPos), Pointing.DOWN, 30).rightClick();
    scene.idle(5);
    scene.effects().indicateRedstone(leverPos);
    scene.world().toggleRedstonePower(lever);
    scene.overlay().showOutline(PonderPalette.GREEN, "scope_redstone_activate", scope, 90);
    scene
        .overlay()
        .showText(90)
        .text("A rising redstone signal activates the scope for the player on the seat")
        .colored(PonderPalette.GREEN)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.3, 0.0))
        .attachKeyFrame();
    scene.idle(100);

    scene.world().toggleRedstonePower(lever);
    scene.idle(20);
    scene.overlay().showControls(util.vector().topOf(leverPos), Pointing.DOWN, 30).rightClick();
    scene.idle(5);
    scene.effects().indicateRedstone(leverPos);
    scene.world().toggleRedstonePower(lever);
    scene.overlay().showOutline(PonderPalette.RED, "scope_redstone_stop", scope, 90);
    scene
        .overlay()
        .showText(90)
        .text("If the player is already using this scope, the next rising signal makes them leave")
        .colored(PonderPalette.RED)
        .placeNearTarget()
        .pointAt(util.vector().centerOf(scopePos).add(0.0, 0.3, 0.0))
        .attachKeyFrame();
    scene.idle(100);
    scene.markAsFinished();
  }

  private static ItemStack boundTurretStack() {
    final ItemStack stack = new ItemStack(PotatoTurretContent.ITEM.get());
    ((PotatoTurretBlockItem) stack.getItem())
        .setBinding(stack, SableBlockBinding.relative(new BlockPos(2, 0, 0)));
    stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    return stack;
  }
}
