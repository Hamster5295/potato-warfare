package io.github.hamster5295.potatowarfare.compat.spore;

/** Pure class-name classification for Spore-owned destructive call sites. */
final class SporeCallerClassifier {
  static final String SPORE_PACKAGE_PREFIX = "com.Harbinger.Spore.";
  private static final String SPORE_ENTITY_PACKAGE_PREFIX = "com.Harbinger.Spore.Sentities.";
  private static final String SPORE_UTILITIES = "com.Harbinger.Spore.ExtremelySusThings.Utilities";

  private SporeCallerClassifier() {}

  static boolean isSporeDestructiveSource(final String className) {
    return className.startsWith(SPORE_ENTITY_PACKAGE_PREFIX) || className.equals(SPORE_UTILITIES);
  }
}
