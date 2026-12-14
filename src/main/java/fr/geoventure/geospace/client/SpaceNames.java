package fr.geoventure.geospace.client;

import fr.geoventure.geocore.client.Translations;
import java.util.List;

/** hbm-space's names for GEONTM blocks and items, read from this mod's lang files as {@code ntmspace.rename.<key>}. */
public final class SpaceNames {

    private static final List<String> KEYS = List.of("block.geontm.fissure_bomb", "block.geontm.moon_turf",
            "block.geontm.refueler", "block.geontm.machine_lpw2", "item.geontm.upgrade_speed_1");

    private SpaceNames() {}

    static void init() {
        for (String key : KEYS) Translations.redirect(key, "geospace.rename." + key);
    }
}
