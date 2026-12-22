package org.hamster5295.waxprotection.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Golden honey splash particle. It moves outward, falls under gravity and collides with the ground
 * through the vanilla particle physics.
 */
public class HoneyParticle extends TextureSheetParticle {
  protected HoneyParticle(
      final ClientLevel level,
      final double x,
      final double y,
      final double z,
      final double xSpeed,
      final double ySpeed,
      final double zSpeed,
      final SpriteSet sprites) {
    super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    this.friction = 0.9F;
    this.gravity = 0.5F;
    this.hasPhysics = true;
    this.lifetime = 18 + this.random.nextInt(10);
    this.quadSize = 0.09F + this.random.nextFloat() * 0.05F;
    this.setColor(
        1.0F, 0.78F + this.random.nextFloat() * 0.12F, 0.22F + this.random.nextFloat() * 0.1F);
    this.pickSprite(sprites);
  }

  @Override
  public ParticleRenderType getRenderType() {
    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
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
      return new HoneyParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
    }
  }
}
