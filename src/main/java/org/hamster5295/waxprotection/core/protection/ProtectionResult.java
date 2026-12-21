package org.hamster5295.waxprotection.core.protection;

public record ProtectionResult(ProtectionOutcome outcome, float severity, int cost) {
  public static ProtectionResult skipped() {
    return new ProtectionResult(ProtectionOutcome.SKIPPED, 0.0F, 0);
  }

  public boolean protectedBlock() {
    return this.outcome == ProtectionOutcome.PROTECTED;
  }
}
