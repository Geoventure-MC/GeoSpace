package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
/*import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.SpaceEntry;
import fr.geoventure.geocore.platform.ModEntries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NtmSpace.MOD_ID)
public final class NeoForgeInit {

    public NeoForgeInit(IEventBus bus) {
        ModEntries.start(new SpaceEntry());
        if (fr.geoventure.geocore.platform.Platform.isClient()) fr.geoventure.geospace.client.SpaceClient.init();
    }
}
*///?}
