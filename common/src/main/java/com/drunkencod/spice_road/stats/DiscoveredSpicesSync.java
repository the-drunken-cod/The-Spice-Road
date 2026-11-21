package com.drunkencod.spice_road.stats;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import com.drunkencod.spice_road.Constants;

/**
 * Server-to-client payload carrying the Spices the receiving player has discovered,
 * so the client can show it (e.g. in the Flavor Folio). Sent to a player on
 * join and whenever their set grows. Each loader registers the payload type
 * and forwards received payloads to {@link #handle}.
 *
 * @param spices The item IDs of the discovered Spices.
 */
public record DiscoveredSpicesSync(List<String> spices) implements CustomPacketPayload {

    /** Payload type ID. */
    public static final CustomPacketPayload.Type<DiscoveredSpicesSync> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "discovered_spices_sync"));

    /** Network codec. */
    public static final StreamCodec<ByteBuf, DiscoveredSpicesSync> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
            .apply(ByteBufCodecs.list())
            .map(DiscoveredSpicesSync::new, DiscoveredSpicesSync::spices);

    /**
     * @param player A connected player.
     * @return A payload of the Spices that player has discovered.
     */
    public static DiscoveredSpicesSync of(ServerPlayer player) {
        return new DiscoveredSpicesSync(DiscoveredSpices.of(player.server).itemsOf(player.getUUID()).stream()
                .map(ResourceLocation::toString).sorted().toList());
    }

    /** Applies a received payload on the client. */
    public void handle() {
        Set<ResourceLocation> discovered = new HashSet<>();
        for (String id : spices) {
            ResourceLocation item = DiscoveredSpices.parseId(id);
            if (item != null)
                discovered.add(item);
        }
        ClientDiscoveredSpices.set(discovered);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
