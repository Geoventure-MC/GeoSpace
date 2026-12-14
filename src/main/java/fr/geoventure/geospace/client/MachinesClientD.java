package fr.geoventure.geospace.client;

import fr.geoventure.geospace.client.gui.machine.GUIMachineStardar;
import fr.geoventure.geospace.client.render.machine.MachineRenderersD;
import fr.geoventure.geospace.registry.SpaceMachinesD;
import fr.geoventure.geocore.client.ClientRegistrations;

/** The progression machines' client half, part D: the StarDar's screen and the StarDar and console renderers. */
public final class MachinesClientD {

    private MachinesClientD() {}

    public static void init() {
        ClientRegistrations.screens(screens -> screens.register(SpaceMachinesD.STARDAR_MENU.get(), GUIMachineStardar::new));
        ClientRegistrations.renderers(MachineRenderersD::register);
    }
}
