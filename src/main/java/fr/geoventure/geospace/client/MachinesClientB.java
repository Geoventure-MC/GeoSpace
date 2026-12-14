package fr.geoventure.geospace.client;

import fr.geoventure.geospace.client.gui.machine.GUIHydroponic;
import fr.geoventure.geospace.client.gui.machine.GUIVacuumCircuit;
import fr.geoventure.geospace.client.render.machine.MachineRenderersB;
import fr.geoventure.geospace.registry.SpaceMachinesB;
import fr.geoventure.geocore.client.ClientRegistrations;

/** The progression machines' client half, part B (screens and renderers of the machines in {@code SpaceMachinesB}). */
public final class MachinesClientB {

    private MachinesClientB() {}

    public static void init() {
        ClientRegistrations.screens(screens -> {
            screens.register(SpaceMachinesB.HYDROBAY_MENU.get(), GUIHydroponic::new);
            screens.register(SpaceMachinesB.VACUUM_CIRCUIT_MENU.get(), GUIVacuumCircuit::new);
        });
        ClientRegistrations.renderers(MachineRenderersB::register);
    }
}
