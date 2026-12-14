package fr.geoventure.geospace.satellite;

import fr.geoventure.geontm.saveddata.satellites.Satellite;
import fr.geoventure.geontm.saveddata.satellites.SatelliteType;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/** hbm-space's {@code SatelliteDysonRelay}: a relay a Dyson swarm's energy is beamed through; no behaviour of its own. */
public class SatelliteDysonRelay extends Satellite {

    public static final MapCodec<SatelliteDysonRelay> CODEC = MapCodec.unit(SatelliteDysonRelay::new);

    @Override
    public SatelliteType type() {
        return SpaceSatellites.DYSON_RELAY;
    }

    @Override
    public String getType() {
        return "DYSON_RELAY";
    }

    @Override
    public Component[] getInfo(Level level) {
        return new Component[] { Component.translatable(SpaceSatellites.SAT_DYSON_RELAY.get().getDescriptionId()) };
    }
}
