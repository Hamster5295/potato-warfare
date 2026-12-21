package org.hamster5295.waxprotection.protection;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;

/** Bridge between the core protection logic and a mod that provides physical bodies. */
public interface ProtectionTargetResolver {
  @Nullable
  ProtectionBody findBody(Level level, BlockPos pos);

  List<HoneycombSteamerBlockEntity> findSteamers(ServerLevel level, ProtectionBody body);
}
