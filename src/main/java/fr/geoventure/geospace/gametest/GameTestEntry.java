package fr.geoventure.geospace.gametest;

import fr.geoventure.geocore.platform.ModEntry;

/** Fabric's {@code geocore:entry} for the GameTest suite; release jars drop the class and its line in fabric.mod.json. */
public final class GameTestEntry implements ModEntry {

    @Override
    public void declare() {
        SpaceGameTests.initAll();
    }
}
