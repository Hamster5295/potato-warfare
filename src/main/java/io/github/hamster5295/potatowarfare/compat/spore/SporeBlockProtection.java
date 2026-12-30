package io.github.hamster5295.potatowarfare.compat.spore;

import dev.ryanhcode.sable.Sable;
import io.github.hamster5295.potatowarfare.api.PotatoWarfareApi;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared decision logic for Spore's direct block destruction paths.
 *
 * <p>Spore calls {@link Level} destruction and replacement methods from entity, projectile and
 * entity-helper code. The optional Spore mixins route those calls here; only Spore-owned entity
 * code is considered, so Spore's own block decay, block entity cleanup and player tools are not
 * affected.
 */
public final class SporeBlockProtection {
  private static final StackWalker STACK_WALKER =
      StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
  private static final ThreadLocal<ProtectedBlock> LAST_PROTECTED = new ThreadLocal<>();

  private SporeBlockProtection() {}

  public static boolean protectDestroyBlock(final Level level, final BlockPos pos) {
    if (!isOnBody(level, pos)) {
      return false;
    }
    if (!isProtectable(level.getBlockState(pos))) {
      return false;
    }
    if (!isSporeDestructiveCaller()) {
      return false;
    }
    return protect((ServerLevel) level, pos);
  }

  public static boolean protectSetBlock(
      final Level level, final BlockPos pos, final BlockState newState) {
    if (!isOnBody(level, pos)) {
      return false;
    }
    final BlockState oldState = level.getBlockState(pos);
    if (!isProtectable(oldState) || oldState.getBlock() == newState.getBlock()) {
      return false;
    }
    if (!isSporeDestructiveCaller()) {
      return false;
    }
    return protect((ServerLevel) level, pos);
  }

  public static boolean protectFall(final Level level, final BlockPos pos) {
    if (!isOnBody(level, pos)) {
      return false;
    }
    if (!isProtectable(level.getBlockState(pos))) {
      return false;
    }
    if (!isSporeDestructiveCaller()) {
      return false;
    }
    return protect((ServerLevel) level, pos);
  }

  private static boolean isOnBody(final Level level, final BlockPos pos) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return false;
    }
    return Sable.HELPER.getContaining(serverLevel, pos) != null;
  }

  private static boolean isProtectable(final BlockState state) {
    return !state.isAir() && !(state.getBlock() instanceof LiquidBlock);
  }

  private static boolean protect(final ServerLevel level, final BlockPos pos) {
    final long gameTime = level.getGameTime();
    final ProtectedBlock lastProtected = LAST_PROTECTED.get();
    if (lastProtected != null && lastProtected.matches(level, pos, gameTime)) {
      return true;
    }
    final boolean protectedBlock = PotatoWarfareApi.tryProtect(level, pos, 1.0F).protectedBlock();
    if (protectedBlock) {
      LAST_PROTECTED.set(new ProtectedBlock(level, pos.immutable(), gameTime));
    }
    return protectedBlock;
  }

  private static boolean isSporeDestructiveCaller() {
    return STACK_WALKER.walk(
        frames ->
            frames
                .limit(32)
                .map(StackWalker.StackFrame::getClassName)
                .filter(name -> name.startsWith(SporeCallerClassifier.SPORE_PACKAGE_PREFIX))
                .findFirst()
                .map(SporeCallerClassifier::isSporeDestructiveSource)
                .orElse(false));
  }

  private record ProtectedBlock(ServerLevel level, BlockPos pos, long gameTime) {
    private boolean matches(
        final ServerLevel otherLevel, final BlockPos otherPos, final long otherGameTime) {
      return this.level == otherLevel
          && this.pos.equals(otherPos)
          && this.gameTime == otherGameTime;
    }
  }
}
