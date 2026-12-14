package fr.geoventure.geospace.fluid;

import com.google.gson.JsonParser;
import fr.geoventure.geocore.dejson.Data;

/** Authored ammonia properties, including the Duna-soil terraformer carried by the chemical thrower. */
public final class SpaceFluidPropertyData {
    static {
        Data.declare("data/geospace/fluid_property/ammonia.json", JsonParser.parseString("""
                {
                  "type": "gaseous",
                  "color": "#00A0F7",
                  "temperature": 20,
                  "hazard": {"poison": 2, "flammability": 0, "reactivity": 1, "symbol": "asphyxiant"},
                  "traits": {
                    "poison": {"withering": true, "level": 4},
                    "geospace:terraformer": {"block": "DUNA"}
                  }
                }
                """).getAsJsonObject());
    }
    private SpaceFluidPropertyData() {}
    public static void init() {}
}
