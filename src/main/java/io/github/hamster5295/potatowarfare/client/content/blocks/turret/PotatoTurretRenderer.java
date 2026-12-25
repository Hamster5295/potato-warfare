package io.github.hamster5295.potatowarfare.client.content.blocks.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlock;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretGeometry;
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

/** Renders the rotating cog, shaft and independently aimed cannon of the Potato Turret. */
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
    final float angle = getKineticAngle(blockEntity, up);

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
    poseStack.translate(
        PotatoTurretGeometry.MOUNT_POINT.x,
        PotatoTurretGeometry.MOUNT_POINT.y,
        PotatoTurretGeometry.MOUNT_POINT.z);
    poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
    poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
    poseStack.translate(
        -PotatoTurretGeometry.CANNON_PIVOT.x,
        -PotatoTurretGeometry.CANNON_PIVOT.y,
        -PotatoTurretGeometry.CANNON_PIVOT.z);

    final var cannonBuffer = buffer.getBuffer(RenderType.cutoutMipped());
    CachedBuffers.partial(PotatoTurretPartialModels.CANNON, state)
        .light(light)
        .renderInto(poseStack, cannonBuffer);

    final float barrelDistance = blockEntity.getBarrelDistance(partialTicks);
    poseStack.pushPose();
    poseStack.translate(0.0D, 0.0D, barrelDistance);
    CachedBuffers.partial(PotatoTurretPartialModels.CANNON_BARREL, state)
        .light(light)
        .renderInto(poseStack, cannonBuffer);
    poseStack.popPose();

    final float bellowDistance = blockEntity.getBellowDistance(partialTicks);
    poseStack.pushPose();
    poseStack.translate(0.0D, -bellowDistance, 0.0D);
    CachedBuffers.partial(PotatoTurretPartialModels.CANNON_BELLOW, state)
        .light(light)
        .renderInto(poseStack, cannonBuffer);
    poseStack.popPose();

    poseStack.pushPose();
    poseStack.translate(0.0D, bellowDistance, 0.0D);
    poseStack.translate(0.5D, 0.5D, 0.0D);
    poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
    poseStack.translate(-0.5D, -0.5D, 0.0D);
    CachedBuffers.partial(PotatoTurretPartialModels.CANNON_BELLOW, state)
        .light(light)
        .renderInto(poseStack, cannonBuffer);
    poseStack.popPose();

    final float cannonCogAngle = blockEntity.getCannonCogAngle(partialTicks);
    poseStack.pushPose();
    poseStack.translate(0.5D, 0.5D, 0.0D);
    poseStack.mulPose(Axis.ZP.rotationDegrees(cannonCogAngle));
    poseStack.translate(-0.5D, -0.5D, 0.0D);
    CachedBuffers.partial(PotatoTurretPartialModels.CANNON_COG, state)
        .light(light)
        .renderInto(poseStack, cannonBuffer);
    poseStack.popPose();

    poseStack.popPose();
  }

  private static float getKineticAngle(
      final PotatoTurretBlockEntity blockEntity, final Direction up) {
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
