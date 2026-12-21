package org.hamster5295.waxprotection.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.hamster5295.waxprotection.protection.ProtectionResult;
import org.hamster5295.waxprotection.protection.ProtectionService;

/**
 * Public entry point for other mods that destroy blocks through their own code paths.
 *
 * <p>Call this on the server before removing or damaging a block. Pass a severity in {@code [0.0,
 * 1.0]}: {@code 0} means no damage (the call is skipped), {@code 1.0} means the block would be
 * completely destroyed and costs 20 points from every steamer on the physical body, and
 * intermediate values cost proportionally (rounded up, at least 1 point).
 *
 * <p>Only cancel or skip the block destruction when the returned result is {@link
 * ProtectionResult#protectedBlock()}. Other outcomes mean no steamer was charged and the caller
 * should proceed normally.
 */
public final class WaxProtectionApi {
  private WaxProtectionApi() {}

  public static ProtectionResult tryProtect(
      final ServerLevel level, final BlockPos pos, final float severity) {
    return ProtectionService.tryProtect(level, pos, severity);
  }
}
