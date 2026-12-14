package fr.geoventure.geospace.gametest.despaceimport;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.gametest.GameTests;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The {@code geospace:despace_*} GameTests, found by annotation; release jars drop this package. */
@EventBusSubscriber(modid = NtmSpace.MOD_ID)
public final class DeSpaceImportGameTestsNeoForge {
    private DeSpaceImportGameTestsNeoForge() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, DeSpaceImportGameTests.TESTS);
    }
}
