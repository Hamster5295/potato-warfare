package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

/**
 * One logical steamer taking part in protection settlement. A standalone steamer and a multiblock
 * controller each count as one participant.
 */
public interface ProtectionParticipant {
  int getCapacity();

  void setCapacity(int capacity);
}
