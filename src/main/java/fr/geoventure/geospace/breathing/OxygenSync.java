package fr.geoventure.geospace.breathing;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.net.GeoCoreCodec;
import fr.geoventure.geocore.net.GeoCoreNetwork;
import fr.geoventure.geocore.net.GeoCorePayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * A player's own oxygen count for the HUD's bubbles (1.7 synced all of {@code GeoNtmLivingProps} to the player each tick;
 * here oxygen, measured gravity and tank use are sent when they change).
 */
public final class OxygenSync {

    private OxygenSync() {}

    public record Payload(int oxygen, boolean gravity, boolean tankInUse) implements GeoCorePayload {
        @Override
        public ResourceLocation id() {
            return CODEC.id();
        }
    }

    public static final GeoCoreCodec<Payload> CODEC = GeoCoreCodec.of(Payload.class, Ids.of(NtmSpace.MOD_ID, "oxygen"),
            (payload, buf) -> {
                buf.writeVarInt(payload.oxygen());
                buf.writeBoolean(payload.gravity());
                buf.writeBoolean(payload.tankInUse());
            }, buf -> new Payload(buf.readVarInt(), buf.readBoolean(), buf.readBoolean()));

    /** The local player's oxygen as last synced (client). */
    public static volatile int clientOxygen = 100;

    public static void init() {
        GeoCoreNetwork.declarePlayToClient(CODEC);
    }

    public static void initClient() {
        GeoCoreNetwork.registerPlayToClient(CODEC, (payload, context) -> {
            clientOxygen = payload.oxygen();
            Breathing.acceptSync(context.player(), payload.oxygen(), payload.gravity(), payload.tankInUse());
        });
    }

    static void send(ServerPlayer player, int oxygen) {
        if (GeoCoreNetwork.canSendToPlayer(player, CODEC)) GeoCoreNetwork.sendToPlayer(player, CODEC,
                new Payload(oxygen, Breathing.hasGravity(player), Breathing.isTankInUse(player)));
    }
}
