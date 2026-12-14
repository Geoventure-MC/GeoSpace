package fr.geoventure.geospace.client;

import fr.geoventure.geospace.client.gui.machine.GUIMachineCryoDistill;
import fr.geoventure.geospace.client.gui.machine.GUIMilkReformer;
import fr.geoventure.geospace.client.render.machine.MachineRenderers;
import fr.geoventure.geospace.registry.SpaceMachines;
import fr.geoventure.geocore.client.ClientRegistrations;

/** The progression machines' client half: their screens and renderers (part one here, B and C in their own classes). */
public final class MachinesClient {

    private MachinesClient() {}

    public static void init() {
        ClientRegistrations.screens(screens -> {
            screens.register(SpaceMachines.CRYO_DISTILL_MENU.get(), GUIMachineCryoDistill::new);
            screens.register(SpaceMachines.MILK_REFORMER_MENU.get(), GUIMilkReformer::new);
        });
        ClientRegistrations.renderers(MachineRenderers::register);
        MachinesClientB.init();
        MachinesClientC.init();
    }
}
