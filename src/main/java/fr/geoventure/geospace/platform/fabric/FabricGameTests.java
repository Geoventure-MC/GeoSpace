package fr.geoventure.geospace.platform.fabric;

/**
 * The {@code fabric-gametest} entrypoint. On 26.1 GeoCore registers every declared suite itself; below it the
 * legacy framework collects test functions from a generator.
 */
public final class FabricGameTests {

    public FabricGameTests() {}

    //? if fabric && <26.1 {
    /*@net.minecraft.gametest.framework.GameTestGenerator
    public static java.util.Collection<net.minecraft.gametest.framework.TestFunction> generate() {
        fr.geoventure.geospace.gametest.SpaceGameTests.initAll();
        return fr.geoventure.geocore.gametest.GameTests.functionsOf(fr.geoventure.geospace.gametest.SpaceGameTests.TESTS);
    }
    *///?}
}
