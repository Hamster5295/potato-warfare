package io.github.hamster5295.potatowarfare.client.content.blocks.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Renders the rotating cog and independently pitched/yawed head of the Potato Turret. */
public final class PotatoTurretRenderer
    extends KineticBlockEntityRenderer<PotatoTurretBlockEntity> {
  public PotatoTurretRenderer(final BlockEntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  protected SuperByteBuffer getRotatedModel(
      final PotatoTurretBlockEntity blockEntity, final BlockState state) {
    return CachedBuffers.partial(PotatoTurretPartialModels.COG, state);
  }

  @Override
  protected void renderSafe(
      final PotatoTurretBlockEntity blockEntity,
      final float partialTicks,
      final PoseStack poseStack,
      final MultiBufferSource buffer,
      final int light,
      final int overlay) {
    super.renderSafe(blockEntity, partialTicks, poseStack, buffer, light, overlay);

    final SuperByteBuffer shaft =
        CachedBuffers.partial(PotatoTurretPartialModels.SHAFT, blockEntity.getBlockState());
    KineticBlockEntityRenderer.renderRotatingBuffer(
        blockEntity, shaft, poseStack, buffer.getBuffer(RenderType.solid()), light);

    final float yaw = blockEntity.getRenderHorizontal(partialTicks);
    final float pitch = blockEntity.getRenderVertical(partialTicks);
    poseStack.pushPose();
    poseStack.translate(0.5D, 1.5D, 0.5D);
    poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
    poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
    poseStack.translate(-0.5D, -0.5D, -0.5D);

    CachedBuffers.partial(PotatoTurretPartialModels.HEAD, blockEntity.getBlockState())
        .light(light)
        .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
    poseStack.popPose();
  }
}
