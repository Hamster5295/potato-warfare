package org.hamster5295.waxprotection.compat.cbc;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import org.hamster5295.waxprotection.core.protection.ProtectionResult;
import org.hamster5295.waxprotection.core.protection.ProtectionService;
import org.hamster5295.waxprotection.core.rules.ProtectionCostRules;
import rbasamoyai.createbigcannons.events.ProjectileDamageEvent;

/**
 * Optional Create Big Cannons compatibility.
 *
 * <p>CBC projectiles can destroy blocks directly (large-cannon penetration, autocannon damage,
 * shrapnel and grapeshot) without firing a vanilla explosion. All of those paths call {@link
 * ProjectileDamageEvent}, which is cancellable.
 *
 * <p>CBC also posts this event once at the explosion centre inside {@code
 * CreateBigCannons.handleCustomExplosion} before running the actual explosion. Those centre checks
 * must not be cancelled here: cancelling one disables terrain damage for the whole explosion
 * without our per-block settlement. CBC explosions are handled separately by the vanilla {@code
 * ExplosionEvent.Detonate} listener.
 */
public final class CbcCompat {
  private static final StackWalker STACK_WALKER =
      StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
  private static final String CBC_CLASS = "rbasamoyai.createbigcannons.CreateBigCannons";
  private static final String EXPLOSION_METHOD = "handleCustomExplosion";

  private final ProtectionService protectionService;

  private CbcCompat(final ProtectionService protectionService) {
    this.protectionService = protectionService;
  }

  public static void register(
      final ModContainer modContainer, final ProtectionService protectionService) {
    CbcConfig.register(modContainer);
    final CbcCompat compat = new CbcCompat(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, compat::onProjectileDamage);
  }

  private void onProjectileDamage(final ProjectileDamageEvent event) {
    if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) {
      return;
    }
    if (isExplosionCenterCheck()) {
      return;
    }

    final float severity = CbcConfig.directHitSeverity();
    if (!ProtectionCostRules.isPositiveSeverity(severity)) {
      return;
    }

    final ProtectionResult result =
        this.protectionService.tryProtect(level, event.getPos(), severity);
    if (result.protectedBlock()) {
      event.setCanceled(true);
    }
  }

  /** Detects the pre-explosion terrain-damage check performed by CBC's custom explosions. */
  private static boolean isExplosionCenterCheck() {
    return STACK_WALKER.walk(
        frames ->
            frames
                .limit(32)
                .anyMatch(
                    frame ->
                        CBC_CLASS.equals(frame.getClassName())
                            && EXPLOSION_METHOD.equals(frame.getMethodName())));
  }
}
