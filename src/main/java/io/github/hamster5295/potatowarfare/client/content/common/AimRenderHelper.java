package io.github.hamster5295.potatowarfare.client.content.common;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

/** Shared rendering transforms for blocks oriented by an {@link AimOrientation}. */
public final class AimRenderHelper {
  private AimRenderHelper() {}

  public static void applyOrientation(final PoseStack poseStack, final AimOrientation orientation) {
    final var x = orientation.localX();
    final var y = orientation.localY();
    final var z = orientation.localZ();
    final Matrix3f basis =
        new Matrix3f(
            (float) x.x,
            (float) x.y,
            (float) x.z,
            (float) y.x,
            (float) y.y,
            (float) y.z,
            (float) z.x,
            (float) z.y,
            (float) z.z);
    poseStack.translate(0.5D, 0.5D, 0.5D);
    poseStack.mulPose(new Quaternionf().setFromNormalized(basis));
    poseStack.translate(-0.5D, -0.5D, -0.5D);
  }
}
