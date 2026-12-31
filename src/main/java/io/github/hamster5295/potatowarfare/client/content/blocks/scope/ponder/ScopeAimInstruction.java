package io.github.hamster5295.potatowarfare.client.content.blocks.scope.ponder;

import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlockEntity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.instruction.TickingInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Client-side Ponder instruction that smoothly turns a Spyglass Scope toward a target aim. */
public final class ScopeAimInstruction extends TickingInstruction {
  private final BlockPos scopePos;
  private final float targetHorizontal;
  private final float targetVertical;
  private final boolean active;
  private float startHorizontal;
  private float startVertical;

  public ScopeAimInstruction(
      final BlockPos scopePos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks) {
    this(scopePos, targetHorizontal, targetVertical, ticks, true);
  }

  public ScopeAimInstruction(
      final BlockPos scopePos,
      final float targetHorizontal,
      final float targetVertical,
      final int ticks,
      final boolean active) {
    super(false, ticks);
    this.scopePos = scopePos.immutable();
    this.targetHorizontal = targetHorizontal;
    this.targetVertical = targetVertical;
    this.active = active;
  }

  @Override
  protected void firstTick(final PonderScene scene) {
    if (scene.getWorld().getBlockEntity(this.scopePos) instanceof ScopeBlockEntity scope) {
      this.startHorizontal = scope.getRenderHorizontal(1.0F);
      this.startVertical = scope.getRenderVertical(1.0F);
    } else {
      this.startHorizontal = this.targetHorizontal;
      this.startVertical = this.targetVertical;
    }
  }

  @Override
  public void tick(final PonderScene scene) {
    super.tick(scene);
    if (!(scene.getWorld().getBlockEntity(this.scopePos) instanceof ScopeBlockEntity scope)) {
      return;
    }

    final float progress = 1.0F - (float) this.remainingTicks / (float) this.totalTicks;
    final float eased = progress * progress * (3.0F - 2.0F * progress);
    scope.setPonderAimActive(this.active);
    scope.setPonderAimTarget(
        AngleHelper.angleLerp(eased, this.startHorizontal, this.targetHorizontal),
        Mth.lerp(eased, this.startVertical, this.targetVertical));
  }
}
