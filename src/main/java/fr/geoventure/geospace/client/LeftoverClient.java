package fr.geoventure.geospace.client;

import fr.geoventure.geontm.client.render.BarrelRenderer;
import fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers;
import fr.geoventure.geontm.client.render.item.CustomItemRenderers;
import fr.geoventure.geospace.block.generic.BrownBarrel;
import fr.geoventure.geospace.client.render.RenderAlgaeFilm;
import fr.geoventure.geospace.client.render.RenderOrrery;
import fr.geoventure.geospace.client.render.RenderSpacePlushie;
import fr.geoventure.geospace.registry.LeftoverContent;
import fr.geoventure.geocore.client.ClientRegistrations;

/**
 * The leftover blocks' client half: the orrery, the algae film and the plushies through their own renderers, the oil
 * barrel through GEONTM's {@link BarrelRenderer} (its skin named by {@link BrownBarrel#barrelSkin}, GEONTM {@code BarrelSkin}), and the plushie items'
 * {@code geospace:plushie} item renderer.
 */
public final class LeftoverClient {

    private LeftoverClient() {}

    public static void init() {
        CustomItemRenderers.register("geospace:plushie", RenderSpacePlushie.Item::new);
        ClientRegistrations.renderers(renderers -> {
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, LeftoverContent.ORRERY_BE.get(), RenderOrrery::new);
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, LeftoverContent.ALGAE_FILM_BE.get(), RenderAlgaeFilm::new);
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, LeftoverContent.PLUSHIE_BE.get(), RenderSpacePlushie::new);
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, LeftoverContent.OIL_BARREL_BE.get(),
                    BarrelRenderer<BrownBarrel.Barrel>::new);
        });
    }
}
