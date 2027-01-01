package io.github.hamster5295.potatowarfare.aiming;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tests pure look-vector construction and sub-level orientation rotation. */
class LookDirectionTest {
  @Test
  void yawAndPitchFollowMinecraftConventions() {
    assertVector(0.0, 0.0, 1.0, LookDirection.fromYawPitch(0.0F, 0.0F));
    assertVector(1.0, 0.0, 0.0, LookDirection.fromYawPitch(-90.0F, 0.0F));
    assertVector(-1.0, 0.0, 0.0, LookDirection.fromYawPitch(90.0F, 0.0F));
    assertVector(0.0, 1.0, 0.0, LookDirection.fromYawPitch(0.0F, -90.0F));
  }

  @Test
  void rotatedSubLevelTransformsLocalLookIntoWorld() {
    final double halfAngle = Math.PI / 4.0;
    final LookDirection.Vector localSouth = LookDirection.fromYawPitch(0.0F, 0.0F);
    final LookDirection.Vector worldEast =
        LookDirection.rotate(localSouth, 0.0, Math.sin(halfAngle), 0.0, Math.cos(halfAngle));
    assertVector(1.0, 0.0, 0.0, worldEast);
  }

  @Test
  void rotatedSubLevelPreservesLocalDirectionRoundTrip() {
    final double halfAngle = Math.PI / 8.0;
    final double qx = 0.0;
    final double qy = Math.sin(halfAngle);
    final double qz = 0.0;
    final double qw = Math.cos(halfAngle);
    final LookDirection.Vector local = LookDirection.fromYawPitch(35.0F, 12.0F);
    final LookDirection.Vector world = LookDirection.rotate(local, qx, qy, qz, qw);
    final LookDirection.Vector roundTrip = LookDirection.rotate(world, -qx, -qy, -qz, qw);
    assertVector(local.x(), local.y(), local.z(), roundTrip);
  }

  private static void assertVector(
      final double x, final double y, final double z, final LookDirection.Vector actual) {
    assertEquals(x, actual.x(), 1.0E-9);
    assertEquals(y, actual.y(), 1.0E-9);
    assertEquals(z, actual.z(), 1.0E-9);
  }
}
