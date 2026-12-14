package fr.geoventure.geospace.client.render;

import fr.geoventure.geospace.client.render.rocket.RenderCombatDropPod;
import fr.geoventure.geospace.registry.DropPodContent;
import fr.geoventure.geocore.client.ClientRegistrations;

/** The combat drop pod's renderers (hbm-space {@code ClientProxy}: the entity and the landed block). */
public final class DropPodRenderers {

    private DropPodRenderers() {}

    public static void init() {
        ClientRegistrations.renderers(r -> {
            r.entity(DropPodContent.COMBAT_POD.get(), RenderCombatDropPod::new);
            RenderCombatPod.register(r);
        });
    }
}
