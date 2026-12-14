package fr.geoventure.geospace.rocket;

import fr.geoventure.geocore.Ids;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** Space 1.7 ResourceManager's HFRWavefrontObject part loads; the remaining parts use face normals. */
public final class RocketPartNormals {
    private RocketPartNormals() {
    }

    public static final Set<ResourceLocation> MESHES = Set.of(
            mesh("geontm", "mp_f_10_kerosene"), mesh("geontm", "mp_f_10_long_kerosene"),
            mesh("geontm", "mp_f_10_15_kerosene"), mesh("geontm", "mp_f_15_kerosene"),
            mesh("geontm", "mp_f_15_hydrogen"), mesh("geontm", "mp_f_15_20_kerosene"),
            mesh("geospace", "mp_f_20_usa"), mesh("geospace", "mp_f_20_6_usa"),
            mesh("geospace", "mp_f_20_3_usa"), mesh("geospace", "mp_f_20_1_usa"),
            mesh("geospace", "mp_f_20_neo"), mesh("geospace", "mp_w_fairing"),
            mesh("geospace", "rp_landing_capsule"), mesh("geospace", "rp_drop_pod"));

    private static ResourceLocation mesh(String namespace, String name) {
        return Ids.of(namespace, "models/missile_parts/" + name + ".obj");
    }
}
