package fr.geoventure.geospace.client;

import fr.geoventure.geospace.client.gui.rocket.GUIMachineDriveProcessor;
import fr.geoventure.geospace.client.render.rocket.RenderDriveProcessor;
import fr.geoventure.geospace.registry.DriveProcessorBlocks;
import fr.geoventure.geocore.client.ClientRegistrations;

/** The drive processor's client start-up (hbm-space {@code ClientProxy}): its screen and block entity renderer. */
public final class DriveProcessorClient {

    private DriveProcessorClient() {}

    public static void init() {
        ClientRegistrations.screens(screens -> screens.register(DriveProcessorBlocks.DRIVE_PROCESSOR_MENU.get(), GUIMachineDriveProcessor::new));
        ClientRegistrations.renderers(r -> r.blockEntity(DriveProcessorBlocks.DRIVE_PROCESSOR_BE.get(), context -> new RenderDriveProcessor()));
    }
}
