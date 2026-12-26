package io.github.hamster5295.potatowarfare.client.content.blocks.turret.ponder;

import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockEntity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.instruction.TickingInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Client-side Ponder instruction that smoothly turns a Potato Turret toward a target aim. */
public final class TurretAimInstruction extends TickingInstruction {
  private final BlockPos turretPos;
  private final float targetHorizontal;
  private final float targetVertical;
  private final boolean active;
  private float startHorizontal;
  private float startVertical;

  public TurretAimInstruction(
      final BlockPos turretPos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks) {
    this(turretPos, targetHorizontal, targetVertical, ticks, true);
  }

  public TurretAimInstruction(
      final BlockPos turretPos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks,
      final boolean active) {
    super(false, ticks);
    this.turretPos = turretPos.immutable();
    this.targetHorizontal = targetHorizontal;
    this.targetVertical = targetVertical;
    this.active = active;
  }

  @Override
  protected void firstTick(final PonderScene scene) {
    if (scene.getWorld().getBlockEntity(this.turretPos) instanceof PotatoTurretBlockEntity turret) {
      this.startHorizontal = turret.getRenderHorizontal(1.0F);
      this.startVertical = turret.getRenderVertical(1.0F);
    } else {
      this.startHorizontal = this.targetHorizontal;
      this.startVertical = this.targetVertical;
    }
  }

  @Override
  public void tick(final PonderScene scene) {
    super.tick(scene);
    if (!(scene.getWorld().getBlockEntity(this.turretPos)
        instanceof PotatoTurretBlockEntity turret)) {
      return;
    }

    final float progress = 1.0F - (float) this.remainingTicks / (float) this.totalTicks;
    final float eased = progress * progress * (3.0F - 2.0F * progress);
    turret.setPonderAimActive(this.active);
    turret.setPonderAimTarget(
        AngleHelper.angleLerp(eased, this.startHorizontal, this.targetHorizontal),
        Mth.lerp(eased, this.startVertical, this.targetVertical));
  }
}
