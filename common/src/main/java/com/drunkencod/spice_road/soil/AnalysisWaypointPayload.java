package com.drunkencod.spice_road.soil;

import io.netty.buffer.ByteBuf;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.compat.map.AnalysisWaypoints;

/**
 * Server-to-client payload telling a player's client what a finished Soil
 * Analyzer analysis told them, so it can leave an Analysis Waypoint in a map
 * mod. Only carries what the chat result already says. Each loader registers
 * the payload type and forwards received payloads to {@link #handle}.
 *
 * @param dimension The dimension the samples were taken in.
 * @param pos       The centroid of the samples.
 * @param outcome   What the analysis said.
 * @param spiceId   The named Spice's ID, or empty unless {@code outcome} is
 *                  {@link SoilAnalysis.Outcome#NAMED}.
 */
public record AnalysisWaypointPayload(ResourceKey<Level> dimension, BlockPos pos, SoilAnalysis.Outcome outcome,
        String spiceId) implements CustomPacketPayload {

    /** Payload type ID. */
    public static final CustomPacketPayload.Type<AnalysisWaypointPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "analysis_waypoint"));

    /** Longest accepted Spice ID, far above any real one. */
    private static final int MAX_SPICE_ID_LENGTH = 64;

    /** Network codec. An unknown outcome index reads as the last one rather than failing the connection. */
    public static final StreamCodec<ByteBuf, AnalysisWaypointPayload> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.DIMENSION), AnalysisWaypointPayload::dimension,
            BlockPos.STREAM_CODEC, AnalysisWaypointPayload::pos,
            ByteBufCodecs.idMapper(AnalysisWaypointPayload::outcomeAt, SoilAnalysis.Outcome::ordinal),
            AnalysisWaypointPayload::outcome,
            ByteBufCodecs.stringUtf8(MAX_SPICE_ID_LENGTH), AnalysisWaypointPayload::spiceId,
            AnalysisWaypointPayload::new);

    /**
     * @param result    What a finished analysis told the player.
     * @param dimension The dimension the samples were taken in.
     * @param pos       The centroid of the samples.
     * @return The payload to send that player.
     */
    public static AnalysisWaypointPayload of(SoilAnalysis.Result result, ResourceKey<Level> dimension,
            BlockPos pos) {
        String spiceId = result.spice() == null ? "" : result.spice().getId();
        return new AnalysisWaypointPayload(dimension, pos, result.outcome(), spiceId);
    }

    private static SoilAnalysis.Outcome outcomeAt(int index) {
        SoilAnalysis.Outcome[] outcomes = SoilAnalysis.Outcome.values();
        return outcomes[Math.max(0, Math.min(index, outcomes.length - 1))];
    }

    /** Applies a received payload on the client. */
    public void handle() {
        AnalysisWaypoints.create(this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
