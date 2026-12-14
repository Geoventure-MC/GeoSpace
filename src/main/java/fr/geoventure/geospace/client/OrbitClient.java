package fr.geoventure.geospace.client;

import fr.geoventure.geospace.client.gui.GUIOrbitalStationComputer;
import fr.geoventure.geospace.client.render.station.StationRenderers;
import fr.geoventure.geospace.registry.StationBlocks;
import fr.geoventure.geocore.client.ClientRegistrations;

/**
 * The orbit's client side: the station computer's screen, the station block renderers, the orbit sky
 * ({@link OrbitSky}). Living free fall is applied by the common vanilla-travel hooks on the client and server.
 */
public final class OrbitClient {

    private OrbitClient() {}

    static void init() {
        ClientRegistrations.screens(screens -> screens.register(StationBlocks.ORBITAL_STATION_COMPUTER_MENU.get(), GUIOrbitalStationComputer::new));
        ClientRegistrations.renderers(StationRenderers::register);
        OrbitSky.init();
        fr.geoventure.geontm.client.render.MachineItemNamespaces.add(fr.geoventure.geospace.NtmSpace.MOD_ID);
    }

}
