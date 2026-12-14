package fr.geoventure.geospace.entity.rocket;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.orbit.OrbitalStation;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.net.GeoCoreCodec;
import fr.geoventure.geocore.net.GeoCoreNetwork;
import fr.geoventure.geocore.net.GeoCorePayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * 1.7 {@code EntityRideableRocket.serialize}/{@code deserialize} ("only used for station syncing"): during a transfer
 * the rocket sends its pilot the travelling station, which becomes the client's {@link OrbitalStation#clientStation}
 * (sky, progress, the transfer overlay).
 */
public final class RocketStationSync {

    private RocketStationSync() {}

    /** The station, written by {@link OrbitalStation#serialize}; decoded into a fresh station on the client. */
    public record Payload(OrbitalStation station) implements GeoCorePayload {
        @Override
        public ResourceLocation id() {
            return CODEC.id();
        }
    }

    public static final GeoCoreCodec<Payload> CODEC = GeoCoreCodec.ofRegistry(Payload.class, Ids.of(NtmSpace.MOD_ID, "rocket_station"),
            (payload, buf) -> payload.station().serialize(buf), buf -> new Payload(OrbitalStation.deserialize(buf)));

    public static void init() {
        GeoCoreNetwork.declarePlayToClient(CODEC);
    }

    public static void initClient() {
        GeoCoreNetwork.registerPlayToClient(CODEC, (payload, context) -> OrbitalStation.clientStation = payload.station());
    }

    static void send(ServerPlayer player, OrbitalStation station) {
        if (GeoCoreNetwork.canSendToPlayer(player, CODEC)) GeoCoreNetwork.sendToPlayer(player, CODEC, new Payload(station));
    }
}
