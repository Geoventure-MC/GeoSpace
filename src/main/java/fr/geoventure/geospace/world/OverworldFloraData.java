package fr.geoventure.geospace.world;

import com.google.gson.JsonObject;
import fr.geoventure.geocore.dejson.BiomeModifiers;
import fr.geoventure.geocore.dejson.Features;
import java.util.List;

/** Space GeoNtmWorldGen: plains-only wild fruit, and eight six-block zinc veins at y 5..36 in Kerbin stone. */
public final class OverworldFloraData {
    static {
        var namespace = "geospace";
        Features.biomeTag(namespace, "has_feature/wild_fruit", new String[] {"minecraft:plains", "minecraft:sunflower_plains"});
        for (var flower : List.of("strawberry", "mint")) {
            var id = namespace + ":" + flower;
            Features.configured(namespace, flower, id, null);
            Features.placed(namespace, flower, id, Features.biome());
        }
        BiomeModifiers.addFeatures(namespace, "wild_fruit", "#geospace:has_feature/wild_fruit",
                List.of("geospace:strawberry", "geospace:mint"), BiomeModifiers.VEGETAL_DECORATION);

        Features.configured(namespace, "ore_zinc", "geontm:legacy_ore",
                Features.ore(Features.blockMatch("minecraft:stone"), Features.state("geospace:ore_zinc", "body", "kerbin"), 6));
        var gate = new JsonObject();
        gate.addProperty("type", "geontm:config");
        gate.addProperty("key", "2.D00_overworldOres");
        gate.addProperty("mode", "switch");
        Features.placed(namespace, "ore_zinc", "geospace:ore_zinc", gate, Features.count(8), Features.inSquare(),
                Features.uniformHeight(Features.absolute(5), Features.absolute(36)), Features.biome());
        BiomeModifiers.addFeatures(namespace, "ore_zinc", "#minecraft:is_overworld", "geospace:ore_zinc",
                BiomeModifiers.UNDERGROUND_ORES);
    }

    /** Pack overrides are generated separately from GEONTM's live declarations of the same paths. */
    public static void declare() {
        var count = new JsonObject();
        count.addProperty("type", "minecraft:count");
        count.addProperty("count", 0);
        for (var feature : List.of("australium", "ore_gneiss_lithium")) {
            Features.placed("geontm", feature, "geontm:" + feature, count);
        }
    }

    private OverworldFloraData() {}
    public static void init() {}
}
