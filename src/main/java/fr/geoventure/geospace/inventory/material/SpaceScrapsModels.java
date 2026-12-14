package fr.geoventure.geospace.inventory.material;

import com.google.gson.JsonObject;
import fr.geoventure.geontm.items.ScrapsModels;
import fr.geoventure.geocore.dejson.Data;
import fr.geoventure.geocore.dejson.Dejson;
import java.util.List;
/** Extends the host selector with the palettes of Space's actual material registrations. */
public final class SpaceScrapsModels {
    private SpaceScrapsModels() {}

    public static void declare() {
        SpaceOreMaterials.register();
        SpaceAlloyMaterials.register();
        SpaceMaterials.register();
        Dejson.generatedSprites("geontm:items/plate_welded", "_", List.of(SpaceAlloyMaterials.IRIDIUM.name));
        var json = new JsonObject();
        json.add("model", ScrapsModels.definition("geospace").toJson());
        Data.declareAsset("assets/geontm/models/item/scraps.json",
                ScrapsModels.FALLBACK_MODEL.models(ScrapsModels.FALLBACK_MODEL_ID)
                        .get(ScrapsModels.FALLBACK_MODEL_ID));
        Data.declareAsset("assets/geontm/items/scraps.json", json);
    }
}
