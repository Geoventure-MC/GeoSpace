package fr.geoventure.geospace.probe.platform.neoforge;

//? if neoforge {
/*import fr.geoventure.geospace.probe.ProbeEntry;
import fr.geoventure.geospace.probe.ProbeGameTests;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geocore.platform.ModEntries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod(ProbeEntry.MOD_ID)
public final class ProbeNeoForge {

    public ProbeNeoForge(IEventBus bus) {
        ModEntries.start(new ProbeEntry());
        if (fr.geoventure.geocore.platform.Platform.isClient()) fr.geoventure.geospace.probe.client.ProbeClient.init();
        bus.addListener((RegisterGameTestsEvent event) -> GameTests.register(event, ProbeGameTests.TESTS));
    }
}
*///?}
