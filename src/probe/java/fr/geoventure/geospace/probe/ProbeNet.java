package fr.geoventure.geospace.probe;

import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.net.GeoCoreCodec;
import fr.geoventure.geocore.net.GeoCoreNetwork;
import fr.geoventure.geocore.net.GeoCorePayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The probe's own play payload beside NTM: Space's: declared in {@code declare()}, flushed once by GeoCore for every
 * mod. {@code /ntmprobe ping <n>} sends it; the client keeps the last value for the harness query.
 */
public final class ProbeNet {

    private ProbeNet() {}

    public record Ping(int value) implements GeoCorePayload {
        @Override
        public ResourceLocation id() {
            return CODEC.id();
        }
    }

    public static final GeoCoreCodec<Ping> CODEC = GeoCoreCodec.of(Ping.class, Ids.of(ProbeEntry.MOD_ID, "ping"),
            (payload, buf) -> buf.writeVarInt(payload.value()), buf -> new Ping(buf.readVarInt()));

    /** The last ping the client received (client). */
    public static volatile int lastPing = -1;

    public static void init() {
        GeoCoreNetwork.declarePlayToClient(CODEC);
    }

    public static void initClient() {
        GeoCoreNetwork.registerPlayToClient(CODEC, (payload, context) -> lastPing = payload.value());
    }

    public static boolean send(ServerPlayer player, int value) {
        if (!GeoCoreNetwork.canSendToPlayer(player, CODEC)) return false;
        GeoCoreNetwork.sendToPlayer(player, CODEC, new Ping(value));
        return true;
    }
}
