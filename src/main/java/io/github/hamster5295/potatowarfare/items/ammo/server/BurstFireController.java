package io.github.hamster5295.potatowarfare.items.ammo.server;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Server-side scheduler for delayed burst shots. Each sequence is independent and can cancel. */
@EventBusSubscriber(modid = PotatoWarfareMod.MODID)
public final class BurstFireController {
  private static final List<Sequence> SEQUENCES = new ArrayList<>();

  private BurstFireController() {}

  public static void schedule(
      final ServerLevel level,
      final int initialDelay,
      final int count,
      final int interval,
      final BooleanSupplier shot) {
    if (count <= 0) {
      return;
    }
    SEQUENCES.add(
        new Sequence(
            level,
            count,
            Math.max(1, interval),
            level.getGameTime() + Math.max(1, initialDelay),
            shot));
  }

  @SubscribeEvent
  public static void onServerTick(final ServerTickEvent.Post event) {
    if (SEQUENCES.isEmpty()) {
      return;
    }
    final Iterator<Sequence> iterator = SEQUENCES.iterator();
    while (iterator.hasNext()) {
      final Sequence sequence = iterator.next();
      if (sequence.level.getGameTime() < sequence.nextTick) {
        continue;
      }

      boolean continueBurst;
      try {
        continueBurst = sequence.shot.getAsBoolean();
      } catch (RuntimeException exception) {
        PotatoWarfareMod.LOGGER.error("Burst fire callback failed", exception);
        continueBurst = false;
      }
      sequence.remaining--;
      if (!continueBurst || sequence.remaining <= 0) {
        iterator.remove();
      } else {
        sequence.nextTick += sequence.interval;
      }
    }
  }

  @SubscribeEvent
  public static void onServerStopped(final ServerStoppedEvent event) {
    SEQUENCES.clear();
  }

  private static final class Sequence {
    private final ServerLevel level;
    private final int interval;
    private final BooleanSupplier shot;
    private int remaining;
    private long nextTick;

    private Sequence(
        final ServerLevel level,
        final int remaining,
        final int interval,
        final long nextTick,
        final BooleanSupplier shot) {
      this.level = level;
      this.remaining = remaining;
      this.interval = interval;
      this.nextTick = nextTick;
      this.shot = shot;
    }
  }
}
