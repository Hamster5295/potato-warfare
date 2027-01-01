package io.github.hamster5295.potatowarfare.integration.sable;

import com.mojang.authlib.GameProfile;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.joml.Vector2i;

/** Shared setup helpers for GameTests that exercise rotated Sable sub-levels. */
public final class SableGameTestSupport {
  private SableGameTestSupport() {}

  public record SeatedPlayer(FakePlayer player, Entity seatEntity) {
    public void discard() {
      this.player.stopRiding();
      this.player.discard();
      this.seatEntity.discard();
    }
  }

  /**
   * Spawns a rotated sub-level whose physical pose is centered on the plot center block, so local
   * block coordinates and world coordinates stay in the same loaded chunk.
   */
  public static ServerSubLevel spawnRotatedSubLevel(
      final ServerLevel level, final BlockState centerState, final double yawRadians) {
    final ServerSubLevelContainer container = SubLevelContainer.getContainer(level);
    if (container == null) {
      throw new IllegalStateException("Sable sub-level container not found");
    }

    final BlockPos center = firstFreePlotCenter(level, container);
    final Pose3d pose = new Pose3d();
    final double x = center.getX() + 0.5;
    final double y = center.getY() + 0.5;
    final double z = center.getZ() + 0.5;
    pose.position().set(x, y, z);
    pose.rotationPoint().set(x, y, z);
    pose.orientation().rotateY(yawRadians);

    final ServerSubLevel subLevel = (ServerSubLevel) container.allocateNewSubLevel(pose);
    final LevelPlot plot = subLevel.getPlot();
    plot.newEmptyChunk(plot.getCenterChunk());
    plot.getEmbeddedLevelAccessor().setBlock(BlockPos.ZERO, centerState, 3);
    subLevel.updateLastPose();
    return subLevel;
  }

  private static BlockPos firstFreePlotCenter(
      final ServerLevel level, final ServerSubLevelContainer container) {
    final int side = 1 << container.getLogSideLength();
    int localX = -1;
    int localZ = -1;
    for (int z = 0; z < side && localZ < 0; z++) {
      for (int x = 0; x < side; x++) {
        if (container.getSubLevel(x, z) == null) {
          localX = x;
          localZ = z;
          break;
        }
      }
    }
    if (localX < 0) {
      throw new IllegalStateException("Sable sub-level container is full");
    }
    final Vector2i origin = container.getOrigin();
    final int logPlotSize = container.getLogPlotSize();
    final int centerChunkX = ((origin.x + localX) << logPlotSize) + (1 << (logPlotSize - 1));
    final int centerChunkZ = ((origin.y + localZ) << logPlotSize) + (1 << (logPlotSize - 1));
    return new BlockPos(
        (centerChunkX << 4) + 8,
        (level.getMinBuildHeight() + level.getMaxBuildHeight()) / 2,
        (centerChunkZ << 4) + 8);
  }

  public static void removeSubLevel(final ServerLevel level, final ServerSubLevel subLevel) {
    final ServerSubLevelContainer container = SubLevelContainer.getContainer(level);
    if (container != null && !subLevel.isRemoved()) {
      container.removeSubLevel(subLevel, SubLevelRemovalReason.REMOVED);
    }
  }

  public static SeatedPlayer seatFakePlayer(
      final ServerLevel level,
      final String name,
      final BlockPos seatPos,
      final float yRot,
      final float xRot) {
    final ArmorStand seatEntity = new ArmorStand(EntityType.ARMOR_STAND, level);
    final Vec3 position = Vec3.atCenterOf(seatPos);
    seatEntity.moveTo(position.x, position.y, position.z, 0.0F, 0.0F);
    if (!level.addFreshEntity(seatEntity)) {
      throw new IllegalStateException("Failed to add test seat entity");
    }

    final FakePlayer player =
        FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), name));
    player.moveTo(position.x, position.y, position.z, yRot, xRot);
    mount(player, seatEntity);
    return new SeatedPlayer(player, seatEntity);
  }

  /**
   * Mounts a test player without going through {@link FakePlayer#startRiding}, which NeoForge
   * intentionally rejects.
   */
  private static void mount(final Entity passenger, final Entity vehicle) {
    try {
      final Field vehicleField = Entity.class.getDeclaredField("vehicle");
      vehicleField.setAccessible(true);
      final Method addPassenger = Entity.class.getDeclaredMethod("addPassenger", Entity.class);
      addPassenger.setAccessible(true);
      vehicleField.set(passenger, vehicle);
      addPassenger.invoke(vehicle, passenger);
    } catch (final ReflectiveOperationException exception) {
      throw new IllegalStateException("Failed to mount GameTest player", exception);
    }
  }
}
