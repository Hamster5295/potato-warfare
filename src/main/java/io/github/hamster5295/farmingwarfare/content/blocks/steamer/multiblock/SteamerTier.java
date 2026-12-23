package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

public enum SteamerTier {
  SMALL(1),
  MEDIUM(2),
  LARGE(3);

  private final int edgeLength;

  SteamerTier(final int edgeLength) {
    this.edgeLength = edgeLength;
  }

  public int edgeLength() {
    return this.edgeLength;
  }

  public int blockCount() {
    return this.edgeLength * this.edgeLength * this.edgeLength;
  }

  public static SteamerTier byOrdinal(final int ordinal) {
    final SteamerTier[] values = values();
    return ordinal >= 0 && ordinal < values.length ? values[ordinal] : SMALL;
  }
}
