package fr.geoventure.geospace.probe.platform.forge;

//? if forge {
/*import fr.geoventure.geospace.probe.ProbeEntry;
import fr.geoventure.geospace.probe.ProbeGameTests;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geocore.platform.ModEntries;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ProbeEntry.MOD_ID)
public final class ProbeForge {

    public ProbeForge() {
        ModEntries.start(new ProbeEntry());
        if (fr.geoventure.geocore.platform.Platform.isClient()) fr.geoventure.geospace.probe.client.ProbeClient.init();
        FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterGameTestsEvent event) ->
                GameTests.register(event, ProbeGameTests.TESTS));
    }
}
*///?}
