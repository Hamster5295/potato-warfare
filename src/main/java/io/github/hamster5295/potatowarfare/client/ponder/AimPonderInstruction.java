package io.github.hamster5295.potatowarfare.client.ponder;

import io.github.hamster5295.potatowarfare.common.aiming.PonderAimTarget;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.instruction.TickingInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/**
 * Client-side Ponder instruction that smoothly turns any {@link PonderAimTarget} toward a target.
 */
public final class AimPonderInstruction extends TickingInstruction {
  private final BlockPos targetPos;
  private final float targetHorizontal;
  private final float targetVertical;
  private final boolean active;
  private float startHorizontal;
  private float startVertical;

  public AimPonderInstruction(
      final BlockPos targetPos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks) {
    this(targetPos, targetHorizontal, targetVertical, ticks, true);
  }

  public AimPonderInstruction(
      final BlockPos targetPos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks,
      final boolean active) {
    super(false, ticks);
    this.targetPos = targetPos.immutable();
    this.targetHorizontal = targetHorizontal;
    this.targetVertical = targetVertical;
    this.active = active;
  }

  @Override
  protected void firstTick(final PonderScene scene) {
    if (scene.getWorld().getBlockEntity(this.targetPos) instanceof PonderAimTarget target) {
      this.startHorizontal = target.getRenderHorizontal(1.0F);
      this.startVertical = target.getRenderVertical(1.0F);
    } else {
      this.startHorizontal = this.targetHorizontal;
      this.startVertical = this.targetVertical;
    }
  }

  @Override
  public void tick(final PonderScene scene) {
    super.tick(scene);
    if (!(scene.getWorld().getBlockEntity(this.targetPos) instanceof PonderAimTarget target)) {
      return;
    }
    final float progress = 1.0F - (float) this.remainingTicks / (float) this.totalTicks;
    final float eased = progress * progress * (3.0F - 2.0F * progress);
    target.setPonderAimActive(this.active);
    target.setPonderAimTarget(
        AngleHelper.angleLerp(eased, this.startHorizontal, this.targetHorizontal),
        Mth.lerp(eased, this.startVertical, this.targetVertical));
  }
}
