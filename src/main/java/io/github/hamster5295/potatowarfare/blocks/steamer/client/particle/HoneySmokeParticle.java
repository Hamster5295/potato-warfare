package io.github.hamster5295.potatowarfare.blocks.steamer.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** Rising honey-coloured smoke particle for a steamer that is actively smelting honeycomb. */
public class HoneySmokeParticle extends BaseAshSmokeParticle {
  protected HoneySmokeParticle(
      final ClientLevel level,
      final double x,
      final double y,
      final double z,
      final double xSpeed,
      final double ySpeed,
      final double zSpeed,
      final float quadSizeMultiplier,
      final SpriteSet sprites) {
    super(
        level,
        x,
        y,
        z,
        0.1F,
        0.1F,
        0.1F,
        xSpeed,
        ySpeed,
        zSpeed,
        quadSizeMultiplier,
        sprites,
        0.3F,
        10,
        -0.08F,
        true);
    this.rCol = 1.0F;
    this.gCol = 0.62F + this.random.nextFloat() * 0.1F;
    this.bCol = 0.12F + this.random.nextFloat() * 0.08F;
  }

  public static class Provider implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet sprites;

    public Provider(final SpriteSet sprites) {
      this.sprites = sprites;
    }

    @Override
    public Particle createParticle(
        final SimpleParticleType type,
        final ClientLevel level,
        final double x,
        final double y,
        final double z,
        final double xSpeed,
        final double ySpeed,
        final double zSpeed) {
      return new HoneySmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, 1.0F, this.sprites);
    }
  }
}
