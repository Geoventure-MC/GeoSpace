package fr.geoventure.geospace.gametest.reinhardtspaceimport;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.gametest.GameTests;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The {@code geospace:reinhardtspaceimport_*} GameTests; release jars drop this package. */
@EventBusSubscriber(modid = NtmSpace.MOD_ID)
public final class ReinhardtSpaceImportGameTestsNeoForge {
    private ReinhardtSpaceImportGameTestsNeoForge() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, ReinhardtSpaceImportGameTests.TESTS);
    }
}
