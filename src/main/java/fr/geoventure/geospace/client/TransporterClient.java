package fr.geoventure.geospace.client;

import fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers;
import fr.geoventure.geospace.client.gui.GUITransporterLinker;
import fr.geoventure.geospace.client.gui.GUITransporterRocket;
import fr.geoventure.geospace.client.render.transporter.RenderTransporterRocket;
import fr.geoventure.geospace.item.ItemTransporterLinker;
import fr.geoventure.geospace.registry.TransporterBlocks;
import fr.geoventure.geocore.client.ClientRegistrations;
import fr.geoventure.geocore.render.CompatBERProvider;
import fr.geoventure.geocore.render.CompatRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The cargo transporter's client side: the pad's screen and renderer, the linker's screen (opened by the item's
 * client-side use) and the linker's transporter list from the server (1.7 {@code TransporterLinkerPacket}).
 */
public final class TransporterClient {

    private TransporterClient() {}

    public static void init() {
        ClientRegistrations.screens(screens -> screens.register(TransporterBlocks.TRANSPORTER_ROCKET_MENU.get(), GUITransporterRocket::new));
        ClientRegistrations.renderers(renderers -> {
            GeoNtmBlockEntityRenderers.Sink sink = new GeoNtmBlockEntityRenderers.Sink() {
                @Override
                public <T extends BlockEntity, S extends CompatRenderState> void register(BlockEntityType<? extends T> type,
                                                                                             CompatBERProvider<T, S> provider) {
                    renderers.blockEntity(type, provider);
                }
            };
            GeoNtmBlockEntityRenderers.regGem(sink, TransporterBlocks.TRANSPORTER_ROCKET_BE.get(), RenderTransporterRocket::new);
        });
        ItemTransporterLinker.registerClientPayload();
        ItemTransporterLinker.setScreenOpener(GUITransporterLinker::open);
    }
}
