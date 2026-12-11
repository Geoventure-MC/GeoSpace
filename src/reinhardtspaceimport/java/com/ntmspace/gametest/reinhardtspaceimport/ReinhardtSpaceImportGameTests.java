package com.ntmspace.gametest.reinhardtspaceimport;

import com.hbm.gametest.portimport.reinhardt.ReinhardtFixtureGameTests;
import com.hbm.gametest.portimport.reinhardt.ReinhardtImportGameTests;
import com.ntmspace.NtmSpace;
import dev.golem.core.gametest.GameTests;

/**
 * HBM's Reinhardt import tests with NTM: Space loaded, under NTM: Space's namespace: the merged tables resolve, the gate
 * lets a world with a body convert and the body moves, the space saved data lands in NTM: Space's files; the registry
 * dump covers both mods from here.
 */
public final class ReinhardtSpaceImportGameTests {
    public static final GameTests.Suite TESTS = GameTests.suite(NtmSpace.MOD_ID);

    static {
        TESTS.function("reinhardtspaceimport_tables_resolve", 20, () -> ReinhardtImportGameTests::tablesResolve);
        TESTS.function("reinhardtspaceimport_bodies_move", 40, () -> ReinhardtImportGameTests::spaceGate);
        TESTS.function("reinhardtspaceimport_space_data", 40, () -> ReinhardtImportGameTests::spaceData);
        TESTS.function("reinhardtspaceimport_space_deferred", 40, () -> ReinhardtImportGameTests::spaceDeferred);
        TESTS.function("reinhardtspaceimport_decisions", 40, () -> ReinhardtImportGameTests::decisions);
        TESTS.function("reinhardtspaceimport_body_ores_and_plants", 40, () -> ReinhardtImportGameTests::bodyOresAndPlants);
        TESTS.function("reinhardtspaceimport_registry_dump", 20, () -> ReinhardtImportGameTests::registryDump);
        TESTS.function("reinhardtspaceimport_fixture_worlds", 20, () -> ReinhardtFixtureGameTests::fixtureWorlds);
    }

    private ReinhardtSpaceImportGameTests() {}
}
