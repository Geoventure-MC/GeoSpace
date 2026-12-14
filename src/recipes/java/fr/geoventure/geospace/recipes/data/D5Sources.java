package fr.geoventure.geospace.recipes.data;

import fr.geoventure.geocore.world.DataSource;
import java.util.List;

/** NTM: Space's fluid property files and its patches of GEONTM's fluids (hbm-space {@code Fluids.init}). */
public final class D5Sources {

    private D5Sources() {}

    public static List<DataSource<?>> sources() {
        return List.of(new SpaceFluidPropertySource(), new SpaceFluidPatchSource());
    }
}
