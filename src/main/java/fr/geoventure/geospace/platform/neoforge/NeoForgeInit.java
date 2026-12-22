package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.SpaceEntry;
import fr.geoventure.geocore.platform.ModEntries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NtmSpace.MOD_ID)
public final class NeoForgeInit {

    public NeoForgeInit(IEventBus bus) {
        ModEntries.start(new SpaceEntry());
        AdAstraAliases.init(bus);
        if (fr.geoventure.geocore.platform.Platform.isClient()) {
            fr.geoventure.geospace.client.SpaceClient.init();
            Client.init(bus);
        }
    }

    private static final class Client {
        static void init(IEventBus bus) {
            bus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) ->
                    e.registerEntityRenderer(AdAstraAliases.WRECK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new));
        }
    }
}
//?}
