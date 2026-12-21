package org.hamster5295.waxprotection.protection;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.hamster5295.waxprotection.WaxProtectionRules;

/**
 * Core protection settlement service. It is independent of any specific mod: physical bodies are
 * supplied through the installed {@link ProtectionTargetResolver}.
 */
public final class ProtectionService {
  private static volatile ProtectionTargetResolver resolver;

  private ProtectionService() {}

  public static void setResolver(final ProtectionTargetResolver targetResolver) {
    resolver = targetResolver;
  }

  private static ProtectionTargetResolver resolver() {
    final ProtectionTargetResolver current = resolver;
    if (current == null) {
      throw new IllegalStateException("Protection target resolver has not been installed");
    }
    return current;
  }

  @Nullable
  public static ProtectionBody findBody(final Level level, final BlockPos pos) {
    return resolver().findBody(level, pos);
  }

  public static boolean isOnPhysicalBody(final Level level, final BlockPos pos) {
    return findBody(level, pos) != null;
  }

  public static ProtectionSession begin(final ServerLevel level, final ProtectionBody body) {
    return new ProtectionSession(resolver().findSteamers(level, body));
  }

  @Nullable
  public static ProtectionSession begin(final ServerLevel level, final BlockPos pos) {
    final ProtectionBody body = findBody(level, pos);
    return body == null ? null : begin(level, body);
  }

  /** Convenience entry point for a single event at one position. */
  public static ProtectionResult tryProtect(
      final ServerLevel level, final BlockPos pos, final float severity) {
    if (!WaxProtectionRules.isPositiveSeverity(severity)) {
      return ProtectionResult.skipped();
    }

    final ProtectionBody body = findBody(level, pos);
    if (body == null) {
      return new ProtectionResult(ProtectionOutcome.NOT_ON_BODY, Math.min(1.0F, severity), 0);
    }

    return begin(level, body).tryProtect(severity);
  }
}
