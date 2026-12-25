package io.github.hamster5295.potatowarfare.client.content.blocks.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlock;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretOrientation;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

/** Renders the rotating cog and independently pitched/yawed head of the Potato Turret. */
public final class PotatoTurretRenderer
    extends KineticBlockEntityRenderer<PotatoTurretBlockEntity> {
  public PotatoTurretRenderer(final BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected void renderSafe(
      final PotatoTurretBlockEntity blockEntity,
      final float partialTicks,
      final PoseStack poseStack,
      final MultiBufferSource buffer,
      final int light,
      final int overlay) {
    final BlockState state = blockEntity.getBlockState();
    final Direction up = PotatoTurretBlock.getUp(state);
    final PotatoTurretOrientation orientation = PotatoTurretOrientation.of(up);
    final float angle = getKineticAngle(blockEntity, state, up);

    poseStack.pushPose();
    applyOrientation(poseStack, orientation);

    final SuperByteBuffer cog = CachedBuffers.partial(PotatoTurretPartialModels.COG, state);
    KineticBlockEntityRenderer.kineticRotationTransform(
        cog, blockEntity, Direction.Axis.Y, angle, light);
    cog.renderInto(poseStack, buffer.getBuffer(getRenderType(blockEntity, state)));

    final SuperByteBuffer shaft = CachedBuffers.partial(PotatoTurretPartialModels.SHAFT, state);
    KineticBlockEntityRenderer.kineticRotationTransform(
        shaft, blockEntity, Direction.Axis.Y, angle, light);
    shaft.renderInto(poseStack, buffer.getBuffer(RenderType.solid()));

    final float yaw = blockEntity.getRenderHorizontal(partialTicks);
    final float pitch = blockEntity.getRenderVertical(partialTicks);
    poseStack.translate(0.5D, 1.5D, 0.5D);
    poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
    poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
    poseStack.translate(-0.5D, -0.5D, -0.5D);

    CachedBuffers.partial(PotatoTurretPartialModels.HEAD, state)
        .light(light)
        .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
    poseStack.popPose();
  }

  private static float getKineticAngle(
      final PotatoTurretBlockEntity blockEntity, final BlockState state, final Direction up) {
    final float angle =
        KineticBlockEntityRenderer.getAngleForBe(
            blockEntity, blockEntity.getBlockPos(), up.getAxis());
    return up.getAxisDirection() == AxisDirection.POSITIVE ? angle : -angle;
  }

  private static void applyOrientation(
      final PoseStack poseStack, final PotatoTurretOrientation orientation) {
    final var x = orientation.localX();
    final var y = orientation.localY();
    final var z = orientation.localZ();
    final Matrix3f basis =
        new Matrix3f(
            (float) x.x,
            (float) y.x,
            (float) z.x,
            (float) x.y,
            (float) y.y,
            (float) z.y,
            (float) x.z,
            (float) y.z,
            (float) z.z);
    poseStack.translate(0.5D, 0.5D, 0.5D);
    poseStack.mulPose(new Quaternionf().setFromNormalized(basis));
    poseStack.translate(-0.5D, -0.5D, -0.5D);
  }
}
