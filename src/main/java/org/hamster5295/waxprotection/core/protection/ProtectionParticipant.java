package org.hamster5295.waxprotection.core.protection;

/**
 * One logical steamer taking part in protection settlement. A standalone steamer and a multiblock
 * controller each count as one participant.
 */
public interface ProtectionParticipant {
  int getCapacity();

  void setCapacity(int capacity);
}
