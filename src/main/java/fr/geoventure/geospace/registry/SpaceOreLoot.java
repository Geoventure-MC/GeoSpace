package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.blocks.RawOres;
import fr.geoventure.geocore.registry.Loot;

/** The ordinary GEONTM australium host shares its planetary variants' configured raw acquisition form. */
public final class SpaceOreLoot {

    private SpaceOreLoot() {}

    public static void declare() {
        Loot.replace("geontm", "ore_australium", RawOres.drop("geospace:raw_australium", Loot.self()));
    }
}
