package io.github.hamster5295.farmingwarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Normalizes Create/Sable block hit results into local body and world coordinates. */
public final class SableImpactResolver {
  public record ImpactLocation(
      @Nullable SubLevel body, BlockPos localBlockPos, Vec3 localHitPos, Vec3 worldHitPos) {
    public boolean onPhysicalBody() {
      return this.body != null;
    }
  }

  private SableImpactResolver() {}

  public static ImpactLocation resolve(
      final LevelAccessor levelAccessor, final BlockHitResult hit) {
    if (!(levelAccessor instanceof Level level)) {
      return new ImpactLocation(null, hit.getBlockPos(), hit.getLocation(), hit.getLocation());
    }

    SubLevel body = Sable.HELPER.getContaining(level, hit.getBlockPos());
    if (body == null) {
      body = Sable.HELPER.getContaining(level, hit.getLocation());
    }
    if (body == null) {
      return new ImpactLocation(null, hit.getBlockPos(), hit.getLocation(), hit.getLocation());
    }

    final Vec3 localHit = hit.getLocation();
    final Vec3 worldHit = body.logicalPose().transformPosition(localHit);
    return new ImpactLocation(body, hit.getBlockPos(), localHit, worldHit);
  }
}
