package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** Bridge between the core protection logic and a mod that provides physical bodies. */
public interface ProtectionTargetResolver {
  @Nullable
  ProtectionBody findBody(Level level, BlockPos pos);

  List<ProtectionParticipant> findParticipants(ServerLevel level, ProtectionBody body);
}
