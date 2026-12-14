package fr.geoventure.geospace.client.render;

import fr.geoventure.geontm.client.render.SocketCentrepieces;
import fr.geoventure.geospace.client.render.mob.SpaceMobModels;
import fr.geoventure.geospace.registry.SpaceMobs;
import fr.geoventure.geocore.client.ClientRegistrations;

/** Space RenderBatterySocket's angel body, turning above the socket with its charged corner arcs. */
public final class SocketAngelCentrepiece {
    private SocketAngelCentrepiece() {
    }

    public static void init() {
        ClientRegistrations.renderers(registrations -> SocketCentrepieces.register(SpaceMobs.CORE_ANGEL.get(),
                new SocketCentrepieces.Centrepiece(SpaceMobModels::bfangel, "body", SpaceMobModels.BFANGEL, 2F, 5F)));
    }
}
