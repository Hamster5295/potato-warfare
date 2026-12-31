package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import io.github.hamster5295.potatowarfare.api.ProtectionGateway;
import io.github.hamster5295.potatowarfare.api.ProtectionOutcome;
import io.github.hamster5295.potatowarfare.api.ProtectionResult;
import java.util.Objects;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Core protection settlement service. It is independent of any specific mod, block entity or
 * configuration class: physical bodies, protection cost and protection listeners are supplied
 * through constructor dependencies.
 */
public final class ProtectionService implements ProtectionGateway {
  private final ProtectionTargetResolver resolver;
  private final IntSupplier protectionCost;
  private final ProtectionListener listener;

  public ProtectionService(
      final ProtectionTargetResolver resolver, final IntSupplier protectionCost) {
    this(resolver, protectionCost, ProtectionListener.NOOP);
  }

  public ProtectionService(
      final ProtectionTargetResolver resolver,
      final IntSupplier protectionCost,
      final ProtectionListener listener) {
    this.resolver = Objects.requireNonNull(resolver, "resolver");
    this.protectionCost = Objects.requireNonNull(protectionCost, "protectionCost");
    this.listener = Objects.requireNonNull(listener, "listener");
  }

  @Nullable
  public ProtectionBody findBody(final Level level, final BlockPos pos) {
    return this.resolver.findBody(level, pos);
  }

  public boolean isOnPhysicalBody(final Level level, final BlockPos pos) {
    return this.findBody(level, pos) != null;
  }

  public ProtectionSession begin(final ServerLevel level, final ProtectionBody body) {
    return new ProtectionSession(
        this.resolver.findParticipants(level, body),
        this.protectionCost.getAsInt(),
        (pos, severity, cost) -> this.listener.onBlockProtected(level, pos, severity, cost));
  }

  @Nullable
  public ProtectionSession begin(final ServerLevel level, final BlockPos pos) {
    final ProtectionBody body = this.findBody(level, pos);
    return body == null ? null : this.begin(level, body);
  }

  /** Convenience entry point for a single event at one position. */
  public ProtectionResult tryProtect(
      final ServerLevel level, final BlockPos pos, final float severity) {
    if (!ProtectionCostRules.isPositiveSeverity(severity)) {
      return ProtectionResult.skipped();
    }

    final ProtectionBody body = this.findBody(level, pos);
    if (body == null) {
      return new ProtectionResult(
          ProtectionOutcome.NOT_ON_BODY, ProtectionCostRules.normalizedSeverity(severity), 0);
    }

    return this.begin(level, body).tryProtect(pos, severity);
  }
}
