package io.github.hamster5295.potatowarfare.network;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client control notification for the Spyglass Scope camera. */
public record ScopeControlPayload(
    BlockPos pos, boolean active, boolean remote, float targetHorizontal, float targetVertical)
    implements CustomPacketPayload {
  public static final Type<ScopeControlPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "scope_control"));

  public static final StreamCodec<RegistryFriendlyByteBuf, ScopeControlPayload> STREAM_CODEC =
      StreamCodec.composite(
          BlockPos.STREAM_CODEC,
          ScopeControlPayload::pos,
          ByteBufCodecs.BOOL,
          ScopeControlPayload::active,
          ByteBufCodecs.BOOL,
          ScopeControlPayload::remote,
          ByteBufCodecs.FLOAT,
          ScopeControlPayload::targetHorizontal,
          ByteBufCodecs.FLOAT,
          ScopeControlPayload::targetVertical,
          ScopeControlPayload::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
