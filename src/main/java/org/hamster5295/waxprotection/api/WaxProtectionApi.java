package org.hamster5295.waxprotection.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.hamster5295.waxprotection.core.protection.ProtectionResult;
import org.hamster5295.waxprotection.core.protection.ProtectionService;

/**
 * Public entry point for other mods that destroy blocks through their own code paths.
 *
 * <p>Call this on the server before removing or damaging a block. Pass a severity in {@code [0.0,
 * 1.0]}: {@code 0} means no damage (the call is skipped), {@code 1.0} means the block would be
 * completely destroyed and costs the configured full-destruction cost from every steamer on the
 * physical body, and intermediate values cost proportionally (rounded up, at least 1 point).
 *
 * <p>Only cancel or skip the block destruction when the returned result is {@link
 * ProtectionResult#protectedBlock()}. Other outcomes mean no steamer was charged and the caller
 * should proceed normally.
 */
public final class WaxProtectionApi {
  private static volatile ProtectionService service;

  private WaxProtectionApi() {}

  public static void install(final ProtectionService protectionService) {
    service = protectionService;
  }

  private static ProtectionService service() {
    final ProtectionService current = service;
    if (current == null) {
      throw new IllegalStateException("Protection service has not been installed");
    }
    return current;
  }

  public static boolean isOnPhysicalBody(final Level level, final BlockPos pos) {
    return service().isOnPhysicalBody(level, pos);
  }

  public static ProtectionResult tryProtect(
      final ServerLevel level, final BlockPos pos, final float severity) {
    return service().tryProtect(level, pos, severity);
  }
}
