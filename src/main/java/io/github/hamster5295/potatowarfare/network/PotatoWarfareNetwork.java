package io.github.hamster5295.potatowarfare.network;

import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeClientBridge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Network payload registration for this mod. */
public final class PotatoWarfareNetwork {
  private PotatoWarfareNetwork() {}

  public static void register(final RegisterPayloadHandlersEvent event) {
    event
        .registrar("1")
        .playToClient(
            ScopeControlPayload.TYPE,
            ScopeControlPayload.STREAM_CODEC,
            (payload, context) ->
                context.enqueueWork(() -> ScopeClientBridge.handleControlPayload(payload)));
  }
}
