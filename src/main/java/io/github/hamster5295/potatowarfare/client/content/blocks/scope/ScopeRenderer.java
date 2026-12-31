package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.hamster5295.potatowarfare.client.content.common.AimRenderHelper;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlock;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeGeometry;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Renders the rotating spyglass model on top of the static bracket. */
public final class ScopeRenderer implements BlockEntityRenderer<ScopeBlockEntity> {
  public ScopeRenderer(final BlockEntityRendererProvider.Context context) {}

  @Override
  public void render(
      final ScopeBlockEntity blockEntity,
      final float partialTicks,
      final PoseStack poseStack,
      final MultiBufferSource buffer,
      final int packedLight,
      final int packedOverlay) {
    if (ScopeCameraController.isFirstPersonViewing(blockEntity.getBlockPos())) {
      return;
    }
    final BlockState state = blockEntity.getBlockState();
    final AimOrientation orientation = AimOrientation.of(ScopeBlock.getUp(state));
    final float yaw = blockEntity.getRenderHorizontal(partialTicks);
    final float pitch = blockEntity.getRenderVertical(partialTicks);

    poseStack.pushPose();
    AimRenderHelper.applyOrientation(poseStack, orientation);
    CachedBuffers.partial(ScopePartialModels.BASE, state)
        .light(packedLight)
        .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
    poseStack.popPose();

    poseStack.pushPose();
    AimRenderHelper.applyOrientation(poseStack, orientation);
    poseStack.translate(
        ScopeGeometry.MOUNT_POINT.x, ScopeGeometry.MOUNT_POINT.y, ScopeGeometry.MOUNT_POINT.z);
    poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
    poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
    poseStack.translate(-0.5D, -ScopeGeometry.SPYGLASS_MODEL_CENTER_Y, -0.5D);
    CachedBuffers.partial(ScopePartialModels.SPYGLASS, state)
        .light(packedLight)
        .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
    poseStack.popPose();
  }
}
