package fr.geoventure.geospace.client;

import fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers;
import fr.geoventure.geospace.client.gui.rocket.GUIOrbitalStationLauncher;
import fr.geoventure.geospace.client.render.station.StationLauncherRenderer;
import fr.geoventure.geospace.registry.StationLauncherBlocks;
import fr.geoventure.geocore.client.ClientRegistrations;
import fr.geoventure.geocore.render.CompatBERProvider;
import fr.geoventure.geocore.render.CompatRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The orbital station launcher's client start-up: its screen and renderer (1.7 {@code ClientProxy}). */
public final class StationLauncherClient {

    private StationLauncherClient() {}

    public static void init() {
        ClientRegistrations.screens(screens ->
                screens.register(StationLauncherBlocks.ORBITAL_STATION_LAUNCHER_MENU.get(), GUIOrbitalStationLauncher::new));
        ClientRegistrations.renderers(renderers -> {
            GeoNtmBlockEntityRenderers.Sink sink = new GeoNtmBlockEntityRenderers.Sink() {
                @Override
                public <T extends BlockEntity, S extends CompatRenderState> void register(BlockEntityType<? extends T> type,
                                                                                             CompatBERProvider<T, S> provider) {
                    renderers.blockEntity(type, provider);
                }
            };
            GeoNtmBlockEntityRenderers.regGem(sink, StationLauncherBlocks.ORBITAL_STATION_LAUNCHER_BE.get(), StationLauncherRenderer::new);
        });
    }
}
