package org.hamster5295.waxprotection.core.protection;

public enum ProtectionOutcome {
  /** Severity was zero or invalid; nothing was checked or changed. */
  SKIPPED,
  /** The position is not on a physical body. */
  NOT_ON_BODY,
  /** The physical body has no honeycomb steamers. */
  NO_STEAMERS,
  /** At least one steamer could not afford the cost; nothing was deducted. */
  INSUFFICIENT,
  /** The event was blocked and every steamer on the body paid the cost once. */
  PROTECTED
}
